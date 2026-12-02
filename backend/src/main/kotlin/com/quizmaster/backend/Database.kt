package com.quizmaster.backend

import kotlinx.serialization.Serializable
import org.mindrot.jbcrypt.BCrypt
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import kotlin.random.Random

@Serializable data class UserDto(val id: Long, val name: String, val email: String, val role: String)
@Serializable data class SessionDto(val token: String, val user: UserDto)
@Serializable data class AuthRequest(val name: String = "", val email: String, val password: String, val role: String = "STUDENT")
@Serializable data class UpdateProfileRequest(val name: String)
@Serializable data class CourseDto(val id: Long, val title: String, val joinCode: String, val instructorName: String)
@Serializable data class CreateCourseRequest(val title: String)
@Serializable data class JoinCourseRequest(val joinCode: String)
@Serializable data class QuizDto(val id: Long, val courseId: Long, val title: String, val timeLimitMinutes: Int, val questionCount: Int, val startsAt: String? = null, val endsAt: String? = null)
@Serializable data class CreateQuizRequest(val courseId: Long, val title: String, val timeLimitMinutes: Int, val startsAt: String? = null, val endsAt: String? = null)
@Serializable data class UpdateQuizRequest(val title: String, val timeLimitMinutes: Int, val startsAt: String? = null, val endsAt: String? = null)
@Serializable data class CreateQuestionRequest(val prompt: String, val type: String = "MCQ", val options: List<String>, val correctIndex: Int)
@Serializable data class OptionDto(val id: Long, val text: String, val isCorrect: Boolean = false)
@Serializable data class QuestionDto(val id: Long, val prompt: String, val type: String, val options: List<OptionDto>)
@Serializable data class QuizSessionDto(val attemptId: Long, val quizId: Long, val title: String, val deadline: String, val questions: List<QuestionDto>)
@Serializable data class AnswerRequest(val questionId: Long, val optionId: Long)
@Serializable data class MessageDto(val message: String)
@Serializable data class ReviewDto(val prompt: String, val chosen: String?, val correct: String, val isCorrect: Boolean)
@Serializable data class ResultDto(val attemptId: Long, val quizTitle: String, val score: Int, val total: Int, val percentage: Double, val answers: List<ReviewDto>)
@Serializable data class AttemptSummaryDto(val attemptId: Long, val quizTitle: String, val score: Int, val total: Int, val submittedAt: String)
@Serializable data class LeaderboardDto(val rank: Int, val studentName: String, val score: Int, val total: Int)
@Serializable data class QuestionStatDto(val prompt: String, val correctRate: Double)
@Serializable data class AnalyticsDto(val average: Double, val highest: Int, val lowest: Int, val attempts: Int, val correctRate: Double, val questions: List<QuestionStatDto> = emptyList())
@Serializable data class AdminOverviewDto(val users: Int, val students: Int, val instructors: Int, val courses: Int, val quizzes: Int, val attempts: Int)

// PostgreSQL JDBC and the relational schema are required by the project image; they are outside the supplied Kotlin lab code.
class QuizDatabase(private val jdbcUrl: String, private val dbUser: String, private val dbPassword: String) {
    init {
        connect().use { c ->
            c.createStatement().use { s ->
                s.execute("""CREATE TABLE IF NOT EXISTS users(id BIGSERIAL PRIMARY KEY,name VARCHAR(120) NOT NULL,email VARCHAR(255) NOT NULL UNIQUE,password_hash VARCHAR(100) NOT NULL,role VARCHAR(20) NOT NULL CHECK(role IN ('STUDENT','INSTRUCTOR','ADMIN')))""")
                s.execute("""CREATE TABLE IF NOT EXISTS courses(id BIGSERIAL PRIMARY KEY,title VARCHAR(200) NOT NULL,join_code VARCHAR(12) NOT NULL UNIQUE,instructor_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE)""")
                s.execute("""CREATE TABLE IF NOT EXISTS enrollments(user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,PRIMARY KEY(user_id,course_id))""")
                s.execute("""CREATE TABLE IF NOT EXISTS quizzes(id BIGSERIAL PRIMARY KEY,course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,title VARCHAR(200) NOT NULL,time_limit_minutes INTEGER NOT NULL CHECK(time_limit_minutes BETWEEN 1 AND 240),starts_at TIMESTAMPTZ,ends_at TIMESTAMPTZ,CHECK(starts_at IS NULL OR ends_at IS NULL OR ends_at > starts_at))""")
                s.execute("""CREATE TABLE IF NOT EXISTS questions(id BIGSERIAL PRIMARY KEY,quiz_id BIGINT NOT NULL REFERENCES quizzes(id) ON DELETE CASCADE,prompt TEXT NOT NULL,type VARCHAR(20) NOT NULL CHECK(type IN ('MCQ','TRUE_FALSE')))""")
                s.execute("""CREATE TABLE IF NOT EXISTS options(id BIGSERIAL PRIMARY KEY,question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,text TEXT NOT NULL,is_correct SMALLINT NOT NULL CHECK(is_correct IN (0,1)))""")
                s.execute("""CREATE TABLE IF NOT EXISTS attempts(id BIGSERIAL PRIMARY KEY,quiz_id BIGINT NOT NULL REFERENCES quizzes(id) ON DELETE CASCADE,user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,started_at TIMESTAMPTZ NOT NULL,submitted_at TIMESTAMPTZ,score INTEGER NOT NULL DEFAULT 0,total INTEGER NOT NULL DEFAULT 0,UNIQUE(quiz_id,user_id))""")
                s.execute("""CREATE TABLE IF NOT EXISTS attempt_answers(attempt_id BIGINT NOT NULL REFERENCES attempts(id) ON DELETE CASCADE,question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,option_id BIGINT REFERENCES options(id) ON DELETE SET NULL,PRIMARY KEY(attempt_id,question_id))""")
                s.execute("CREATE INDEX IF NOT EXISTS idx_quizzes_course ON quizzes(course_id)")
                s.execute("CREATE INDEX IF NOT EXISTS idx_attempts_quiz ON attempts(quiz_id,score DESC)")
            }
        }
    }

    private fun connect(): Connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    fun register(input: AuthRequest): Pair<UserDto, String> {
        require(input.name.isNotBlank() && input.email.contains("@") && input.password.length >= 8) { "Enter a name, valid email, and password with at least 8 characters." }
        val role = input.role.uppercase()
        require(role == "STUDENT" || role == "INSTRUCTOR") { "Role must be STUDENT or INSTRUCTOR." }
        connect().use { c ->
            c.prepareStatement("INSERT INTO users(name,email,password_hash,role) VALUES(?,?,?,?)").use { p ->
                p.setString(1, input.name.trim()); p.setString(2, input.email.trim().lowercase())
                p.setString(3, BCrypt.hashpw(input.password, BCrypt.gensalt(12))); p.setString(4, role); p.executeUpdate()
            }
            val user = userByEmail(c, input.email.trim().lowercase())!!
            return user to tokenFor(user)
        }
    }

    fun login(input: AuthRequest): Pair<UserDto, String> {
        connect().use { c ->
            c.prepareStatement("SELECT id,name,email,password_hash,role FROM users WHERE email=?").use { p ->
                p.setString(1, input.email.trim().lowercase()); p.executeQuery().use { rs ->
                    require(rs.next() && BCrypt.checkpw(input.password, rs.getString("password_hash"))) { "Email or password is incorrect." }
                    val user = UserDto(rs.getLong("id"), rs.getString("name"), rs.getString("email"), rs.getString("role"))
                    return user to tokenFor(user)
                }
            }
        }
    }

    private fun tokenFor(user: UserDto) = JwtTokens.create(user)
    fun updateProfile(userId: Long, name: String): UserDto {
        require(name.isNotBlank() && name.length <= 120) { "Name must contain between 1 and 120 characters." }
        connect().use { c ->
            c.prepareStatement("UPDATE users SET name=? WHERE id=?").use { p -> p.setString(1,name.trim());p.setLong(2,userId);require(p.executeUpdate()==1) { "User account was not found." } }
            return c.prepareStatement("SELECT id,name,email,role FROM users WHERE id=?").use { p -> p.setLong(1,userId);p.executeQuery().use { rs -> rs.next();UserDto(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getString(4)) } }
        }
    }
    private fun userByEmail(c: Connection, email: String): UserDto? = c.prepareStatement("SELECT id,name,email,role FROM users WHERE email=?").use { p ->
        p.setString(1, email); p.executeQuery().use { rs -> if (rs.next()) UserDto(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)) else null }
    }

    fun createCourse(userId: Long, title: String): CourseDto {
        require(title.isNotBlank()) { "Course title is required." }
        val code = (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"[Random.nextInt(32)] }.joinToString("")
        connect().use { c ->
            c.prepareStatement("INSERT INTO courses(title,join_code,instructor_id) VALUES(?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS).use { p ->
                p.setString(1, title.trim()); p.setString(2, code); p.setLong(3, userId); p.executeUpdate()
                p.generatedKeys.use { keys -> keys.next(); return CourseDto(keys.getLong(1), title.trim(), code, userName(c, userId)) }
            }
        }
    }

    fun courses(userId: Long): List<CourseDto> = connect().use { c ->
        c.prepareStatement("SELECT c.id,c.title,c.join_code,u.name FROM courses c JOIN users u ON u.id=c.instructor_id WHERE c.instructor_id=? OR EXISTS(SELECT 1 FROM enrollments e WHERE e.course_id=c.id AND e.user_id=?) ORDER BY c.id DESC").use { p ->
            p.setLong(1,userId); p.setLong(2,userId); p.executeQuery().use { rs -> buildList { while (rs.next()) add(CourseDto(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getString(4))) } }
        }
    }

    fun joinCourse(userId: Long, code: String): CourseDto = connect().use { c ->
        c.prepareStatement("SELECT c.id,c.title,c.join_code,u.name FROM courses c JOIN users u ON u.id=c.instructor_id WHERE c.join_code=?").use { p ->
            p.setString(1,code.trim().uppercase()); p.executeQuery().use { rs ->
                require(rs.next()) { "Course code was not found." }
                val course = CourseDto(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getString(4))
                c.prepareStatement("INSERT INTO enrollments(user_id,course_id) VALUES(?,?) ON CONFLICT(user_id,course_id) DO NOTHING").use { e -> e.setLong(1,userId); e.setLong(2,course.id); e.executeUpdate() }
                course
            }
        }
    }

    fun createQuiz(userId: Long, courseId: Long, title: String, limit: Int, startsAt: String?, endsAt: String?): QuizDto {
        require(title.isNotBlank() && limit in 1..240) { "Enter a title and a time limit from 1 to 240 minutes." }
        val start = startsAt?.takeIf { it.isNotBlank() }?.let { java.time.OffsetDateTime.parse(it).toInstant() }
        val end = endsAt?.takeIf { it.isNotBlank() }?.let { java.time.OffsetDateTime.parse(it).toInstant() }
        require(start == null || end == null || end > start) { "The end date must be after the start date." }
        connect().use { c ->
            require(isCourseInstructor(c, courseId, userId)) { "Only the course instructor can create quizzes." }
            c.prepareStatement("INSERT INTO quizzes(course_id,title,time_limit_minutes,starts_at,ends_at) VALUES(?,?,?,?::timestamptz,?::timestamptz)", java.sql.Statement.RETURN_GENERATED_KEYS).use { p ->
                p.setLong(1,courseId); p.setString(2,title.trim()); p.setInt(3,limit);p.setString(4,start?.toString());p.setString(5,end?.toString());p.executeUpdate()
                p.generatedKeys.use { rs -> rs.next(); return QuizDto(rs.getLong(1),courseId,title.trim(),limit,0,start?.toString(),end?.toString()) }
            }
        }
    }

    fun updateQuiz(userId: Long, quizId: Long, input: UpdateQuizRequest): QuizDto {
        require(input.title.isNotBlank() && input.timeLimitMinutes in 1..240) { "Enter a title and a time limit from 1 to 240 minutes." }
        val start = input.startsAt?.takeIf { it.isNotBlank() }?.let { java.time.OffsetDateTime.parse(it).toInstant() }
        val end = input.endsAt?.takeIf { it.isNotBlank() }?.let { java.time.OffsetDateTime.parse(it).toInstant() }
        require(start == null || end == null || end > start) { "The end date must be after the start date." }
        connect().use { c ->
            require(isQuizInstructor(c, quizId, userId)) { "Only the course instructor can edit this quiz." }
            val started = c.prepareStatement("SELECT 1 FROM attempts WHERE quiz_id=?").use { p -> p.setLong(1, quizId); p.executeQuery().use { it.next() } }
            require(!started) { "A quiz cannot be edited after a student has started it." }
            c.prepareStatement("UPDATE quizzes SET title=?,time_limit_minutes=?,starts_at=?::timestamptz,ends_at=?::timestamptz WHERE id=?").use { p ->
                p.setString(1, input.title.trim()); p.setInt(2, input.timeLimitMinutes); p.setString(3, start?.toString()); p.setString(4, end?.toString()); p.setLong(5, quizId); p.executeUpdate()
            }
            val info = quizInfo(c, quizId)!!
            return QuizDto(quizId, info.first, input.title.trim(), input.timeLimitMinutes, info.third, start?.toString(), end?.toString())
        }
    }

    fun deleteQuiz(userId: Long, quizId: Long): MessageDto = connect().use { c ->
        require(isQuizInstructor(c, quizId, userId)) { "Only the course instructor can delete this quiz." }
        c.prepareStatement("DELETE FROM quizzes WHERE id=?").use { p -> p.setLong(1, quizId); require(p.executeUpdate() == 1) { "Quiz not found." } }
        MessageDto("Quiz deleted")
    }

    fun addQuestion(userId: Long, quizId: Long, input: CreateQuestionRequest): QuestionDto {
        val type = input.type.uppercase()
        require(input.prompt.isNotBlank() && (type == "MCQ" || type == "TRUE_FALSE")) { "Question text and a supported question type are required." }
        require(input.options.size >= 2 && input.options.all { it.isNotBlank() } && input.correctIndex in input.options.indices) { "Provide at least two options and select a correct option." }
        require(type != "TRUE_FALSE" || input.options.size == 2) { "True/False questions must have exactly two options." }
        connect().use { c ->
            require(isQuizInstructor(c, quizId, userId)) { "Only the quiz instructor can add questions." }
            val started = c.prepareStatement("SELECT 1 FROM attempts WHERE quiz_id=?").use { p -> p.setLong(1, quizId); p.executeQuery().use { it.next() } }
            require(!started) { "Questions cannot be added after a student has started the quiz." }
            c.autoCommit = false
            try {
                val questionId = c.prepareStatement("INSERT INTO questions(quiz_id,prompt,type) VALUES(?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS).use { p ->
                    p.setLong(1,quizId); p.setString(2,input.prompt.trim()); p.setString(3,type); p.executeUpdate()
                    p.generatedKeys.use { keys -> keys.next(); keys.getLong(1) }
                }
                val options = input.options.mapIndexed { index, text ->
                    c.prepareStatement("INSERT INTO options(question_id,text,is_correct) VALUES(?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS).use { op ->
                        op.setLong(1,questionId); op.setString(2,text.trim()); op.setShort(3,if(index==input.correctIndex) 1.toShort() else 0.toShort()); op.executeUpdate()
                        op.generatedKeys.use { generated -> generated.next(); OptionDto(generated.getLong(1),text.trim()) }
                    }
                }
                c.commit()
                return QuestionDto(questionId,input.prompt.trim(),type,options)
            } catch (error: Exception) { c.rollback(); throw error }
        }
    }

    fun questions(userId: Long, quizId: Long): List<QuestionDto> = connect().use { c ->
        require(isQuizInstructor(c, quizId, userId)) { "Only the course instructor can manage this question bank." }
        questionRows(c, quizId, includeCorrect = true)
    }

    fun updateQuestion(userId: Long, quizId: Long, questionId: Long, input: CreateQuestionRequest): QuestionDto {
        val type = input.type.uppercase()
        require(input.prompt.isNotBlank() && (type == "MCQ" || type == "TRUE_FALSE")) { "Question text and a supported type are required." }
        require(input.options.size >= 2 && input.options.all { it.isNotBlank() } && input.correctIndex in input.options.indices) { "Provide options and select the correct answer." }
        require(type != "TRUE_FALSE" || input.options.size == 2) { "True/False questions must have exactly two options." }
        return connect().use { c ->
            require(isQuizInstructor(c, quizId, userId)) { "Only the course instructor can edit questions." }
            val belongs = c.prepareStatement("SELECT 1 FROM questions WHERE id=? AND quiz_id=?").use { p -> p.setLong(1, questionId); p.setLong(2, quizId); p.executeQuery().use { it.next() } }
            require(belongs) { "Question not found." }
            val started = c.prepareStatement("SELECT 1 FROM attempts WHERE quiz_id=?").use { p -> p.setLong(1, quizId); p.executeQuery().use { it.next() } }
            require(!started) { "Questions cannot be edited after a student has started the quiz." }
            c.autoCommit = false
            try {
                c.prepareStatement("UPDATE questions SET prompt=?,type=? WHERE id=?").use { p -> p.setString(1, input.prompt.trim()); p.setString(2, type); p.setLong(3, questionId); p.executeUpdate() }
                c.prepareStatement("DELETE FROM options WHERE question_id=?").use { p -> p.setLong(1, questionId); p.executeUpdate() }
                val options = input.options.mapIndexed { index, text ->
                    c.prepareStatement("INSERT INTO options(question_id,text,is_correct) VALUES(?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS).use { p ->
                        p.setLong(1, questionId); p.setString(2, text.trim()); p.setShort(3, if (index == input.correctIndex) 1.toShort() else 0.toShort()); p.executeUpdate()
                        p.generatedKeys.use { rs -> rs.next(); OptionDto(rs.getLong(1), text.trim()) }
                    }
                }
                c.commit()
                QuestionDto(questionId, input.prompt.trim(), type, options)
            } catch (error: Exception) { c.rollback(); throw error }
        }
    }

    fun deleteQuestion(userId: Long, quizId: Long, questionId: Long): MessageDto = connect().use { c ->
        require(isQuizInstructor(c, quizId, userId)) { "Only the course instructor can delete questions." }
        val started = c.prepareStatement("SELECT 1 FROM attempts WHERE quiz_id=?").use { p -> p.setLong(1, quizId); p.executeQuery().use { it.next() } }
        require(!started) { "Questions cannot be deleted after a student has started the quiz." }
        c.prepareStatement("DELETE FROM questions WHERE id=? AND quiz_id=?").use { p -> p.setLong(1, questionId); p.setLong(2, quizId); require(p.executeUpdate() == 1) { "Question not found." } }
        MessageDto("Question deleted")
    }

    fun quizzes(userId: Long): List<QuizDto> = connect().use { c ->
        c.prepareStatement("SELECT q.id,q.course_id,q.title,q.time_limit_minutes,COUNT(DISTINCT x.id),q.starts_at,q.ends_at FROM quizzes q JOIN courses c ON c.id=q.course_id LEFT JOIN questions x ON x.quiz_id=q.id WHERE c.instructor_id=? OR EXISTS(SELECT 1 FROM enrollments e WHERE e.course_id=c.id AND e.user_id=?) GROUP BY q.id ORDER BY q.id DESC").use { p ->
            p.setLong(1,userId); p.setLong(2,userId); p.executeQuery().use { rs -> buildList { while(rs.next()) add(QuizDto(rs.getLong(1),rs.getLong(2),rs.getString(3),rs.getInt(4),rs.getInt(5),rs.getObject(6,java.time.OffsetDateTime::class.java)?.toInstant()?.toString(),rs.getObject(7,java.time.OffsetDateTime::class.java)?.toInstant()?.toString())) } }
        }
    }

    fun start(userId: Long, quizId: Long): QuizSessionDto = connect().use { c ->
        val quiz = quizInfo(c,quizId) ?: error("Quiz not found.")
        require(isEnrolled(c,userId,quiz.first) || isCourseInstructor(c,quiz.first,userId)) { "Join the course before starting this quiz." }
        require(quiz.third > 0) { "This quiz has no questions yet." }
        val existing = c.prepareStatement("SELECT id,started_at,submitted_at FROM attempts WHERE quiz_id=? AND user_id=?").use { p -> p.setLong(1,quizId);p.setLong(2,userId);p.executeQuery().use { rs -> if(rs.next()) Triple(rs.getLong(1),rs.getObject(2,java.time.OffsetDateTime::class.java).toInstant().toString(),rs.getObject(3,java.time.OffsetDateTime::class.java)?.toInstant()?.toString()) else null } }
        require(existing?.third == null) { "You have already submitted this quiz." }
        if (existing == null) require(isQuizOpenNow(c,quizId)) { "This quiz is outside its available date range." }
        val attemptId: Long
        val startedAt: Instant
        if (existing != null) { attemptId=existing.first; startedAt=Instant.parse(existing.second) }
        else {
            startedAt=Instant.now()
            c.prepareStatement("INSERT INTO attempts(quiz_id,user_id,started_at,total) VALUES(?,?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS).use { p -> p.setLong(1,quizId);p.setLong(2,userId);p.setString(3,startedAt.toString());p.setInt(4,quiz.third);p.executeUpdate();p.generatedKeys.use { rs -> rs.next();attemptId=rs.getLong(1) } }
        }
        val questions = questionRows(c,quizId)
        QuizSessionDto(attemptId,quizId,quiz.second,startedAt.plusSeconds(quiz.fourth*60L).toString(),questions)
    }

    fun answer(userId: Long, attemptId: Long, answer: AnswerRequest) = connect().use { c ->
        val attempt = attempt(c,attemptId) ?: error("Attempt not found.")
        require(attempt.userId==userId && attempt.submittedAt==null) { "This attempt cannot be changed." }
        require(Instant.now().isBefore(Instant.parse(attempt.startedAt).plusSeconds(attempt.timeLimit*60L))) { "The time limit has ended. Submit the quiz to see your result." }
        val valid = c.prepareStatement("SELECT 1 FROM options o JOIN questions q ON q.id=o.question_id WHERE o.id=? AND q.id=? AND q.quiz_id=?").use { p -> p.setLong(1,answer.optionId);p.setLong(2,answer.questionId);p.setLong(3,attempt.quizId);p.executeQuery().use { it.next() } }
        require(valid) { "The selected option does not belong to this question." }
        c.prepareStatement("INSERT INTO attempt_answers(attempt_id,question_id,option_id) VALUES(?,?,?) ON CONFLICT(attempt_id,question_id) DO UPDATE SET option_id=excluded.option_id").use { p -> p.setLong(1,attemptId);p.setLong(2,answer.questionId);p.setLong(3,answer.optionId);p.executeUpdate() }
        MessageDto("Answer saved")
    }

    fun submit(userId: Long, attemptId: Long): ResultDto = connect().use { c ->
        val attempt = attempt(c,attemptId) ?: error("Attempt not found.")
        require(attempt.userId==userId) { "This attempt belongs to another student." }
        if(attempt.submittedAt==null) {
            val correct = c.prepareStatement("SELECT COUNT(*) FROM attempt_answers aa JOIN options o ON o.id=aa.option_id AND o.is_correct=1 WHERE aa.attempt_id=?").use { p -> p.setLong(1,attemptId);p.executeQuery().use { it.next();it.getInt(1) } }
            c.prepareStatement("UPDATE attempts SET score=?,submitted_at=? WHERE id=?").use { p -> p.setInt(1,correct);p.setString(2,Instant.now().toString());p.setLong(3,attemptId);p.executeUpdate() }
        }
        result(c,attemptId)
    }

    fun result(userId: Long, attemptId: Long): ResultDto = connect().use { c ->
        val a=attempt(c,attemptId) ?: error("Attempt not found."); require(a.userId==userId || isCourseInstructor(c,a.courseId,userId)) { "You cannot view this result." }; result(c,attemptId)
    }

    fun history(userId: Long): List<AttemptSummaryDto> = connect().use { c ->
        c.prepareStatement("SELECT a.id,q.title,a.score,a.total,a.submitted_at FROM attempts a JOIN quizzes q ON q.id=a.quiz_id WHERE a.user_id=? AND a.submitted_at IS NOT NULL ORDER BY a.submitted_at DESC").use { p ->
            p.setLong(1,userId);p.executeQuery().use { rs -> buildList { while(rs.next()) add(AttemptSummaryDto(rs.getLong(1),rs.getString(2),rs.getInt(3),rs.getInt(4),rs.getObject(5,java.time.OffsetDateTime::class.java).toInstant().toString())) } }
        }
    }

    private fun result(c: Connection, attemptId: Long): ResultDto {
        val summary=c.prepareStatement("SELECT a.quiz_id,a.score,a.total,q.title FROM attempts a JOIN quizzes q ON q.id=a.quiz_id WHERE a.id=?").use { p -> p.setLong(1,attemptId);p.executeQuery().use { rs -> rs.next(); intArrayOf(rs.getInt(1),rs.getInt(2),rs.getInt(3)) to rs.getString(4) } }
        val answers=c.prepareStatement("SELECT q.prompt,chosen.text,correct.text,COALESCE(chosen.is_correct,0) FROM questions q JOIN attempts a ON a.quiz_id=q.quiz_id LEFT JOIN attempt_answers aa ON aa.question_id=q.id AND aa.attempt_id=a.id LEFT JOIN options chosen ON chosen.id=aa.option_id JOIN options correct ON correct.question_id=q.id AND correct.is_correct=1 WHERE a.id=? ORDER BY q.id").use { p -> p.setLong(1,attemptId);p.executeQuery().use { rs -> buildList { while(rs.next()) add(ReviewDto(rs.getString(1),rs.getString(2),rs.getString(3),rs.getInt(4)==1)) } } }
        val score=summary.first[1];val total=summary.first[2]
        return ResultDto(attemptId,summary.second,score,total,if(total==0) 0.0 else score*100.0/total,answers)
    }

    fun leaderboard(userId: Long, quizId: Long): List<LeaderboardDto> = connect().use { c ->
        val info=quizInfo(c,quizId) ?: error("Quiz not found.");require(isEnrolled(c,userId,info.first)||isCourseInstructor(c,info.first,userId)) { "Join the course to view its leaderboard." }
        c.prepareStatement("SELECT u.name,a.score,a.total FROM attempts a JOIN users u ON u.id=a.user_id WHERE a.quiz_id=? AND a.submitted_at IS NOT NULL ORDER BY a.score DESC,a.submitted_at ASC,u.name ASC").use { p -> p.setLong(1,quizId);p.executeQuery().use { rs -> buildList { var rank=0;while(rs.next()){rank++;add(LeaderboardDto(rank,rs.getString(1),rs.getInt(2),rs.getInt(3))) } } } }
    }

    fun analytics(userId: Long, quizId: Long): AnalyticsDto = connect().use { c ->
        val info=quizInfo(c,quizId) ?: error("Quiz not found.");require(isCourseInstructor(c,info.first,userId)) { "Only the instructor can view analytics." }
        val aggregate=c.prepareStatement("SELECT COALESCE(AVG(score*100.0/NULLIF(total,0)),0),COALESCE(MAX(score),0),COALESCE(MIN(score),0),COUNT(*),COALESCE(SUM(score)*100.0/NULLIF(SUM(total),0),0) FROM attempts WHERE quiz_id=? AND submitted_at IS NOT NULL").use { p -> p.setLong(1,quizId);p.executeQuery().use { rs -> rs.next(); doubleArrayOf(rs.getDouble(1),rs.getDouble(2),rs.getDouble(3),rs.getDouble(4),rs.getDouble(5)) } }
        val stats=c.prepareStatement("SELECT q.prompt,COALESCE(SUM(CASE WHEN o.is_correct=1 THEN 1 ELSE 0 END)*100.0/NULLIF(COUNT(DISTINCT a.id),0),0) FROM questions q LEFT JOIN attempts a ON a.quiz_id=q.quiz_id AND a.submitted_at IS NOT NULL LEFT JOIN attempt_answers aa ON aa.attempt_id=a.id AND aa.question_id=q.id LEFT JOIN options o ON o.id=aa.option_id WHERE q.quiz_id=? GROUP BY q.id ORDER BY q.id").use { p -> p.setLong(1,quizId);p.executeQuery().use { rs -> buildList { while(rs.next()) add(QuestionStatDto(rs.getString(1),rs.getDouble(2))) } } }
        AnalyticsDto(aggregate[0],aggregate[1].toInt(),aggregate[2].toInt(),aggregate[3].toInt(),aggregate[4],stats)
    }

    fun analyticsCsv(userId: Long, quizId: Long): String = connect().use { c ->
        val info=quizInfo(c,quizId) ?: error("Quiz not found.");require(isCourseInstructor(c,info.first,userId)) { "Only the instructor can export quiz results." }
        val rows=c.prepareStatement("SELECT u.name,u.email,a.score,a.total,a.submitted_at FROM attempts a JOIN users u ON u.id=a.user_id WHERE a.quiz_id=? AND a.submitted_at IS NOT NULL ORDER BY a.score DESC,a.submitted_at ASC,u.name ASC").use { p ->
            p.setLong(1,quizId);p.executeQuery().use { rs -> buildList { while(rs.next()) add(listOf(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5))) } }
        }
        (listOf("student_name,email,score,total,submitted_at") + rows.map { row -> row.joinToString(",") { value ->
            val safe=if(value.firstOrNull() in listOf('=','+','-','@')) "'$value" else value
            "\"${safe.replace("\"","\"\"")}\""
        } }).joinToString("\n")
    }

    fun adminOverview(): AdminOverviewDto = connect().use { c ->
        c.createStatement().use { s -> s.executeQuery("SELECT (SELECT COUNT(*) FROM users),(SELECT COUNT(*) FROM users WHERE role='STUDENT'),(SELECT COUNT(*) FROM users WHERE role='INSTRUCTOR'),(SELECT COUNT(*) FROM courses),(SELECT COUNT(*) FROM quizzes),(SELECT COUNT(*) FROM attempts)").use { rs ->
            rs.next(); AdminOverviewDto(rs.getInt(1),rs.getInt(2),rs.getInt(3),rs.getInt(4),rs.getInt(5),rs.getInt(6))
        } }
    }

    private data class Attempt(val quizId: Long,val userId: Long,val startedAt: String,val submittedAt: String?,val timeLimit: Int,val courseId: Long)
    private fun attempt(c: Connection,id:Long):Attempt?=c.prepareStatement("SELECT a.quiz_id,a.user_id,a.started_at,a.submitted_at,q.time_limit_minutes,q.course_id FROM attempts a JOIN quizzes q ON q.id=a.quiz_id WHERE a.id=?").use { p -> p.setLong(1,id);p.executeQuery().use { rs -> if(rs.next()) Attempt(rs.getLong(1),rs.getLong(2),rs.getObject(3,java.time.OffsetDateTime::class.java).toInstant().toString(),rs.getObject(4,java.time.OffsetDateTime::class.java)?.toInstant()?.toString(),rs.getInt(5),rs.getLong(6)) else null } }
    private fun questionRows(c:Connection,quizId:Long,includeCorrect:Boolean=false)=c.prepareStatement("SELECT id,prompt,type FROM questions WHERE quiz_id=? ORDER BY RANDOM()").use { p -> p.setLong(1,quizId);p.executeQuery().use { rs -> buildList { while(rs.next()){val id=rs.getLong(1);val options=c.prepareStatement("SELECT id,text,is_correct FROM options WHERE question_id=? ORDER BY RANDOM()").use { op -> op.setLong(1,id);op.executeQuery().use { ors -> buildList { while(ors.next()) add(OptionDto(ors.getLong(1),ors.getString(2),includeCorrect && ors.getInt(3)==1)) } } };add(QuestionDto(id,rs.getString(2),rs.getString(3),options)) } } } }
    private fun quizInfo(c:Connection,id:Long):Quadruple<Long,String,Int,Int>?=c.prepareStatement("SELECT course_id,title,(SELECT COUNT(*) FROM questions WHERE quiz_id=quizzes.id),time_limit_minutes FROM quizzes WHERE id=?").use { p -> p.setLong(1,id);p.executeQuery().use { rs -> if(rs.next()) Quadruple(rs.getLong(1),rs.getString(2),rs.getInt(3),rs.getInt(4)) else null } }
    private fun isCourseInstructor(c:Connection,course:Long,user:Long)=c.prepareStatement("SELECT 1 FROM courses WHERE id=? AND instructor_id=?").use { p -> p.setLong(1,course);p.setLong(2,user);p.executeQuery().use { it.next() } }
    private fun isQuizInstructor(c:Connection,quiz:Long,user:Long)=c.prepareStatement("SELECT 1 FROM quizzes q JOIN courses c ON c.id=q.course_id WHERE q.id=? AND c.instructor_id=?").use { p -> p.setLong(1,quiz);p.setLong(2,user);p.executeQuery().use { it.next() } }
    private fun isEnrolled(c:Connection,user:Long,course:Long)=c.prepareStatement("SELECT 1 FROM enrollments WHERE user_id=? AND course_id=?").use { p -> p.setLong(1,user);p.setLong(2,course);p.executeQuery().use { it.next() } }
    private fun isQuizOpenNow(c:Connection,quiz:Long)=c.prepareStatement("SELECT (starts_at IS NULL OR starts_at <= now()) AND (ends_at IS NULL OR ends_at >= now()) FROM quizzes WHERE id=?").use { p -> p.setLong(1,quiz);p.executeQuery().use { it.next() && it.getBoolean(1) } }
    private fun userName(c:Connection,id:Long)=c.prepareStatement("SELECT name FROM users WHERE id=?").use { p -> p.setLong(1,id);p.executeQuery().use { it.next();it.getString(1) } }
    private data class Quadruple<A,B,C,D>(val first:A,val second:B,val third:C,val fourth:D)
}
