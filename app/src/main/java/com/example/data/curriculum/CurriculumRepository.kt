package com.example.data.curriculum

import com.example.data.curriculum.levels.Level01Data
import com.example.data.curriculum.levels.Level02Data
import com.example.data.curriculum.levels.Level03Data
import com.example.data.curriculum.levels.Level04Data
import com.example.data.curriculum.levels.Level05Data
import com.example.data.curriculum.levels.Level06Data
import com.example.data.curriculum.levels.Level07Data
import com.example.data.curriculum.levels.Level08Data
import com.example.data.curriculum.levels.Level09Data
import com.example.data.curriculum.levels.Level10Data
import com.example.data.curriculum.levels.Level11Data
import com.example.data.curriculum.levels.Level12Data
import com.example.data.models.CurriculumLevel
import com.example.data.models.LearningModule
import com.example.data.models.Lesson
import com.example.data.models.QuizQuestion

object CurriculumRepository {
    val levels: List<CurriculumLevel> = listOf(
        Level01Data.level,
        Level02Data.level,
        Level03Data.level,
        Level04Data.level,
        Level05Data.level,
        Level06Data.level,
        Level07Data.level,
        Level08Data.level,
        Level09Data.level,
        Level10Data.level,
        Level11Data.level,
        Level12Data.level,
    )

    val allModules: List<LearningModule> = levels.flatMap { it.modules }

    val allLessons: List<Lesson> = allModules.flatMap { it.lessons }

    val totalLessonsCount: Int = allLessons.size

    private val lessonByIdMap: Map<String, Lesson> = allLessons.associateBy { it.id }
    private val moduleByIdMap: Map<String, LearningModule> = allModules.associateBy { it.id }
    private val levelByIdMap: Map<Int, CurriculumLevel> = levels.associateBy { it.id }

    fun getLevel(levelId: Int): CurriculumLevel? = levelByIdMap[levelId]

    fun getModule(moduleId: String): LearningModule? = moduleByIdMap[moduleId]

    fun getLesson(lessonId: String): Lesson? = lessonByIdMap[lessonId]

    fun getPreviousLesson(lessonId: String): Lesson? {
        val idx = allLessons.indexOfFirst { it.id == lessonId }
        return if (idx > 0) allLessons[idx - 1] else null
    }

    fun getNextLesson(lessonId: String): Lesson? {
        val idx = allLessons.indexOfFirst { it.id == lessonId }
        return if (idx >= 0 && idx < allLessons.lastIndex) allLessons[idx + 1] else null
    }

    fun isLessonUnlocked(lessonId: String, completedLessonIds: Set<String>): Boolean {
        val idx = allLessons.indexOfFirst { it.id == lessonId }
        if (idx <= 0) return true
        if (lessonId in completedLessonIds) return true
        val prev = allLessons[idx - 1]
        return prev.id in completedLessonIds
    }

    fun getQuizById(quizId: String): Pair<String, List<QuizQuestion>>? {
        if (quizId.startsWith("LEVEL_")) {
            val lvlId = quizId.removePrefix("LEVEL_").toIntOrNull() ?: return null
            val lvl = getLevel(lvlId) ?: return null
            return "آزمون جامع سطح ${lvl.id}: ${lvl.titleFa}" to lvl.finalExam
        }
        if (quizId.startsWith("MOD_")) {
            val modId = quizId.removePrefix("MOD_")
            val mod = getModule(modId) ?: return null
            return "آزمون ماژول: ${mod.titleFa}" to mod.moduleQuiz
        }
        return null
    }
}
