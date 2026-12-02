package com.quizmaster.app.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

// Room provides the required offline cache for the available quizzes screen; Room is specified in the project image, not taught by the PDF.
@Entity(tableName = "quiz_cache") data class CachedQuiz(
    @PrimaryKey val id: Long,
    val courseId: Long,
    val title: String,
    val timeLimitMinutes: Int,
    val questionCount: Int
)

@Entity(tableName = "attempt_progress", primaryKeys = ["attemptId", "questionId"])
data class CachedAnswer(val attemptId: Long, val questionId: Long, val optionId: Long)

@Dao interface QuizDao {
    @Query("SELECT * FROM quiz_cache ORDER BY id DESC") suspend fun all(): List<CachedQuiz>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun replaceAll(quizzes: List<CachedQuiz>)
    @Query("SELECT * FROM attempt_progress WHERE attemptId = :attemptId") suspend fun answers(attemptId: Long): List<CachedAnswer>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveAnswer(answer: CachedAnswer)
    @Query("DELETE FROM attempt_progress WHERE attemptId = :attemptId") suspend fun clearAnswers(attemptId: Long)
}

@Database(entities = [CachedQuiz::class, CachedAnswer::class], version = 1, exportSchema = false)
abstract class QuizDatabase : RoomDatabase() { abstract fun quizDao(): QuizDao }
