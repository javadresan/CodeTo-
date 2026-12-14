package com.example.data.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun observeUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getUserProgressOnce(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProgress(progress: UserProgressEntity)

    @Query("DELETE FROM user_progress")
    suspend fun clearAll()
}

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getByLessonId(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LessonProgressEntity)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAll()
}

@Dao
interface ExerciseProgressDao {
    @Query("SELECT * FROM exercise_progress")
    fun observeAllExerciseProgress(): Flow<List<ExerciseProgressEntity>>

    @Query("SELECT * FROM exercise_progress WHERE exerciseId = :id")
    suspend fun getById(id: String): ExerciseProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ExerciseProgressEntity)

    @Query("DELETE FROM exercise_progress")
    suspend fun clearAll()
}

@Dao
interface QuizProgressDao {
    @Query("SELECT * FROM quiz_progress")
    fun observeAllQuizProgress(): Flow<List<QuizProgressEntity>>

    @Query("SELECT * FROM quiz_progress WHERE quizId = :quizId")
    suspend fun getByQuizId(quizId: String): QuizProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: QuizProgressEntity)

    @Query("DELETE FROM quiz_progress")
    suspend fun clearAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun observeAllAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE achievementId = :id")
    suspend fun getById(id: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AchievementEntity)

    @Query("DELETE FROM achievements")
    suspend fun clearAll()
}

@Database(
    entities = [
        UserProgressEntity::class,
        LessonProgressEntity::class,
        ExerciseProgressEntity::class,
        QuizProgressEntity::class,
        AchievementEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class CodeToDatabase : RoomDatabase() {
    abstract fun userProgressDao(): UserProgressDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun exerciseProgressDao(): ExerciseProgressDao
    abstract fun quizProgressDao(): QuizProgressDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile
        private var INSTANCE: CodeToDatabase? = null

        fun getInstance(context: Context): CodeToDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CodeToDatabase::class.java,
                    "codeto_learning_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
