package com.example.data.repository

import com.example.data.curriculum.AchievementsCatalog
import com.example.data.curriculum.CurriculumRepository
import com.example.data.database.AchievementEntity
import com.example.data.database.CodeToDatabase
import com.example.data.database.ExerciseProgressEntity
import com.example.data.database.LessonProgressEntity
import com.example.data.database.QuizProgressEntity
import com.example.data.database.UserProgressEntity
import com.example.data.local_storage.AppSettings
import com.example.data.local_storage.SettingsDataStore
import com.example.data.models.Achievement
import com.example.data.models.DailyMission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.concurrent.TimeUnit

data class AppLearningState(
    val userProgress: UserProgressEntity = UserProgressEntity(),
    val lessonProgressMap: Map<String, LessonProgressEntity> = emptyMap(),
    val exerciseProgressMap: Map<String, ExerciseProgressEntity> = emptyMap(),
    val quizProgressMap: Map<String, QuizProgressEntity> = emptyMap(),
    val unlockedAchievements: Map<String, AchievementEntity> = emptyMap(),
    val settings: AppSettings = AppSettings(),
) {
    val completedLessonIds: Set<String>
        get() = lessonProgressMap.filterValues { it.isCompleted }.keys

    val completedExerciseIds: Set<String>
        get() = exerciseProgressMap.filterValues { it.isCompleted }.keys

    val overallCourseProgress: Float
        get() = (completedLessonIds.size.toFloat() / CurriculumRepository.totalLessonsCount.coerceAtLeast(1)).coerceIn(0f, 1f)

    val dailyMissions: List<DailyMission>
        get() {
            val todayDay = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
            val isToday = userProgress.lastActivityEpochDay == todayDay
            val lessonsToday = if (isToday) userProgress.lessonsCompletedToday else 0
            val exercisesToday = if (isToday) userProgress.exercisesCompletedToday else 0
            val quizzesToday = if (isToday) userProgress.quizzesPassedToday else 0
            return listOf(
                DailyMission(
                    id = "mission_lessons",
                    titleFa = "تکمیل هدف روزانه دروس",
                    targetCount = settings.dailyGoalLessons,
                    currentCount = lessonsToday,
                    xpReward = 40,
                ),
                DailyMission(
                    id = "mission_practice",
                    titleFa = "حل ۱ تمرین کدنویسی در آزمایشگاه",
                    targetCount = 1,
                    currentCount = exercisesToday,
                    xpReward = 30,
                ),
                DailyMission(
                    id = "mission_quiz",
                    titleFa = "قبولی در ۱ آزمون ماژول یا سطح",
                    targetCount = 1,
                    currentCount = quizzesToday,
                    xpReward = 35,
                ),
            )
        }
}

class CodeToRepository(
    private val db: CodeToDatabase,
    private val settingsDataStore: SettingsDataStore,
) {
    private val userDao = db.userProgressDao()
    private val lessonDao = db.lessonProgressDao()
    private val exerciseDao = db.exerciseProgressDao()
    private val quizDao = db.quizProgressDao()
    private val achievementDao = db.achievementDao()

    val appStateFlow: Flow<AppLearningState> = combine(
        userDao.observeUserProgress(),
        lessonDao.observeAllLessonProgress(),
        exerciseDao.observeAllExerciseProgress(),
        quizDao.observeAllQuizProgress(),
        achievementDao.observeAllAchievements(),
        settingsDataStore.settingsFlow,
    ) { values ->
        val user = values[0] as UserProgressEntity? ?: UserProgressEntity()
        @Suppress("UNCHECKED_CAST")
        val lessons = (values[1] as List<LessonProgressEntity>).associateBy { it.lessonId }
        @Suppress("UNCHECKED_CAST")
        val exercises = (values[2] as List<ExerciseProgressEntity>).associateBy { it.exerciseId }
        @Suppress("UNCHECKED_CAST")
        val quizzes = (values[3] as List<QuizProgressEntity>).associateBy { it.quizId }
        @Suppress("UNCHECKED_CAST")
        val achievements = (values[4] as List<AchievementEntity>).filter { it.isUnlocked }.associateBy { it.achievementId }
        val settings = values[5] as AppSettings
        AppLearningState(user, lessons, exercises, quizzes, achievements, settings)
    }

    suspend fun ensureInitialized() {
        if (userDao.getUserProgressOnce() == null) {
            userDao.upsertUserProgress(UserProgressEntity())
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) = settingsDataStore.setOnboardingCompleted(completed)
    suspend fun setFontSizeScale(scale: Float) = settingsDataStore.setFontSizeScale(scale)
    suspend fun setSoundEnabled(enabled: Boolean) = settingsDataStore.setSoundEnabled(enabled)
    suspend fun setAnimationsEnabled(enabled: Boolean) = settingsDataStore.setAnimationsEnabled(enabled)
    suspend fun setDailyGoalLessons(count: Int) = settingsDataStore.setDailyGoalLessons(count)
    suspend fun setDisplayName(name: String) = settingsDataStore.setDisplayName(name)

    suspend fun recordLessonOpened(lessonId: String) {
        val lesson = CurriculumRepository.getLesson(lessonId) ?: return
        val current = userDao.getUserProgressOnce() ?: UserProgressEntity()
        userDao.upsertUserProgress(
            current.copy(
                currentLevel = lesson.levelId,
                currentModuleId = lesson.moduleId,
                lastLessonId = lesson.id,
            )
        )
    }

    suspend fun completeLesson(lessonId: String, quizScore: Int = 100): List<Achievement> {
        val lesson = CurriculumRepository.getLesson(lessonId) ?: return emptyList()
        val now = System.currentTimeMillis()
        val existing = lessonDao.getByLessonId(lessonId)
        val wasAlreadyCompleted = existing?.isCompleted == true

        lessonDao.upsert(
            LessonProgressEntity(
                lessonId = lessonId,
                isCompleted = true,
                completionDate = existing?.completionDate?.takeIf { it > 0L } ?: now,
                quizScore = maxOf(existing?.quizScore ?: 0, quizScore),
                attempts = (existing?.attempts ?: 0) + 1,
            )
        )

        val current = userDao.getUserProgressOnce() ?: UserProgressEntity()
        val nextLesson = CurriculumRepository.getNextLesson(lessonId) ?: lesson
        var updated = applyStreakAndDailyActivity(
            current,
            now = now,
            addLesson = if (!wasAlreadyCompleted) 1 else 0,
        )
        updated = updated.copy(
            currentLevel = nextLesson.levelId,
            currentModuleId = nextLesson.moduleId,
            lastLessonId = nextLesson.id,
            totalXp = updated.totalXp + if (!wasAlreadyCompleted) lesson.xpReward else 0,
            completedLessonsCount = updated.completedLessonsCount + if (!wasAlreadyCompleted) 1 else 0,
        )
        userDao.upsertUserProgress(updated)
        return evaluateAndUnlockAchievements(updated)
    }

    suspend fun completeExercise(exerciseId: String, code: String, xpReward: Int): List<Achievement> {
        val now = System.currentTimeMillis()
        val existing = exerciseDao.getById(exerciseId)
        val wasCompleted = existing?.isCompleted == true

        exerciseDao.upsert(
            ExerciseProgressEntity(
                exerciseId = exerciseId,
                isCompleted = true,
                savedCode = code,
                completionDate = existing?.completionDate?.takeIf { it > 0L } ?: now,
            )
        )

        val current = userDao.getUserProgressOnce() ?: UserProgressEntity()
        var updated = applyStreakAndDailyActivity(
            current,
            now = now,
            addExercise = if (!wasCompleted) 1 else 0,
        )
        updated = updated.copy(
            totalXp = updated.totalXp + if (!wasCompleted) xpReward else 0,
            completedExercisesCount = updated.completedExercisesCount + if (!wasCompleted) 1 else 0,
        )
        userDao.upsertUserProgress(updated)
        return evaluateAndUnlockAchievements(updated)
    }

    suspend fun completeQuiz(quizId: String, score: Int, totalQuestions: Int, xpReward: Int): List<Achievement> {
        val now = System.currentTimeMillis()
        val passed = totalQuestions > 0 && (score.toFloat() / totalQuestions) >= 0.6f
        val existing = quizDao.getByQuizId(quizId)
        val wasPassed = existing?.passed == true

        quizDao.upsert(
            QuizProgressEntity(
                quizId = quizId,
                bestScore = maxOf(existing?.bestScore ?: 0, score),
                totalQuestions = totalQuestions,
                passed = wasPassed || passed,
                completionDate = now,
            )
        )

        val current = userDao.getUserProgressOnce() ?: UserProgressEntity()
        val grantXp = if (passed && !wasPassed) xpReward else 0
        var updated = applyStreakAndDailyActivity(
            current,
            now = now,
            addQuiz = if (passed && !wasPassed) 1 else 0,
        )
        updated = updated.copy(totalXp = updated.totalXp + grantXp)
        userDao.upsertUserProgress(updated)
        return evaluateAndUnlockAchievements(updated)
    }

    private fun applyStreakAndDailyActivity(
        user: UserProgressEntity,
        now: Long,
        addLesson: Int = 0,
        addExercise: Int = 0,
        addQuiz: Int = 0,
    ): UserProgressEntity {
        val today = now / TimeUnit.DAYS.toMillis(1)
        val newStreak = when {
            user.lastActivityEpochDay == 0L -> 1
            user.lastActivityEpochDay == today -> user.currentStreak.coerceAtLeast(1)
            user.lastActivityEpochDay == today - 1 -> user.currentStreak + 1
            else -> 1
        }
        val isSameDay = user.lastActivityEpochDay == today
        return user.copy(
            currentStreak = newStreak,
            longestStreak = maxOf(user.longestStreak, newStreak),
            lastActivityEpochDay = today,
            lessonsCompletedToday = (if (isSameDay) user.lessonsCompletedToday else 0) + addLesson,
            exercisesCompletedToday = (if (isSameDay) user.exercisesCompletedToday else 0) + addExercise,
            quizzesPassedToday = (if (isSameDay) user.quizzesPassedToday else 0) + addQuiz,
            lastActivityTimestamp = now,
        )
    }

    private suspend fun evaluateAndUnlockAchievements(user: UserProgressEntity): List<Achievement> {
        val unlockedNow = mutableListOf<Achievement>()
        val now = System.currentTimeMillis()

        // Snapshot completed counts
        val completedLessonIds = mutableSetOf<String>()
        CurriculumRepository.allLessons.forEach { lesson ->
            if (lessonDao.getByLessonId(lesson.id)?.isCompleted == true) {
                completedLessonIds.add(lesson.id)
            }
        }

        fun isLevelCompleted(levelId: Int): Boolean {
            val lvl = CurriculumRepository.getLevel(levelId) ?: return false
            val ids = lvl.modules.flatMap { it.lessons }.map { it.id }
            return ids.isNotEmpty() && ids.all { it in completedLessonIds }
        }

        var passedQuizzes = 0
        CurriculumRepository.allModules.forEach { m ->
            if (quizDao.getByQuizId("MOD_${m.id}")?.passed == true) passedQuizzes++
        }
        CurriculumRepository.levels.forEach { l ->
            if (quizDao.getByQuizId("LEVEL_${l.id}")?.passed == true) passedQuizzes++
        }

        val conditions = mapOf(
            "first_step" to (completedLessonIds.isNotEmpty()),
            "first_program" to (user.completedExercisesCount >= 1),
            "variables_master" to isLevelCompleted(2),
            "loop_king" to isLevelCompleted(5),
            "bug_hunter" to (user.completedExercisesCount >= 5),
            "function_master" to isLevelCompleted(7),
            "oop_architect" to isLevelCompleted(9),
            "streak_3" to (user.longestStreak >= 3),
            "streak_7" to (user.longestStreak >= 7),
            "quiz_ace" to (passedQuizzes >= 3),
            "python_pro" to (completedLessonIds.size >= 90),
            "codeto_champion" to isLevelCompleted(12),
        )

        var bonusXp = 0
        for (ach in AchievementsCatalog.allAchievements) {
            if (conditions[ach.id] == true) {
                val existing = achievementDao.getById(ach.id)
                if (existing?.isUnlocked != true) {
                    achievementDao.upsert(AchievementEntity(ach.id, isUnlocked = true, unlockedDate = now))
                    unlockedNow.add(ach)
                    bonusXp += ach.xpReward
                }
            }
        }

        if (bonusXp > 0) {
            val latest = userDao.getUserProgressOnce() ?: user
            userDao.upsertUserProgress(latest.copy(totalXp = latest.totalXp + bonusXp))
        }
        return unlockedNow
    }

    suspend fun resetAllProgress() {
        lessonDao.clearAll()
        exerciseDao.clearAll()
        quizDao.clearAll()
        achievementDao.clearAll()
        userDao.clearAll()
        userDao.upsertUserProgress(UserProgressEntity())
    }
}
