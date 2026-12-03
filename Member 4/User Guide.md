# QuizMaster — User Guide

## Instructor

1. Register/sign in as Instructor.
2. Create a course and share its join code.
3. Create a quiz, set its time limit and optional start/end dates, and add MCQ or True/False questions.
4. After students submit attempts, open Analytics to review average/high/low/correct-rate and question statistics; export CSV if needed.

## Student

1. Register/sign in as Student and join a course using the instructor's code.
2. Open an available quiz and answer before the countdown expires.
3. Submit, review chosen versus correct answers, then use Results for history and the quiz leaderboard.

## Admin

Admin accounts are provisioned by changing an existing account's role in PostgreSQL. Sign out and back in after the role is changed, then use Admin overview.

The API and PostgreSQL server must be running and reachable for account, quiz, submission, and analytics operations. Room stores active answer progress locally for recovery.
