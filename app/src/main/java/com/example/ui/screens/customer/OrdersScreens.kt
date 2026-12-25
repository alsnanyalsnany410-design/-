package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.AddressItem
import com.example.data.api.CurrencyConfig
import com.example.data.api.OrderSummary
import com.example.data.api.SolarDesignResult
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.openExternalMaps
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarSuccess
import com.example.ui.theme.SolarSuccessContainer

@Composable
fun CustomerOrdersScreen(
    ordersState: UiState<List<OrderSummary>>,
    actionState: UiState<String>,
    reviewState: UiState<String>,
    currencies: List<CurrencyConfig>,
    onRefresh: () -> Unit,
    onRequestDeletion: (Long, String) -> Unit,
    onConfirmReceived: (Long) -> Unit,
    onSubmitReview: (Long, String, Long, Int, String) -> Unit,
    onClearAction: () -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("all") }
    var deleteTargetOrder by remember { mutableStateOf<OrderSummary?>(null) }
    var deleteReason by remember { mutableStateOf("") }
    var reviewOrder by remember { mutableStateOf<OrderSummary?>(null) }

    LaunchedEffect(Unit) { onRefresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(
            title = "طلباتي",
            actions = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تحديث")
                }
            },
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val tabs = listOf(
                "all" to "الكل",
                "product" to "الشراء",
                "installation" to "التركيب",
                "maintenance" to "الصيانة",
                "cancelled" to "الملغاة",
                "completed" to "المكتملة",
            )
            items(tabs) { (key, label) ->
                FilterChip(
                    selected = selectedTab == key,
                    onClick = { selectedTab = key },
                    label = { Text(label) },
                )
            }
        }

        if (actionState is UiState.Success) {
            Surface(
                color = SolarSuccessContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(actionState.data, color = SolarSuccess, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearAction) { Text("حسناً") }
                }
            }
        } else if (actionState is UiState.Error) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(actionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearAction) { Text("إغلاق") }
                }
            }
        }

        when (ordersState) {
            is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل الطلبات...")
            is UiState.Error -> ErrorStateView(ordersState.message, onRetry = onRefresh)
            is UiState.Success -> {
                val filtered = ordersState.data.filter { order ->
                    when (selectedTab) {
                        "all" -> true
                        "product" -> order.orderType.equals("product", true)
                        "installation" -> order.orderType.equals("installation", true)
                        "maintenance" -> order.orderType.equals("maintenance", true)
                        "cancelled" -> order.status.equals("cancelled", true) || order.status.equals("canceled", true)
                        "completed" -> order.status.equals("completed", true)
                        else -> true
                    }
                }
                if (filtered.isEmpty()) {
                    EmptyStateView(
                        title = "لا توجد طلبات حالياً",
                        subtitle = "طلبات الشراء والتركيب والصيانة ستظهر هنا.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filtered, key = { it.id }) { order ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("طلب ${order.displayNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        StatusBadge(order.status)
                                    }
                                    Text(SolarFormatters.orderTypeLabel(order.orderType), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "القيمة: ${SolarFormatters.formatAmount(order.displayTotal, order.currencyCode, currencies)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (!order.description.isNullOrBlank()) {
                                        Text(order.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    val addr = order.addressText ?: listOfNotNull(order.city, order.streetAddress).joinToString(" - ")
                                    if (addr.isNotBlank()) {
                                        Text("العنوان: $addr", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (!order.engineerName.isNullOrBlank()) {
                                        Text("المهندس المسؤول: ${order.engineerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    if (!order.createdAt.isNullOrBlank()) {
                                        Text(order.createdAt, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    // Action buttons strictly gated by backend state
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (order.canConfirm) {
                                            Button(
                                                onClick = { onConfirmReceived(order.id) },
                                                modifier = Modifier.weight(1f).testTag("confirm_order_${order.id}"),
                                            ) {
                                                Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تأكيد الاستلام")
                                            }
                                        }
                                        if (!order.status.equals("completed", true) && !order.status.equals("cancelled", true)) {
                                            OutlinedButton(
                                                onClick = {
                                                    deleteTargetOrder = order
                                                    deleteReason = ""
                                                },
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Icon(Icons.Filled.DeleteOutline, null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("طلب حذف")
                                            }
                                        }
                                        if (order.status.equals("completed", true)) {
                                            OutlinedButton(
                                                onClick = { reviewOrder = order },
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Icon(Icons.Filled.Star, null, tint = SolarGold, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("إضافة تقييم")
                                            }
                                        }
                                        if (order.latitude != null && order.longitude != null) {
                                            IconButton(onClick = { openExternalMaps(context, order.latitude, order.longitude, order.displayNumber) }) {
                                                Icon(Icons.Filled.Map, contentDescription = "عرض الموقع على الخريطة")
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

    // Request Deletion Dialog (POST /orders/request-deletion)
    deleteTargetOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { deleteTargetOrder = null },
            title = { Text("طلب حذف / إلغاء ${order.displayNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "سيتم إرسال طلب الحذف لمراجعة مدير النظام دون حذف الطلب محلياً من التطبيق.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = deleteReason,
                        onValueChange = { deleteReason = it },
                        label = { Text("سبب طلب الحذف *") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRequestDeletion(order.id, deleteReason)
                    deleteTargetOrder = null
                }) { Text("إرسال الطلب") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetOrder = null }) { Text("إلغاء") }
            },
        )
    }

    // Review Dialog (POST /reviews)
    reviewOrder?.let { order ->
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        val targetType = if (order.orderType.equals("product", true)) "product" else "engineer"
        val targetId = if (targetType == "engineer") (order.engineerId ?: order.id) else (order.items.firstOrNull()?.productId ?: order.id)
        AlertDialog(
            onDismissRequest = { reviewOrder = null },
            title = { Text("تقييم الطلب ${order.displayNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Filled.Star else Icons.Filled.StarOutline,
                                    contentDescription = "$star نجوم",
                                    tint = SolarGold,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("تعليقك (اختياري)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (reviewState is UiState.Error) {
                        Text(reviewState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReview(order.id, targetType, targetId, rating, comment)
                    reviewOrder = null
                }) { Text("إرسال التقييم") }
            },
            dismissButton = {
                TextButton(onClick = { reviewOrder = null }) { Text("إغلاق") }
            },
        )
    }
}

@Composable
fun ServiceOrderScreen(
    orderType: String, // "installation" or "maintenance"
    preselectedDesignId: Long?,
    savedDesigns: List<SolarDesignResult>,
    addressesState: UiState<List<AddressItem>>,
    currencies: List<CurrencyConfig>,
    actionState: UiState<String>,
    onSubmit: (String, Long, String, Long?, String, Double) -> Unit,
    onOpenAddresses: () -> Unit,
    onBack: () -> Unit,
) {
    val isInstallation = orderType == "installation"
    var description by remember { mutableStateOf("") }
    var agreedFee by remember { mutableStateOf("0") }
    var selectedCurrency by remember { mutableStateOf(currencies.firstOrNull()?.code?.uppercase() ?: "YER") }
    var selectedAddressId by remember { mutableStateOf<Long?>(null) }
    var selectedDesignId by remember { mutableStateOf(preselectedDesignId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(
            title = if (isInstallation) "طلب تركيب منظومة شمسية" else "طلب صيانة منظومة",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ServerGapNoticeCard(
                title = "ملاحظة المرفقات",
                message = "مسار POST /orders الحالي لا يثبت دعم رفع صور العميل مع طلبات التركيب أو الصيانة. يمكنك وصف المشكلة أو المنظومة بوضوح هنا.",
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(if (isInstallation) "وصف طلب التركيب وملاحظاتك *" else "وصف العطل والمنظومة *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("service_description_input"),
            )

            if (savedDesigns.isNotEmpty() || preselectedDesignId != null) {
                Text("ربط بتصميم شمسي (الجلسة الحالية)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedDesignId == null,
                            onClick = { selectedDesignId = null },
                            label = { Text("بدون تصميم") },
                        )
                    }
                    items(savedDesigns) { d ->
                        val id = d.id ?: return@items
                        FilterChip(
                            selected = selectedDesignId == id,
                            onClick = { selectedDesignId = id },
                            label = { Text(d.title ?: "تصميم #$id") },
                        )
                    }
                }
            }

            Text("العملة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                currencies.forEach { c ->
                    FilterChip(
                        selected = selectedCurrency == c.code.uppercase(),
                        onClick = { selectedCurrency = c.code.uppercase() },
                        label = { Text(c.code.uppercase()) },
                    )
                }
            }

            OutlinedTextField(
                value = agreedFee,
                onValueChange = { agreedFee = it },
                label = { Text("الأجر المتفق عليه (اختياري، 0 للتحديد لاحقاً)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("موقع التنفيذ *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onOpenAddresses) { Text("إضافة / إدارة") }
                    }
                    when (addressesState) {
                        is UiState.Success -> {
                            if (addressesState.data.isEmpty()) {
                                Text("أضف عنواناً مع إحداثيات GPS أولاً.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            } else {
                                val effectiveId = selectedAddressId ?: addressesState.data.first().id
                                addressesState.data.forEach { addr ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = effectiveId == addr.id, onClick = { selectedAddressId = addr.id })
                                        Column {
                                            Text(addr.label ?: "عنوان", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text(addr.formattedAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                        is UiState.Loading -> LoadingView("جاري تحميل العناوين...")
                        is UiState.Error -> Text(addressesState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        UiState.Idle -> Unit
                    }
                }
            }

            if (actionState is UiState.Error) {
                Text(actionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (actionState is UiState.Success) {
                Surface(color = SolarSuccessContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(actionState.data, color = SolarSuccess, modifier = Modifier.padding(12.dp))
                }
            }

            val addrId = selectedAddressId ?: (addressesState as? UiState.Success)?.data?.firstOrNull()?.id
            SolarPrimaryButton(
                text = if (isInstallation) "إرسال طلب التركيب" else "إرسال طلب الصيانة",
                enabled = addrId != null,
                isLoading = actionState is UiState.Loading,
                testTag = "submit_service_order_button",
                onClick = {
                    if (addrId != null) {
                        onSubmit(orderType, addrId, description, selectedDesignId, selectedCurrency, agreedFee.toDoubleOrNull() ?: 0.0)
                    }
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
