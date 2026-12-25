# SMART SOLAR — تقرير إصلاح الاتصال بـ REST API `/api/v1/` ودليل توجيه PHP

> **شفافية مهمة حول بيئة العمل**: لا يحتوي هذا المستودع على ملفات خادم PHP (`public/api/v1/index.php` أو `.htaccess` أو قاعدة البيانات — المجلد `/public` يحتوي فقط على `assets/`). لذلك تم إصلاح جميع ملفات Android بالكامل وتجهيز **التعديلات الجاهزة للنسخ واللصق** لملفات PHP/Apache أدناه، ولا يمكن الوصول إلى الشبكة المحلية `10.134.253.35` من بيئة البناء السحابية لتنفيذ طلبات HTTP الحية.

---

## 1. الملفات المعدّلة في مشروع Android

1. `app/src/main/java/com/example/data/preferences/AppPreferences.kt`
   - تحديث العنوان الافتراضي إلى `http://10.134.253.35/smart-solar234/public/api/v1/`.
   - تحسين `normalizeBaseUrl()` لمنع تكرار `/api/v1/api/v1/` أو الشرطات المزدوجة `//`، وترقية الروابط القديمة التي تنتهي بـ `/api/` إلى `/api/v1/`، وإضافة `/api/v1/` تلقائياً إذا أدخل المستخدم مجلد المشروع فقط دون فرض اسم مجلد ثابت.
   - إضافة `resolveEndpointUrl()` لضمان عدم تكرار `/api/v1/` عند دمج أي مسار نسبي.
   - إصلاح `assetBaseUrl` ليحذف `/api/v1` (أو `/api/vN`) بحيث تُحمّل صور المنتجات من `.../public/`.
   - ترحيل تلقائي للروابط القديمة المحفوظة في DataStore (`URL_SCHEMA_VERSION = 2`).
2. `app/src/main/java/com/example/data/api/ApiClient.kt`
   - ترقية `diagnoseConnection()` لفحص **المسارات الخمسة الفعلية بالترتيب**:
     1. `GET app/settings`
     2. `GET categories`
     3. `GET products`
     4. `GET meta/yemen-cities`
     5. `POST auth/login` (ببيانات غير صحيحة متعمدة للتحقق من رجوع `401` أو `422` وليس `404`)
   - إضافة `EndpointProbeResult` و`ProbeStatus` و`classifyHttpProbeStatus()` للتفريق بدقة بين `200` و`401` و`403` و`404` و`422` و`500` وأخطاء JSON وأخطاء الشبكة.
   - عدم إعلان نجاح الاتصال لمجرد استجابة عنوان IP.
3. `app/src/main/java/com/example/ui/state/MainViewModel.kt`
   - إضافة `lastDiagnosticReport: StateFlow<ConnectionDiagnosticReport?>` لعرض نتيجة كل مسار على حدة.
   - إضافة `refreshAppSettingsInBackground()` لتحميل إعدادات المنصة والشعار والألوان والعملات **في الخلفية بعد دخول الرئيسية فقط** دون إبطاء Splash أو Onboarding.
4. `app/src/main/java/com/example/ui/screens/SettingsScreens.kt`
   - الحفاظ على **مربع إدخال واحد فقط** لرابط الاتصال الكامل مع معاينة حية للرابط المُطبّع ومصدر الصور.
   - إضافة بطاقة `EndpointDiagnosticsCard` لعرض حالة كل مسار من المسارات الخمسة مع رمز HTTP وزمن الاستجابة بالمللي ثانية.
5. `app/src/main/java/com/example/ui/navigation/SmartSolarNavHost.kt`
   - ربط `diagnosticReport` في جميع وجهات `ServerSettingsScreen` (الدخول، الزائر، العميل، البائع، المهندس).
   - استدعاء `mainVm.refreshAppSettingsInBackground()` في الخلفية عند دخول `GuestShell` و`CustomerShell`.
6. `app/src/test/java/com/example/SmartSolarUpgradeTest.kt`
   - إضافة اختبارات شاملة لتطبيع `/public/api/v1/`، منع التكرار، `assetBaseUrl`، `resolveEndpointUrl`، وتصنيف `200 / 401 / 403 / 404 / 422 / 500`.

### التحقق من `SmartSolarApiService.kt`
جميع المسارات في `SmartSolarApiService.kt` نسبية تماماً ولا تحتوي على `/` بادئة ولا `/api/` ولا `/api/v1/` (مثل `app/settings`, `categories`, `products`, `meta/yemen-cities`, `auth/login`, `auth/register`, `auth/register-partner`, `orders`, `addresses`, ...). وبذلك تُدمج مباشرة مع `baseUrl` المُطبّع المنتهي بـ `/api/v1/` دون تكرار أو نقص.

---

## 2. الإصلاحات المطلوبة على خادم PHP / Apache (جاهزة للنسخ واللصق)

### أ) `public/api/v1/index.php` — استخراج المسار بأمان داخل مجلد فرعي
استبدل السطر القديم الذي يفترض وجود API في جذر الموقع:
```php
// قديم (يفشل داخل /smart-solar234/public/api/v1/)
$route = preg_replace('#^/api/v1#', '', $uriPath);
```
بهذا الكود المرن الذي يعمل سواء كان المشروع في جذر النطاق أو داخل أي مجلد فرعي:
```php
$uriPath = parse_url($_SERVER['REQUEST_URI'] ?? '/', PHP_URL_PATH) ?: '/';
$uriPath = rawurldecode($uriPath);

// إزالة بادئة مجلد السكربت إذا كان Apache يمرّر الطلب مباشرة إلى index.php
$scriptDir = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '')), '/');

if ($scriptDir !== '' && $scriptDir !== '/' && stripos($uriPath, $scriptDir) === 0) {
    $route = substr($uriPath, strlen($scriptDir));
} elseif (($pos = stripos($uriPath, '/api/v1')) !== false) {
    $route = substr($uriPath, $pos + strlen('/api/v1'));
} else {
    $route = $uriPath;
}

// تنظيف الشرطات المزدوجة وإزالة /index.php إن وُجدت
$route = preg_replace('#^/index\.php#i', '', $route);
$route = preg_replace('#/+#', '/', '/' . ltrim($route, '/'));
$route = $route === '/' ? '/' : rtrim($route, '/');
```

### ب) `public/api/v1/.htaccess`
```apache
RewriteEngine On
# لا تفترض RewriteBase ثابتاً حتى يعمل مع أي اسم مجلد
RewriteCond %{REQUEST_FILENAME} !-f
RewriteCond %{REQUEST_FILENAME} !-d
RewriteRule ^(.*)$ index.php [QSA,L]

# تمرير ترويسة Authorization إلى PHP (مهم لجلسات Bearer)
RewriteCond %{HTTP:Authorization} .
RewriteRule .* - [E=HTTP_AUTHORIZATION:%{HTTP:Authorization}]
```

### ج) `public/.htaccess`
```apache
RewriteEngine On
RewriteCond %{HTTP:Authorization} .
RewriteRule .* - [E=HTTP_AUTHORIZATION:%{HTTP:Authorization}]

# توجيه أي طلب يبدأ بـ api/v1 إلى public/api/v1/index.php
RewriteCond %{REQUEST_FILENAME} !-f
RewriteCond %{REQUEST_FILENAME} !-d
RewriteRule ^api/v1(?:/(.*))?$ api/v1/index.php [QSA,L]
```

### د) `.htaccess` في جذر المشروع (اختياري إذا لم يكن `DocumentRoot` يشير إلى `public/`)
```apache
RewriteEngine On
RewriteCond %{REQUEST_URI} !/public/ [NC]
RewriteRule ^(.*)$ public/$1 [L,QSA]
```

### هـ) إعدادات Apache / XAMPP الواجب التأكد منها
1. تفعيل `mod_rewrite`: أزل `#` من `LoadModule rewrite_module modules/mod_rewrite.so` في `httpd.conf`.
2. تفعيل `AllowOverride All` داخل بلوك `<Directory "C:/xampp/htdocs">` (أو مسار المشروع).
3. إعادة تشغيل Apache بعد التعديل.
4. التأكد من أن `GET /api/v1/categories` و`GET /api/v1/products` و`GET /api/v1/app/settings` و`GET /api/v1/meta/yemen-cities` مسموح بها للزائر دون فرض Bearer Token.

---

## 3. أوامر اختبار الاتصال الفعلي (لتشغيلها من الحاسوب أو الهاتف على شبكة `10.134.253.35`)

```bash
BASE="http://10.134.253.35/smart-solar234/public/api/v1"

curl -i "$BASE/app/settings"
curl -i "$BASE/categories"
curl -i "$BASE/products"
curl -i "$BASE/meta/yemen-cities"
curl -i -X POST "$BASE/auth/login" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{"email":"probe-check@invalid.local","password":"000000","device_name":"curl-probe"}'
```

**النتائج المتوقعة عند نجاح توجيه PHP:**
- `app/settings`, `categories`, `products`, `meta/yemen-cities` → `HTTP 200` + `application/json`
- `POST auth/login` بالبيانات غير الصحيحة → `HTTP 401` (يُثبت أن المسار يعمل وليس `404`)

---

## 4. نتائج التحقق المنفّذة فعلياً في بيئة البناء

| الفحص | النتيجة |
|---|---|
| `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon` | **نجح** (`BUILD SUCCESSFUL`) |
| الاختبارات المحلية (`TEST-*.xml`) | **11/11 نجحت** (`ExampleRobolectricTest`: 1، `ExampleUnitTest`: 1، `SmartSolarUpgradeTest`: 9) |
| ملف APK المحدث (Debug) | `SMART_SOLAR.apk` — `31,991,415` بايت (~30.51 MB) |
| SHA-256 | `ad7ccaab536724d884e10fe57bfb6bf3076847bacc124e7d4272c5b12a4f41a6` |
| فحص الضغط والتوقيع | `unzip -tq`: سليم، `apksigner verify`: **APK Signature Scheme v2: true** |
| الاتصال الحي بـ `10.134.253.35` وتعديل PHP | **لم يتم من بيئة البناء السحابية** لعدم وجود ملفات PHP في المستودع وعدم وجود وصول إلى الشبكة المحلية |
