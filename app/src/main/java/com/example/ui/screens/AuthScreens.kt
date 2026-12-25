package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.api.CityItem
import com.example.ui.components.ImagePickerStrip
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarLogo
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.state.UiState
import com.example.ui.theme.SolarAlertContainer
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarNavy
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer

@Composable
fun LoginScreen(
    serverBaseUrl: String,
    sessionExpiredMessage: String?,
    authActionState: UiState<String>,
    onLogin: (String, String) -> Unit,
    onNavigateCustomerRegister: () -> Unit,
    onNavigatePartnerRegister: (String) -> Unit,
    onOpenServerSettings: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmartSolarLogo(sizeDp = 50)
            IconButton(
                onClick = onOpenServerSettings,
                modifier = Modifier.testTag("login_server_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "مرحباً بعودتك",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "سجّل دخولك كعميل أو بائع أو مهندس. إدارة مدير النظام متاحة عبر موقع PHP فقط.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (!sessionExpiredMessage.isNullOrBlank()) {
            Surface(
                color = SolarAlertContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = sessionExpiredMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة المرور") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = stringResource(R.string.cd_password_visibility),
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                )

                if (authActionState is UiState.Error) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = authActionState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                SolarPrimaryButton(
                    text = "تسجيل الدخول",
                    isLoading = authActionState is UiState.Loading,
                    testTag = "login_submit_button",
                    onClick = { onLogin(email, password) },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ServerGapNoticeCard(
            title = "استعادة كلمة المرور غير متاحة عبر API",
            message = "مسار إعادة تعيين كلمة المرور غير منفذ حالياً في الخادم (راجع API_GAPS_REPORT.md). تواصل مع إدارة SMART SOLAR عند الحاجة.",
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ليس لديك حساب؟ أنشئ حسابك الجديد:",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onNavigateCustomerRegister,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_customer_register_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("تسجيل حساب عميل جديد")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onNavigatePartnerRegister("seller") },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_seller_register_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("انضمام بائع")
            }
            OutlinedButton(
                onClick = { onNavigatePartnerRegister("engineer") },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_engineer_register_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Engineering, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("انضمام مهندس")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "عنوان الخادم الحالي",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = serverBaseUrl,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
                TextButton(onClick = onOpenServerSettings) {
                    Text("تغيير")
                }
            }
        }
    }
}

@Composable
fun CustomerRegisterScreen(
    cities: List<CityItem>,
    citiesUsingFallback: Boolean,
    authActionState: UiState<String>,
    onRegister: (String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(cities.firstOrNull()?.displayName ?: "") }
    var address by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "تسجيل حساب عميل", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ServerGapNoticeCard(
                title = "ملاحظة الصورة الشخصية",
                message = "مسار تسجيل العميل الحالي لا يدعم رفع صورة شخصية. يمكنك إكمال التسجيل الآن بالبيانات الأساسية المعتمدة.",
            )
            if (citiesUsingFallback) {
                ServerGapNoticeCard(
                    title = "قائمة المدن الاحتياطية",
                    message = "تعذر جلب المدن من الخادم (/meta/yemen-cities)، تُعرض القائمة المحلية مؤقتاً.",
                )
            }
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("الاسم الكامل *") },
                leadingIcon = { Icon(Icons.Filled.Person, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("البريد الإلكتروني *") },
                leadingIcon = { Icon(Icons.Filled.Email, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_email_input"),
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("رقم الهاتف *") },
                leadingIcon = { Icon(Icons.Filled.Phone, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("كلمة المرور (8 أحرف على الأقل) *") },
                leadingIcon = { Icon(Icons.Filled.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = stringResource(R.string.cd_password_visibility),
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_password_input"),
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("المدينة / المحافظة") },
                leadingIcon = { Icon(Icons.Filled.LocationCity, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("العنوان التفصيلي") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )

            if (authActionState is UiState.Error) {
                Text(authActionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            SolarPrimaryButton(
                text = "إنشاء الحساب",
                isLoading = authActionState is UiState.Loading,
                testTag = "reg_submit_button",
                onClick = { onRegister(fullName, email, phone, password, city, address) },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PartnerRegisterScreen(
    initialRole: String,
    cities: List<CityItem>,
    authActionState: UiState<String>,
    onSubmitPartner: (
        userType: String,
        fullName: String,
        email: String,
        phone: String,
        password: String,
        city: String,
        address: String,
        shopName: String,
        description: String,
        shopSpecs: String,
        shopPhotoUri: Uri?,
        shopLogoUri: Uri?,
        shopDocumentUris: List<Uri>,
        specialization: String,
        qualifications: String,
        experienceText: String,
        previousWorkText: String,
        experienceYears: String,
        engineerPhotoUri: Uri?,
        portfolioUris: List<Uri>,
    ) -> Unit,
    onBack: () -> Unit,
) {
    var role by remember { mutableStateOf(if (initialRole == "engineer") "engineer" else "seller") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(cities.firstOrNull()?.displayName ?: "") }
    var address by remember { mutableStateOf("") }

    // Seller fields
    var shopName by remember { mutableStateOf("") }
    var shopDescription by remember { mutableStateOf("") }
    var shopSpecs by remember { mutableStateOf("") }
    var shopPhoto by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var shopLogo by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var shopDocs by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // Engineer fields
    var specialization by remember { mutableStateOf("") }
    var qualifications by remember { mutableStateOf("") }
    var experienceText by remember { mutableStateOf("") }
    var previousWork by remember { mutableStateOf("") }
    var experienceYears by remember { mutableStateOf("") }
    var engineerPhoto by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var portfolioImages by remember { mutableStateOf<List<Uri>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(
            title = if (role == "seller") "طلب انضمام بائع" else "طلب انضمام مهندس",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = role == "seller",
                    onClick = { role = "seller" },
                    label = { Text("بائع / متجر") },
                    leadingIcon = { Icon(Icons.Filled.Storefront, null, modifier = Modifier.size(18.dp)) },
                )
                FilterChip(
                    selected = role == "engineer",
                    onClick = { role = "engineer" },
                    label = { Text("مهندس طاقة شمسية") },
                    leadingIcon = { Icon(Icons.Filled.Engineering, null, modifier = Modifier.size(18.dp)) },
                )
            }

            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("الاسم الكامل *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الهاتف *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("كلمة المرور (8 أحرف+) *") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("المدينة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان") }, modifier = Modifier.fillMaxWidth())

            if (role == "seller") {
                Text("بيانات المتجر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("اسم المتجر *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shopDescription, onValueChange = { shopDescription = it }, label = { Text("وصف المتجر") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shopSpecs, onValueChange = { shopSpecs = it }, label = { Text("مواصفات المحل والخدمات") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                ImagePickerStrip(
                    label = "صورة المحل (shop_photo)",
                    selectedUris = shopPhoto,
                    maxItems = 1,
                    onAddUris = { shopPhoto = it.take(1) },
                    onRemoveUri = { shopPhoto = emptyList() },
                )
                ImagePickerStrip(
                    label = "شعار المتجر (shop_logo)",
                    selectedUris = shopLogo,
                    maxItems = 1,
                    onAddUris = { shopLogo = it.take(1) },
                    onRemoveUri = { shopLogo = emptyList() },
                )
                ImagePickerStrip(
                    label = "وثائق المتجر (shop_documents)",
                    selectedUris = shopDocs,
                    maxItems = 4,
                    onAddUris = { shopDocs = (shopDocs + it).take(4) },
                    onRemoveUri = { shopDocs = shopDocs - it },
                )
            } else {
                Text("بيانات المهندس", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                ServerGapNoticeCard(
                    title = "تنويه بخصوص الشهادات المستقلة",
                    message = "مسار الانضمام الحالي يدعم الصورة الشخصية ومعرض الأعمال (portfolio_images) فقط، ولا يدعم رفع ملفات شهادات مستقلة بعد.",
                )
                OutlinedTextField(value = specialization, onValueChange = { specialization = it }, label = { Text("التخصص *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qualifications, onValueChange = { qualifications = it }, label = { Text("المؤهل العلمي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = experienceYears, onValueChange = { experienceYears = it }, label = { Text("سنوات الخبرة") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = experienceText, onValueChange = { experienceText = it }, label = { Text("ملخص الخبرات") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = previousWork, onValueChange = { previousWork = it }, label = { Text("الأعمال السابقة") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                ImagePickerStrip(
                    label = "الصورة الشخصية (engineer_photo)",
                    selectedUris = engineerPhoto,
                    maxItems = 1,
                    onAddUris = { engineerPhoto = it.take(1) },
                    onRemoveUri = { engineerPhoto = emptyList() },
                )
                ImagePickerStrip(
                    label = "معرض الأعمال (portfolio_images)",
                    selectedUris = portfolioImages,
                    maxItems = 6,
                    onAddUris = { portfolioImages = (portfolioImages + it).take(6) },
                    onRemoveUri = { portfolioImages = portfolioImages - it },
                )
            }

            if (authActionState is UiState.Error) {
                Text(authActionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            SolarPrimaryButton(
                text = "إرسال طلب الانضمام للمراجعة",
                isLoading = authActionState is UiState.Loading,
                testTag = "partner_register_submit",
                onClick = {
                    onSubmitPartner(
                        role, fullName, email, phone, password, city, address,
                        shopName, shopDescription, shopSpecs,
                        shopPhoto.firstOrNull(), shopLogo.firstOrNull(), shopDocs,
                        specialization, qualifications, experienceText, previousWork, experienceYears,
                        engineerPhoto.firstOrNull(), portfolioImages,
                    )
                },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PartnerPendingScreen(
    role: String?,
    statusMessage: String?,
    onRefreshStatus: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier.size(96.dp),
            shape = RoundedCornerShape(28.dp),
            color = SolarGoldContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.HourglassTop,
                    contentDescription = null,
                    tint = SolarGold,
                    modifier = Modifier.size(50.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "حسابك قيد مراجعة الإدارة",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = statusMessage ?: stringResource(R.string.partner_pending_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
        ) {
            Text(
                text = if (role == "seller") "نوع الحساب: بائع / متجر" else "نوع الحساب: مهندس طاقة شمسية",
                style = MaterialTheme.typography.labelLarge,
                color = SolarNavy,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        SolarPrimaryButton(
            text = "تحديث حالة الحساب",
            onClick = onRefreshStatus,
            testTag = "refresh_partner_status_button",
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("العودة إلى تسجيل الدخول")
        }
    }
}
