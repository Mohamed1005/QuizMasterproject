# Member 2 — Quiz & Question Bank

Own quiz authoring and question-bank management end to end: create/edit/delete quizzes, add/edit/delete questions and options, and validate dates and limits.

## Screens and UI responsibilities

- Instructor quiz list/management, create/edit quiz form, question bank, add/edit question form.
- Source: `app/src/main/java/com/quizmaster/app/ui/QuizScreens.kt` — own `QuizListScreen`, `QuizCard`, `CreateQuizScreen`, `AddQuestionScreen`, and `QuestionBankScreen` only.
- Own quiz/question routes in `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt`; coordinate route edits with Member 1 (team leader) and Member 3.

## API responsibilities

- `GET /api/quizzes`, `POST /api/quizzes`, `PUT /api/quizzes/{id}`, `DELETE /api/quizzes/{id}`.
- `GET /api/quizzes/{id}/questions`, `POST /api/quizzes/{id}/questions`, `PUT /api/quizzes/{id}/questions/{questionId}`, `DELETE /api/quizzes/{id}/questions/{questionId}`.
- Own quiz/question declarations in `app/src/main/java/com/quizmaster/app/data/QuizApi.kt` and related quiz/question DTOs in `Models.kt`.
- Own these routes in `backend/src/main/kotlin/com/quizmaster/backend/Application.kt`.

## Database responsibilities

- Tables: `quizzes`, `questions`, `options` in `backend/schema.sql` and startup schema in `backend/src/main/kotlin/com/quizmaster/backend/Database.kt`.
- Own quiz/question/options database operations in `Database.kt`; coordinate because the file is shared.
- Validate nonblank prompts/options, supported MCQ/TRUE_FALSE types, one selected correct option, two options for True/False, time range, and valid availability dates. Prevent edits after attempts start.

## Files to study

- UI: the quiz-authoring composables listed above in `QuizScreens.kt`.
- State/network: quiz/question methods in `QuizViewModel.kt`, quiz/question models in `Models.kt`, matching declarations in `QuizApi.kt`, and `Network.kt`.
- Backend/data: quiz/question routes in `Application.kt`, matching functions in `Database.kt`, quiz/question rows in `schema.sql`, and `backend/API.md`/`backend/ERD.md`.
- Labs: Lab 2 (lists/loops), Lab 3 (functions/lambdas/null safety), Lab 4 (data classes and classes), Lab 5 (TextField/RadioButton/Button/Compose state), Lab 6 (coroutines and StateFlow), Lab 7 (Material 3 themes).

## Handoff

Send Member 3 the quiz IDs, session question/option ID behavior, and restrictions on changing questions after attempts start. Coordinate shared-file changes with Members 1, 3, 4, and 5.
