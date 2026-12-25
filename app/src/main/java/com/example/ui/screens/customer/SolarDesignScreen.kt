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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.api.CurrencyConfig
import com.example.data.api.SolarDesignResult
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.components.StatCard
import com.example.ui.state.ApplianceLoadItem
import com.example.ui.state.SolarFormatters
import com.example.ui.state.UiState
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarNavy

@Composable
fun SolarDesignScreen(
    appliances: List<ApplianceLoadItem>,
    currencies: List<CurrencyConfig>,
    resultState: UiState<SolarDesignResult>,
    onAddAppliance: (String, Double, Int, Double) -> Unit,
    onRemoveAppliance: (Long) -> Unit,
    onSubmitDesign: (String, String, Double?) -> Unit,
    onRequestInstallation: (Long?) -> Unit,
) {
    var designTitle by remember { mutableStateOf("تصميم منزلي") }
    var selectedCurrency by remember { mutableStateOf(currencies.firstOrNull()?.code?.uppercase() ?: "YER") }
    var appName by remember { mutableStateOf("") }
    var appWatts by remember { mutableStateOf("") }
    var appQty by remember { mutableStateOf("1") }
    var appHours by remember { mutableStateOf("6") }

    val totalWatts = remember(appliances) { appliances.sumOf { it.totalWatts } }
    val totalDailyKwh = remember(appliances) { appliances.sumOf { it.dailyWh } / 1000.0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SmartSolarTopBar(title = "تصميم وحساب المنظومة", subtitle = "احسب احتياجك من الطاقة والألواح والبطاريات")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live load summary
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        title = "إجمالي الأحمال",
                        value = "${totalWatts.toInt()} W",
                        icon = Icons.Filled.ElectricBolt,
                        accentColor = SolarGold,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        title = "الاستهلاك اليومي",
                        value = String.format("%.2f kWh", totalDailyKwh),
                        icon = Icons.Filled.SolarPower,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تقديرات مشتقة للعرض: أسبوعياً ${String.format("%.2f", totalDailyKwh * 7)} kWh | شهرياً ${String.format("%.2f", totalDailyKwh * 30)} kWh (ليست حساباً مستقلاً من الخادم).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Preset chips
            item {
                Text("إضافة جهاز سريع:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SolarFormatters.presetAppliances) { (name, watts, hours) ->
                        AssistChip(
                            onClick = { onAddAppliance(name, watts, 1, hours) },
                            label = { Text("$name (${watts.toInt()}W)") },
                            leadingIcon = { Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp)) },
                        )
                    }
                }
            }

            // Custom Appliance form
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("إضافة جهاز مخصص", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = appName,
                            onValueChange = { appName = it },
                            label = { Text("اسم الجهاز") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = appWatts,
                                onValueChange = { appWatts = it },
                                label = { Text("القدرة (W)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = appQty,
                                onValueChange = { appQty = it },
                                label = { Text("العدد") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.7f),
                            )
                            OutlinedTextField(
                                value = appHours,
                                onValueChange = { appHours = it },
                                label = { Text("ساعات/يوم") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val w = appWatts.toDoubleOrNull() ?: return@OutlinedButton
                                val q = appQty.toIntOrNull() ?: 1
                                val h = appHours.toDoubleOrNull() ?: 1.0
                                if (appName.isNotBlank()) {
                                    onAddAppliance(appName, w, q, h)
                                    appName = ""
                                    appWatts = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إضافة الجهاز للقائمة")
                        }
                    }
                }
            }

            // Added appliances list
            if (appliances.isNotEmpty()) {
                item {
                    Text("الأجهزة المضافة (${appliances.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(appliances, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${item.watts.toInt()}W × ${item.quantity} × ${item.dailyHours} ساعة = ${String.format("%.2f", item.dailyWh / 1000.0)} kWh/يوم",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onRemoveAppliance(item.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "حذف الجهاز", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            // Submit Form
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = designTitle,
                            onValueChange = { designTitle = it },
                            label = { Text("عنوان التصميم") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("solar_design_title_input"),
                        )
                        Text("العملة المفضلة للتكلفة", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            currencies.forEach { c ->
                                FilterChip(
                                    selected = selectedCurrency == c.code.uppercase(),
                                    onClick = { selectedCurrency = c.code.uppercase() },
                                    label = { Text(c.code.uppercase()) },
                                )
                            }
                        }
                        if (resultState is UiState.Error) {
                            Text(resultState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        SolarPrimaryButton(
                            text = "إرسال التصميم وحساب المنظومة من الخادم",
                            isLoading = resultState is UiState.Loading,
                            testTag = "submit_solar_design_button",
                            onClick = { onSubmitDesign(designTitle, selectedCurrency, null) },
                        )
                    }
                }
            }

            // Server Result Card
            if (resultState is UiState.Success) {
                val res = resultState.data
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SolarEmeraldContainer.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, SolarEmeraldDark.copy(alpha = 0.25f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "نتيجة حساب الخادم (${res.title ?: designTitle})",
                                style = MaterialTheme.typography.titleMedium,
                                color = SolarEmeraldDark,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "الافتراضات الحالية في PHP: ألواح 550W وبطاريات 48V. يُرجى مراجعة مهندس مختص قبل التنفيذ النهائي.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolarNavy,
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ResultBox("عدد الألواح (550W)", "${res.panelCount ?: 0} لوح", Modifier.weight(1f))
                                ResultBox("سعة البطارية (48V)", "${res.batteryCapacityAh ?: 0.0} Ah", Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ResultBox("قدرة العاكس", "${res.inverterKva ?: 0.0} kVA", Modifier.weight(1f))
                                ResultBox("الاستهلاك اليومي", "${res.dailyConsumptionKwh ?: 0.0} kWh", Modifier.weight(1f))
                            }
                            res.dailyConsumptionKwh?.let { d ->
                                Text(
                                    text = "تقدير مشتق (×7 / ×30): أسبوعياً ${String.format("%.2f", d * 7)} kWh | شهرياً ${String.format("%.2f", d * 30)} kWh",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarNavy,
                                )
                            }
                            Button(
                                onClick = { onRequestInstallation(res.id) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) {
                                Icon(Icons.Filled.BatteryChargingFull, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("طلب تركيب لهذا التصميم")
                            }
                        }
                    }
                }
            }

            // Accessories gap notice
            item {
                ServerGapNoticeCard(
                    title = "الملحقات والحساب الهندسي المتقدم",
                    message = "الإضافات المطلوبة (منظم الشحن، القواطع، الأسلاك، وسائل الحماية) واختيار أحجام ألواح/بطاريات متعددة تحتاج إلى تطوير محرك الحسابات في PHP. لا يعرض التطبيق قياسات غير صادرة من الخادم.",
                )
            }
        }
    }
}

@Composable
private fun ResultBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SolarNavy)
        }
    }
}
