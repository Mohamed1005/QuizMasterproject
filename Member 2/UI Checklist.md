# Member 2 — Study and implementation checklist

- [ ] Explain the quiz form, time limit, optional ISO-8601 availability dates, and validation/error messages.
- [ ] Explain MCQ versus True/False, option lists, and selection of the correct option.
- [ ] Explain the relationship Course → Quiz → Question → Option and its keys in PostgreSQL.
- [ ] Explain why an instructor cannot edit the question bank after an attempt has started.
- [ ] Trace quiz creation from Compose through ViewModel/API/Ktor to PostgreSQL.
- [ ] Learn the labs listed in `README.md`, particularly collections, data classes, Compose form state, and coroutines.
- [ ] Check create/edit/delete quiz and question flows, including invalid form input; record actual outcomes.
- [ ] Update `backend/API.md` when quiz/question endpoints, access, or request fields change; explain the relevant entities in `backend/ERD.md`.
- [ ] Keep API/ERD docs consistent with analytics endpoints owned by Member 4; coordinate any shared schema/design changes.
- [ ] Check create/edit/delete quiz and question validation, then send actual test steps/results to Member 3 for the combined test report.
- [ ] Coordinate shared-file changes before editing navigation, DTO, API, ViewModel, or database files; send Member 4 the schema and fields needed for analytics.
