# QuizMaster REST API

Base URL: `http://localhost:8080/api`. JSON is used for request and response bodies. Except registration/login, send `Authorization: Bearer <token>`. IDs are PostgreSQL-generated integers.

## Authentication and enrollment — Member 1

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| POST | `/auth/register` | Public | Create a Student or Instructor account and issue a JWT |
| POST | `/auth/login` | Public | Verify credentials and issue a JWT |
| PUT | `/users/me` | Signed in | Update the account display name |
| GET | `/courses/mine` | Signed in | List courses the user teaches or joined |
| POST | `/courses` | Instructor | Create a course and generate a six-character join code |
| POST | `/courses/join` | Student | Join by `{"joinCode":"ABC234"}` |

Register body: `{"name":"Mona Ali","email":"mona@example.com","password":"at-least-8-chars","role":"STUDENT"}`. Role can be `STUDENT` or `INSTRUCTOR`. Passwords are stored as BCrypt hashes.

## Quizzes and question bank — Member 2

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| GET | `/quizzes` | Signed in | List quizzes for taught/enrolled courses |
| POST | `/quizzes` | Instructor | Create a quiz |
| PUT | `/quizzes/{id}` | Instructor | Edit quiz metadata before an attempt starts |
| DELETE | `/quizzes/{id}` | Instructor | Delete a quiz and its dependent data |
| GET | `/quizzes/{id}/questions` | Instructor | View question bank including correct options |
| POST | `/quizzes/{id}/questions` | Instructor | Add a question |
| PUT | `/quizzes/{id}/questions/{questionId}` | Instructor | Edit a question and its options before attempts start |
| DELETE | `/quizzes/{id}/questions/{questionId}` | Instructor | Delete a question before attempts start |

Quiz body: `{"courseId":1,"title":"Kotlin Basics","timeLimitMinutes":20,"startsAt":null,"endsAt":null}`. Optional dates use ISO-8601 UTC. Question body: `{"prompt":"Which keyword is read-only?","type":"MCQ","options":["var","val","when","for"],"correctIndex":1}`. Use `TRUE_FALSE` with exactly two options for a true/false question.

## Quiz engine — Member 3

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| GET | `/quizzes/{id}/start` | Enrolled Student | Start or resume the single permitted attempt; returns shuffled questions and deadline |
| POST | `/attempts/{id}/answers` | Attempt owner | Save one answer as `{"questionId":1,"optionId":2}` |
| POST | `/attempts/{id}/submit` | Attempt owner | Submit and grade the attempt |

## Grading, results, and leaderboard — Member 4

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| GET | `/attempts/{id}/result` | Attempt owner or course Instructor | Score and correct-versus-chosen review |
| GET | `/attempts/mine` | Student | Submitted result history |
| GET | `/quizzes/{id}/leaderboard` | Enrolled Student or course Instructor | Scores ranked by score, earlier submission, then name |

## Analytics, CSV, and Admin overview — Member 4 (absorbs part of original Member 5 module)

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| GET | `/quizzes/{id}/analytics` | Instructor | Average, high/low score, correct rate, per-question rates |
| GET | `/quizzes/{id}/analytics/csv` | Instructor | CSV download of submitted attempts |
| GET | `/admin/overview` | Admin | Count users, students, instructors, courses, quizzes, and attempts |

Errors use a JSON `{"message":"..."}` body and an HTTP 4xx/5xx status. The API does not return correct-option flags in a student quiz session.

Ownership is by module routes, not by the whole `Application.kt` or `Database.kt` file. Coordinate shared-file edits and integrate via Member 1.
