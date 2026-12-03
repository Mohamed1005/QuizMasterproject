# Member 4 — Grading, Results & Leaderboard

Own post-submission grading and all student/instructor result views end to end.

## Screens and UI responsibilities

- Result screen, correct-versus-chosen answer review, results history, per-quiz leaderboard.
- Source: `app/src/main/java/com/quizmaster/app/ui/ResultScreens.kt` — own `ResultScreen`, `HistoryScreen`, and `LeaderboardScreen` only. Analytics/Admin screens belong to Member 5.
- Own result/history/leaderboard routes in `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt`, coordinated with the shared file owner.

## API responsibilities

- `GET /api/attempts/{id}/result`, `GET /api/attempts/mine`, `GET /api/quizzes/{id}/leaderboard`.
- Own the matching Retrofit declarations in `app/src/main/java/com/quizmaster/app/data/QuizApi.kt`, result DTOs in `Models.kt`, and matching Ktor routes in `backend/src/main/kotlin/com/quizmaster/backend/Application.kt`.
- Coordinate `POST /api/attempts/{id}/submit` with Member 3: Member 3 owns triggering the request; Member 4 owns grading and final result behavior.

## Database responsibilities

- Scoring logic, result review query, completed attempt history query, and leaderboard ordering in `backend/src/main/kotlin/com/quizmaster/backend/Database.kt`.
- Use `attempts`, `attempt_answers`, `questions`, `options`, and `users`; coordinate schema edits with Members 2 and 3.
- Tie-break order implemented by the current API is score descending, submission time ascending, then student name ascending.

## Files to study

- `ResultScreens.kt` result/history/leaderboard composables.
- Result navigation in `AppNavigation.kt`, result/history/leaderboard ViewModel methods in `QuizViewModel.kt`, matching DTOs in `Models.kt`, API methods in `QuizApi.kt`.
- Result/leaderboard routes in `Application.kt`, score/review/history/leaderboard functions in `Database.kt`, relevant tables in `schema.sql`, and `backend/API.md`/`backend/ERD.md`.
- Labs: Lab 2–4 (collections, functions, data classes), Lab 5 (Compose cards/state), Lab 6 (StateFlow, coroutine loading/error), Lab 7 (Material 3 styling).

## Explain and check

- [ ] Explain server-side grading and why the client cannot decide its score.
- [ ] Explain how unanswered questions appear in review and how the attempt history is sorted.
- [ ] Explain leaderboard access checks and score/time/name tie-break ordering.
- [ ] Check submitted result, review, history, leaderboard, and repeat-submit behavior on live data; record actual outcomes.
- [ ] Coordinate changes to shared ViewModel, routes, DTO/API, and database code with Members 1–3 and 5.
