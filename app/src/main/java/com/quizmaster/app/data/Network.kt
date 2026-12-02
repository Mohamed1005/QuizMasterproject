package com.quizmaster.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType

private val Context.sessionStore by preferencesDataStore("quizmaster_session")

// DataStore persistence and Retrofit/OkHttp authentication are added for the project-sheet requirements; DataStore is introduced in Lab 7.
class SessionStore(private val context: Context) {
    private val tokenKey = stringPreferencesKey("token")
    private val nameKey = stringPreferencesKey("name")
    private val roleKey = stringPreferencesKey("role")
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    suspend fun token(): String? = context.sessionStore.data.first()[tokenKey]
    suspend fun identity(): Pair<String, String>? {
        val values = context.sessionStore.data.first()
        val name = values[nameKey] ?: return null
        return name to (values[roleKey] ?: "STUDENT")
    }
    suspend fun darkTheme(): Boolean? = context.sessionStore.data.first()[darkThemeKey]
    suspend fun saveDarkTheme(dark: Boolean) { context.sessionStore.edit { it[darkThemeKey] = dark } }
    suspend fun save(token: String, name: String, role: String) { context.sessionStore.edit { it[tokenKey] = token; it[nameKey] = name; it[roleKey] = role } }
    suspend fun clear() { context.sessionStore.edit { it.remove(tokenKey); it.remove(nameKey); it.remove(roleKey) } }
}

object ApiFactory {
    fun create(store: SessionStore): QuizApi {
        val auth = Interceptor { chain ->
            val token = kotlinx.coroutines.runBlocking { store.token() }
            val request = chain.request().newBuilder().apply {
                if (token != null) addHeader("Authorization", "Bearer $token")
            }.build()
            chain.proceed(request)
        }
        val client = OkHttpClient.Builder().addInterceptor(auth).build()
        val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
        return Retrofit.Builder()
            .baseUrl("http://192.168.1.112:8081/api/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build().create(QuizApi::class.java)
    }
}
