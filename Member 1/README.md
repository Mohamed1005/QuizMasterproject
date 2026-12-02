# العضو 1 — المصادقة والالتحاق بالمقررات، قائد الفريق

## نطاق الموديول

هذا العضو يملك موديول Authentication & Enrollment كاملًا (واجهة، API، قاعدة بيانات)، ويقود دمج الفروع والتسليم.

- الواجهة: Login، Register، Profile، Join Course by Code، My Courses.
- الإدارة: مراجعة لوحة ملخص المنصة للحسابات الإدارية.
- API: `POST /api/auth/register`، `POST /api/auth/login`، `POST /api/courses/join`، `GET /api/courses/mine`.
- قاعدة البيانات: `users` و`courses` و`enrollments`.
- مسؤولية القائد: مستودع GitHub خاص، commits أسبوعية، مراجعة الدمج، التكامل النهائي، وREADME.

## ملفات المشروع التي يراجعها ويعدلها

- `app/src/main/java/com/quizmaster/app/ui/AppNavigation.kt` — الشاشات والتنقل.
- `app/src/main/java/com/quizmaster/app/ui/AuthAndHomeScreens.kt` — تسجيل الدخول والتسجيل والملف الشخصي.
- `app/src/main/java/com/quizmaster/app/ui/QuizViewModel.kt` — حالة الدخول وتدفق البيانات.
- `app/src/main/java/com/quizmaster/app/ui/ResultScreens.kt` — بطاقة ملخص مسؤول النظام بالتنسيق مع العضو 3.
- `app/src/main/java/com/quizmaster/app/data/QuizApi.kt` — عقد API.
- `backend/src/main/kotlin/com/quizmaster/backend/Database.kt` — عمليات المستخدم والمقرر والتسجيل.
- `backend/src/main/kotlin/com/quizmaster/backend/Application.kt` — مسارات المصادقة والمقررات.

## ماذا يذاكر من السكاشن؟

- Lab 1–2: المتغيرات، الشروط، `when`، القوائم والحلقات.
- Lab 3: الدوال، أنواع `String?` وعمليات null safety.
- Lab 4: الكلاسات والـconstructors و`private` لحماية البيانات.
- Lab 5: `TextField` و`Button` و`Column` و`Row` وCompose state.
- Lab 6: coroutine و`StateFlow` وحالات التحميل والنجاح والخطأ.
- Lab 7: Material 3 والثيم وحفظ التفضيل.

## مسؤولية التحقق

شرح تدفق التسجيل وتخزين كلمة المرور كـhash، سبب JWT، ربط الحساب بدور الطالب أو المدرس، والتحقق من ملكية المقرر. لا تشارك أسرار قاعدة البيانات أو JWT في Git.
