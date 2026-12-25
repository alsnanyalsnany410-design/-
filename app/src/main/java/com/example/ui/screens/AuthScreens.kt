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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.ui.state.PasswordValidator
import com.example.ui.state.UiState
import com.example.ui.theme.SolarAlertContainer
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldDark
import com.example.ui.theme.SolarNavy
import com.example.ui.theme.SolarOutlineLight

@Composable
fun LoginScreen(
    serverBaseUrl: String,
    sessionExpiredMessage: String?,
    authActionState: UiState<String>,
    onLogin: (String, String, Boolean) -> Unit,
    onNavigateCustomerRegister: () -> Unit,
    onNavigatePartnerRegister: (String) -> Unit,
    onOpenServerSettings: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var legacyMode by remember { mutableStateOf(false) }
    var localPinError by remember { mutableStateOf<String?>(null) }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenServerSettings,
                    modifier = Modifier.testTag("login_server_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = SolarEmerald,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onContinueAsGuest,
            modifier = Modifier.testTag("continue_as_guest_button"),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp), tint = SolarEmerald)
            Spacer(modifier = Modifier.width(6.dp))
            Text("العودة للتصفح كزائر", color = SolarEmerald, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "مرحباً بعودتك",
            style = MaterialTheme.typography.headlineLarge,
            color = SolarNavy,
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
                shape = RoundedCornerShape(14.dp),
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
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SolarOutlineLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = SolarEmerald) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { raw ->
                        if (legacyMode) {
                            password = raw
                            localPinError = null
                        } else {
                            val sanitized = PasswordValidator.sanitizePinInput(raw)
                            password = sanitized
                            localPinError = if (raw.any { it !in '0'..'9' }) {
                                "يُسمح بالأرقام فقط من 0 إلى 9 (بدون حروف أو رموز)."
                            } else if (raw.length > PasswordValidator.REQUIRED_LENGTH) {
                                "كلمة المرور يجب ألا تزيد عن 6 أرقام."
                            } else {
                                null
                            }
                        }
                    },
                    label = {
                        Text(if (legacyMode) "كلمة المرور (حساب قديم)" else "كلمة المرور (6 أرقام فقط)")
                    },
                    placeholder = { Text(if (legacyMode) "أدخل كلمة مرورك الحالية" else "مثال: 123456") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = SolarEmerald) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = stringResource(R.string.cd_password_visibility),
                            )
                        }
                    },
                    isError = localPinError != null,
                    supportingText = {
                        Text(
                            text = localPinError
                                ?: if (legacyMode) "وضع الحساب القديم لا يغيّر كلمة مرورك المخزنة في PHP."
                                else "أدخل 6 أرقام بالضبط من 0 إلى 9 (${password.length}/6)",
                        )
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (legacyMode) KeyboardType.Password else KeyboardType.NumberPassword
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                )

                TextButton(
                    onClick = {
                        legacyMode = !legacyMode
                        password = ""
                        localPinError = null
                    },
                    modifier = Modifier.align(Alignment.Start),
                ) {
                    Text(
                        text = if (legacyMode) "العودة إلى رمز الدخول من 6 أرقام"
                        else "لديك حساب قديم بكلمة مرور نصية؟",
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarGoldDark,
                    )
                }

                if (authActionState is UiState.Error) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = SolarAlertContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = authActionState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SolarPrimaryButton(
                    text = "تسجيل الدخول",
                    isLoading = authActionState is UiState.Loading,
                    testTag = "login_submit_button",
                    onClick = {
                        if (!legacyMode) {
                            val err = PasswordValidator.validateSixDigitPin(password)
                            if (err != null) {
                                localPinError = err
                                return@SolarPrimaryButton
                            }
                        }
                        localPinError = null
                        onLogin(email, password, legacyMode)
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        ServerGapNoticeCard(
            title = "توافق كلمة المرور (6 أرقام) مع خادم PHP",
            message = "التطبيق يفرض 6 أرقام فقط افتراضياً ولا يغيّر كلمات مرور الحسابات القديمة في الخادم. يمكن للحسابات القديمة استخدام خيار «حساب قديم» دون تعطل.",
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "ليس لديك حساب؟ أنشئ حسابك الجديد:",
            style = MaterialTheme.typography.titleSmall,
            color = SolarNavy,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onNavigateCustomerRegister,
            border = BorderStroke(1.2.dp, SolarEmerald),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_customer_register_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = SolarEmerald, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("تسجيل حساب عميل جديد", color = SolarEmerald, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onNavigatePartnerRegister("seller") },
                border = BorderStroke(1.dp, SolarOutlineLight),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_seller_register_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Storefront, contentDescription = null, tint = SolarGoldDark, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("انضمام بائع", color = SolarNavy)
            }
            OutlinedButton(
                onClick = { onNavigatePartnerRegister("engineer") },
                border = BorderStroke(1.dp, SolarOutlineLight),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_engineer_register_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Engineering, contentDescription = null, tint = SolarEmerald, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("انضمام مهندس", color = SolarNavy)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            color = SolarEmeraldContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SolarOutlineLight),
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
                        color = SolarNavy,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TextButton(onClick = onOpenServerSettings) {
                    Text("تغيير", color = SolarEmerald, fontWeight = FontWeight.Bold)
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
    onNeedCities: () -> Unit,
    onRegister: (String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    LaunchedEffect(Unit) { onNeedCities() }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember(cities) { mutableStateOf(cities.firstOrNull()?.displayName ?: "") }
    var address by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localPinError by remember { mutableStateOf<String?>(null) }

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
                title = "ملاحظة الصورة الشخصية وتنسيق كلمة المرور",
                message = "التسجيل يعتمد رمز مرور من 6 أرقام فقط (مثال: 123456). إذا كان خادم PHP يفرض حداً أدنى 8 أحرف، سيظهر رد الخادم مباشرة دون تغيير بيانات قديمة.",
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
                leadingIcon = { Icon(Icons.Filled.Person, null, tint = SolarEmerald) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("البريد الإلكتروني *") },
                leadingIcon = { Icon(Icons.Filled.Email, null, tint = SolarEmerald) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("reg_email_input"),
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("رقم الهاتف *") },
                leadingIcon = { Icon(Icons.Filled.Phone, null, tint = SolarEmerald) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
            )
            OutlinedTextField(
                value = password,
                onValueChange = { raw ->
                    password = PasswordValidator.sanitizePinInput(raw)
                    localPinError = when {
                        raw.any { it !in '0'..'9' } -> "يُسمح بالأرقام فقط من 0 إلى 9 (بدون حروف أو رموز)."
                        raw.length > PasswordValidator.REQUIRED_LENGTH -> "كلمة المرور يجب ألا تزيد عن 6 أرقام."
                        else -> null
                    }
                },
                label = { Text("كلمة المرور (6 أرقام فقط) *") },
                placeholder = { Text("123456") },
                leadingIcon = { Icon(Icons.Filled.Lock, null, tint = SolarEmerald) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = stringResource(R.string.cd_password_visibility),
                        )
                    }
                },
                isError = localPinError != null,
                supportingText = {
                    Text(localPinError ?: "6 أرقام بالضبط من 0 إلى 9 (${password.length}/6)")
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("reg_password_input"),
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("المدينة / المحافظة") },
                leadingIcon = { Icon(Icons.Filled.LocationCity, null, tint = SolarEmerald) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("العنوان التفصيلي") },
                shape = RoundedCornerShape(14.dp),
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
                onClick = {
                    val err = PasswordValidator.validateSixDigitPin(password)
                    if (err != null) {
                        localPinError = err
                        return@SolarPrimaryButton
                    }
                    localPinError = null
                    onRegister(fullName, email, phone, password, city, address)
                },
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
    onNeedCities: () -> Unit,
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
    LaunchedEffect(Unit) { onNeedCities() }

    var role by remember { mutableStateOf(if (initialRole == "engineer") "engineer" else "seller") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localPinError by remember { mutableStateOf<String?>(null) }
    var city by remember(cities) { mutableStateOf(cities.firstOrNull()?.displayName ?: "") }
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

            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("الاسم الكامل *") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الهاتف *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = password,
                onValueChange = { raw ->
                    password = PasswordValidator.sanitizePinInput(raw)
                    localPinError = when {
                        raw.any { it !in '0'..'9' } -> "يُسمح بالأرقام فقط من 0 إلى 9 (بدون حروف أو رموز)."
                        raw.length > PasswordValidator.REQUIRED_LENGTH -> "كلمة المرور يجب ألا تزيد عن 6 أرقام."
                        else -> null
                    }
                },
                label = { Text("كلمة المرور (6 أرقام فقط) *") },
                placeholder = { Text("123456") },
                leadingIcon = { Icon(Icons.Filled.Lock, null, tint = SolarEmerald) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = stringResource(R.string.cd_password_visibility),
                        )
                    }
                },
                isError = localPinError != null,
                supportingText = {
                    Text(localPinError ?: "6 أرقام بالضبط من 0 إلى 9 (${password.length}/6)")
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("partner_reg_password_input"),
            )
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("المدينة") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())

            if (role == "seller") {
                Text("بيانات المتجر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SolarNavy)
                OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("اسم المتجر *") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shopDescription, onValueChange = { shopDescription = it }, label = { Text("وصف المتجر") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shopSpecs, onValueChange = { shopSpecs = it }, label = { Text("مواصفات المحل والخدمات") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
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
                Text("بيانات المهندس", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SolarNavy)
                ServerGapNoticeCard(
                    title = "تنويه بخصوص الشهادات المستقلة",
                    message = "مسار الانضمام الحالي يدعم الصورة الشخصية ومعرض الأعمال (portfolio_images) فقط، ولا يدعم رفع ملفات شهادات مستقلة بعد.",
                )
                OutlinedTextField(value = specialization, onValueChange = { specialization = it }, label = { Text("التخصص *") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qualifications, onValueChange = { qualifications = it }, label = { Text("المؤهل العلمي") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = experienceYears, onValueChange = { experienceYears = it }, label = { Text("سنوات الخبرة") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = experienceText, onValueChange = { experienceText = it }, label = { Text("ملخص الخبرات") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = previousWork, onValueChange = { previousWork = it }, label = { Text("الأعمال السابقة") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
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
                    val err = PasswordValidator.validateSixDigitPin(password)
                    if (err != null) {
                        localPinError = err
                        return@SolarPrimaryButton
                    }
                    localPinError = null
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
            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.45f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.HourglassTop,
                    contentDescription = null,
                    tint = SolarGoldDark,
                    modifier = Modifier.size(50.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "حسابك قيد مراجعة الإدارة",
            style = MaterialTheme.typography.headlineMedium,
            color = SolarNavy,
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
            color = SolarEmeraldContainer,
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
            border = BorderStroke(1.dp, SolarEmerald),
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("العودة للتصفح كزائر", color = SolarEmerald, fontWeight = FontWeight.SemiBold)
        }
    }
}
