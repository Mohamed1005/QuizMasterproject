# Member 2 — Quiz & Question Bank + API/ERD Documentation

Own quiz authoring and question-bank management end to end. Absorb the API and database design documentation responsibilities formerly assigned to Member 5. Member 3 owns the integrated test report; Member 4 owns Analytics, CSV export, the Admin overview, and the user guide.

## Screens and UI responsibilities

- Instructor quiz list/management, create/edit quiz form, question bank, add/edit question form.
- Source: `app/src/main/java/com/quizmaster/app/ui/QuizScreens.kt` — own `QuizListScreen`, `QuizCard`, `CreateQuizScreen`, `AddQuestionScreen`, and `QuestionBankScreen`.
- Member 4 owns analytics/admin screens in `ResultScreens.kt`; Member 2 coordinates any question/quiz integration with Member 4 because that file contains both modules.
- Own quiz/question routes in `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt`; coordinate route edits with Members 1, 3, and 4.

## API responsibilities

- `GET /api/quizzes`, `POST /api/quizzes`, `PUT /api/quizzes/{id}`, `DELETE /api/quizzes/{id}`.
- `GET /api/quizzes/{id}/questions`, `POST /api/quizzes/{id}/questions`, `PUT /api/quizzes/{id}/questions/{questionId}`, `DELETE /api/quizzes/{id}/questions/{questionId}`.
- Own quiz/question declarations in `app/src/main/java/com/quizmaster/app/data/QuizApi.kt` and related quiz/question DTOs in `Models.kt`.
- Own quiz/question routes in `backend/src/main/kotlin/com/quizmaster/backend/Application.kt`.

## Database responsibilities

- Tables: `quizzes`, `questions`, `options` in `backend/schema.sql` and startup schema in `backend/src/main/kotlin/com/quizmaster/backend/Database.kt`.
- Own quiz/question/options database operations in `Database.kt`; coordinate because the file is shared.
- Validate nonblank prompts/options, supported MCQ/TRUE_FALSE types, one selected correct option, two options for True/False, time range, and valid availability dates. Prevent edits after attempts start.
- Own only quiz/question/options operations. Analytics aggregates and Admin overview belong to Member 4.

## Documentation and testing responsibilities

- Own `backend/API.md` and `backend/ERD.md`; update them when your quiz/question endpoints or schema change.
- Check quiz authoring and validation, then send the actual steps/results to Member 3 for the combined verification report.
- Member 4 owns the end-user guide; Member 3 owns the test report. Root README integration remains with Member 1.

## Files to study

- UI: quiz-authoring composables in `QuizScreens.kt`.
- State/network: quiz/question methods in `QuizViewModel.kt`, models in `Models.kt`, declarations in `QuizApi.kt`, and `Network.kt`.
- Backend/data: quiz/question routes in `Application.kt`, matching functions in `Database.kt`, quiz/question rows in `schema.sql`, `backend/API.md`, and `backend/ERD.md`.
- Documentation: API contract and database relationships; root `README.md` integration remains with Member 1.
- Labs: Lab 2 (lists/loops), Lab 3 (functions/lambdas/null safety), Lab 4 (data classes and classes), Lab 5 (TextField/RadioButton/Button/Compose state), Lab 6 (coroutines and StateFlow), Lab 7 (Material 3 themes).

## Handoff

Send Member 3 quiz IDs, session question/option ID behavior, question validation and restrictions on editing after attempts start. Send Member 4 the quiz/question fields and analytics expectations. Coordinate shared-file changes with Members 1, 3, and 4.
