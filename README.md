# SMART SOLAR – تطبيق Android المتكامل

تطبيق Android أصلي مبني بلغة **Kotlin** و **Jetpack Compose** و **Material Design 3**، يدعم اللغة العربية واتجاه **RTL** بشكل افتراضي، ومتصل مباشرة بنظام **SMART SOLAR PHP ADMIN** عبر REST API.

يخدم التطبيق ثلاثة أدوار فقط (تظل لوحة مدير النظام Admin داخل موقع PHP الحالي):
1. **العميل (`customer`)**
2. **البائع (`seller`)**
3. **المهندس (`engineer`)**

---

## البنية التقنية
- **MVVM Architecture + Repository Pattern**
- **Retrofit + OkHttp + Moshi** (مع معترض `dynamicBaseUrlInterceptor` لتغيير عنوان الخادم وقت التشغيل دون إعادة بناء)
- **Kotlin Coroutines & StateFlow**
- **Navigation Compose** مع عزل كامل لمسارات الأدوار الثلاثة
- **Android Keystore (AES-256-GCM) + DataStore Preferences** لتشفير رمز الجلسة (Token) وعدم حفظ كلمات المرور مطلقاً
- **Coil** لتحميل الصور
- **Google Play Services Location** لالتقاط إحداثيات GPS الفعلية بعد موافقة المستخدم
- **Android Photo Picker** (صفر صلاحيات تخزين واسعة) لرفع الصور بحد أقصى 5MB
- **خطوط عربية محلية:** `Cairo` و `Tajawal` في `app/src/main/res/font/`

---

## إعداد الاتصال بخادم PHP وتغيير عنوان IP

العنوان الافتراضي المهيأ في `AppPreferences.kt`:
```
http://10.46.17.35/solar-admin/api/v1/
```

### طريقة التغيير من داخل التطبيق (دون تعديل الكود)
1. من شاشة **تسجيل الدخول** اضغط أيقونة الإعدادات (أو من شاشة **حسابي ← إعداد الاتصال بالخادم (IP)**).
2. أدخل:
   - **عنوان الخادم:** مثلاً `http://192.168.1.50`
   - **مسار المشروع:** مثلاً `/solar-admin`
   - **مسار API:** مثلاً `/api/v1/`
3. راجع معاينة **الرابط النهائي (Base URL)** وتأكد من عدم تكرار `/v1/`.
4. اضغط **اختبار الاتصال (GET /app/settings)** للتأكد من استجابة الخادم.
5. اضغط **حفظ الإعدادات وتطبيقها**.

> **ملاحظة أمنية:** تم تفعيل `cleartextTrafficPermitted="true"` في `network_security_config.xml` للسماح باختبار HTTP على الشبكة المحلية فقط. عند النشر للإنتاج يُوصى باستخدام **HTTPS** وتقييد HTTP المحلي.

---

## المسارات المعتمدة المستخدمة فقط
التطبيق لا يستدعي أي مسار غير مثبت في القائمة المعتمدة:
- `GET /app/settings` ، `GET /meta/yemen-cities`
- `POST /auth/login` ، `POST /auth/register` ، `POST /auth/register-partner` ، `POST /auth/logout`
- `GET /profile` ، `POST /profile/complete`
- `GET /categories` ، `GET /products`
- `GET /addresses` ، `POST /addresses`
- `GET /orders` ، `POST /orders` ، `POST /orders/request-deletion` ، `POST /orders/confirm-received`
- `POST /solar-designs`
- `GET /seller/products` ، `POST /seller/products` ، `GET /seller/orders` ، `POST /seller/orders/{id}/status`
- `POST /engineer/availability` ، `GET /engineer/tasks` ، `POST /engineer/tasks/{id}/accept` ، `POST /engineer/tasks/{id}/reject` ، `POST /engineer/tasks/{id}/start` ، `POST /engineer/tasks/{id}/report` ، `POST /engineer/tasks/report`
- `GET /notifications` ، `GET /balances` ، `POST /reviews` ، `POST /support/tickets`

للاطلاع على الوظائف غير المنفذة حالياً في الخادم راجع ملف **[API_GAPS_REPORT.md](API_GAPS_REPORT.md)**.

---

## خطوات البناء والتصدير (APK) في Android Studio
1. افتح مجلد المشروع في **Android Studio** (إصدار حديث يدعم AGP 9.x و JDK 17).
2. انتظر مزامنة Gradle.
3. لتجربة البناء من سطر الأوامر:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   وسيظهر ملف APK في المسار: `app/build/outputs/apk/debug/app-debug.apk`.
4. للنسخة النهائية (Release)، استخدم `Build → Generate Signed Bundle / APK` في Android Studio مع مفتاح التوقيع الخاص بك.

---

## العملات والعمولات
- العملات المدعومة حصراً: **YER** (الريال اليمني)، **SAR** (الريال السعودي)، **USD** (الدولار الأمريكي).
- لا يتم جمع عملات مختلفة أو تحويلها أو تثبيت نسب العمولة داخل التطبيق؛ جميع الحسابات المالية والعمولات تُدار حصراً في خادم PHP (`FinanceService.php`).

## الخرائط والموقع
- لا يتضمن الكود أي مفاتيح خرائط سرية.
- عند عدم تهيئة مفتاح Google Maps تظهر رسالة واضحة مع دعم التقاط موقع GPS الفعلي عبر `FusedLocationProviderClient`، وإدخال الإحداثيات الحقيقية يدوياً، وفتح الموقع في تطبيق الخرائط الخارجي.
