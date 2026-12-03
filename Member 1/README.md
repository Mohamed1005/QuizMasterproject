# Member 1 — Authentication & Enrollment (Team Leader)

Own this feature end to end: sign-in, registration, profile, instructor course creation, student course-code enrollment, and My Courses. Coordinate shared-file edits with the other owners; do not independently rewrite another member's functions in `QuizViewModel.kt`, `AppNavigation.kt`, `QuizApi.kt`, `Models.kt`, or `Database.kt`.

## Screens and UI responsibilities

- Login, Register, Profile, My Courses, Join Course by Code, and Create Course.
- Source: `app/src/main/java/com/quizmaster/app/ui/AuthAndHomeScreens.kt`.
- Connect screens and routes in `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt`.
- Own auth/enrollment-specific state operations in `app/src/main/java/com/quizmaster/app/ui/QuizViewModel.kt`.

## API responsibilities

- `POST /api/auth/register`, `POST /api/auth/login`, `PUT /api/users/me`.
- `POST /api/courses`, `POST /api/courses/join`, `GET /api/courses/mine`.
- API declarations: `app/src/main/java/com/quizmaster/app/data/QuizApi.kt`.
- Auth/course request and response models: `app/src/main/java/com/quizmaster/app/data/Models.kt`.
- Server routes: `backend/src/main/kotlin/com/quizmaster/backend/Application.kt`.

## Database responsibilities

- Tables: `users`, `courses`, `enrollments` in `backend/schema.sql` and backend startup schema in `backend/src/main/kotlin/com/quizmaster/backend/Database.kt`.
- Own only registration/login/profile/course/enrollment database operations in `Database.kt`; coordinate edits to this shared file.
- Learn the role constraints, unique email/join code, course ownership, and enrollment relationship.

## Files to study

- UI: `AuthAndHomeScreens.kt`, auth/course parts of `AppNavigation.kt`.
- State/network: auth/course methods in `QuizViewModel.kt`, auth/course DTOs in `Models.kt`, auth/course declarations in `QuizApi.kt`, `Network.kt`.
- Backend/security: auth/course routes in `Application.kt`, auth/course functions in `Database.kt`, `JwtTokens.kt`, relevant rows in `schema.sql`, and `backend/API.md`.
- Overall: root `README.md`, `backend/ERD.md`, and `backend/build.gradle.kts`.
- Labs: Lab 1–4 for Kotlin basics, collections, functions/null safety, and classes; Lab 5 for Compose forms/state; Lab 6 for coroutines/StateFlow/loading and errors; Lab 7 for Material 3 and saved settings.

## Team-leader work

Maintain the private repository, make regular commits, review and merge members' changes, resolve integration conflicts, keep the root README and API docs consistent, and coordinate final integration. Do not claim a test was run unless it was actually run; record device/database/version and outcome in the verification notes.
