package com.quizmaster.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Navigation Compose and MVVM are required by the project sheet; these APIs are beyond the UI components demonstrated in the labs.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizMasterApp(viewModel: QuizViewModel, darkMode: Boolean, onThemeChange: (Boolean) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "login"
    val topLevel = setOf("home", "courses", "quizzes", "history")
    val title = when {
        route.startsWith("take/") -> "Take quiz"
        route.startsWith("result/") -> "Your result"
        route.startsWith("leaderboard/") -> "Leaderboard"
        route.startsWith("analytics/") -> "Quiz analytics"
        route.startsWith("createQuiz/") -> "Create quiz"
        route.startsWith("addQuestion/") -> "Question bank"
        route.startsWith("questionBank/") || route.startsWith("editQuestion/") -> "Question bank"
        route.startsWith("editQuiz/") -> "Edit quiz"
        else -> when(route) {
            "home" -> "QuizMaster"
            "courses" -> "My courses"
            "quizzes" -> "Quizzes"
            "history" -> "Results history"
            "profile" -> "Profile"
            "admin" -> "Admin overview"
            "createCourse" -> "New course"
            "register" -> "Create account"
            else -> "Welcome"
        }
    }

    LaunchedEffect(Unit) { viewModel.restoreSession() }
    LaunchedEffect(state.signedIn) {
        if (state.signedIn && route in setOf("login", "register")) {
            nav.navigate("home") { popUpTo("login") { inclusive = true }; launchSingleTop = true }
        }
    }
    LaunchedEffect(state.error, state.notice) {
        val message = state.error ?: state.notice
        if (message != null) snackbar.showSnackbar(message)
        viewModel.clearError(); viewModel.clearNotice()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (state.signedIn && route !in topLevel && route != "home" && !route.startsWith("take/")) {
                        IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                    }
                },
                actions = {
                    if (state.signedIn && !route.startsWith("take/")) {
                        IconButton(onClick = { onThemeChange(!darkMode) }) {
                            Icon(if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Toggle dark mode")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (state.signedIn && !route.startsWith("take/")) NavigationBar {
                listOf("home" to "Home", "courses" to "Courses", "quizzes" to "Quizzes", "history" to "Results").forEach { (destination, label) ->
                    NavigationBarItem(
                        selected = route == destination,
                        onClick = { nav.navigate(destination) { popUpTo(nav.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                        icon = { Text(label.take(1)) },
                        label = { Text(label) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        NavHost(navController = nav, startDestination = "login", modifier = Modifier.padding(padding)) {
            composable("login") { LoginScreen(busy = state.busy, onLogin = { email, password, _ -> viewModel.signIn(email, password) }, onRegister = { nav.navigate("register") }) }
            composable("register") { RegisterScreen(busy = state.busy, onRegister = { name, email, password, role -> viewModel.register(name, email, password, role) }, onLogin = { nav.popBackStack() }) }
            composable("home") { HomeScreen(state = state, onCourses = { nav.navigate("courses") }, onQuizzes = { nav.navigate("quizzes") }, onCreateCourse = { nav.navigate("createCourse") }, onAdmin = { nav.navigate("admin") }, onProfile = { nav.navigate("profile") }, onRefresh = { viewModel.refresh() }) }
            composable("courses") { CoursesScreen(state = state, onJoin = { viewModel.joinCourse(it) }, onCreate = { nav.navigate("createCourse") }, onRefresh = { viewModel.refresh() }) }
            composable("createCourse") { CreateCourseScreen(busy = state.busy, onCreate = { title -> viewModel.createCourse(title) { nav.popBackStack() } }) }
            composable("quizzes") { QuizListScreen(state = state, onCreate = { courseId -> nav.navigate("createQuiz/$courseId") }, onStart = { id -> viewModel.startQuiz(id) { nav.navigate("take/$id") } }, onAddQuestions = { nav.navigate("questionBank/$it") }, onEdit = { nav.navigate("editQuiz/${it.id}") }, onDelete = { viewModel.deleteQuiz(it.id) }, onAnalytics = { nav.navigate("analytics/$it") }, onLeaderboard = { nav.navigate("leaderboard/$it") }, onRefresh = { viewModel.refresh() }) }
            composable("createQuiz/{courseId}", arguments = listOf(navArgument("courseId") { type = NavType.LongType })) { back ->
                CreateQuizScreen(courseId = back.arguments?.getLong("courseId") ?: 0L, busy = state.busy, onCreate = { title, minutes, start, end -> viewModel.createQuiz(back.arguments?.getLong("courseId") ?: 0L, title, minutes, start, end) { nav.navigate("questionBank/${it.id}") } })
            }
            composable("editQuiz/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) { back ->
                val quiz=state.quizzes.firstOrNull { it.id == (back.arguments?.getLong("quizId") ?: 0L) }
                if (quiz == null) EmptyState("Quiz details are not available.")
                else CreateQuizScreen(courseId = quiz.courseId, busy = state.busy, initial = quiz, onCreate = { title, minutes, start, end -> viewModel.updateQuiz(quiz.id,title,minutes,start,end) { nav.popBackStack() } })
            }
            composable("questionBank/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) { back ->
                val id=back.arguments?.getLong("quizId") ?: 0L
                LaunchedEffect(id) { viewModel.loadQuestions(id) }
                QuestionBankScreen(questions = state.questionBank, busy = state.busy, onAdd = { nav.navigate("addQuestion/$id") }, onEdit = { nav.navigate("editQuestion/$id/${it.id}") }, onDelete = { viewModel.deleteQuestion(id,it) })
            }
            composable("addQuestion/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) { back ->
                val id = back.arguments?.getLong("quizId") ?: 0L
                AddQuestionScreen(busy = state.busy, onAdd = { prompt, options, correct, type -> viewModel.addQuestion(id, prompt, options, correct, type) { nav.popBackStack() } }, onDone = { nav.popBackStack() })
            }
            composable("editQuestion/{quizId}/{questionId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType }, navArgument("questionId") { type = NavType.LongType })) { back ->
                val quizId=back.arguments?.getLong("quizId") ?: 0L
                val question=state.questionBank.firstOrNull { it.id == (back.arguments?.getLong("questionId") ?: 0L) }
                if(question == null) EmptyState("Question details are not available.")
                else AddQuestionScreen(busy = state.busy, initial = question, onAdd = { prompt,options,correct,type -> viewModel.updateQuestion(quizId,question.id,prompt,options,correct,type) { nav.popBackStack() } }, onDone = { nav.popBackStack() })
            }
            composable("take/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) {
                val session = state.session
                if (session == null) EmptyState("Preparing your quiz…")
                else QuizTakeScreen(session = session, busy = state.busy, onSaveLocal = { attempt, question, option -> viewModel.saveLocalAnswer(attempt, question, option) }, onLoadProgress = { attempt, callback -> viewModel.loadProgress(attempt, callback) }, onSubmit = { answers -> viewModel.submitWithAnswers(session.attemptId, answers) { nav.navigate("result/${it.attemptId}") { popUpTo("home") } } }, onAutoSubmit = { viewModel.submit(session.attemptId) { nav.navigate("result/${it.attemptId}") { popUpTo("home") } } })
            }
            composable("result/{attemptId}", arguments = listOf(navArgument("attemptId") { type = NavType.LongType })) { back ->
                val id=back.arguments?.getLong("attemptId") ?: 0L
                LaunchedEffect(id) { viewModel.loadResult(id) }
                ResultScreen(result = state.result, busy = state.busy, onHome = { nav.navigate("home") { popUpTo("home") } })
            }
            composable("history") { LaunchedEffect(Unit) { viewModel.loadHistory() }; HistoryScreen(items = state.history, busy = state.busy, onOpen = { nav.navigate("result/$it") }) }
            composable("leaderboard/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) { back ->
                val id=back.arguments?.getLong("quizId") ?: 0L
                LaunchedEffect(id) { viewModel.loadLeaderboard(id) }
                LeaderboardScreen(items = state.leaderboard, busy = state.busy)
            }
            composable("analytics/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) { back ->
                val id=back.arguments?.getLong("quizId") ?: 0L
                val context= LocalContext.current
                var csvText by remember { mutableStateOf<String?>(null) }
                var csvRequest by remember { mutableIntStateOf(0) }
                // Android's document picker is used for the required CSV export; this platform API is outside the supplied Compose labs.
                val csvPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
                    val content=csvText
                    if(uri != null && content != null) scope.launch(Dispatchers.IO) {
                        val saved=runCatching {
                            requireNotNull(context.contentResolver.openOutputStream(uri)) { "Could not open the selected file." }
                                .bufferedWriter().use { it.write(content) }
                        }.isSuccess
                        withContext(Dispatchers.Main) { snackbar.showSnackbar(if(saved) "CSV export saved" else "Could not save CSV") }
                    }
                    csvText=null
                }
                LaunchedEffect(csvRequest) { if(csvText != null) csvPicker.launch("quiz-$id-results.csv") }
                LaunchedEffect(id) { viewModel.loadAnalytics(id) }
                AnalyticsScreen(value = state.analytics, busy = state.busy, onExport = { viewModel.exportCsv(id) { csvText=it; csvRequest++ } })
            }
            composable("profile") { ProfileScreen(name = state.name, role = state.role, onSave = { viewModel.updateProfile(it) }, onSignOut = { viewModel.signOut(); nav.navigate("login") { popUpTo(nav.graph.id) { inclusive = true } } }) }
            composable("admin") { LaunchedEffect(Unit) { viewModel.loadAdminOverview() }; AdminOverviewScreen(state.adminOverview, state.busy) }
        }
    }
}
