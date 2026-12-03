# QuizMaster — Android and REST project

QuizMaster is a mobile quiz and exam app for students, instructors, and administrators. The Android front end is Kotlin with Jetpack Compose and follows the patterns taught in the seven supplied lab sheets: composable functions, state, Material 3 themes, data classes, null safety, collections, and coroutine-based work. The project sheet adds Navigation Compose, MVVM/StateFlow, Retrofit/OkHttp, Room, DataStore, a REST service, security, and a relational database.

## Project layout

- `app/` — Android application, Compose screens, navigation, ViewModel, Retrofit client, Room cache, and DataStore session.
- `backend/` — Ktor REST API and PostgreSQL schema.
- `backend/schema.sql` and `backend/ERD.md` — relational schema and ERD.
- `Member 1/` through `Member 4/` — four end-to-end ownership folders. Former Member 5 duties are split: Member 2 owns API/ERD docs, Member 3 owns integrated testing report, and Member 4 owns analytics/CSV/Admin overview and user guide.

## Team division (four members)

Each member owns the UI, API, and database work for one module as listed in their folder. Read the matching `README.md` and `UI Checklist.md` before editing.

| Member | Module | Folder |
| --- | --- | --- |
| 1 | Authentication & Enrollment; team leader and integration | `Member 1/` |
| 2 | Quiz & Question Bank + API/ERD documentation | `Member 2/` |
| 3 | Student Quiz Engine + integrated test report | `Member 3/` |
| 4 | Grading, Results, Leaderboard + Analytics/CSV/Admin + User Guide | `Member 4/` |

The implementation has shared source files. In particular, `Database.kt`, `Application.kt`, `QuizViewModel.kt`, `QuizApi.kt`, `Models.kt`, `AppNavigation.kt`, and `ResultScreens.kt` contain multiple members' modules. Ownership is by feature functions/routes/DTOs, not by exclusive ownership of the whole file; coordinate edits and merge through Member 1. Former Member 5 duties are divided across Members 2–4 as shown above.

## Features

- Student and instructor registration/sign-in, hashed passwords, JWT sessions, profile, course creation, and course-code enrollment.
- Instructor quiz creation with a time limit and optional availability window; MCQ and True/False questions with answer validation.
- Student quiz start, shuffled question/option order, countdown, question navigation, local Room progress, automatic submission on timeout, server-side grading, and correct-versus-chosen answer review.
- Per-quiz results history and leaderboard; instructor averages, highest/lowest scores, correct rate, per-question statistics, and CSV export.
- Material 3 light/dark appearance, loading/empty/error messages, PostgreSQL persistence, Room quiz/progress cache, and DataStore session persistence.

## Start the PostgreSQL backend

1. Create a PostgreSQL database named `quizmaster` and give a login role permission to create tables in it. The server creates its tables on startup. `backend/schema.sql` is also included for review or manual setup.
2. Set these environment variables in the terminal used to start the server:

   ```powershell
   $env:DB_USER = "postgres"
   $env:DB_PASSWORD = "your-local-postgres-password"
   $env:JWT_SECRET = "use-a-random-secret-of-at-least-32-characters"
   $env:JDBC_URL = "jdbc:postgresql://localhost:5432/quizmaster"
   ```

3. Open `backend/` as a Gradle project in IntelliJ IDEA, or run it with an installed Gradle distribution using `gradle run`. The server listens on port `8080`; set `PORT` to override it.
4. Confirm `http://localhost:8080/health` responds before launching the app.

Never commit real database passwords or JWT secrets. The values above are examples.

## Start the Android app

Open this project root in Android Studio, allow Gradle sync, and launch `app` on an emulator. The default API URL is `http://10.0.2.2:8080/api/`, which reaches the host computer from the Android emulator. For a physical phone, change the base URL in `app/src/main/java/com/quizmaster/app/data/Network.kt` to the computer's LAN address and allow port `8080` through the local firewall.

Register an instructor to create a course and quiz, then register a student and use the course's six-character code to join it.

To provision an administrator, register the account normally, then have the PostgreSQL owner assign its role with `UPDATE users SET role='ADMIN' WHERE email='admin@example.com';`. Sign out and back in so the JWT contains the new role. Admins can view the platform overview.

## Course-scope notes

The Android UI uses Compose, state, Material 3, Kotlin, collections, null safety, and coroutines covered in Labs 1–7. Navigation Compose, MVVM, Retrofit, Room, PostgreSQL, Ktor, JWT, and SQL are included to meet the separate project-sheet requirements; these project-specific additions are marked in source comments. The backend uses environment variables for secrets.

No build or emulator run has been performed here; this workspace does not have Gradle or the Android SDK installed.
