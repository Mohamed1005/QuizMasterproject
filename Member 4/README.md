# Member 4 — Grading, Results & Leaderboard

Own post-submission grading, all student/instructor result views, and the analytics/CSV/Admin overview module. Also absorb the user-manual responsibility formerly assigned to Member 5.

## Screens and UI responsibilities

- Result screen, correct-versus-chosen answer review, results history, per-quiz leaderboard, analytics dashboard, CSV export, and Admin overview.
- Source: `app/src/main/java/com/quizmaster/app/ui/ResultScreens.kt` — own `ResultScreen`, `HistoryScreen`, `LeaderboardScreen`, `AnalyticsScreen`, and `AdminOverviewScreen`.
- Own result/history/leaderboard/analytics/admin routes in `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt`, coordinated with shared-file owners.

## API responsibilities

- `GET /api/attempts/{id}/result`, `GET /api/attempts/mine`, `GET /api/quizzes/{id}/leaderboard`.
- Own the matching Retrofit declarations in `app/src/main/java/com/quizmaster/app/data/QuizApi.kt`, result DTOs in `Models.kt`, and matching Ktor routes in `backend/src/main/kotlin/com/quizmaster/backend/Application.kt`.
- Coordinate `POST /api/attempts/{id}/submit` with Member 3: Member 3 owns triggering the request; Member 4 owns grading and final result behavior.
- Also own `GET /api/quizzes/{id}/analytics`, `GET /api/quizzes/{id}/analytics/csv`, and `GET /api/admin/overview`, including matching API declarations and DTOs.

## Database responsibilities

- Scoring logic, result review query, completed attempt history query, and leaderboard ordering in `backend/src/main/kotlin/com/quizmaster/backend/Database.kt`.
- Use `attempts`, `attempt_answers`, `questions`, `options`, and `users`; coordinate schema edits with Members 2 and 3.
- Tie-break order implemented by the current API is score descending, submission time ascending, then student name ascending.
- Own aggregate analytics queries (average, highest/lowest, attempt count, correct rates), CSV generation, and Admin overview counts in `Database.kt`; use existing tables and coordinate shared edits.

## User documentation (from original Member 5)

- Own `Member 4/User Guide.md`; keep the Instructor, Student, and Admin steps consistent with the current app and API.
- Send actual results/analytics/CSV checks to Member 3 for the combined test report.

## Files to study

- `ResultScreens.kt` result/history/leaderboard/analytics/admin composables.
- Matching routes in `AppNavigation.kt`, result/analytics/admin ViewModel methods in `QuizViewModel.kt`, DTOs in `Models.kt`, and declarations in `QuizApi.kt`.
- Matching routes in `Application.kt`; score/review/history/leaderboard/aggregate/CSV/admin functions in `Database.kt`; relevant tables in `schema.sql`; `backend/API.md`/`backend/ERD.md`; and `Member 4/User Guide.md`.
- Labs: Lab 2–4 (collections, functions, data classes), Lab 5 (Compose cards/state), Lab 6 (StateFlow, coroutine loading/error), Lab 7 (Material 3 styling).

## Explain and check

- [ ] Explain server-side grading and why the client cannot decide its score.
- [ ] Explain how unanswered questions appear in review and how the attempt history is sorted.
- [ ] Explain leaderboard access checks and score/time/name tie-break ordering.
- [ ] Explain average/high/low, attempt count, overall and per-question correct rates, CSV columns, and Admin access control.
- [ ] Check submitted result/review/history/leaderboard, empty and populated analytics, CSV save, and Admin access; send actual outcomes to Member 3.
- [ ] Maintain the user guide; coordinate changes to shared ViewModel, routes, DTO/API, and database code with Members 1–3.
