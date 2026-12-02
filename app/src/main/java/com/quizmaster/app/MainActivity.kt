package com.quizmaster.app

import android.os.Bundle
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quizmaster.app.data.SessionStore
import com.quizmaster.app.ui.QuizMasterApp
import com.quizmaster.app.ui.QuizViewModel
import com.quizmaster.app.ui.QuizViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var darkMode by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val store = remember { SessionStore(context) }
            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) { darkMode = store.darkTheme() }
            val dark = darkMode ?: isSystemInDarkTheme()
            // Lab 7 theme guidance: keep system status icons readable in both color schemes.
            SideEffect {
                val window = (context as Activity).window
                WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !dark
            }
            MaterialTheme(colorScheme = if (dark) darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFFB6C5FF),
                secondary = androidx.compose.ui.graphics.Color(0xFFB7C8E8),
                background = androidx.compose.ui.graphics.Color(0xFF101318),
                surface = androidx.compose.ui.graphics.Color(0xFF191D24)
            ) else lightColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF3459B8),
                secondary = androidx.compose.ui.graphics.Color(0xFF526584),
                background = androidx.compose.ui.graphics.Color(0xFFF6F7FB),
                surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
            )) {
                val vm: QuizViewModel = viewModel(factory = QuizViewModelFactory(application))
                QuizMasterApp(viewModel = vm, darkMode = dark, onThemeChange = { chosen -> darkMode = chosen; scope.launch { store.saveDarkTheme(chosen) } })
            }
        }
    }
}
