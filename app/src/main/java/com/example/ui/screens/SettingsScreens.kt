package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.NotificationItem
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
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer

@Composable
fun ServerSettingsScreen(
    currentConfig: ServerConfig,
    connectionStatus: UiState<String>,
    onTestConnection: (ServerConfig) -> Unit,
    onSaveConfig: (ServerConfig) -> Unit,
    onReplayOnboarding: (() -> Unit)? = null,
    onBack: () -> Unit,
) {
    var host by remember(currentConfig) { mutableStateOf(currentConfig.host) }
    var projectPath by remember(currentConfig) { mutableStateOf(currentConfig.projectPath) }
    var apiPath by remember(currentConfig) { mutableStateOf(currentConfig.apiPath) }
    val previewConfig = remember(host, projectPath, apiPath) {
        ServerConfig(host = host, projectPath = projectPath, apiPath = apiPath)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "إعداد الاتصال بالخادم", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "يتصل التطبيق مباشرة بخادم SMART SOLAR PHP ADMIN. يمكنك تغيير عنوان IP أو المسار في أي وقت دون إعادة بناء التطبيق.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                label = { Text("عنوان الخادم (IP أو Domain)") },
                placeholder = { Text("http://10.46.17.35") },
                leadingIcon = { Icon(Icons.Filled.Dns, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("server_host_input"),
            )
            OutlinedTextField(
                value = projectPath,
                onValueChange = { projectPath = it },
                label = { Text("مسار المشروع") },
                placeholder = { Text("/solar-admin") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("server_project_path_input"),
            )
            OutlinedTextField(
                value = apiPath,
                onValueChange = { apiPath = it },
                label = { Text("مسار API") },
                placeholder = { Text("/api/v1/") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("server_api_path_input"),
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "الرابط النهائي (Base URL)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = previewConfig.baseUrl,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "مسار الاختبار: ${previewConfig.baseUrl}app/settings",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when (connectionStatus) {
                is UiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("جاري اختبار الاتصال بالخادم...")
                    }
                }
                is UiState.Success -> {
                    Surface(
                        color = SolarSuccessContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudDone, null, tint = SolarSuccess)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(connectionStatus.data, color = SolarSuccess, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is UiState.Error -> {
                    Surface(
                        color = SolarAlertContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudOff, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(connectionStatus.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                UiState.Idle -> Unit
            }

            OutlinedButton(
                onClick = { onTestConnection(previewConfig) },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("test_connection_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("اختبار الاتصال (GET /app/settings)")
            }

            SolarPrimaryButton(
                text = "حفظ الإعدادات وتطبيقها",
                testTag = "save_server_config_button",
                onClick = { onSaveConfig(previewConfig) },
            )

            if (onReplayOnboarding != null) {
                OutlinedButton(
                    onClick = onReplayOnboarding,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("replay_onboarding_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("إعادة عرض الشاشات التعريفية")
                }
            }

            ServerGapNoticeCard(
                title = "ملاحظة الأمان للشبكة",
                message = "يُسمح بـ HTTP المحلي لأغراض الاختبار على الشبكة الداخلية فقط عبر network_security_config. يُنصح باستخدام HTTPS في بيئة الإنتاج.",
            )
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
                    Icon(Icons.Filled.Refresh, contentDescription = "تحديث")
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
                        subtitle = "ستظهر هنا إشعارات الطلبات والمهام والتحديثات الإدارية.",
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.data, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    Icon(
                                        Icons.Filled.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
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
                message = "تدعم API الحالية إنشاء التذاكر فقط (POST /support/tickets). عرض سجل التذاكر والردود غير منفذ بعد في الخادم.",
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
                        Button(onClick = {
                            subject = ""
                            message = ""
                            onReset()
                        }) { Text("إرسال تذكرة أخرى") }
                    }
                }
            } else {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("عنوان المشكلة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("تفاصيل المشكلة *") },
                    minLines = 4,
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
                    Icon(Icons.Filled.Refresh, contentDescription = "تحديث البيانات")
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
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    HorizontalDivider()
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
            ) {
                Icon(Icons.Filled.Notifications, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("الإشعارات")
            }

            OutlinedButton(
                onClick = onOpenSupport,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.SupportAgent, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("الدعم والمساعدة")
            }

            OutlinedButton(
                onClick = onOpenServerSettings,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_server_settings_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Dns, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("إعداد الاتصال بالخادم (IP)")
            }

            if (onReplayOnboarding != null) {
                OutlinedButton(
                    onClick = onReplayOnboarding,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_replay_onboarding_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("إعادة عرض الشاشات التعريفية")
                }
            }

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logout_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الخروج", color = MaterialTheme.colorScheme.error)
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
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
