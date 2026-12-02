package com.quizmaster.app.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import okhttp3.ResponseBody
import retrofit2.http.Streaming

// Retrofit and JSON serialization implement the required REST connection; the PDF covers Compose and coroutines, not networking libraries.
interface QuizApi {
    @POST("auth/register") suspend fun register(@Body body: AuthRequest): SessionDto
    @POST("auth/login") suspend fun login(@Body body: AuthRequest): SessionDto
    @PUT("users/me") suspend fun updateProfile(@Body body: UpdateProfileRequest): UserDto
    @GET("courses/mine") suspend fun courses(): List<CourseDto>
    @POST("courses") suspend fun createCourse(@Body body: CreateCourseRequest): CourseDto
    @POST("courses/join") suspend fun joinCourse(@Body body: JoinCourseRequest): CourseDto
    @GET("quizzes") suspend fun quizzes(): List<QuizDto>
    @POST("quizzes") suspend fun createQuiz(@Body body: CreateQuizRequest): QuizDto
    @PUT("quizzes/{id}") suspend fun updateQuiz(@Path("id") quizId: Long, @Body body: UpdateQuizRequest): QuizDto
    @DELETE("quizzes/{id}") suspend fun deleteQuiz(@Path("id") quizId: Long): MessageDto
    @GET("quizzes/{id}/questions") suspend fun questions(@Path("id") quizId: Long): List<QuestionDto>
    @POST("quizzes/{id}/questions") suspend fun addQuestion(@Path("id") quizId: Long, @Body body: CreateQuestionRequest): QuestionDto
    @PUT("quizzes/{id}/questions/{questionId}") suspend fun updateQuestion(@Path("id") quizId: Long, @Path("questionId") questionId: Long, @Body body: CreateQuestionRequest): QuestionDto
    @DELETE("quizzes/{id}/questions/{questionId}") suspend fun deleteQuestion(@Path("id") quizId: Long, @Path("questionId") questionId: Long): MessageDto
    @GET("quizzes/{id}/start") suspend fun startQuiz(@Path("id") quizId: Long): QuizSessionDto
    @POST("attempts/{id}/answers") suspend fun saveAnswer(@Path("id") attemptId: Long, @Body body: AnswerRequest): MessageDto
    @POST("attempts/{id}/submit") suspend fun submit(@Path("id") attemptId: Long): ResultDto
    @GET("attempts/{id}/result") suspend fun result(@Path("id") attemptId: Long): ResultDto
    @GET("attempts/mine") suspend fun history(): List<AttemptSummaryDto>
    @GET("quizzes/{id}/leaderboard") suspend fun leaderboard(@Path("id") quizId: Long): List<LeaderboardDto>
    @GET("quizzes/{id}/analytics") suspend fun analytics(@Path("id") quizId: Long): AnalyticsDto
    @Streaming @GET("quizzes/{id}/analytics/csv") suspend fun exportAnalytics(@Path("id") quizId: Long): ResponseBody
    @GET("admin/overview") suspend fun adminOverview(): AdminOverviewDto
}
