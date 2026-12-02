# العضو 3 — محرك الاختبار والتصحيح والنتائج والتحليلات

## نطاق الموديول

هذا العضو يملك موديول Member 3 ويستوعب فوقه مسؤوليات العضوين 4 و5 كاملة.

### Member 3: Quiz Engine (Student Side)

- الواجهة: الاختبارات المتاحة، شاشة الاختبار مع countdown، التنقل بين الأسئلة، وحوار التسليم.
- API: `GET /api/quizzes/{id}/start`، `POST /api/attempts/{id}/answers`، `POST /api/attempts/{id}/submit`.
- قاعدة البيانات: `attempts` و`attempt_answers`.
- إضافات: الإرسال التلقائي عند انتهاء الوقت وحفظ تقدم محلي بـRoom.

### Member 4: Grading, Results & Leaderboard (مضاف إلى هذا العضو)

- الواجهة: شاشة النتيجة ومراجعة الإجابات والسجل ولوحة ترتيب كل اختبار.
- API: `GET /api/attempts/{id}/result` و`GET /api/quizzes/{id}/leaderboard`.
- البيانات: منطق التصحيح والترتيب والتعادل على جداول المحاولات والإجابات.
- إضافة: التصحيح على الخادم وقواعد فض التعادل.

### Member 5: Analytics, Testing & Documentation (مضاف إلى هذا العضو)

- الواجهة: لوحة المدرس ومخططات وإحصاء كل سؤال.
- API: `GET /api/quizzes/{id}/analytics`.
- API export: `GET /api/quizzes/{id}/analytics/csv`.
- قاعدة البيانات: aggregate queries للمتوسط والأعلى والأقل ونسبة الإجابات الصحيحة.
- الإضافة: تصدير CSV، تقرير الاختبار، توثيق API ودليل المستخدم.

## ملفات المشروع التي يراجعها ويعدلها

- `app/src/main/java/com/quizmaster/app/ui/QuizScreens.kt` — شاشة الطالب والعداد.
- `app/src/main/java/com/quizmaster/app/ui/ResultScreens.kt` — النتيجة والسجل والترتيب والتحليلات.
- `app/src/main/java/com/quizmaster/app/data/LocalDatabase.kt` — Room cache.
- `app/src/main/java/com/quizmaster/app/ui/QuizViewModel.kt` — حالة الاختبار والنتائج.
- `backend/src/main/kotlin/com/quizmaster/backend/Database.kt` — حفظ الإجابات والتصحيح والترتيب والتحليل.
- `backend/src/main/kotlin/com/quizmaster/backend/Application.kt` — مسارات المحاولة والنتائج.

## ماذا يذاكر من السكاشن؟

- Lab 2–3: الحلقات والقوائم والدوال والـlambda.
- Lab 4: classes وdata classes وsealed interfaces.
- Lab 5: Compose `RadioButton` و`Button` والحالة.
- Lab 6: coroutines و`delay` و`StateFlow` والتعامل مع حالات Loading/Success/Failure.
- Lab 7: عرض الشاشات بألوان Material 3.

## المطلوب شرحه

كيف ترتبط إجابة الطالب بسؤاله ومحاولته، كيف يمنع الخادم المحاولة الثانية، كيف يفرض الوقت، وكيف يحسب الدرجة والإحصائيات والترتيب.
