package com.example

import com.example.data.api.ApiEnvelope
import com.example.data.api.CityItem
import com.example.data.api.ConnectionErrorType
import com.example.data.api.ProbeStatus
import com.example.data.api.ProductItem
import com.example.data.api.StoreSummary
import com.example.data.api.YemenCitiesData
import com.example.data.api.classifyHttpProbeStatus
import com.example.data.api.classifyNetworkException
import com.example.data.api.smartSolarMoshi
import com.example.data.preferences.ServerConfig
import com.example.ui.state.PasswordValidator
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class SmartSolarUpgradeTest {

    @Test
    fun `password validator accepts 8 or more chars including letters digits and symbols`() {
        assertTrue(PasswordValidator.isValidRegistrationPassword("12345678"))
        assertTrue(PasswordValidator.isValidRegistrationPassword("Solar@2026"))
        assertTrue(PasswordValidator.isValidRegistrationPassword("Ab1!xy#9"))
        assertTrue(PasswordValidator.isValidRegistrationPassword("very-long-password-123!"))
        assertNull(PasswordValidator.validateRegistrationPassword("Solar@2026!"))
    }

    @Test
    fun `password validator rejects passwords shorter than 8 chars or blank`() {
        assertFalse(PasswordValidator.isValidRegistrationPassword(""))
        assertFalse(PasswordValidator.isValidRegistrationPassword("123456"))
        assertFalse(PasswordValidator.isValidRegistrationPassword("Ab1!567"))
        assertFalse(PasswordValidator.isValidRegistrationPassword("        "))

        assertNotNull(PasswordValidator.validateRegistrationPassword(""))
        val shortErr = PasswordValidator.validateRegistrationPassword("1234567")
        assertNotNull(shortErr)
        assertTrue(shortErr!!.contains("8 أحرف"))
    }

    @Test
    fun `password confirmation requires exact match`() {
        assertNull(PasswordValidator.validatePasswordConfirmation("Solar@2026!", "Solar@2026!"))
        assertNotNull(PasswordValidator.validatePasswordConfirmation("Solar@2026!", ""))
        assertNotNull(PasswordValidator.validatePasswordConfirmation("Solar@2026!", "solar@2026!"))
        assertNotNull(PasswordValidator.validatePasswordConfirmation("Solar@2026!", "Solar@2026"))
    }

    @Test
    fun `login password validator allows legacy accounts shorter than 8 chars`() {
        assertNull(PasswordValidator.validateLoginPassword("123456"))
        assertNull(PasswordValidator.validateLoginPassword("1234"))
        assertNull(PasswordValidator.validateLoginPassword("old1"))
        assertNull(PasswordValidator.validateLoginPassword("Solar@2026!"))
        assertNotNull(PasswordValidator.validateLoginPassword(""))
        assertNotNull(PasswordValidator.validateLoginPassword("   "))
    }

    @Test
    fun `yemen cities envelope parses exact PHP data cities json without id or name_ar`() {
        val json = """
            {
              "ok": true,
              "data": {
                "cities": [
                  {
                    "city_name": "صنعاء",
                    "governorate": "أمانة العاصمة"
                  },
                  {
                    "city_name": "المكلا",
                    "governorate": "حضرموت"
                  }
                ]
              }
            }
        """.trimIndent()

        val type = Types.newParameterizedType(ApiEnvelope::class.java, YemenCitiesData::class.java)
        val adapter = smartSolarMoshi.adapter<ApiEnvelope<YemenCitiesData>>(type)
        val envelope = adapter.fromJson(json)

        assertNotNull(envelope)
        assertEquals(true, envelope!!.ok)
        assertTrue(envelope.isRequestSuccessful)

        val cities = envelope.data?.cities
        assertNotNull(cities)
        assertEquals(2, cities!!.size)

        val sanaa = cities[0]
        assertEquals("صنعاء", sanaa.cityName)
        assertEquals("صنعاء", sanaa.displayName)
        assertEquals("أمانة العاصمة", sanaa.governorate)
        assertEquals("أمانة العاصمة", sanaa.governorateDisplay)
        assertEquals("صنعاء — أمانة العاصمة", sanaa.fullLabel)

        val mukalla = cities[1]
        assertEquals("المكلا", mukalla.displayName)
        assertEquals("حضرموت", mukalla.governorateDisplay)
    }

    @Test
    fun `api envelope ok false marks request unsuccessful`() {
        val json = """{"ok": false, "message": "تعذر جلب البيانات"}"""
        val type = Types.newParameterizedType(ApiEnvelope::class.java, YemenCitiesData::class.java)
        val envelope = smartSolarMoshi.adapter<ApiEnvelope<YemenCitiesData>>(type).fromJson(json)
        assertNotNull(envelope)
        assertFalse(envelope!!.isRequestSuccessful)
        assertEquals("تعذر جلب البيانات", envelope.displayMessage())
    }

    @Test
    fun `product visibility filter hides inactive draft and pending seller products`() {
        val visible = ProductItem(id = 1, nameAr = "لوح شمسي", sellerId = 10, shopName = "متجر النور", isActive = 1, isPublished = 1, status = "active", sellerStatus = "approved")
        val inactive = ProductItem(id = 2, nameAr = "بطارية مخفية", sellerId = 10, shopName = "متجر النور", isActive = 0)
        val unpublished = ProductItem(id = 3, nameAr = "عاكس مسودة", sellerId = 10, shopName = "متجر النور", isPublished = 0)
        val draft = ProductItem(id = 4, nameAr = "منظم مسودة", sellerId = 10, shopName = "متجر النور", status = "draft")
        val pendingSeller = ProductItem(id = 5, nameAr = "منتج بائع معلق", sellerId = 11, shopName = "متجر معلق", sellerStatus = "pending")
        val suspendedSeller = ProductItem(id = 6, nameAr = "منتج بائع موقوف", sellerId = 12, shopName = "متجر موقوف", sellerStatus = "suspended")

        assertTrue(visible.isPubliclyAvailable)
        assertFalse(inactive.isPubliclyAvailable)
        assertFalse(unpublished.isPubliclyAvailable)
        assertFalse(draft.isPubliclyAvailable)
        assertFalse(pendingSeller.isPubliclyAvailable)
        assertFalse(suspendedSeller.isPubliclyAvailable)
    }

    @Test
    fun `store summary strictly isolates products per seller and ignores hidden items`() {
        val items = listOf(
            ProductItem(
                id = 1, nameAr = "لوح 550W", sellerId = 101, shopName = "شمس اليمن",
                sellerName = "أحمد", sellerCity = "صنعاء", shopDescription = "متخصصون بالألواح",
            ),
            ProductItem(
                id = 2, nameAr = "عاكس 5KW", sellerId = 101, shopName = "شمس اليمن",
                sellerName = "أحمد",
            ),
            ProductItem(
                id = 3, nameAr = "بطارية مخفية لشمس اليمن", sellerId = 101, shopName = "شمس اليمن",
                isActive = 0,
            ),
            ProductItem(
                id = 4, nameAr = "بطارية ليثيوم", sellerId = 202, shopName = "طاقة عدن",
                sellerName = "سالم", sellerCity = "عدن",
            ),
            ProductItem(
                id = 5, nameAr = "منتج لبائع غير معتمد", sellerId = 303, shopName = "متجر غير معتمد",
                sellerStatus = "pending",
            ),
        )

        val stores = StoreSummary.fromProducts(items)
        assertEquals(2, stores.size)

        val yemenSolar = stores.first { it.sellerId == 101L }
        assertEquals("شمس اليمن", yemenSolar.shopName)
        assertEquals("صنعاء", yemenSolar.city)
        assertEquals("متخصصون بالألواح", yemenSolar.description)
        assertEquals(2, yemenSolar.productCount)
        assertEquals(setOf(1L, 2L), yemenSolar.products.map { it.id }.toSet())

        val adenEnergy = stores.first { it.sellerId == 202L }
        assertEquals("طاقة عدن", adenEnergy.shopName)
        assertEquals("عدن", adenEnergy.city)
        assertEquals(1, adenEnergy.productCount)
        assertEquals(setOf(4L), adenEnergy.products.map { it.id }.toSet())
    }

    @Test
    fun `server config defaults to public api v1 and never duplicates version segments`() {
        val defaultConfig = ServerConfig()
        assertEquals("http://10.134.253.35/smart-solar234/public/api/v1/", defaultConfig.baseUrl)
        assertEquals("http://10.134.253.35/smart-solar234/public/", defaultConfig.assetBaseUrl)
        assertEquals("http://10.134.253.35", defaultConfig.originUrl)

        // Legacy `/api` without `/v1` upgrades automatically
        val legacyApi = ServerConfig("http://10.134.253.35/smart-solar234/api")
        assertEquals("http://10.134.253.35/smart-solar234/api/v1/", legacyApi.baseUrl)

        // Duplicate `/api/v1/api/v1/` is collapsed cleanly
        val duplicated = ServerConfig("http://10.134.253.35/smart-solar234/public/api/v1/api/v1/")
        assertEquals("http://10.134.253.35/smart-solar234/public/api/v1/", duplicated.baseUrl)

        // Folder without `/api/v1` gets `/api/v1/` appended while preserving arbitrary folder depth
        val folderOnly = ServerConfig("http://192.168.1.100/custom/nested/public")
        assertEquals("http://192.168.1.100/custom/nested/public/api/v1/", folderOnly.baseUrl)
        assertEquals("http://192.168.1.100/custom/nested/public/", folderOnly.assetBaseUrl)

        // Explicit `/api/v2/` preserved untouched
        val v2Domain = ServerConfig("https://example.com/solar/api/v2/")
        assertEquals("https://example.com/solar/api/v2/", v2Domain.baseUrl)
        assertEquals("https://example.com/solar/", v2Domain.assetBaseUrl)

        // Double slashes inside path collapsed
        val doubleSlash = ServerConfig("http://10.134.253.35//smart-solar234/public//api/v1")
        assertEquals("http://10.134.253.35/smart-solar234/public/api/v1/", doubleSlash.baseUrl)

        // resolveEndpointUrl prevents duplicated prefixes and double slashes
        assertEquals(
            "http://10.134.253.35/smart-solar234/public/api/v1/app/settings",
            defaultConfig.resolveEndpointUrl("app/settings"),
        )
        assertEquals(
            "http://10.134.253.35/smart-solar234/public/api/v1/categories",
            defaultConfig.resolveEndpointUrl("/api/v1/categories"),
        )
        assertEquals(
            "http://10.134.253.35/smart-solar234/public/api/v1/auth/login",
            defaultConfig.resolveEndpointUrl("/api/auth/login"),
        )
    }

    @Test
    fun `server config validates base url accurately`() {
        assertNull(ServerConfig.validateBaseUrl("http://10.134.253.35/smart-solar234/public/api/v1/"))
        assertNull(ServerConfig.validateBaseUrl("https://example.com/project/public/api/v1/"))
        assertNotNull(ServerConfig.validateBaseUrl(""))
        assertNotNull(ServerConfig.validateBaseUrl("10.134.253.35/api/v1/"))
        assertNotNull(ServerConfig.validateBaseUrl("http://10.134.253.35/my project/api/v1/"))
        assertNotNull(ServerConfig.validateBaseUrl("ftp://example.com/api/v1/"))
    }

    @Test
    fun `classifyHttpProbeStatus differentiates 200 401 403 404 422 and 500`() {
        assertEquals(ProbeStatus.OK_200, classifyHttpProbeStatus(200).first)
        assertEquals(ProbeStatus.AUTH_401, classifyHttpProbeStatus(401, expectAuthRejection = true).first)
        assertEquals(ProbeStatus.FORBIDDEN_403, classifyHttpProbeStatus(403).first)
        assertEquals(ProbeStatus.NOT_FOUND_404, classifyHttpProbeStatus(404).first)
        assertEquals(ProbeStatus.VALIDATION_422, classifyHttpProbeStatus(422).first)
        assertEquals(ProbeStatus.SERVER_500, classifyHttpProbeStatus(500).first)
    }

    @Test
    fun `classifyNetworkException separates dns, refused, timeout, and json parse errors`() {
        val dns = classifyNetworkException(UnknownHostException("bad.local"), "http://bad.local/api/v1/")
        assertEquals(ConnectionErrorType.UNKNOWN_HOST, dns.errorType)
        assertTrue(dns.isNetworkError)
        assertTrue(dns.technicalDetails!!.contains("UnknownHostException"))

        val refused = classifyNetworkException(ConnectException("refused"))
        assertEquals(ConnectionErrorType.CONNECT_REFUSED, refused.errorType)
        assertTrue(refused.isNetworkError)

        val timeout = classifyNetworkException(SocketTimeoutException("timeout"))
        assertEquals(ConnectionErrorType.TIMEOUT, timeout.errorType)
        assertTrue(timeout.isNetworkError)

        val jsonErr = classifyNetworkException(JsonDataException("Expected BEGIN_OBJECT but was STRING"))
        assertEquals(ConnectionErrorType.JSON_PARSE_ERROR, jsonErr.errorType)
        assertFalse(jsonErr.isNetworkError)
    }
}
