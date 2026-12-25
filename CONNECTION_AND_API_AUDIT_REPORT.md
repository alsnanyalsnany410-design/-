# SMART SOLAR — تقرير فحص الاتصال ونقاط API والفجوات (Audit Report)

> **ملاحظة مهمة بالشفافية الكاملة**: لا يحتوي هذا المستودع على ملفات خادم PHP أو قاعدة البيانات أو وثائق `API_DOCUMENTATION*`. جميع الفحوصات والتعديلات المنفذة تمت في مشروع Android فقط، ولم يتم الوصول إلى الشبكة المحلية `10.134.253.35` أو تشغيل استعلامات على PHP الفعلي.

---

## 1. تحليل السبب الجذري لمشكلة المهلة وفشل تحميل البيانات

| المشكلة السابقة | التأثير | الإصلاح المنفذ داخل Android |
|---|---|---|
| وجود `http://10.46.17.35/solar-admin/api/v1/` كافتراضي قديم مع تقسيم الرابط إلى 3 حقول | صعوبة إدخال رابط كامل مثل `http://10.134.253.35/smart-solar234/api/` | استبدال الحقول الثلاثة بحقل واحد: **`رابط الاتصال الكامل بالخادم (Base URL)`**، والافتراضي الجديد `http://10.134.253.35/smart-solar234/api/` |
| وجود `dynamicBaseUrlInterceptor` يزيل `/api/v1/` بآلية هشة | كسر مسارات API التي لا تحتوي على `/v1/` | حذف Interceptor الهش وإعادة بناء `Retrofit` ذرياً في `ApiClient.setConfig()` من الرابط الكامل الموحّد |
| تهيئة `currentRetrofit` قبل `okHttpClient` داخل `ApiClient` | `NullPointerException` محتمل عند بدء التطبيق (تم كشفه بواسطة `ExampleRobolectricTest`) | نقل تهيئة `authHeaderInterceptor` و`safeLoggingInterceptor` و`okHttpClient` قبل `currentRetrofit` |
| رسائل خطأ عامة تخفي سبب الفشل | عرض «انتهت مهلة الاتصال» دون التمييز بين خطأ DNS أو رفض الاتصال أو 404 أو JSON | إضافة `classifyNetworkException()` و`ConnectionDiagnosticReport` لتمييز: `INVALID_URL`، `UNKNOWN_HOST`، `NO_ROUTE`، `CONNECT_REFUSED`، `TIMEOUT`، `SSL_ERROR`، `CLEARTEXT_BLOCKED`، `JSON_PARSE_ERROR`، ورموز HTTP (`400–5xx`) |
| عدم إمكانية فتح إعدادات الخادم بسهولة عند الفشل | احتجاز الزائر/العميل في شاشة الخطأ | إضافة زر **`إعداد الخادم`** مباشرة داخل شاشات خطأ الرئيسية والمنتجات والمتاجر |

### أسباب أخرى يجب فحصها على الحاسوب / الهاتف (خارج بيئة البناء)
1. **الشبكة**: تأكد أن الهاتف والحاسوب (XAMPP/WAMP/Apache) على **نفس شبكة Wi-Fi** وأن عنوان IPv4 الفعلي للحاسوب هو `10.134.253.35` (يتغير عند إعادة تشغيل الراوتر/Hotspot).
2. **Apache/Nginx**: تأكد من تشغيل خدمة الويب ومن أن مجلد `smart-solar234/api/` موجود ويُرجع JSON عبر المتصفح على الهاتف:
   `http://10.134.253.35/smart-solar234/api/app/settings`
3. **جدار الحماية (Windows Firewall / Linux UFW)**: السماح بالمنفذ `80` (أو المنفذ المستخدم) للوارد من الشبكة المحلية.
4. **صلاحية الزوار**: إذا أعاد `GET /products` أو `GET /categories` الرمز `HTTP 401`، يجب إتاحتهما دون تسجيل دخول في PHP ليعمل وضع الزائر.

---

## 2. قائمة جميع مسارات API المستخدمة في التطبيق (`SmartSolarApiService.kt`)

| الطريقة | المسار النسبي (يلحق بالـ Base URL) | الغرض | مصادقة | حالة التحقق من PHP الحي |
|---|---|---|---|---|
| `GET` | `app/settings` | إعدادات المنصة والعملات واختبار الاتصال | لا | غير متاح من بيئة البناء |
| `GET` | `meta/yemen-cities` | قائمة المدن اليمنية | لا | غير متاح (يوجد fallback محلي معلَن) |
| `POST` | `auth/register` | تسجيل عميل جديد | لا | غير متاح |
| `POST` (Multipart) | `auth/register-partner` | طلب انضمام بائع أو مهندس | لا | غير متاح |
| `POST` | `auth/login` | تسجيل الدخول | لا | غير متاح |
| `POST` | `auth/logout` | تسجيل الخروج | Bearer | غير متاح |
| `GET` | `profile` | بيانات المستخدم الحالي | Bearer | غير متاح |
| `POST` (Multipart) | `profile/complete` | استكمال ملف البائع/المهندس | Bearer | غير متاح |
| `GET` | `categories` | التصنيفات الحقيقية من قاعدة البيانات | يُفضّل عامة للزائر | غير متاح |
| `GET` | `products?category_id=&currency=&q=` | قائمة المنتجات (تُبنى منها قائمة المتاجر حالياً) | يُفضّل عامة للزائر | غير متاح |
| `GET` / `POST` | `addresses` | عرض وإضافة عناوين مع GPS | Bearer | غير متاح |
| `POST` (Multipart) | `join-applications` | إرسال طلبات الانضمام الإضافية | Bearer | غير متاح |
| `GET` / `POST` | `orders` | عرض وإنشاء طلبات المنتجات والخدمات | Bearer | غير متاح |
| `POST` | `orders/request-deletion` | طلب حذف/إلغاء طلب | Bearer | غير متاح |
| `POST` | `orders/confirm-received` | تأكيد الاستلام | Bearer | غير متاح |
| `POST` | `solar-designs` | حساب وحفظ التصميم الشمسي | Bearer | غير متاح |
| `GET` / `POST` (Multipart) | `seller/products` | منتجات البائع وإضافة منتج جديد | Bearer (Seller) | غير متاح |
| `GET` | `seller/orders` | طلبات البائع | Bearer (Seller) | غير متاح |
| `POST` | `seller/orders/{id}/status` | تحديث حالة طلب البائع | Bearer (Seller) | غير متاح |
| `POST` | `engineer/availability` | تحديث توافر المهندس | Bearer (Engineer) | غير متاح |
| `GET` | `engineer/tasks` | مهام المهندس | Bearer (Engineer) | غير متاح |
| `POST` | `engineer/tasks/{id}/accept` / `reject` / `start` | قبول/رفض/بدء مهمة | Bearer (Engineer) | غير متاح |
| `POST` (Multipart) | `engineer/tasks/{id}/report` و`engineer/tasks/report` | رفع تقارير المهمة والصور | Bearer (Engineer) | غير متاح |
| `GET` | `notifications` | الإشعارات | Bearer | غير متاح |
| `GET` | `balances` | الأرصدة لكل عملة بشكل مستقل | Bearer | غير متاح |
| `POST` | `reviews` | إرسال تقييم | Bearer | غير متاح |
| `POST` | `support/tickets` | فتح تذكرة دعم | Bearer | غير متاح |

---

## 3. فجوات خادم PHP المبلّغ عنها بأمانة (لم يتم اختراع مسارات بديلة)

1. لا يوجد مسار مستقل `GET /stores` أو `GET /stores/{id}`؛ لذا يعرض التطبيق المتاجر حالياً مستخرجةً حصرياً من بيانات `GET /products` مع عزل صارم عبر `storeKey` وإشعار واضح.
2. لا يوجد مسار مستقل لجلب قائمة التقييمات (`GET /reviews`) أو عرض تفاصيل منتج مفردة (`GET /products/{id}`).
3. لا توجد مسارات تعديل أو حذف منتجات البائع أو حذف العناوين أو استعراض سجل تذاكر الدعم أو سجل التصاميم الشمسية المحفوظة (`GET /solar-designs`).
4. حساب الملحقات الهندسية التفصيلية (منظم الشحن، القواطع، الأسلاك) يعتمد على خادم PHP.

---

## 4. ملخص الاختبارات والتحقق

### ما تم التحقق منه فعلياً في بيئة البناء
- بناء حزمة Debug: `:app:assembleDebug` **نجح** (`SMART_SOLAR.apk` — 32,113,204 بايت، SHA-256: `2b3e756734423cedd373579a78fcaae42e15e5efc85b4d353bae3708a5219c07`).
- سلامة الضغط: `unzip -tq SMART_SOLAR.apk` — **No errors detected**.
- التوقيع: `apksigner verify` — **APK Signature Scheme v2: true**.
- الاختبارات المحلية: **10/10 نجحت** (`ExampleRobolectricTest`: 1، `ExampleUnitTest`: 1، `SmartSolarUpgradeTest`: 8 تشمل التحقق من `ServerConfig` الجديد وتصنيف أخطاء الشبكة وعزل المتاجر وكلمة المرور).

### ما لم يتم التحقق منه هنا (يتطلب جهازاً فعلياً أو خادم PHP)
- التثبيت والتشغيل الفعلي على هاتف Android (لا يوجد emulator أو ADB في بيئة البناء).
- الاستجابة الحقيقية لخادم `http://10.134.253.35/smart-solar234/api/` وقواعد بيانات MySQL/PHP.
- بناء نسخة Release موقَّعة (ملف `my-upload-key.jks` ومتغيرات التوقيع السرية غير متوفرة).
