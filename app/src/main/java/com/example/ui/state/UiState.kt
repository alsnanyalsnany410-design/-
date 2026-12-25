package com.example.ui.state

import com.example.data.api.CurrencyConfig
import com.example.data.api.ProductItem
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<out T>(
        val data: T,
        val isFromCache: Boolean = false,
        val cacheNotice: String? = null,
    ) : UiState<T>
    data class Error(
        val message: String,
        val isUnauthorized: Boolean = false,
        val technicalDetails: String? = null,
    ) : UiState<Nothing>
}

data class CartItem(
    val product: ProductItem,
    val quantity: Int,
) {
    val subtotal: Double get() = product.price * quantity
}

data class ApplianceLoadItem(
    val id: Long,
    val name: String,
    val watts: Double,
    val quantity: Int,
    val dailyHours: Double,
) {
    val totalWatts: Double get() = watts * quantity
    val dailyWh: Double get() = watts * quantity * dailyHours
}

object SolarFormatters {
    fun formatAmount(amount: Double, currencyCode: String, currencies: List<CurrencyConfig> = CurrencyConfig.DEFAULT_LIST): String {
        val cfg = currencies.firstOrNull { it.code.equals(currencyCode, ignoreCase = true) }
        val decimals = (cfg?.decimalPlaces ?: if (currencyCode.equals("YER", true)) 0 else 2).coerceIn(0, 2)
        val pattern = if (decimals == 0) "#,##0" else "#,##0." + "0".repeat(decimals)
        val symbols = DecimalFormatSymbols(Locale.US)
        val formatted = DecimalFormat(pattern, symbols).format(amount)
        val symbol = cfg?.symbol?.takeIf { it.isNotBlank() } ?: currencyCode.uppercase()
        return "$formatted $symbol"
    }

    fun currencyLabel(code: String, currencies: List<CurrencyConfig> = CurrencyConfig.DEFAULT_LIST): String {
        val cfg = currencies.firstOrNull { it.code.equals(code, ignoreCase = true) }
        return when {
            cfg?.nameAr != null -> "${cfg.nameAr} (${cfg.code.uppercase()})"
            code.equals("YER", true) -> "الريال اليمني (YER)"
            code.equals("SAR", true) -> "الريال السعودي (SAR)"
            code.equals("USD", true) -> "الدولار الأمريكي (USD)"
            else -> code.uppercase()
        }
    }

    fun orderTypeLabel(type: String?): String = when (type?.lowercase()) {
        "product" -> "طلب شراء منتجات"
        "installation" -> "طلب تركيب منظومة"
        "maintenance" -> "طلب صيانة"
        else -> "طلب"
    }

    fun statusLabel(status: String?): String = when (status?.lowercase()) {
        "pending" -> "قيد الانتظار"
        "confirmed" -> "تم التأكيد"
        "processing" -> "قيد التجهيز"
        "shipped" -> "تم الشحن"
        "delivered" -> "تم التسليم"
        "awaiting_assignment" -> "بانتظار إسناد مهندس"
        "assigned" -> "تم الإسناد"
        "accepted" -> "مقبول من المهندس"
        "rejected" -> "مرفوض من المهندس"
        "in_progress" -> "قيد التنفيذ"
        "awaiting_customer_confirmation" -> "بانتظار تأكيد العميل"
        "completed" -> "مكتمل"
        "cancelled", "canceled" -> "ملغي"
        "active", "approved", "verified" -> "معتمد ونشط"
        "suspended", "banned" -> "موقوف"
        else -> status ?: "غير محدد"
    }

    fun availabilityLabel(value: String?): String = when (value?.lowercase()) {
        "available" -> "متاح"
        "busy" -> "مشغول"
        "unavailable" -> "غير متوفر"
        else -> "غير محدد"
    }

    fun roleLabel(role: String?): String = when (role?.lowercase()) {
        "customer" -> "عميل"
        "seller" -> "بائع / متجر"
        "engineer" -> "مهندس طاقة شمسية"
        else -> "مستخدم"
    }

    val presetAppliances = listOf(
        Triple("ثلاجة", 150.0, 24.0),
        Triple("تلفاز LED", 80.0, 6.0),
        Triple("إضاءة LED", 15.0, 8.0),
        Triple("مروحة", 60.0, 10.0),
        Triple("غسالة ملابس", 500.0, 2.0),
        Triple("مضخة مياه", 750.0, 1.5),
        Triple("كمبيوتر / لابتوب", 100.0, 6.0),
        Triple("مكيف هواء", 1500.0, 6.0),
    )

    // Fallback city list shown explicitly with offline notice only when GET /meta/yemen-cities fails
    val fallbackYemenCities = listOf(
        "صنعاء", "عدن", "تعز", "الحديدة", "إب", "المكلا", "ذمار", "عمران",
        "صعدة", "حجة", "البيضاء", "مأرب", "شبوة", "الضالع", "لحج", "أبين", "المهرة", "سقطرى",
    )

    val fallbackYemenCityItems = listOf(
        com.example.data.api.CityItem(cityName = "صنعاء", governorate = "أمانة العاصمة"),
        com.example.data.api.CityItem(cityName = "عدن", governorate = "عدن"),
        com.example.data.api.CityItem(cityName = "تعز", governorate = "تعز"),
        com.example.data.api.CityItem(cityName = "الحديدة", governorate = "الحديدة"),
        com.example.data.api.CityItem(cityName = "إب", governorate = "إب"),
        com.example.data.api.CityItem(cityName = "المكلا", governorate = "حضرموت"),
        com.example.data.api.CityItem(cityName = "ذمار", governorate = "ذمار"),
        com.example.data.api.CityItem(cityName = "عمران", governorate = "عمران"),
        com.example.data.api.CityItem(cityName = "صعدة", governorate = "صعدة"),
        com.example.data.api.CityItem(cityName = "حجة", governorate = "حجة"),
        com.example.data.api.CityItem(cityName = "البيضاء", governorate = "البيضاء"),
        com.example.data.api.CityItem(cityName = "مأرب", governorate = "مأرب"),
        com.example.data.api.CityItem(cityName = "شبوة", governorate = "شبوة"),
        com.example.data.api.CityItem(cityName = "الضالع", governorate = "الضالع"),
        com.example.data.api.CityItem(cityName = "لحج", governorate = "لحج"),
        com.example.data.api.CityItem(cityName = "أبين", governorate = "أبين"),
        com.example.data.api.CityItem(cityName = "الغيدة", governorate = "المهرة"),
        com.example.data.api.CityItem(cityName = "حديبو", governorate = "سقطرى"),
    )
}
