# العضو 2 — الاختبارات وبنك الأسئلة

## نطاق الموديول

هذا العضو يملك Quiz & Question Bank كاملًا (واجهة، API، قاعدة بيانات).

- الواجهة: إنشاء/تعديل الاختبار، إضافة/تعديل الأسئلة والخيارات، وعرض بنك الأسئلة.
- API: `GET/POST/PUT/DELETE /api/quizzes` و`GET/POST/PUT/DELETE /api/quizzes/{id}/questions`.
- قاعدة البيانات: `quizzes` و`questions` و`options`.
- التحقق: خيار صحيح واحد على الأقل، تواريخ صحيحة، وقت من 1 إلى 240 دقيقة، وTrue/False بخيارين.

## ملفات المشروع التي يراجعها ويعدلها

- `app/src/main/java/com/quizmaster/app/ui/QuizScreens.kt` — قائمة الاختبارات ونموذج الإنشاء ومحرر الأسئلة.
- `app/src/main/java/com/quizmaster/app/data/Models.kt` — نماذج الاختبارات والأسئلة.
- `app/src/main/java/com/quizmaster/app/data/QuizApi.kt` — مسارات الموديول.
- `backend/src/main/kotlin/com/quizmaster/backend/Database.kt` — عمليات حفظ الاختبار والأسئلة والخيارات.
- `backend/schema.sql` — جداول الموديول وعلاقاتها.

## ماذا يذاكر من السكاشن؟

- Lab 2: `List` و`MutableList` والحلقات لعرض الخيارات.
- Lab 3: الدوال وlambda لتقليل تكرار التحقق من الحقول.
- Lab 4: data classes وخصائص الكلاسات وencapsulation.
- Lab 5: Compose `TextField` و`RadioButton` والأزرار والحالة.
- Lab 6: sealed UI states وcoroutines و`StateFlow`.
- Lab 7: استخدام ألوان Material 3 في محرر الأسئلة.

## المطلوب شرحه

علاقة الاختبار بالمقرر، وعلاقة السؤال بخياراته، حفظ `correctIndex` كخيار صحيح في قاعدة البيانات، والتحقق قبل إرسال نموذج الإنشاء.
