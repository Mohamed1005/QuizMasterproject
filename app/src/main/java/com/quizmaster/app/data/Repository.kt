package com.quizmaster.app.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Repository uses coroutine dispatchers as shown in Lab 6 and adds the required Room cache from the project sheet.
class QuizRepository(context: Context, val sessionStore: SessionStore) {
    val api: QuizApi = ApiFactory.create(sessionStore)
    private val db = Room.databaseBuilder(context, QuizDatabase::class.java, "quizmaster.db").build()

    suspend fun quizzes(): List<QuizDto> = withContext(Dispatchers.IO) {
        try {
            val fresh = api.quizzes()
            db.quizDao().replaceAll(fresh.map { CachedQuiz(it.id, it.courseId, it.title, it.timeLimitMinutes, it.questionCount) })
            fresh
        } catch (error: Exception) {
            db.quizDao().all().map { QuizDto(it.id, it.courseId, it.title, it.timeLimitMinutes, it.questionCount) }
        }
    }

    suspend fun saveProgress(attemptId: Long, questionId: Long, optionId: Long) = withContext(Dispatchers.IO) {
        db.quizDao().saveAnswer(CachedAnswer(attemptId, questionId, optionId))
    }
    suspend fun progress(attemptId: Long): Map<Long, Long> = withContext(Dispatchers.IO) {
        db.quizDao().answers(attemptId).associate { it.questionId to it.optionId }
    }
    suspend fun clearProgress(attemptId: Long) = withContext(Dispatchers.IO) { db.quizDao().clearAnswers(attemptId) }
}
