# Verification status

The source workspace does not include Gradle, Android SDK, an Android emulator, or a running PostgreSQL server. As a result, no build, server launch, or on-device execution report is available from this workspace. Do not mark the project runtime-verified until these steps are completed locally:

- [ ] Create the PostgreSQL database and set `DB_USER`, `DB_PASSWORD`, `JDBC_URL`, and `JWT_SECRET`.
- [ ] Start the API and confirm `/health`.
- [ ] Sync and launch `app` from Android Studio on an emulator.
- [ ] Walk the instructor flow, then the student flow, on that emulator.
- [ ] Check the timeout, one-attempt limit, answer review, result history, leaderboard, analytics, CSV save picker, and offline Room progress.
- [ ] Replace this note with the date, device, API/database versions, and observed outcomes.
