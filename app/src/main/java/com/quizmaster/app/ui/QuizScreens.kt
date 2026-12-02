package com.quizmaster.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quizmaster.app.data.QuizDto
import com.quizmaster.app.data.QuestionDto
import com.quizmaster.app.data.QuizSessionDto
import kotlinx.coroutines.delay
import java.time.Instant
import kotlin.math.max

@Composable
fun QuizListScreen(
    state: AppState,
    onCreate: (Long) -> Unit,
    onStart: (Long) -> Unit,
    onAddQuestions: (Long) -> Unit,
    onEdit: (QuizDto) -> Unit,
    onDelete: (QuizDto) -> Unit,
    onAnalytics: (Long) -> Unit,
    onLeaderboard: (Long) -> Unit,
    onRefresh: () -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (state.role == "INSTRUCTOR") {
            item { Text("Create a quiz", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            if (state.courses.isEmpty()) item { EmptyState("Create a course before adding a quiz.") }
            items(state.courses, key = { "course-${it.id}" }) { course ->
                ActionCard(course.title, "Create a quiz for this course", "Create quiz", onClick = { onCreate(course.id) })
            }
        }
        item { Text(if (state.role == "INSTRUCTOR") "Your quizzes" else "Available quizzes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (state.quizzes.isEmpty()) item { EmptyState("No quizzes are available yet.") }
        items(state.quizzes, key = { it.id }) { quiz ->
            QuizCard(quiz = quiz, instructor = state.role == "INSTRUCTOR", onStart = { onStart(quiz.id) }, onAddQuestions = { onAddQuestions(quiz.id) }, onEdit = { onEdit(quiz) }, onDelete = { onDelete(quiz) }, onAnalytics = { onAnalytics(quiz.id) }, onLeaderboard = { onLeaderboard(quiz.id) })
        }
        item { OutlinedButton(onClick = onRefresh, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Refresh quizzes") } }
        if (state.busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun QuizCard(quiz: QuizDto, instructor: Boolean, onStart: () -> Unit, onAddQuestions: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, onAnalytics: () -> Unit, onLeaderboard: () -> Unit) {
    var confirmDelete by remember(quiz.id) { mutableStateOf(false) }
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Delete this quiz?") }, text = { Text("The quiz, attempts, and results will be removed.") }, confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete", color = MaterialTheme.colorScheme.error) } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } })
    Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(quiz.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("${quiz.questionCount} questions · ${quiz.timeLimitMinutes} minutes", color = MaterialTheme.colorScheme.secondary)
            if (quiz.startsAt != null || quiz.endsAt != null) Text("Scheduled quiz", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (instructor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onAddQuestions) { Text("Questions") }
                            OutlinedButton(onClick = onEdit) { Text("Edit quiz") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onAnalytics) { Text("Analytics") }
                            TextButton(onClick = { confirmDelete = true }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                } else {
                    Button(onClick = onStart, enabled = quiz.questionCount > 0) { Text("Start quiz") }
                    OutlinedButton(onClick = onLeaderboard) { Text("Leaderboard") }
                }
            }
        }
    }
}

@Composable
fun CreateQuizScreen(courseId: Long, busy: Boolean, initial: QuizDto? = null, onCreate: (String, Int, String?, String?) -> Unit) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var minutes by remember(initial?.id) { mutableStateOf((initial?.timeLimitMinutes ?: 20).toString()) }
    var startsAt by remember(initial?.id) { mutableStateOf(initial?.startsAt ?: "") }
    var endsAt by remember(initial?.id) { mutableStateOf(initial?.endsAt ?: "") }
    var validation by remember { mutableStateOf<String?>(null) }
    FormColumn {
        Text(if (initial == null) "Set up your quiz" else "Edit quiz details", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Course #$courseId", color = MaterialTheme.colorScheme.secondary)
        OutlinedTextField(title, { title = it; validation = null }, label = { Text("Quiz title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit); validation = null }, label = { Text("Time limit (minutes)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Optional availability dates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text("Use ISO-8601 with timezone, for example 2026-12-10T09:00:00Z.", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(startsAt, { startsAt = it; validation = null }, label = { Text("Starts at (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(endsAt, { endsAt = it; validation = null }, label = { Text("Ends at (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = {
            val limit = minutes.toIntOrNull()
            val validDates = listOf(startsAt, endsAt).filter { it.isNotBlank() }.all { runCatching { Instant.parse(it) }.isSuccess }
            when {
                title.isBlank() -> validation = "Enter a quiz title."
                limit == null || limit !in 1..240 -> validation = "Time limit must be between 1 and 240 minutes."
                !validDates -> validation = "Enter dates in ISO-8601 UTC format."
                else -> onCreate(title.trim(), limit, startsAt.ifBlank { null }, endsAt.ifBlank { null })
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(if (busy) "Saving…" else if (initial == null) "Create quiz" else "Save changes") }
    }
}

@Composable
fun AddQuestionScreen(busy: Boolean, initial: QuestionDto? = null, onAdd: (String, List<String>, Int, String) -> Unit, onDone: () -> Unit) {
    var prompt by remember(initial?.id) { mutableStateOf(initial?.prompt ?: "") }
    var trueFalse by remember(initial?.id) { mutableStateOf(initial?.type == "TRUE_FALSE") }
    var correctIndex by remember(initial?.id) { mutableIntStateOf(initial?.options?.indexOfFirst { it.isCorrect }?.coerceAtLeast(0) ?: 0) }
    val options = remember(initial?.id) { mutableStateListOf(*(initial?.options?.map { it.text }?.toMutableList()?.apply { while(size<4) add("") }?.toTypedArray() ?: arrayOf("", "", "", ""))) }
    var validation by remember { mutableStateOf<String?>(null) }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Add a question", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = !trueFalse, onClick = { trueFalse = false }, label = { Text("Multiple choice") })
                Spacer(Modifier.width(10.dp))
                FilterChip(selected = trueFalse, onClick = { trueFalse = true; options[0] = "True"; options[1] = "False"; correctIndex = 0 }, label = { Text("True / False") })
            }
        }
        item { OutlinedTextField(prompt, { prompt = it; validation = null }, label = { Text("Question") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
        items(if (trueFalse) 2 else 4) { index ->
            if (!trueFalse) OutlinedTextField(options[index], { options[index] = it; validation = null }, label = { Text("Option ${('A'.code + index).toChar()}") }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = correctIndex == index, onClick = { correctIndex = index })
                Text("${if (trueFalse) options[index] else "Option ${('A'.code + index).toChar()}"} is correct")
            }
        }
        item { Text("Choose exactly one correct option.", color = MaterialTheme.colorScheme.secondary) }
        item { validation?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
        item {
            Button(onClick = {
                val active = options.take(if (trueFalse) 2 else 4)
                if (prompt.isBlank() || active.any { it.isBlank() }) validation = "Enter the question and all options."
                else onAdd(prompt.trim(), active.toList(), correctIndex, if (trueFalse) "TRUE_FALSE" else "MCQ")
            }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (initial == null) "Save question" else "Save changes") }
        }
        item { OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Back to question bank") } }
        item { if (busy) LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
fun QuestionBankScreen(questions: List<QuestionDto>, busy: Boolean, onAdd: () -> Unit, onEdit: (QuestionDto) -> Unit, onDelete: (Long) -> Unit) {
    var pendingDelete by remember { mutableStateOf<QuestionDto?>(null) }
    pendingDelete?.let { question ->
        AlertDialog(onDismissRequest = { pendingDelete = null }, title = { Text("Delete this question?") }, text = { Text("This question and its options will be removed from the quiz.") }, confirmButton = { TextButton(onClick = { pendingDelete = null; onDelete(question.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) } }, dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } })
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Question bank", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("＋  Add question") } }
        if (questions.isEmpty() && !busy) item { EmptyState("This quiz has no questions yet.") }
        items(questions, key = { it.id }) { question ->
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(question.prompt, fontWeight = FontWeight.SemiBold)
                    Text("${question.type.replace('_', ' ')} · ${question.options.size} options", color = MaterialTheme.colorScheme.secondary)
                    question.options.forEach { option ->
                        Text("${if (option.isCorrect) "✓  Correct · " else "•  "}${option.text}", color = if (option.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(question) }) { Text("Edit") }
                        TextButton(onClick = { pendingDelete = question }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
fun QuizTakeScreen(session: QuizSessionDto, busy: Boolean, onSaveLocal: (Long, Long, Long) -> Unit, onLoadProgress: (Long, (Map<Long, Long>) -> Unit) -> Unit, onSubmit: (Map<Long, Long>) -> Unit, onAutoSubmit: () -> Unit) {
    val answers: SnapshotStateMap<Long, Long> = remember(session.attemptId) { mutableStateMapOf() }
    var current by remember(session.attemptId) { mutableIntStateOf(0) }
    var secondsLeft by remember(session.attemptId) { mutableLongStateOf(max(0, Instant.parse(session.deadline).epochSecond - Instant.now().epochSecond)) }
    var showSubmit by remember { mutableStateOf(false) }
    val currentAutoSubmit by rememberUpdatedState(onAutoSubmit)

    LaunchedEffect(session.attemptId) { onLoadProgress(session.attemptId) { answers.putAll(it) } }
    LaunchedEffect(session.deadline) {
        while (secondsLeft > 0) { delay(1000); secondsLeft = max(0, Instant.parse(session.deadline).epochSecond - Instant.now().epochSecond) }
        currentAutoSubmit()
    }

    if (showSubmit) AlertDialog(
        onDismissRequest = { showSubmit = false },
        title = { Text("Submit your quiz?") },
        text = { Text("Your answers will be graded and cannot be changed afterward.") },
        confirmButton = { TextButton(onClick = { showSubmit = false; onSubmit(answers.toMap()) }) { Text("Submit") } },
        dismissButton = { TextButton(onClick = { showSubmit = false }) { Text("Review answers") } }
    )

    val question = session.questions.getOrNull(current)
    if (question == null) { EmptyState("This quiz does not have any questions."); return }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(session.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Question ${current + 1} of ${session.questions.size}", color = MaterialTheme.colorScheme.secondary)
            }
            Surface(color = if (secondsLeft < 60) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp)) {
                Text("%02d:%02d".format(secondsLeft / 60, secondsLeft % 60), Modifier.padding(horizontal = 12.dp, vertical = 9.dp), fontWeight = FontWeight.Bold)
            }
        }
        LinearProgressIndicator(progress = { (current + 1).toFloat() / session.questions.size }, modifier = Modifier.fillMaxWidth())
        Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(question.type.replace('_', ' '), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Text(question.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                question.options.forEach { option ->
                    val selected = answers[question.id] == option.id
                    Card(onClick = { answers[question.id] = option.id; onSaveLocal(session.attemptId, question.id, option.id) }, colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected, onClick = { answers[question.id] = option.id; onSaveLocal(session.attemptId, question.id, option.id) })
                            Text(option.text, Modifier.padding(vertical = 12.dp))
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = { current-- }, enabled = current > 0) { Text("Previous") }
            if (current < session.questions.lastIndex) Button(onClick = { current++ }) { Text("Next question") }
            else Button(onClick = { showSubmit = true }, enabled = !busy) { Text("Submit quiz") }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}
