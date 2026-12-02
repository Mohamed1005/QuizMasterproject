# QuizMaster ERD

```mermaid
erDiagram
    USERS ||--o{ COURSES : teaches
    USERS ||--o{ ENROLLMENTS : joins
    COURSES ||--o{ ENROLLMENTS : contains
    COURSES ||--o{ QUIZZES : offers
    QUIZZES ||--o{ QUESTIONS : contains
    QUESTIONS ||--o{ OPTIONS : offers
    USERS ||--o{ ATTEMPTS : takes
    QUIZZES ||--o{ ATTEMPTS : receives
    ATTEMPTS ||--o{ ATTEMPT_ANSWERS : records
    QUESTIONS ||--o{ ATTEMPT_ANSWERS : answered
    OPTIONS ||--o{ ATTEMPT_ANSWERS : selected
```

The schema contains eight related tables, primary and foreign keys, uniqueness constraints, and validation checks. See `schema.sql`.
