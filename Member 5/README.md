# Member 5 — Analytics, Testing & Documentation

Own instructor analytics, per-question statistics, CSV export, test/report records, API documentation, and user documentation end to end. This member also owns the Admin overview screen/API summary because it is a project role not assigned to another module in the five-row division.

## Screens and UI responsibilities

- Instructor analytics dashboard with average, highest/lowest, correct-rate and per-question rates; CSV export action.
- Admin overview screen for platform counts.
- Source: `app/src/main/java/com/quizmaster/app/ui/ResultScreens.kt` — own `AnalyticsScreen` and `AdminOverviewScreen` only; Member 4 owns the other composables in this file.
- CSV document-picker callback and analytics/admin routes in `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt`; coordinate shared-file edits.

## API responsibilities

- `GET /api/quizzes/{id}/analytics`, `GET /api/quizzes/{id}/analytics/csv`, `GET /api/admin/overview`.
- Own analytics/admin Retrofit declarations in `app/src/main/java/com/quizmaster/app/data/QuizApi.kt`, analytics/admin DTOs in `Models.kt`, and matching Ktor routes in `backend/src/main/kotlin/com/quizmaster/backend/Application.kt`.
- Keep `backend/API.md` consistent with actual endpoint behavior and access roles.

## Database responsibilities

- Aggregate queries for average, highest, lowest, attempt count, total correct rate, and per-question correct rates in `backend/src/main/kotlin/com/quizmaster/backend/Database.kt`.
- CSV generation and safe CSV field quoting; Admin overview count query.
- Uses existing project tables; do not add a table unless the schema/design actually needs it.

## Documentation/testing responsibilities

- Own `backend/API.md`, `backend/ERD.md`, the user guide, verification report, and root README review/integration with Member 1.
- Suggested files: `Member 5/User Guide.md`, `Member 5/Verification Notes.md`, `backend/API.md`, `backend/ERD.md`.
- Test instructor analytics, per-question rates, CSV save, and Admin overview; document exact outcomes and environment. If a test was not run, label it not run.

## Files to study

- Analytics/Admin composables in `ResultScreens.kt`, analytics/admin route code in `AppNavigation.kt`.
- Corresponding methods in `QuizViewModel.kt`, analytics/admin DTOs in `Models.kt`, and API declarations in `QuizApi.kt`.
- Analytics/admin routes in `Application.kt`, aggregate/CSV/admin functions in `Database.kt`, all data relationships in `schema.sql` and `ERD.md`, endpoint contract in `API.md`.
- Labs: Lab 2–4 (collections, functions, data classes), Lab 5 (Compose), Lab 6 (coroutines/Flow and loading/error), Lab 7 (Material 3). Any chart library or file picker API beyond the labs must be explained as required project implementation.

## Explain and check

- [ ] Explain each aggregate and denominator used in analytics.
- [ ] Explain per-question correct rate and CSV columns/quoting.
- [ ] Check analytics for empty and completed-attempt data, CSV export, and Admin-only overview access.
- [ ] Coordinate all shared-file changes with Members 1–4; keep docs aligned with merged code.
