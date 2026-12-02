package com.quizmaster.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.quizmaster.app.data.AnalyticsDto
import com.quizmaster.app.data.AdminOverviewDto
import com.quizmaster.app.data.AnswerRequest
import com.quizmaster.app.data.AttemptSummaryDto
import com.quizmaster.app.data.AuthRequest
import com.quizmaster.app.data.CourseDto
import com.quizmaster.app.data.CreateCourseRequest
import com.quizmaster.app.data.CreateQuestionRequest
import com.quizmaster.app.data.CreateQuizRequest
import com.quizmaster.app.data.JoinCourseRequest
import com.quizmaster.app.data.LeaderboardDto
import com.quizmaster.app.data.QuizDto
import com.quizmaster.app.data.QuestionDto
import com.quizmaster.app.data.QuizRepository
import com.quizmaster.app.data.QuizSessionDto
import com.quizmaster.app.data.ResultDto
import com.quizmaster.app.data.SessionDto
import com.quizmaster.app.data.SessionStore
import com.quizmaster.app.data.UpdateQuizRequest
import com.quizmaster.app.data.UpdateProfileRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ViewModel and StateFlow provide the MVVM/state-hoisting layer requested by the project sheet; Lab 6 introduces sealed UI states and coroutines.
data class AppState(
    val name: String = "",
    val role: String = "STUDENT",
    val signedIn: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
    val courses: List<CourseDto> = emptyList(),
    val quizzes: List<QuizDto> = emptyList(),
    val questionBank: List<QuestionDto> = emptyList(),
    val session: QuizSessionDto? = null,
    val result: ResultDto? = null,
    val history: List<AttemptSummaryDto> = emptyList(),
    val leaderboard: List<LeaderboardDto> = emptyList(),
    val analytics: AnalyticsDto? = null,
    val adminOverview: AdminOverviewDto? = null
)

class QuizViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionStore = SessionStore(application)
    private val repository = QuizRepository(application, sessionStore)
    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    fun restoreSession() = viewModelScope.launch {
        val identity = sessionStore.identity()
        if (identity != null && sessionStore.token() != null) {
            _state.value = _state.value.copy(name = identity.first, role = identity.second, signedIn = true)
            refresh()
        }
    }

    fun signIn(email: String, password: String, role: String? = null) = runRequest {
        val session = repository.api.login(AuthRequest(email = email, password = password, role = role ?: "STUDENT"))
        acceptSession(session)
        refresh()
    }

    fun register(name: String, email: String, password: String, role: String) = runRequest {
        acceptSession(repository.api.register(AuthRequest(name = name, email = email, password = password, role = role)))
        refresh()
    }

    private suspend fun acceptSession(session: SessionDto) {
        sessionStore.save(session.token, session.user.name, session.user.role)
        _state.value = _state.value.copy(name = session.user.name, role = session.user.role, signedIn = true, error = null)
    }

    fun refresh() = runRequest {
        val courses = runCatching { repository.api.courses() }.getOrElse { _state.value.courses }
        val quizzes = repository.quizzes()
        _state.value = _state.value.copy(courses = courses, quizzes = quizzes)
    }

    fun joinCourse(code: String) = runRequest {
        val course = repository.api.joinCourse(JoinCourseRequest(code))
        _state.value = _state.value.copy(notice = "Joined ${course.title}", courses = repository.api.courses())
    }

    fun updateProfile(name: String) = runRequest {
        val user=repository.api.updateProfile(UpdateProfileRequest(name))
        val token=sessionStore.token() ?: error("Sign in again to update your profile.")
        sessionStore.save(token,user.name,user.role)
        _state.value=_state.value.copy(name=user.name,role=user.role,notice="Profile updated")
    }

    fun createCourse(title: String, onCreated: (CourseDto) -> Unit = {}) = runRequest {
        val course = repository.api.createCourse(CreateCourseRequest(title))
        _state.value = _state.value.copy(courses = repository.api.courses(), notice = "Course created")
        onCreated(course)
    }

    fun createQuiz(courseId: Long, title: String, minutes: Int, startsAt: String?, endsAt: String?, onCreated: (QuizDto) -> Unit = {}) = runRequest {
        val quiz = repository.api.createQuiz(CreateQuizRequest(courseId, title, minutes, startsAt, endsAt))
        _state.value = _state.value.copy(quizzes = repository.api.quizzes(), notice = "Quiz created")
        onCreated(quiz)
    }

    fun updateQuiz(quizId: Long, title: String, minutes: Int, startsAt: String?, endsAt: String?, onUpdated: () -> Unit = {}) = runRequest {
        repository.api.updateQuiz(quizId, UpdateQuizRequest(title, minutes, startsAt, endsAt))
        _state.value = _state.value.copy(quizzes = repository.api.quizzes(), notice = "Quiz updated")
        onUpdated()
    }

    fun deleteQuiz(quizId: Long) = runRequest {
        repository.api.deleteQuiz(quizId)
        _state.value = _state.value.copy(quizzes = repository.api.quizzes(), notice = "Quiz deleted")
    }

    fun loadQuestions(quizId: Long) = runRequest { _state.value = _state.value.copy(questionBank = repository.api.questions(quizId)) }

    fun addQuestion(quizId: Long, prompt: String, options: List<String>, correctIndex: Int, type: String = "MCQ", onSaved: () -> Unit = {}) = runRequest {
        repository.api.addQuestion(quizId, CreateQuestionRequest(prompt, type, options, correctIndex))
        _state.value = _state.value.copy(quizzes = repository.api.quizzes(), questionBank = repository.api.questions(quizId), notice = "Question added")
        onSaved()
    }

    fun updateQuestion(quizId: Long, questionId: Long, prompt: String, options: List<String>, correctIndex: Int, type: String, onSaved: () -> Unit = {}) = runRequest {
        repository.api.updateQuestion(quizId, questionId, CreateQuestionRequest(prompt, type, options, correctIndex))
        _state.value = _state.value.copy(questionBank = repository.api.questions(quizId), notice = "Question updated")
        onSaved()
    }

    fun deleteQuestion(quizId: Long, questionId: Long) = runRequest {
        repository.api.deleteQuestion(quizId, questionId)
        _state.value = _state.value.copy(questionBank = repository.api.questions(quizId), notice = "Question deleted")
    }

    fun startQuiz(quizId: Long, onStarted: (QuizSessionDto) -> Unit = {}) = runRequest {
        val session = repository.api.startQuiz(quizId)
        _state.value = _state.value.copy(session = session, result = null)
        onStarted(session)
    }

    fun answer(attemptId: Long, questionId: Long, optionId: Long) = runRequest {
        repository.saveProgress(attemptId, questionId, optionId)
        repository.api.saveAnswer(attemptId, AnswerRequest(questionId, optionId))
    }

    fun saveLocalAnswer(attemptId: Long, questionId: Long, optionId: Long) = viewModelScope.launch {
        try {
            repository.saveProgress(attemptId, questionId, optionId)
            repository.api.saveAnswer(attemptId, AnswerRequest(questionId, optionId))
        }
        catch (error: Exception) { _state.value = _state.value.copy(error = error.message ?: "Could not save local progress") }
    }

    fun loadProgress(attemptId: Long, onLoaded: (Map<Long, Long>) -> Unit) = viewModelScope.launch {
        onLoaded(repository.progress(attemptId))
    }

    fun submitWithAnswers(attemptId: Long, answers: Map<Long, Long>, onSubmitted: (ResultDto) -> Unit = {}) = runRequest {
        answers.forEach { (questionId, optionId) -> repository.api.saveAnswer(attemptId, AnswerRequest(questionId, optionId)) }
        val result = repository.api.submit(attemptId)
        repository.clearProgress(attemptId)
        _state.value = _state.value.copy(result = result)
        val history = runCatching { repository.api.history() }.getOrElse { _state.value.history }
        _state.value = _state.value.copy(history = history)
        onSubmitted(result)
    }

    fun submit(attemptId: Long, onSubmitted: (ResultDto) -> Unit = {}) = runRequest {
        val result = repository.api.submit(attemptId)
        repository.clearProgress(attemptId)
        _state.value = _state.value.copy(result = result, history = repository.api.history())
        onSubmitted(result)
    }

    fun loadHistory() = runRequest { _state.value = _state.value.copy(history = repository.api.history()) }
    fun loadResult(id: Long) = runRequest { _state.value = _state.value.copy(result = null); _state.value = _state.value.copy(result = repository.api.result(id)) }
    fun loadLeaderboard(id: Long) = runRequest { _state.value = _state.value.copy(leaderboard = repository.api.leaderboard(id)) }
    fun loadAnalytics(id: Long) = runRequest { _state.value = _state.value.copy(analytics = repository.api.analytics(id)) }
    fun loadAdminOverview() = runRequest { _state.value = _state.value.copy(adminOverview = repository.api.adminOverview()) }
    fun exportCsv(id: Long, onReady: (String) -> Unit) = runRequest { onReady(withContext(Dispatchers.IO) { repository.api.exportAnalytics(id).string() }) }
    fun clearNotice() { _state.value = _state.value.copy(notice = null) }
    fun clearError() { _state.value = _state.value.copy(error = null) }

    fun signOut() = viewModelScope.launch {
        sessionStore.clear()
        _state.value = AppState()
    }

    private fun runRequest(block: suspend () -> Unit) = viewModelScope.launch {
        _state.value = _state.value.copy(busy = true, error = null, notice = null)
        try { block() }
        catch (error: Exception) { _state.value = _state.value.copy(error = error.message ?: "Something went wrong") }
        finally { _state.value = _state.value.copy(busy = false) }
    }
}

class QuizViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = QuizViewModel(application) as T
}
