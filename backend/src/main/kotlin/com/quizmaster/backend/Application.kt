package com.quizmaster.backend

import io.ktor.http.HttpStatusCode
import io.ktor.http.ContentType
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.delete
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.SQLException
import java.time.DateTimeException

// Ktor, REST routing, and JWT middleware implement the backend layer requested by the project sheet.
fun main() {
    val secret = System.getenv("JWT_SECRET") ?: error("Set JWT_SECRET to a random secret of at least 32 characters.")
    require(secret.length >= 32) { "JWT_SECRET must contain at least 32 characters." }
    val jdbcUrl = System.getenv("JDBC_URL") ?: "jdbc:postgresql://localhost:5432/quizmaster"
    val dbUser = System.getenv("DB_USER") ?: "postgres"
    val dbPassword = System.getenv("DB_PASSWORD") ?: error("Set DB_PASSWORD for the PostgreSQL user.")
    JwtTokens.configure(secret)
    val database = QuizDatabase(jdbcUrl, dbUser, dbPassword)
    val port = (System.getenv("PORT") ?: "8080").toInt()
    embeddedServer(Netty, port = port, host = "0.0.0.0") { module(database) }.start(wait = true)
}

fun Application.module(database: QuizDatabase) {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true; explicitNulls = false }) }
    install(StatusPages) {
        exception<ForbiddenException> { call, cause -> call.respond(HttpStatusCode.Forbidden, MessageDto(cause.message ?: "This action is not allowed.")) }
        exception<DateTimeException> { call, _ -> call.respond(HttpStatusCode.BadRequest, MessageDto("Dates must use ISO-8601 format with a timezone.")) }
        exception<SQLException> { call, cause ->
            if (cause.sqlState == "23505") call.respond(HttpStatusCode.Conflict, MessageDto("That email, course code, or quiz record already exists."))
            else call.respond(HttpStatusCode.InternalServerError, MessageDto("The database could not complete the request."))
        }
        exception<IllegalArgumentException> { call, cause -> call.respond(HttpStatusCode.BadRequest, MessageDto(cause.message ?: "Invalid request.")) }
        exception<IllegalStateException> { call, cause -> call.respond(HttpStatusCode.BadRequest, MessageDto(cause.message ?: "Request could not be completed.")) }
        exception<ContentTransformationException> { call, _ -> call.respond(HttpStatusCode.BadRequest, MessageDto("Request body is invalid.")) }
        exception<Throwable> { call, _ -> call.respond(HttpStatusCode.InternalServerError, MessageDto("The server could not complete the request.")) }
    }
    install(Authentication) {
        jwt("auth-jwt") {
            verifier(JwtTokens.verifier())
            validate { credential ->
                val id=credential.payload.getClaim("uid").asLong()
                if(id != null && id > 0) JWTPrincipal(credential.payload) else null
            }
            challenge { _, _ -> call.respond(HttpStatusCode.Unauthorized, MessageDto("Sign in to continue.")) }
        }
    }
    routing {
        get("/health") { call.respond(MessageDto("QuizMaster API is running")) }
        route("/api") {
            post("/auth/register") {
                val body=call.receive<AuthRequest>(); val (user,token)=db { database.register(body) }
                call.respond(SessionDto(token,user))
            }
            post("/auth/login") {
                val body=call.receive<AuthRequest>(); val (user,token)=db { database.login(body) }; call.respond(SessionDto(token,user))
            }
            authenticate("auth-jwt") {
                get("/admin/overview") {
                    call.requireRole("ADMIN")
                    call.respond(db { database.adminOverview() })
                }
                put("/users/me") {
                    val userId=call.userId();val body=call.receive<UpdateProfileRequest>()
                    call.respond(db { database.updateProfile(userId,body.name) })
                }
                get("/courses/mine") { val userId=call.userId(); call.respond(db { database.courses(userId) }) }
                post("/courses") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val body=call.receive<CreateCourseRequest>()
                    call.respond(db { database.createCourse(userId,body.title) })
                }
                post("/courses/join") {
                    call.requireRole("STUDENT")
                    val userId=call.userId(); val body=call.receive<JoinCourseRequest>()
                    call.respond(db { database.joinCourse(userId,body.joinCode) })
                }
                get("/quizzes") { val userId=call.userId(); call.respond(db { database.quizzes(userId) }) }
                post("/quizzes") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val body=call.receive<CreateQuizRequest>()
                    call.respond(db { database.createQuiz(userId,body.courseId,body.title,body.timeLimitMinutes,body.startsAt,body.endsAt) })
                }
                put("/quizzes/{id}") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id"); val body=call.receive<UpdateQuizRequest>()
                    call.respond(db { database.updateQuiz(userId,id,body) })
                }
                delete("/quizzes/{id}") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id")
                    call.respond(db { database.deleteQuiz(userId,id) })
                }
                get("/quizzes/{id}/questions") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id")
                    call.respond(db { database.questions(userId,id) })
                }
                get("/quizzes/{id}/start") {
                    call.requireRole("STUDENT")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id")
                    call.respond(db { database.start(userId,id) })
                }
                post("/quizzes/{id}/questions") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id"); val body=call.receive<CreateQuestionRequest>()
                    call.respond(db { database.addQuestion(userId,id,body) })
                }
                put("/quizzes/{id}/questions/{questionId}") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id"); val questionId=call.parameters["questionId"].toLongParam("question id"); val body=call.receive<CreateQuestionRequest>()
                    call.respond(db { database.updateQuestion(userId,id,questionId,body) })
                }
                delete("/quizzes/{id}/questions/{questionId}") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id"); val questionId=call.parameters["questionId"].toLongParam("question id")
                    call.respond(db { database.deleteQuestion(userId,id,questionId) })
                }
                post("/attempts/{id}/answers") {
                    call.requireRole("STUDENT")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("attempt id"); val body=call.receive<AnswerRequest>()
                    call.respond(db { database.answer(userId,id,body) })
                }
                post("/attempts/{id}/submit") {
                    call.requireRole("STUDENT")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("attempt id")
                    call.respond(db { database.submit(userId,id) })
                }
                get("/attempts/{id}/result") { val userId=call.userId(); val id=call.parameters["id"].toLongParam("attempt id"); call.respond(db { database.result(userId,id) }) }
                get("/attempts/mine") { val userId=call.userId(); call.respond(db { database.history(userId) }) }
                get("/quizzes/{id}/leaderboard") { val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id"); call.respond(db { database.leaderboard(userId,id) }) }
                get("/quizzes/{id}/analytics") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id")
                    call.respond(db { database.analytics(userId,id) })
                }
                get("/quizzes/{id}/analytics/csv") {
                    call.requireRole("INSTRUCTOR")
                    val userId=call.userId(); val id=call.parameters["id"].toLongParam("quiz id"); val csv=db { database.analyticsCsv(userId,id) }
                    call.respondText(csv, ContentType.Text.CSV.withParameter("charset","UTF-8"))
                }
            }
        }
    }
}

// JDBC calls run on the IO dispatcher so database work never blocks Ktor's event loop.
private suspend fun <T> db(block: () -> T): T = withContext(Dispatchers.IO) { block() }

private fun io.ktor.server.application.ApplicationCall.userId(): Long = principal<JWTPrincipal>()?.payload?.getClaim("uid")?.asLong()
    ?: throw IllegalArgumentException("Sign in to continue.")

private suspend fun io.ktor.server.application.ApplicationCall.requireRole(role: String) {
    val actual=principal<JWTPrincipal>()?.payload?.getClaim("role")?.asString()
    if(actual != role) throw ForbiddenException("This action requires the $role role.")
}

private fun String?.toLongParam(label: String): Long = this?.toLongOrNull() ?: throw IllegalArgumentException("Invalid $label.")

private class ForbiddenException(message: String) : RuntimeException(message)
