package com.example.ui.screens.engineer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.api.BalanceItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.EngineerTaskItem
import com.example.data.api.UserProfile
import com.example.ui.components.BalanceCardPerCurrency
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.ImagePickerStrip
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.openExternalMaps
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarInfo
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer

@Composable
fun EngineerDashboardScreen(
    user: UserProfile?,
    availability: String,
    tasksState: UiState<List<EngineerTaskItem>>,
    balancesState: UiState<List<BalanceItem>>,
    currencies: List<CurrencyConfig>,
    actionState: UiState<String>,
    onUpdateAvailability: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenTasks: () -> Unit,
    onRefresh: () -> Unit,
) {
    LaunchedEffect(Unit) { onRefresh() }

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val newCount = tasks.count { it.effectiveStatus in listOf("assigned", "pending") }
    val activeCount = tasks.count { it.effectiveStatus in listOf("accepted", "in_progress") }
    val completedCount = tasks.count { it.effectiveStatus == "completed" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.displayName?.ifBlank { "لوحة المهندس" } ?: "لوحة المهندس",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(user?.specialization ?: "مهندس طاقة شمسية", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (user?.displayRating != null && user.displayRating!! > 0.0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, null, tint = SolarGold, modifier = Modifier.size(16.dp))
                                Text(String.format("%.1f", user.displayRating), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                Row {
                    IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "تحديث") }
                    IconButton(onClick = onOpenNotifications) { Icon(Icons.Filled.Notifications, contentDescription = "الإشعارات") }
                }
            }
        }

        // Availability Selector
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("حالة التوفر الميداني", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        StatusBadge(availability, SolarFormatters.availabilityLabel(availability))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("available", "busy", "unavailable").forEach { statusKey ->
                            FilterChip(
                                selected = availability == statusKey,
                                onClick = { onUpdateAvailability(statusKey) },
                                label = { Text(SolarFormatters.availabilityLabel(statusKey)) },
                            )
                        }
                    }
                    if (actionState is UiState.Error) {
                        Text(actionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("جديدة", newCount.toString(), Icons.Filled.Assignment, SolarGold, Modifier.weight(1f))
                StatCard("جارية", activeCount.toString(), Icons.Filled.PlayArrow, SolarInfo, Modifier.weight(1f))
                StatCard("مكتملة", completedCount.toString(), Icons.Filled.CheckCircle, SolarSuccess, Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("المستحقات والأرصدة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onOpenTasks) { Text("عرض المهام") }
            }
        }

        when (balancesState) {
            is UiState.Loading, UiState.Idle -> item { LoadingView("جاري تحميل المستحقات...") }
            is UiState.Error -> item { ErrorStateView(balancesState.message, onRetry = onRefresh) }
            is UiState.Success -> {
                if (balancesState.data.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "لا توجد مستحقات مسجلة بعد",
                            subtitle = "تُسجَّل المستحقات بعد رفع التقرير الفني وتأكيد العميل.",
                        )
                    }
                } else {
                    items(balancesState.data, key = { it.currencyCode }) { b ->
                        BalanceCardPerCurrency(b, currencies)
                    }
                }
            }
        }
    }
}

@Composable
fun EngineerTasksScreen(
    tasksState: UiState<List<EngineerTaskItem>>,
    onSelectTask: (EngineerTaskItem) -> Unit,
    onRefresh: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf("all") }
    LaunchedEffect(Unit) { onRefresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = "المهام المسندة إليّ",
            actions = { IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "تحديث") } },
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                listOf(
                    "all" to "الكل",
                    "new" to "الجديدة",
                    "active" to "الجارية",
                    "awaiting" to "بانتظار العميل",
                    "completed" to "المكتملة",
                )
            ) { (key, label) ->
                FilterChip(selected = selectedTab == key, onClick = { selectedTab = key }, label = { Text(label) })
            }
        }
        when (tasksState) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل المهام...")
            is UiState.Error -> ErrorStateView(tasksState.message, onRetry = onRefresh)
            is UiState.Success -> {
                val filtered = tasksState.data.filter { task ->
                    when (selectedTab) {
                        "all" -> true
                        "new" -> task.effectiveStatus in listOf("assigned", "pending")
                        "active" -> task.effectiveStatus in listOf("accepted", "in_progress")
                        "awaiting" -> task.effectiveStatus == "awaiting_customer_confirmation"
                        "completed" -> task.effectiveStatus == "completed"
                        else -> true
                    }
                }
                if (filtered.isEmpty()) {
                    EmptyStateView(
                        title = "لا توجد مهام مسندة إليك",
                        subtitle = "عند إسناد طلب تركيب أو صيانة لك من النظام سيظهر هنا.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filtered, key = { it.id }) { task ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectTask(task) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("مهمة #${task.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        StatusBadge(task.effectiveStatus)
                                    }
                                    Text(SolarFormatters.orderTypeLabel(task.effectiveType), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    if (!task.customerName.isNullOrBlank()) {
                                        Text("العميل: ${task.customerName}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (task.fullAddress.isNotBlank()) {
                                        Text("العنوان: ${task.fullAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (!task.createdAt.isNullOrBlank()) {
                                        Text(task.createdAt, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
fun EngineerTaskDetailScreen(
    task: EngineerTaskItem,
    actionState: UiState<String>,
    onAccept: (Long) -> Unit,
    onReject: (Long, String) -> Unit,
    onStart: (EngineerTaskItem) -> Unit,
    onSubmitReport: (EngineerTaskItem, String, List<Uri>, List<Uri>) -> Unit,
    onClearAction: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }
    var reportText by remember { mutableStateOf(task.reportText ?: "") }
    var beforeUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var afterUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var copyFeedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "تفاصيل المهمة #${task.id}", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (actionState is UiState.Success) {
                Surface(color = SolarSuccessContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(actionState.data, color = SolarSuccess, modifier = Modifier.weight(1f))
                        TextButton(onClick = onClearAction) { Text("حسناً") }
                    }
                }
            } else if (actionState is UiState.Error) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(actionState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                        TextButton(onClick = onClearAction) { Text("إغلاق") }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(SolarFormatters.orderTypeLabel(task.effectiveType), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        StatusBadge(task.effectiveStatus)
                    }
                    if (!task.customerName.isNullOrBlank()) Text("العميل: ${task.customerName}")
                    if (!task.customerPhone.isNullOrBlank()) Text("هاتف العميل: ${task.customerPhone}")
                    if (!task.description.isNullOrBlank()) Text("التفاصيل: ${task.description}", style = MaterialTheme.typography.bodyMedium)
                    if (task.fullAddress.isNotBlank()) {
                        Text("العنوان: ${task.fullAddress}", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("address", task.fullAddress))
                                copyFeedback = "تم نسخ العنوان."
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نسخ العنوان")
                        }
                    }
                    if (!copyFeedback.isNullOrBlank()) {
                        Text(copyFeedback!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (task.latitude != null && task.longitude != null) {
                        Text(
                            "الإحداثيات الحقيقية: ${String.format("%.5f, %.5f", task.latitude, task.longitude)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(
                            onClick = { openExternalMaps(context, task.latitude, task.longitude, "مهمة #${task.id}") },
                            modifier = Modifier.fillMaxWidth().testTag("engineer_open_map_button"),
                        ) {
                            Icon(Icons.Filled.Map, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح موقع العميل والاتجاهات")
                        }
                    }
                }
            }

            // Lifecycle actions strictly matching backend flow
            when (task.effectiveStatus) {
                "assigned", "pending" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SolarPrimaryButton(
                            text = "قبول المهمة",
                            isLoading = actionState is UiState.Loading,
                            testTag = "accept_task_button",
                            onClick = { onAccept(task.id) },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = { showRejectDialog = true },
                            modifier = Modifier.weight(1f).height(52.dp).testTag("reject_task_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("رفض المهمة", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                "accepted" -> {
                    SolarPrimaryButton(
                        text = "بدء التنفيذ الميداني",
                        isLoading = actionState is UiState.Loading,
                        testTag = "start_task_button",
                        onClick = { onStart(task) },
                    )
                }
                "in_progress" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.UploadFile, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("رفع التقرير الفني وصور قبل / بعد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "بعد رفع التقرير ستنتقل حالة المهمة إلى (بانتظار تأكيد العميل). لا تُغلق المهمة محلياً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = reportText,
                                onValueChange = { reportText = it },
                                label = { Text("نص التقرير الفني *") },
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth().testTag("report_text_input"),
                            )
                            ImagePickerStrip(
                                label = "صور قبل التنفيذ (حد أقصى 5MB)",
                                selectedUris = beforeUris,
                                maxItems = 3,
                                onAddUris = { beforeUris = (beforeUris + it).take(3) },
                                onRemoveUri = { beforeUris = beforeUris - it },
                            )
                            ImagePickerStrip(
                                label = "صور بعد التنفيذ (حد أقصى 5MB)",
                                selectedUris = afterUris,
                                maxItems = 3,
                                onAddUris = { afterUris = (afterUris + it).take(3) },
                                onRemoveUri = { afterUris = afterUris - it },
                            )
                            SolarPrimaryButton(
                                text = "إرسال التقرير الفني",
                                isLoading = actionState is UiState.Loading,
                                testTag = "submit_report_button",
                                onClick = { onSubmitReport(task, reportText, beforeUris, afterUris) },
                            )
                        }
                    }
                }
                "awaiting_customer_confirmation" -> {
                    ServerGapNoticeCard(
                        title = "تم رفع التقرير الفني",
                        message = "المهمة الآن بانتظار تأكيد العميل للاستلام عبر التطبيق ليقوم الخادم بإغلاقها واحتساب المستحقات.",
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("رفض المهمة #${task.id}") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("سبب الرفض") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onReject(task.id, rejectReason)
                    showRejectDialog = false
                }) { Text("تأكيد الرفض") }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) { Text("إلغاء") }
            },
        )
    }
}
