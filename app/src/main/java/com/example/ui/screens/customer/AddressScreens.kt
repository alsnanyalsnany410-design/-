package com.example.ui.screens.customer

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.api.AddressItem
import com.example.data.api.CityItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingView
import com.example.ui.components.ServerGapNoticeCard
import com.example.ui.components.SmartSolarTopBar
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.openExternalMaps
import com.example.ui.state.UiState
import com.google.android.gms.location.LocationServices

@Composable
fun AddressesScreen(
    state: UiState<List<AddressItem>>,
    onRefresh: () -> Unit,
    onAddAddress: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { onRefresh() }

    Scaffold(
        topBar = { SmartSolarTopBar(title = "عناويني ومواقعي", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddAddress,
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("add_address_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "إضافة عنوان", tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            ServerGapNoticeCard(
                title = "تعديل وحذف العناوين غير متاح حالياً",
                message = "تدعم API الحالية عرض العناوين وإضافتها فقط (GET / POST /addresses). لا توجد مسارات تعديل أو حذف مثبتة.",
                modifier = Modifier.padding(16.dp),
            )
            when (state) {
                is UiState.Loading, UiState.Idle -> LoadingView("جاري تحميل العناوين...")
                is UiState.Error -> ErrorStateView(state.message, onRetry = onRefresh)
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyStateView(
                            title = "لا توجد عناوين محفوظة",
                            subtitle = "أضف عنواناً مع إحداثيات GPS لتتمكن من إرسال طلبات الشراء والتركيب والصيانة.",
                            actionLabel = "إضافة عنوان جديد",
                            onAction = onAddAddress,
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(state.data, key = { it.id }) { addr ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(addr.label ?: "عنوان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                            if (addr.isDefault == 1) StatusBadge("active", "الافتراضي")
                                        }
                                        Text(addr.formattedAddress, style = MaterialTheme.typography.bodyMedium)
                                        if (addr.latitude != null && addr.longitude != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = "GPS: ${String.format("%.5f, %.5f", addr.latitude, addr.longitude)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                OutlinedButton(
                                                    onClick = { openExternalMaps(context, addr.latitude, addr.longitude, addr.label ?: "موقع") },
                                                ) {
                                                    Icon(Icons.Filled.Map, null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("الخريطة")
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
    }
}

@Composable
fun AddAddressScreen(
    cities: List<CityItem>,
    actionState: UiState<AddressItem>,
    onSave: (String, String, String, String, Double?, Double?, Boolean) -> Unit,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var label by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(cities.firstOrNull()?.displayName ?: "") }
    var district by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var latText by remember { mutableStateOf("") }
    var lngText by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(true) }
    var gpsNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(actionState) {
        if (actionState is UiState.Success) {
            onSaved()
        }
    }

    val fetchCurrentLocation = {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    latText = String.format("%.6f", location.latitude)
                    lngText = String.format("%.6f", location.longitude)
                    gpsNotice = "تم التقاط موقعك الحالي بنجاح."
                } else {
                    gpsNotice = "تعذر الحصول على آخر موقع. تأكد من تفعيل GPS أو أدخل الإحداثيات الحقيقية يدوياً."
                }
            }.addOnFailureListener {
                gpsNotice = "تعذر قراءة موقع GPS حالياً."
            }
        } catch (_: SecurityException) {
            gpsNotice = "صلاحية الموقع غير ممنوحة."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchCurrentLocation()
        else gpsNotice = "تم رفض صلاحية الموقع. يمكنك إدخال الإحداثيات الحقيقية يدوياً."
    }

    val lat = latText.toDoubleOrNull()
    val lng = lngText.toDoubleOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        SmartSolarTopBar(title = "إضافة عنوان جديد", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ServerGapNoticeCard(
                title = "تحديد الموقع الجغرافي",
                message = stringResource(R.string.maps_key_missing_notice),
            )

            OutlinedButton(
                onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        fetchCurrentLocation()
                    } else {
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pick_gps_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.MyLocation, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تحديد موقعي الحالي عبر GPS")
            }

            if (!gpsNotice.isNullOrBlank()) {
                Text(gpsNotice!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    label = { Text("خط العرض (Lat) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("addr_lat_input"),
                )
                OutlinedTextField(
                    value = lngText,
                    onValueChange = { lngText = it },
                    label = { Text("خط الطول (Lng) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("addr_lng_input"),
                )
            }

            if (lat != null && lng != null && !(lat == 0.0 && lng == 0.0)) {
                OutlinedButton(
                    onClick = { openExternalMaps(context, lat, lng, label.ifBlank { "الموقع المحدد" }) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Map, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("معاينة الإحداثيات في الخرائط")
                }
            }

            OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("اسم العنوان (مثل: المنزل / المكتب) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("المدينة / المحافظة *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("المديرية / الحي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("الشارع / أقرب معلم *") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isDefault, onCheckedChange = { isDefault = it })
                Text("تعيين كعنوان افتراضي", style = MaterialTheme.typography.bodyMedium)
            }

            if (actionState is UiState.Error) {
                Text(actionState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            SolarPrimaryButton(
                text = "حفظ العنوان",
                isLoading = actionState is UiState.Loading,
                testTag = "save_address_button",
                onClick = { onSave(label, city, district, street, lat, lng, isDefault) },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
