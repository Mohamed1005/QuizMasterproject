package com.quizmaster.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quizmaster.app.data.AnalyticsDto
import com.quizmaster.app.data.AdminOverviewDto
import com.quizmaster.app.data.AttemptSummaryDto
import com.quizmaster.app.data.LeaderboardDto
import com.quizmaster.app.data.ResultDto

@Composable
fun ResultScreen(result: ResultDto?, busy: Boolean, onHome: () -> Unit) {
    if (result == null) {
        LoadingOrEmpty(busy, "Loading your result…")
        return
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${result.percentage.toInt()}%", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(result.quizTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("${result.score} correct out of ${result.total}")
                    LinearProgressIndicator(progress = { if (result.total == 0) 0f else result.score.toFloat() / result.total }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        item { Text("Answer review", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        items(result.answers) { answer ->
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(answer.prompt, fontWeight = FontWeight.SemiBold)
                    Text("Your answer: ${answer.chosen ?: "Not answered"}", color = if (answer.isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    if (!answer.isCorrect) Text("Correct answer: ${answer.correct}", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        item { Button(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("Back to dashboard") } }
    }
}

@Composable
fun HistoryScreen(items: List<AttemptSummaryDto>, busy: Boolean, onOpen: (Long) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Your completed attempts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (items.isEmpty() && !busy) item { EmptyState("Your submitted quizzes will appear here.") }
        items(items, key = { it.attemptId }) { item ->
            Card(onClick = { onOpen(item.attemptId) }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.quizTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(item.submittedAt.take(16).replace('T', ' '), color = MaterialTheme.colorScheme.secondary)
                    }
                    Text("${item.score}/${item.total}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
fun LeaderboardScreen(items: List<LeaderboardDto>, busy: Boolean) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Top quiz results", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (items.isEmpty() && !busy) item { EmptyState("No submitted attempts are available yet.") }
        items(items, key = { it.rank }) { item ->
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${item.rank.toString().padStart(2, '0')}  ${item.studentName}", fontWeight = FontWeight.SemiBold)
                    Text("${item.score} / ${item.total}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
fun AnalyticsScreen(value: AnalyticsDto?, busy: Boolean, onExport: () -> Unit = {}) {
    if (value == null) {
        LoadingOrEmpty(busy, "Loading instructor analytics…")
        return
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Performance overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        item { OutlinedButton(onClick = onExport, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Export results as CSV") } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Average", "${value.average.toInt()}%", Modifier.weight(1f))
                StatCard("Attempts", value.attempts.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Highest", value.highest.toString(), Modifier.weight(1f))
                StatCard("Lowest", value.lowest.toString(), Modifier.weight(1f))
            }
        }
        item { Text("Correct rate · ${value.correctRate.toInt()}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        item { LinearProgressIndicator(progress = { (value.correctRate / 100.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth()) }
        item { Text("Per-question performance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (value.questions.isEmpty()) item { EmptyState("Question statistics appear after students submit attempts.") }
        items(value.questions) { stat ->
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stat.prompt, fontWeight = FontWeight.SemiBold)
                    Text("${stat.correctRate.toInt()}% correct", color = MaterialTheme.colorScheme.secondary)
                    LinearProgressIndicator(progress = { (stat.correctRate / 100.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
fun AdminOverviewScreen(value: AdminOverviewDto?, busy: Boolean) {
    if (value == null) { LoadingOrEmpty(busy, "Loading administration overview…"); return }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Platform overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { StatCard("Users", value.users.toString(), Modifier.weight(1f)); StatCard("Students", value.students.toString(), Modifier.weight(1f)) } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { StatCard("Instructors", value.instructors.toString(), Modifier.weight(1f)); StatCard("Courses", value.courses.toString(), Modifier.weight(1f)) } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { StatCard("Quizzes", value.quizzes.toString(), Modifier.weight(1f)); StatCard("Attempts", value.attempts.toString(), Modifier.weight(1f)) } }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun LoadingOrEmpty(busy: Boolean, message: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth()) else EmptyState(message)
        Spacer(Modifier.height(14.dp))
        Text(message, color = MaterialTheme.colorScheme.secondary)
    }
}
