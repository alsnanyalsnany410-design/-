package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Standard envelope returned by SMART SOLAR PHP API v1.
 * Tolerates both wrapped (`data` object) and flat payloads where applicable.
 */
@JsonClass(generateAdapter = true)
data class ApiEnvelope<T>(
    @Json(name = "ok") val ok: Boolean? = null,
    @Json(name = "success") val success: Boolean? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "message_ar") val messageAr: String? = null,
    @Json(name = "error") val error: String? = null,
    @Json(name = "data") val data: T? = null,
) {
    val isRequestSuccessful: Boolean
        get() = ok != false && success != false

    fun displayMessage(): String? = messageAr?.takeIf { it.isNotBlank() }
        ?: message?.takeIf { it.isNotBlank() }
        ?: error?.takeIf { it.isNotBlank() }
}

// ==========================================
// 1. App Settings & Branding (/app/settings)
// ==========================================
@JsonClass(generateAdapter = true)
data class AppSettingsData(
    @Json(name = "platform") val platform: PlatformSettings? = null,
    @Json(name = "theme") val theme: ThemeSettings? = null,
    @Json(name = "assets") val assets: List<AssetItem> = emptyList(),
    @Json(name = "backgrounds") val backgrounds: List<BackgroundItem> = emptyList(),
    @Json(name = "currencies") val currencies: List<CurrencyConfig> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PlatformSettings(
    @Json(name = "name_ar") val nameAr: String? = null,
    @Json(name = "name_en") val nameEn: String? = null,
    @Json(name = "short_name") val shortName: String? = null,
    @Json(name = "description_ar") val descriptionAr: String? = null,
    @Json(name = "settings_version") val settingsVersion: String? = null,
)

@JsonClass(generateAdapter = true)
data class ThemeSettings(
    @Json(name = "primary_color") val primaryColor: String? = null,
    @Json(name = "secondary_color") val secondaryColor: String? = null,
    @Json(name = "button_color") val buttonColor: String? = null,
    @Json(name = "background_color") val backgroundColor: String? = null,
    @Json(name = "text_color") val textColor: String? = null,
    @Json(name = "card_color") val cardColor: String? = null,
    @Json(name = "alert_color") val alertColor: String? = null,
)

@JsonClass(generateAdapter = true)
data class AssetItem(
    @Json(name = "asset_key") val assetKey: String? = null,
    @Json(name = "file_path") val filePath: String? = null,
    @Json(name = "label_ar") val labelAr: String? = null,
)

@JsonClass(generateAdapter = true)
data class BackgroundItem(
    @Json(name = "screen_key") val screenKey: String? = null,
    @Json(name = "image_path") val imagePath: String? = null,
    @Json(name = "overlay_opacity") val overlayOpacity: Double? = null,
    @Json(name = "position_css") val positionCss: String? = null,
    @Json(name = "fit_mode") val fitMode: String? = null,
)

@JsonClass(generateAdapter = true)
data class CurrencyConfig(
    @Json(name = "code") val code: String = "YER",
    @Json(name = "name_ar") val nameAr: String? = null,
    @Json(name = "symbol") val symbol: String? = null,
    @Json(name = "decimal_places") val decimalPlaces: Int? = 2,
    @Json(name = "is_default") val isDefault: Int? = 0,
) {
    val isSupported: Boolean get() = code.uppercase() in SUPPORTED_CURRENCIES
    companion object {
        val SUPPORTED_CURRENCIES = listOf("YER", "SAR", "USD")
        val DEFAULT_LIST = listOf(
            CurrencyConfig("YER", "الريال اليمني", "ر.ي", 0, 1),
            CurrencyConfig("SAR", "الريال السعودي", "ر.س", 2, 0),
            CurrencyConfig("USD", "الدولار الأمريكي", "$", 2, 0),
        )
    }
}

// ==========================================
// 2. Meta (/meta/yemen-cities)
// ==========================================
@JsonClass(generateAdapter = true)
data class YemenCitiesData(
    @Json(name = "cities") val cities: List<CityItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CityItem(
    @Json(name = "city_name") val cityName: String? = null,
    @Json(name = "governorate") val governorate: String? = null,
) {
    val displayName: String
        get() = cityName?.trim()?.takeIf { it.isNotBlank() }
            ?: governorate?.trim()?.takeIf { it.isNotBlank() }
            ?: ""

    val governorateDisplay: String
        get() = governorate?.trim().orEmpty()

    val fullLabel: String
        get() {
            val city = cityName?.trim().orEmpty()
            val gov = governorate?.trim().orEmpty()
            return when {
                city.isNotEmpty() && gov.isNotEmpty() && city != gov -> "$city — $gov"
                city.isNotEmpty() -> city
                else -> gov
            }
        }
}

// ==========================================
// 3. Auth & Profile
// ==========================================
@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "device_name") val deviceName: String,
)

@JsonClass(generateAdapter = true)
data class RegisterCustomerRequest(
    @Json(name = "full_name") val fullName: String,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String,
    @Json(name = "password") val password: String,
    @Json(name = "city") val city: String,
    @Json(name = "address") val address: String,
    @Json(name = "device_name") val deviceName: String,
)

@JsonClass(generateAdapter = true)
data class AuthData(
    @Json(name = "token") val token: String? = null,
    @Json(name = "user") val user: UserProfile? = null,
    @Json(name = "message") val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "email") val email: String? = null,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "user_type") val userType: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "approval_status") val approvalStatus: String? = null,
    @Json(name = "is_approved") val isApproved: Int? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "address") val address: String? = null,
    @Json(name = "avatar") val avatar: String? = null,
    @Json(name = "photo") val photo: String? = null,
    @Json(name = "rating") val rating: Double? = null,
    @Json(name = "avg_rating") val avgRating: Double? = null,
    @Json(name = "profile_completed") val profileCompleted: Int? = null,
    // Seller fields
    @Json(name = "shop_name") val shopName: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "shop_specs") val shopSpecs: String? = null,
    @Json(name = "logo") val logo: String? = null,
    @Json(name = "shop_logo") val shopLogo: String? = null,
    @Json(name = "shop_photo") val shopPhoto: String? = null,
    // Engineer fields
    @Json(name = "specialization") val specialization: String? = null,
    @Json(name = "qualifications") val qualifications: String? = null,
    @Json(name = "experience_text") val experienceText: String? = null,
    @Json(name = "previous_work_text") val previousWorkText: String? = null,
    @Json(name = "experience_years") val experienceYears: Int? = null,
    @Json(name = "availability") val availability: String? = null,
    @Json(name = "engineer_photo") val engineerPhoto: String? = null,
) {
    val displayName: String get() = fullName ?: name ?: ""
    val displayPhoto: String? get() = avatar ?: photo ?: engineerPhoto ?: shopLogo ?: logo ?: shopPhoto
    val displayRating: Double? get() = rating ?: avgRating
    val effectiveStatus: String get() = (approvalStatus ?: status ?: "pending").lowercase()
    val isAccountActive: Boolean
        get() = when {
            userType.equals("customer", ignoreCase = true) ->
                effectiveStatus !in listOf("suspended", "banned", "rejected", "disabled")
            isApproved == 1 -> true
            else -> effectiveStatus in listOf("active", "approved", "verified")
        }
}

// ==========================================
// 4. Categories & Products
// ==========================================
@JsonClass(generateAdapter = true)
data class CategoryItem(
    @Json(name = "id") val id: Long = 0,
    @Json(name = "name_ar") val nameAr: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "icon") val icon: String? = null,
    @Json(name = "image") val image: String? = null,
) {
    val displayName: String get() = nameAr ?: name ?: "تصنيف"
}

@JsonClass(generateAdapter = true)
data class ProductItem(
    @Json(name = "id") val id: Long = 0,
    @Json(name = "sku") val sku: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "name_ar") val nameAr: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "price") val price: Double = 0.0,
    @Json(name = "currency_code") val currencyCode: String = "YER",
    @Json(name = "stock_qty") val stockQty: Int = 0,
    @Json(name = "warranty_years") val warrantyYears: Int? = null,
    @Json(name = "category_id") val categoryId: Long? = null,
    @Json(name = "category_name") val categoryName: String? = null,
    @Json(name = "seller_id") val sellerId: Long? = null,
    @Json(name = "shop_name") val shopName: String? = null,
    @Json(name = "seller_name") val sellerName: String? = null,
    @Json(name = "shop_description") val shopDescription: String? = null,
    @Json(name = "seller_description") val sellerDescription: String? = null,
    @Json(name = "shop_logo") val shopLogo: String? = null,
    @Json(name = "seller_logo") val sellerLogo: String? = null,
    @Json(name = "shop_photo") val shopPhoto: String? = null,
    @Json(name = "seller_photo") val sellerPhoto: String? = null,
    @Json(name = "seller_city") val sellerCity: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "seller_address") val sellerAddress: String? = null,
    @Json(name = "address") val address: String? = null,
    @Json(name = "seller_status") val sellerStatus: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "is_active") val isActive: Int? = null,
    @Json(name = "is_published") val isPublished: Int? = null,
    @Json(name = "rating") val rating: Double? = null,
    @Json(name = "avg_rating") val avgRating: Double? = null,
    @Json(name = "reviews_count") val reviewsCount: Int? = null,
    @Json(name = "image") val image: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "images") val images: List<String> = emptyList(),
) {
    val displayName: String get() = nameAr ?: name ?: "منتج شمسي"
    val displayStore: String get() = shopName?.takeIf { it.isNotBlank() } ?: sellerName?.takeIf { it.isNotBlank() } ?: "متجر معتمد"
    val displaySellerName: String? get() = sellerName?.takeIf { it.isNotBlank() }
    val displayShopDescription: String? get() = shopDescription?.takeIf { it.isNotBlank() } ?: sellerDescription?.takeIf { it.isNotBlank() }
    val displayShopLogo: String? get() = shopLogo?.takeIf { it.isNotBlank() } ?: sellerLogo?.takeIf { it.isNotBlank() }
    val displayShopPhoto: String? get() = shopPhoto?.takeIf { it.isNotBlank() } ?: sellerPhoto?.takeIf { it.isNotBlank() }
    val displayCity: String? get() = sellerCity?.takeIf { it.isNotBlank() } ?: city?.takeIf { it.isNotBlank() }
    val displayAddress: String? get() = sellerAddress?.takeIf { it.isNotBlank() } ?: address?.takeIf { it.isNotBlank() }
    val displayRating: Double? get() = rating ?: avgRating
    val primaryImage: String? get() = image ?: imageUrl ?: images.firstOrNull()

    /**
     * Unique stable key identifying the seller/store for strict product isolation.
     */
    val storeKey: String get() = if (sellerId != null && sellerId > 0) "seller_$sellerId" else "name_${displayStore.trim().lowercase()}"

    /**
     * Respects server-provided visibility/status flags if returned by PHP.
     * Hidden, inactive, draft, rejected, or unpublished items are never shown to guests.
     */
    val isPubliclyAvailable: Boolean
        get() {
            if (isActive == 0) return false
            if (isPublished == 0) return false
            val st = status?.trim()?.lowercase()
            if (st in listOf("draft", "hidden", "inactive", "archived", "deleted", "rejected", "pending", "unpublished")) {
                return false
            }
            val sst = sellerStatus?.trim()?.lowercase()
            if (sst in listOf("pending", "rejected", "suspended", "banned", "inactive", "disabled")) {
                return false
            }
            return true
        }
}

/**
 * Approved active seller/store summary constructed strictly from real server product records
 * (until dedicated GET /stores and GET /stores/{id} endpoints are implemented in PHP).
 */
data class StoreSummary(
    val storeKey: String,
    val sellerId: Long?,
    val shopName: String,
    val sellerName: String?,
    val description: String?,
    val logoUrl: String?,
    val coverPhotoUrl: String?,
    val city: String?,
    val address: String?,
    val products: List<ProductItem>,
) {
    val productCount: Int get() = products.size

    companion object {
        fun fromProducts(products: List<ProductItem>): List<StoreSummary> {
            val publicProducts = products.filter { it.isPubliclyAvailable }
            return publicProducts
                .groupBy { it.storeKey }
                .map { (key, sellerProducts) ->
                    val first = sellerProducts.first()
                    StoreSummary(
                        storeKey = key,
                        sellerId = sellerProducts.firstNotNullOfOrNull { it.sellerId },
                        shopName = first.displayStore,
                        sellerName = sellerProducts.firstNotNullOfOrNull { it.displaySellerName },
                        description = sellerProducts.firstNotNullOfOrNull { it.displayShopDescription },
                        logoUrl = sellerProducts.firstNotNullOfOrNull { it.displayShopLogo },
                        coverPhotoUrl = sellerProducts.firstNotNullOfOrNull { it.displayShopPhoto },
                        city = sellerProducts.firstNotNullOfOrNull { it.displayCity },
                        address = sellerProducts.firstNotNullOfOrNull { it.displayAddress },
                        products = sellerProducts,
                    )
                }
                .sortedByDescending { it.productCount }
        }
    }
}


// ==========================================
// 5. Addresses
// ==========================================
@JsonClass(generateAdapter = true)
data class AddressItem(
    @Json(name = "id") val id: Long = 0,
    @Json(name = "label") val label: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "district") val district: String? = null,
    @Json(name = "street_address") val streetAddress: String? = null,
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "is_default") val isDefault: Int? = 0,
) {
    val formattedAddress: String
        get() = listOfNotNull(city, district, streetAddress)
            .filter { it.isNotBlank() }
            .joinToString(" - ")
}

@JsonClass(generateAdapter = true)
data class CreateAddressRequest(
    @Json(name = "label") val label: String,
    @Json(name = "city") val city: String,
    @Json(name = "district") val district: String,
    @Json(name = "street_address") val streetAddress: String,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "is_default") val isDefault: Int,
)

// ==========================================
// 6. Orders
// ==========================================
@JsonClass(generateAdapter = true)
data class OrderItemPayload(
    @Json(name = "product_id") val productId: Long,
    @Json(name = "quantity") val quantity: Int,
)

@JsonClass(generateAdapter = true)
data class CreateProductOrderRequest(
    @Json(name = "order_type") val orderType: String = "product",
    @Json(name = "address_id") val addressId: Long,
    @Json(name = "currency_code") val currencyCode: String,
    @Json(name = "items") val items: List<OrderItemPayload>,
    @Json(name = "notes") val notes: String? = null,
)

@JsonClass(generateAdapter = true)
data class CreateServiceOrderRequest(
    @Json(name = "order_type") val orderType: String, // "installation" or "maintenance"
    @Json(name = "address_id") val addressId: Long,
    @Json(name = "description") val description: String,
    @Json(name = "solar_design_id") val solarDesignId: Long? = null,
    @Json(name = "currency_code") val currencyCode: String,
    @Json(name = "agreed_fee") val agreedFee: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class OrderDeletionRequest(
    @Json(name = "order_id") val orderId: Long,
    @Json(name = "reason") val reason: String,
)

@JsonClass(generateAdapter = true)
data class ConfirmOrderReceivedRequest(
    @Json(name = "order_id") val orderId: Long,
)

@JsonClass(generateAdapter = true)
data class OrderLineItem(
    @Json(name = "product_id") val productId: Long? = null,
    @Json(name = "product_name") val productName: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "quantity") val quantity: Int = 1,
    @Json(name = "price") val price: Double? = null,
    @Json(name = "unit_price") val unitPrice: Double? = null,
    @Json(name = "seller_id") val sellerId: Long? = null,
) {
    val displayName: String get() = productName ?: name ?: "منتج"
    val displayPrice: Double get() = price ?: unitPrice ?: 0.0
}

@JsonClass(generateAdapter = true)
data class OrderSummary(
    @Json(name = "id") val id: Long = 0,
    @Json(name = "order_number") val orderNumber: String? = null,
    @Json(name = "order_type") val orderType: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "total_amount") val totalAmount: Double? = null,
    @Json(name = "total") val total: Double? = null,
    @Json(name = "agreed_fee") val agreedFee: Double? = null,
    @Json(name = "currency_code") val currencyCode: String = "YER",
    @Json(name = "description") val description: String? = null,
    @Json(name = "address_text") val addressText: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "street_address") val streetAddress: String? = null,
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "engineer_id") val engineerId: Long? = null,
    @Json(name = "engineer_name") val engineerName: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "all_sellers_delivered") val allSellersDelivered: Int? = null,
    @Json(name = "report_completed") val reportCompleted: Int? = null,
    @Json(name = "can_confirm_received") val canConfirmReceived: Int? = null,
    @Json(name = "deletion_requested") val deletionRequested: Int? = null,
    @Json(name = "items") val items: List<OrderLineItem> = emptyList(),
) {
    val displayTotal: Double get() = totalAmount ?: total ?: agreedFee ?: 0.0
    val displayNumber: String get() = orderNumber ?: "#$id"
    val canConfirm: Boolean
        get() = when {
            status.equals("completed", true) || status.equals("cancelled", true) -> false
            canConfirmReceived == 1 -> true
            orderType.equals("product", true) ->
                allSellersDelivered == 1 || status.equals("delivered", true) || status.equals("awaiting_customer_confirmation", true)
            else ->
                reportCompleted == 1 || status.equals("awaiting_customer_confirmation", true)
        }
}

// ==========================================
// 7. Solar Design (/solar-designs)
// ==========================================
@JsonClass(generateAdapter = true)
data class SolarAppliancePayload(
    @Json(name = "appliance_name") val applianceName: String,
    @Json(name = "watts") val watts: Double,
    @Json(name = "quantity") val quantity: Int,
    @Json(name = "daily_hours") val dailyHours: Double,
)

@JsonClass(generateAdapter = true)
data class SolarDesignRequest(
    @Json(name = "title") val title: String,
    @Json(name = "currency_code") val currencyCode: String,
    @Json(name = "estimated_cost") val estimatedCost: Double? = null,
    @Json(name = "items") val items: List<SolarAppliancePayload>,
)

@JsonClass(generateAdapter = true)
data class SolarDesignResult(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "currency_code") val currencyCode: String? = null,
    @Json(name = "estimated_cost") val estimatedCost: Double? = null,
    @Json(name = "daily_consumption_kwh") val dailyConsumptionKwh: Double? = null,
    @Json(name = "panel_count") val panelCount: Int? = null,
    @Json(name = "battery_capacity_ah") val batteryCapacityAh: Double? = null,
    @Json(name = "inverter_kva") val inverterKva: Double? = null,
    @Json(name = "created_at") val createdAt: String? = null,
)

// ==========================================
// 8. Seller (/seller/products, /seller/orders)
// ==========================================
@JsonClass(generateAdapter = true)
data class SellerOrderSummary(
    @Json(name = "id") val id: Long = 0,
    @Json(name = "order_id") val orderId: Long? = null,
    @Json(name = "sub_order_number") val subOrderNumber: String? = null,
    @Json(name = "order_number") val orderNumber: String? = null,
    @Json(name = "customer_name") val customerName: String? = null,
    @Json(name = "customer_phone") val customerPhone: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "total_amount") val totalAmount: Double? = null,
    @Json(name = "subtotal") val subtotal: Double? = null,
    @Json(name = "currency_code") val currencyCode: String = "YER",
    @Json(name = "delivery_address") val deliveryAddress: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "items") val items: List<OrderLineItem> = emptyList(),
) {
    val displayTotal: Double get() = totalAmount ?: subtotal ?: 0.0
    val nextAllowedStatus: String?
        get() = when (status?.lowercase()) {
            "pending" -> "confirmed"
            "confirmed" -> "processing"
            "processing" -> "shipped"
            "shipped" -> "delivered"
            else -> null
        }
}

@JsonClass(generateAdapter = true)
data class UpdateSellerOrderStatusRequest(
    @Json(name = "status") val status: String,
)

// ==========================================
// 9. Engineer (/engineer/*)
// ==========================================
@JsonClass(generateAdapter = true)
data class UpdateAvailabilityRequest(
    @Json(name = "availability") val availability: String, // available, busy, unavailable
)

@JsonClass(generateAdapter = true)
data class RejectTaskRequest(
    @Json(name = "reason") val reason: String,
)

@JsonClass(generateAdapter = true)
data class EngineerTaskItem(
    @Json(name = "id") val id: Long = 0,
    @Json(name = "service_request_id") val serviceRequestId: Long? = null,
    @Json(name = "order_id") val orderId: Long? = null,
    @Json(name = "order_type") val orderType: String? = null,
    @Json(name = "service_type") val serviceType: String? = null,
    @Json(name = "customer_name") val customerName: String? = null,
    @Json(name = "customer_phone") val customerPhone: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "district") val district: String? = null,
    @Json(name = "street_address") val streetAddress: String? = null,
    @Json(name = "address") val address: String? = null,
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "assignment_status") val assignmentStatus: String? = null,
    @Json(name = "report_text") val reportText: String? = null,
    @Json(name = "agreed_fee") val agreedFee: Double? = null,
    @Json(name = "currency_code") val currencyCode: String? = "YER",
    @Json(name = "created_at") val createdAt: String? = null,
) {
    val effectiveStatus: String get() = (assignmentStatus ?: status ?: "assigned").lowercase()
    val effectiveType: String get() = orderType ?: serviceType ?: "installation"
    val fullAddress: String
        get() = address?.takeIf { it.isNotBlank() }
            ?: listOfNotNull(city, district, streetAddress).filter { it.isNotBlank() }.joinToString(" - ")
}

// ==========================================
// 10. Balances, Notifications, Reviews, Support
// ==========================================
@JsonClass(generateAdapter = true)
data class BalanceItem(
    @Json(name = "currency_code") val currencyCode: String = "YER",
    @Json(name = "gross_sales") val grossSales: Double? = null,
    @Json(name = "total_sales") val totalSales: Double? = null,
    @Json(name = "total_earnings") val totalEarnings: Double? = null,
    @Json(name = "total_commission") val totalCommission: Double? = null,
    @Json(name = "commission_amount") val commissionAmount: Double? = null,
    @Json(name = "net_earnings") val netEarnings: Double? = null,
    @Json(name = "total_paid") val totalPaid: Double? = null,
    @Json(name = "payouts_total") val payoutsTotal: Double? = null,
    @Json(name = "available_balance") val availableBalance: Double? = null,
    @Json(name = "balance") val balance: Double? = null,
) {
    val displayGross: Double get() = grossSales ?: totalSales ?: totalEarnings ?: 0.0
    val displayCommission: Double get() = totalCommission ?: commissionAmount ?: 0.0
    val displayNet: Double get() = netEarnings ?: (displayGross - displayCommission)
    val displayPaid: Double get() = totalPaid ?: payoutsTotal ?: 0.0
    val displayAvailable: Double get() = availableBalance ?: balance ?: 0.0
}

@JsonClass(generateAdapter = true)
data class NotificationItem(
    @Json(name = "id") val id: Long = 0,
    @Json(name = "title") val title: String? = null,
    @Json(name = "body") val body: String? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "type") val type: String? = null,
    @Json(name = "is_read") val isRead: Int? = 0,
    @Json(name = "created_at") val createdAt: String? = null,
) {
    val displayBody: String get() = body ?: message ?: ""
}

@JsonClass(generateAdapter = true)
data class ReviewRequest(
    @Json(name = "order_id") val orderId: Long,
    @Json(name = "target_type") val targetType: String, // product, seller, engineer
    @Json(name = "target_id") val targetId: Long,
    @Json(name = "rating") val rating: Int,
    @Json(name = "comment") val comment: String,
)

@JsonClass(generateAdapter = true)
data class SupportTicketRequest(
    @Json(name = "subject") val subject: String,
    @Json(name = "message") val message: String,
    @Json(name = "priority") val priority: String, // low, medium, high
)

@JsonClass(generateAdapter = true)
data class SupportTicketResult(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "ticket_number") val ticketNumber: String? = null,
    @Json(name = "status") val status: String? = null,
)
