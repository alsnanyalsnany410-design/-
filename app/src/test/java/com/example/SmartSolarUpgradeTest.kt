package com.example

import com.example.data.api.ProductItem
import com.example.data.api.StoreSummary
import com.example.data.preferences.ServerConfig
import com.example.ui.state.PasswordValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartSolarUpgradeTest {

    @Test
    fun `password validator accepts exact 6 ASCII digits`() {
        assertTrue(PasswordValidator.isValidSixDigitPin("123456"))
        assertTrue(PasswordValidator.isValidSixDigitPin("000000"))
        assertTrue(PasswordValidator.isValidSixDigitPin("987654"))
        assertNull(PasswordValidator.validateSixDigitPin("123456"))
    }

    @Test
    fun `password validator rejects short long letters symbols and empty`() {
        assertFalse(PasswordValidator.isValidSixDigitPin(""))
        assertFalse(PasswordValidator.isValidSixDigitPin("12345"))
        assertFalse(PasswordValidator.isValidSixDigitPin("1234567"))
        assertFalse(PasswordValidator.isValidSixDigitPin("12a456"))
        assertFalse(PasswordValidator.isValidSixDigitPin("12-456"))
        assertFalse(PasswordValidator.isValidSixDigitPin("12 456"))

        assertNotNull(PasswordValidator.validateSixDigitPin(""))
        assertNotNull(PasswordValidator.validateSixDigitPin("123"))
        assertNotNull(PasswordValidator.validateSixDigitPin("1234567"))
        assertNotNull(PasswordValidator.validateSixDigitPin("abc123"))
    }

    @Test
    fun `password sanitizer keeps only first 6 ASCII digits`() {
        assertEquals("123456", PasswordValidator.sanitizePinInput("12a34!5678"))
        assertEquals("09", PasswordValidator.sanitizePinInput("ab0-9cd"))
        assertEquals("", PasswordValidator.sanitizePinInput("abc!@#"))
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
    fun `server config builds normalized base url without duplicate v1`() {
        val defaultConfig = ServerConfig()
        assertEquals("http://10.46.17.35/solar-admin/api/v1/", defaultConfig.baseUrl)

        val customConfig = ServerConfig(
            host = "http://192.168.1.50/",
            projectPath = "solar-admin/",
            apiPath = "api/v1",
        )
        assertEquals("http://192.168.1.50/solar-admin/api/v1/", customConfig.baseUrl)
    }
}
