# Member 3 — Quiz Engine (Student Side)

Own the active student attempt end to end: available quizzes, start/resume attempt, shuffled questions, answer selection, question navigation, countdown, local Room progress, and submit dialog/timeout submission. Absorb Member 5's test report responsibility by collecting test evidence from Members 2 and 4 and documenting integrated scenarios.

## Screens and UI responsibilities

- Student's available quiz entry and active quiz screen with timer/navigation/submit.
- In `app/src/main/java/com/quizmaster/app/ui/QuizScreens.kt`, own the student-facing quiz list behavior in coordination with Member 2, and `QuizTakeScreen` only; quiz authoring belongs to Member 2.
- Own take/start routes in `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt`; coordinate the shared navigation file.

## API responsibilities

- `GET /api/quizzes/{id}/start` (start or resume).
- `POST /api/attempts/{id}/answers` (save/update answer).
- `POST /api/attempts/{id}/submit` (request submission; server-side grading implementation belongs to Member 4).
- Own these Retrofit declarations in `app/src/main/java/com/quizmaster/app/data/QuizApi.kt` and attempt-session DTOs in `Models.kt`, coordinated with Members 2 and 4.
- Own matching start/answer/submit routes in `backend/src/main/kotlin/com/quizmaster/backend/Application.kt`; coordinate route code with Member 4.

## Database responsibilities

- Tables: `attempts`, `attempt_answers` in `backend/schema.sql` and startup schema in `backend/src/main/kotlin/com/quizmaster/backend/Database.kt`.
- Own attempt creation/resume and answer persistence functions; coordinate the shared database file with Member 4, who owns grading/results.
- Own local cache definitions/access in `app/src/main/java/com/quizmaster/app/data/LocalDatabase.kt` and `Repository.kt`.

## Testing responsibility (from original Member 5)

- Own `Member 3/Verification Notes.md` as the combined test report. Collect each member's actual module test outcomes; do not mark unchecked scenarios as passed.
- Check integrated registration/course/quiz/student-attempt/result/analytics paths where the environment permits, and record device, API/database setup, date, steps, and observed result.

## Files to study

- `QuizScreens.kt` (`QuizTakeScreen`), take routes in `AppNavigation.kt`, attempt methods in `QuizViewModel.kt`.
- `LocalDatabase.kt`, `Repository.kt`, attempt/session models in `Models.kt`, attempt endpoints in `QuizApi.kt`.
- Start/answer/submit route code in `Application.kt`, attempt creation/answer persistence in `Database.kt`, attempt tables in `schema.sql`, and `backend/API.md`.
- Combined verification report: `Member 3/Verification Notes.md`.
- Labs: Lab 2–3 (lists, loops, functions/lambdas), Lab 4 (data classes/classes), Lab 5 (Compose state and selection controls), Lab 6 (coroutines, Flow, delay and loading/error states), Lab 7 (Material 3).

## Explain and check

- [ ] Explain one attempt per student per quiz, server deadline, shuffled presentation, Room progress, and why correct answers are not sent to the student.
- [ ] Check answer persistence, app pause/resume, timeout auto-submit, and manual submit against a live API/database; record actual outcomes.
- [ ] Coordinate API/DTO/database changes with Member 4 before merging.
