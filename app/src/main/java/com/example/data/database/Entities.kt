package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val currentLevel: Int = 1,
    val currentModuleId: String = "L1M1",
    val lastLessonId: String = "L1M1L1",
    val totalXp: Int = 0,
    val completedLessonsCount: Int = 0,
    val completedExercisesCount: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActivityEpochDay: Long = 0L,
    val lessonsCompletedToday: Int = 0,
    val exercisesCompletedToday: Int = 0,
    val quizzesPassedToday: Int = 0,
    val lastActivityTimestamp: Long = 0L,
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val isCompleted: Boolean = false,
    val completionDate: Long = 0L,
    val quizScore: Int = 0,
    val attempts: Int = 0,
)

@Entity(tableName = "exercise_progress")
data class ExerciseProgressEntity(
    @PrimaryKey val exerciseId: String,
    val isCompleted: Boolean = false,
    val savedCode: String = "",
    val completionDate: Long = 0L,
)

@Entity(tableName = "quiz_progress")
data class QuizProgressEntity(
    @PrimaryKey val quizId: String,
    val bestScore: Int = 0,
    val totalQuestions: Int = 0,
    val passed: Boolean = false,
    val completionDate: Long = 0L,
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val isUnlocked: Boolean = false,
    val unlockedDate: Long = 0L,
)
