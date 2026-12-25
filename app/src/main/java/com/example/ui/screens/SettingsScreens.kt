package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.ConnectionDiagnosticReport
import com.example.data.api.EndpointProbeResult
import com.example.data.api.NotificationItem
import com.example.data.api.ProbeStatus
import com.example.data.api.SupportTicketResult
import com.example.data.api.UserProfile
import com.example.data.preferences.ServerConfig
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarAlertContainer
import com.example.ui.theme.SolarBorderSoft
import com.example.ui.theme.SolarEarthyGold
import com.example.ui.theme.SolarEarthyGoldDark
import com.example.ui.theme.SolarEarthyGoldSoft
import com.example.ui.theme.SolarForestGreen
import com.example.ui.theme.SolarSageGreen
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer

/**
 * Single-field Server Base URL settings screen.
 * No split IP / project folder / API path fields.
 * Shows real diagnostic causes (UnknownHost, ConnectException, Timeout, HTTP status, JSON error, SSL).
 * Never pretends saving a URL equals a successful connection.
 */
@Composable
fun ServerSettingsScreen(
    currentConfig: ServerConfig,
    connectionStatus: UiState<ConnectionDiagnosticReport>,
    diagnosticReport: ConnectionDiagnosticReport? = null,
    savedNotice: String?,
    onTestConnection: (String) -> Unit,
    onSaveConfig: (String) -> Boolean,
    onReplayOnboarding: (() -> Unit)? = null,
    onBack: () -> Unit,
) {
    var baseUrlInput by remember(currentConfig.baseUrl) { mutableStateOf(currentConfig.baseUrl) }
    var showTechDetails by remember { mutableStateOf(false) }

    val validationError = remember(baseUrlInput) {
        if (baseUrlInput.isBlank()) null else ServerConfig.validateBaseUrl(baseUrlInput)
    }
    val normalizedPreview = remember(baseUrlInput) {
        if (baseUrlInput.isBlank()) ServerConfig.DEFAULT_BASE_URL else ServerConfig.normalizeBaseUrl(baseUrlInput)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(
            title = "إعداد الاتصال بالخادم",
            subtitle = "رابط واحد مرن للاتصال بخادم PHP",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "أدخل أو الصق رابط الاتصال الكامل بخادم SMART SOLAR PHP مهما تغيّر عنوان IP أو اسم النطاق أو المجلدات. يتطبق التغيير فوراً على جميع خدمات الاتصال دون إعادة بناء التطبيق.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Single full Base URL input
            OutlinedTextField(
                value = baseUrlInput,
                onValueChange = { baseUrlInput = it },
                label = { Text("رابط الاتصال الكامل بالخادم (Base URL)") },
                placeholder = { Text(ServerConfig.DEFAULT_BASE_URL) },
                leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = SolarForestGreen) },
                trailingIcon = {
                    if (baseUrlInput.isNotEmpty()) {
                        TextButton(onClick = { baseUrlInput = ServerConfig.DEFAULT_BASE_URL }) {
                            Text("افتراضي", color = SolarEarthyGoldDark, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                isError = validationError != null,
                supportingText = {
                    Text(
                        validationError
                            ?: "مثال: http://10.134.253.35/smart-solar234/public/api/v1/ — يتم إضافة /api/v1/ تلقائياً دون تكرار.",
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = SolarForestGreen,
                    unfocusedBorderColor = SolarBorderSoft,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("server_base_url_input"),
            )

            // Active saved URL card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SolarBorderSoft),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = SolarEarthyGoldDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الرابط المستخدم حالياً في التطبيق",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = currentConfig.baseUrl,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = SolarForestGreen,
                    )
                    Text(
                        text = "الرابط بعد التطبيع (دون تكرار /api/v1/): $normalizedPreview",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "صور المنتجات تُحمّل من: ${ServerConfig(baseUrlInput).assetBaseUrl}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Saved (untested) honest notice
            if (!savedNotice.isNullOrBlank()) {
                Surface(
                    color = SolarEarthyGoldSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SolarEarthyGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = SolarEarthyGoldDark, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(savedNotice, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Real connection test diagnostic status
            when (connectionStatus) {
                is UiState.Loading -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SolarBorderSoft),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            CircularProgressIndicator(
                                color = SolarForestGreen,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("جاري فحص الاتصال بالخادم وتحليل الاستجابة...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is UiState.Success -> {
                    val report = connectionStatus.data
                    Surface(
                        color = SolarSuccessContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SolarForestGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudDone, contentDescription = null, tint = SolarSuccess)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    report.summaryMessage,
                                    color = SolarSuccess,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            TextButton(
                                onClick = { showTechDetails = !showTechDetails },
                                contentPadding = PaddingValues(0.dp),
                            ) {
                                Text(if (showTechDetails) "إخفاء التفاصيل التقنية" else "عرض التفاصيل التقنية", color = SolarForestGreen)
                                Icon(if (showTechDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = SolarForestGreen)
                            }
                            AnimatedVisibility(visible = showTechDetails) {
                                Text(
                                    text = report.technicalDetails,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Surface(
                        color = SolarAlertContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    connectionStatus.message,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            if (!connectionStatus.technicalDetails.isNullOrBlank()) {
                                TextButton(
                                    onClick = { showTechDetails = !showTechDetails },
                                    contentPadding = PaddingValues(0.dp),
                                ) {
                                    Text(
                                        if (showTechDetails) "إخفاء التفاصيل التقنية" else "عرض التفاصيل التقنية",
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                    Icon(
                                        if (showTechDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                                AnimatedVisibility(visible = showTechDetails) {
                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = connectionStatus.technicalDetails,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                UiState.Idle -> Unit
            }

            // 5-endpoint detailed probe checklist
            if (diagnosticReport != null && diagnosticReport.endpoints.isNotEmpty() && connectionStatus !is UiState.Loading) {
                EndpointDiagnosticsCard(endpoints = diagnosticReport.endpoints)
            }

            // Test Connection Button
            OutlinedButton(
                onClick = { onTestConnection(baseUrlInput) },
                enabled = connectionStatus !is UiState.Loading,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, SolarForestGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("test_connection_button"),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = SolarForestGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("اختبار الاتصال", color = SolarForestGreen, fontWeight = FontWeight.Bold)
            }

            // Save Settings Button
            SolarPrimaryButton(
                text = "حفظ الإعدادات وتطبيقها",
                enabled = connectionStatus !is UiState.Loading,
                testTag = "save_server_config_button",
                onClick = { onSaveConfig(baseUrlInput) },
            )

            // Quick checklist for network timeout causes
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SolarBorderSoft),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "دليل التحقق السريع عند فشل الاتصال",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "• تأكد أن الرابط ينتهي بـ /public/api/v1/ إذا كان المشروع مثبتاً داخل مجلد فرعي في XAMPP/Apache.\n" +
                            "• تأكد من تفعيل mod_rewrite وAllowOverride All في Apache.\n" +
                            "• إذا أعادت المسارات HTTP 404، افحص استخراج REQUEST_URI في public/api/v1/index.php وملف public/.htaccess.\n" +
                            "• إذا أعاد POST auth/login الرمز 401 فهذا يعني أن مسار الدخول يعمل بنجاح ورفض البيانات التجريبية.\n" +
                            "• تأكد أن الهاتف والحاسوب متصلان بنفس شبكة Wi-Fi مع السماح للمنفذ 80 في جدار الحماية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (onReplayOnboarding != null) {
                OutlinedButton(
                    onClick = onReplayOnboarding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("replay_onboarding_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SolarBorderSoft),
                ) {
                    Text("إعادة عرض الشاشات التعريفية", color = MaterialTheme.colorScheme.onSurface)
                }
            }

            ServerGapNoticeCard(
                title = "ملاحظة الأمان للشبكة",
                message = "يُسمح بـ HTTP محلياً لأغراض الربط الديناميكي مع خادم الشبكة الداخلية عبر عنوان IP قابل للتعديل. عند النشر للإنتاج يُوصى باستخدام HTTPS دائماً.",
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun EndpointDiagnosticsCard(endpoints: List<EndpointProbeResult>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SolarBorderSoft),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "نتائج فحص مسارات API v1 (${endpoints.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            endpoints.forEachIndexed { index, probe ->
                val (badgeBg, badgeFg) = when {
                    probe.isExpectedHealthy -> SolarSuccessContainer to SolarSuccess
                    probe.status == ProbeStatus.AUTH_401 || probe.status == ProbeStatus.VALIDATION_422 ->
                        SolarEarthyGoldSoft to SolarEarthyGoldDark
                    else -> SolarAlertContainer to MaterialTheme.colorScheme.error
                }
                val codeLabel = probe.httpCode?.toString() ?: "ERR"
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${probe.method} /${probe.path} — ${probe.label}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "$codeLabel • ${probe.latencyMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text(
                        text = probe.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (index < endpoints.lastIndex) {
                    HorizontalDivider(color = SolarBorderSoft)
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    state: UiState<List<NotificationItem>>,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    LaunchedEffect(Unit) { onRefresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(
            title = "الإشعارات",
            onBack = onBack,
            actions = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تحديث", tint = SolarForestGreen)
                }
            },
        )
        when (state) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل الإشعارات...")
            is UiState.Error -> ErrorStateView(state.message, onRetry = onRefresh)
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    EmptyStateView(
                        title = "لا توجد إشعارات حالياً",
                        subtitle = "ستظهر هنا إشعارات الطلبات والمهام والتحديثات الصادرة من النظام.",
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.data, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, SolarBorderSoft),
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SolarSageGreen,
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Filled.Notifications,
                                                contentDescription = null,
                                                tint = SolarForestGreen,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title ?: "إشعار",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.displayBody,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (!item.createdAt.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = item.createdAt,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportScreen(
    state: UiState<SupportTicketResult>,
    onSubmit: (String, String, String) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("medium") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "الدعم والمساعدة", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ServerGapNoticeCard(
                title = "سجل التذاكر غير متاح حالياً",
                message = "تدعم واجهة API الحالية إنشاء التذاكر فقط (POST /support/tickets). عرض سجل التذاكر والردود يتطلب تنفيذ مسار القراءة في PHP.",
            )

            if (state is UiState.Success) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SolarSuccessContainer),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.CheckCircle, null, tint = SolarSuccess, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("تم إرسال تذكرة الدعم بنجاح", style = MaterialTheme.typography.titleMedium, color = SolarSuccess)
                        val number = state.data.ticketNumber ?: state.data.id?.toString()
                        if (!number.isNullOrBlank()) {
                            Text("رقم التذكرة: $number", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                subject = ""
                                message = ""
                                onReset()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SolarForestGreen, contentColor = Color.White),
                        ) { Text("إرسال تذكرة أخرى") }
                    }
                }
            } else {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("عنوان المشكلة *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("تفاصيل المشكلة *") },
                    minLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("support_message_input"),
                )
                Text("درجة الأولوية", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("low" to "منخفضة", "medium" to "متوسطة", "high" to "عالية").forEach { (key, label) ->
                        FilterChip(
                            selected = priority == key,
                            onClick = { priority = key },
                            label = { Text(label) },
                        )
                    }
                }
                if (state is UiState.Error) {
                    Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                SolarPrimaryButton(
                    text = "إرسال تذكرة الدعم",
                    isLoading = state is UiState.Loading,
                    testTag = "support_submit_button",
                    onClick = { onSubmit(subject, message, priority) },
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    user: UserProfile?,
    onRefresh: () -> Unit,
    onOpenServerSettings: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenNotifications: () -> Unit,
    onLogout: () -> Unit,
    onReplayOnboarding: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    extraActions: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = "حسابي",
            onBack = onBack,
            actions = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تحديث البيانات", tint = SolarForestGreen)
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SolarBorderSoft),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.displayName?.ifBlank { "مستخدم SMART SOLAR" } ?: "مستخدم SMART SOLAR",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = SolarFormatters.roleLabel(user?.userType),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusBadge(user?.effectiveStatus)
                    }
                    HorizontalDivider(color = SolarBorderSoft)
                    ProfileInfoRow(Icons.Filled.Email, "البريد الإلكتروني", user?.email ?: "—")
                    ProfileInfoRow(Icons.Filled.Phone, "رقم الهاتف", user?.phone ?: "—")
                    ProfileInfoRow(Icons.Filled.LocationCity, "المدينة", user?.city ?: "—")
                    ProfileInfoRow(Icons.Filled.Person, "العنوان", user?.address ?: "—")
                }
            }

            if (user?.userType.equals("customer", true)) {
                ServerGapNoticeCard(
                    title = "تحديث الصورة وكلمة المرور",
                    message = "مسارات تحديث صورة العميل وتغيير كلمة المرور غير متاحة حالياً في API الخادم.",
                )
            }

            extraActions()

            OutlinedButton(
                onClick = onOpenNotifications,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SolarBorderSoft),
            ) {
                Icon(Icons.Filled.Notifications, null, tint = SolarForestGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("الإشعارات", color = MaterialTheme.colorScheme.onSurface)
            }

            OutlinedButton(
                onClick = onOpenSupport,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SolarBorderSoft),
            ) {
                Icon(Icons.Filled.SupportAgent, null, tint = SolarForestGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("الدعم والمساعدة", color = MaterialTheme.colorScheme.onSurface)
            }

            OutlinedButton(
                onClick = onOpenServerSettings,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_server_settings_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SolarForestGreen.copy(alpha = 0.45f)),
            ) {
                Icon(Icons.Filled.Link, null, tint = SolarForestGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("إعداد رابط الاتصال بالخادم", color = SolarForestGreen, fontWeight = FontWeight.SemiBold)
            }

            if (onReplayOnboarding != null) {
                OutlinedButton(
                    onClick = onReplayOnboarding,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_replay_onboarding_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SolarBorderSoft),
                ) {
                    Text("إعادة عرض الشاشات التعريفية", color = MaterialTheme.colorScheme.onSurface)
                }
            }

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logout_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الخروج", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = SolarForestGreen, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
