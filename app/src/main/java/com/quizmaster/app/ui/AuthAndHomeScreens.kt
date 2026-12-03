package com.quizmaster.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.quizmaster.app.R
import com.quizmaster.app.data.CourseDto
import androidx.compose.foundation.layout.Box

@Composable
fun LoginScreen(busy: Boolean, onLogin: (String, String, String?) -> Unit, onRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    FormColumn {
        BrandMark()
        Text("Welcome back", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Sign in to your courses and quizzes", color = MaterialTheme.colorScheme.secondary)
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(onClick = { onLogin(email.trim(), password, null) }, enabled = !busy && email.isNotBlank() && password.isNotBlank(), modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(if (busy) "Signing in…" else "Sign in") }
        TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("New to QuizMaster?")
            Text("Create an account")}
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }}
}

@Composable
fun RegisterScreen(busy: Boolean, onRegister: (String, String, String, String) -> Unit, onLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("STUDENT") }
    FormColumn {
        BrandMark()
        Text("Create your account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Join a course or create quizzes for your students.", color = MaterialTheme.colorScheme.secondary)
        OutlinedTextField(name, { name = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password (8+ characters)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("I am a", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf("STUDENT" to "Student", "INSTRUCTOR" to "Instructor").forEach { (value, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = role == value, onClick = { role = value })
                    Text(label)
                }
            }
        }
        Button(onClick = { onRegister(name.trim(), email.trim(), password, role) }, enabled = !busy && name.isNotBlank() && email.contains("@") && password.length >= 8, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(if (busy) "Creating account…" else "Create account") }
        TextButton(onClick = onLogin, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Already registered? Sign in") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

@Composable
fun HomeScreen(state: AppState, onCourses: () -> Unit, onQuizzes: () -> Unit, onCreateCourse: () -> Unit, onAdmin: () -> Unit, onProfile: () -> Unit, onRefresh: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Good to see you,", style = MaterialTheme.typography.titleMedium)
                    Text(state.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(when(state.role) { "INSTRUCTOR" -> "Your teaching space is ready."; "ADMIN" -> "Your platform overview is ready."; else -> "Ready for your next quiz?" }, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Courses", state.courses.size.toString(), Modifier.weight(1f))
                StatCard("Available quizzes", state.quizzes.size.toString(), Modifier.weight(1f))
            }
        }
        item { Text("Quick actions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        item { ActionCard("My courses", "Join with a course code or see your classes", "Open courses", onCourses) }
        item { ActionCard("Quizzes", "Take an exam or manage your question bank", "View quizzes", onQuizzes) }
        if (state.role == "INSTRUCTOR") item { ActionCard("New course", "Create a course and share its join code", "Create course", onCreateCourse) }
        if (state.role == "ADMIN") item { ActionCard("Admin overview", "See users, courses, quizzes, and attempts", "Open overview", onAdmin) }
        item { ActionCard("Your profile", "Account details and sign out", "Open profile", onProfile) }
        item { OutlinedButton(onClick = onRefresh, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text(if (state.busy) "Refreshing…" else "Refresh") } }
        if (state.busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
fun CoursesScreen(state: AppState, onJoin: (String) -> Unit, onCreate: () -> Unit, onRefresh: () -> Unit) {
    var code by remember { mutableStateOf("") }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (state.role == "STUDENT") item {
            SectionCard {
                Text("Join a course", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Enter the code shared by your instructor.", color = MaterialTheme.colorScheme.secondary)
                OutlinedTextField(code, { code = it.uppercase() }, label = { Text("Course join code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { onJoin(code.trim()); code = "" }, enabled = !state.busy && code.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Join course") }
            }
        }
        if (state.role == "INSTRUCTOR") item { Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) { Text("＋  Create a course") } }
        item { Text("Your courses", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (state.courses.isEmpty()) item { EmptyState("No courses yet. Join one with a code to get started.") }
        items(state.courses, key = { it.id }) { course -> CourseCard(course) }
        item { TextButton(onClick = onRefresh, enabled = !state.busy) { Text("Refresh courses") } }
    }
}

@Composable
fun CreateCourseScreen(busy: Boolean, onCreate: (String) -> Unit) {
    var title by remember { mutableStateOf("") }
    FormColumn {
        Text("Create a course", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Students will use the generated code to join.", color = MaterialTheme.colorScheme.secondary)
        OutlinedTextField(title, { title = it }, label = { Text("Course name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(onClick = { onCreate(title.trim()) }, enabled = !busy && title.isNotBlank(), modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Create course") }
    }
}

@Composable
fun ProfileScreen(name: String, role: String, onSave: (String) -> Unit, onSignOut: () -> Unit) {
    var editedName by remember(name) { mutableStateOf(name) }
    FormColumn {
        BrandMark()
        Text("Your profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(editedName, { editedName = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        InfoRow("Account role", role.lowercase().replaceFirstChar { it.uppercase() })
        InfoRow("Product", "QuizMaster · Online Quiz & Exam")
        Button(onClick = { onSave(editedName.trim()) }, enabled = editedName.isNotBlank() && editedName.trim() != name, modifier = Modifier.fillMaxWidth()) { Text("Save profile") }
        Button(onClick = onSignOut, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth()) { Text("Sign out") }
    }
}

@Composable
fun FormColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).imePadding(), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally, content = content)
}

@Composable
fun BrandMark() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(90.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun ActionCard(title: String, description: String, action: String, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.secondary)
            TextButton(onClick = onClick) { Text(action) }
        }
    }
}

@Composable
fun CourseCard(course: CourseDto) {
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(course.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("Instructor · ${course.instructorName}", color = MaterialTheme.colorScheme.secondary)
            Text("Join code  ${course.joinCode}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content) }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, color = MaterialTheme.colorScheme.secondary); Text(value, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun EmptyState(message: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Text(message, Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
