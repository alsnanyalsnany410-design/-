package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.data.api.CityItem
import com.example.ui.screens.CustomerRegisterScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.state.UiState
import com.example.ui.theme.SmartSolarTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartSolarAuthUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val serverCities = listOf(
        CityItem(cityName = "عدن", governorate = "عدن"),
        CityItem(cityName = "صنعاء", governorate = "أمانة العاصمة"),
        CityItem(cityName = "تعز", governorate = "تعز"),
    )

    @Test
    fun `customer register shows server cities without fallback notice and submits 8 plus password`() {
        var submittedPassword: String? = null
        var submittedCity: String? = null

        composeRule.setContent {
            SmartSolarTheme {
                CustomerRegisterScreen(
                    cities = serverCities,
                    citiesLoading = false,
                    citiesUsingFallback = false,
                    citiesErrorMessage = null,
                    authActionState = UiState.Idle,
                    onNeedCities = {},
                    onRegister = { _, _, _, password, _, city, _ ->
                        submittedPassword = password
                        submittedCity = city
                    },
                    onBack = {},
                )
            }
        }

        // Fallback warning must NOT appear when real server cities are loaded
        composeRule.onNodeWithText("بيانات احتياطية مؤقتة للمدن").assertDoesNotExist()
        composeRule.onNodeWithText("تعذر جلب المدن", substring = true).assertDoesNotExist()

        // Open city dropdown and select صنعاء -> binds محافظة: أمانة العاصمة
        composeRule.onNodeWithTag("reg_city_input_toggle").performScrollTo().performClick()
        composeRule.onNodeWithText("صنعاء").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("المحافظة: أمانة العاصمة").assertIsDisplayed()

        // Short password (< 8 chars) is rejected
        composeRule.onNodeWithTag("reg_name_input").performScrollTo().performTextInput("أحمد علي")
        composeRule.onNodeWithTag("reg_email_input").performScrollTo().performTextInput("ahmed@example.com")
        composeRule.onNodeWithTag("reg_phone_input").performScrollTo().performTextInput("777112233")
        composeRule.onNodeWithTag("reg_password_input").performScrollTo().performTextInput("123456")
        composeRule.onNodeWithTag("reg_confirm_password_input").performScrollTo().performTextInput("123456")
        composeRule.onNodeWithTag("reg_submit_button").performScrollTo().performClick()
        assertNull(submittedPassword)
        composeRule.onNodeWithText("كلمة المرور يجب ألا تقل عن 8 أحرف (تم إدخال 6).")
            .performScrollTo()
            .assertIsDisplayed()

        // Add more chars (letters + symbols) so length >= 8 -> succeeds with exact password
        composeRule.onNodeWithTag("reg_password_input").performScrollTo().performTextInput("Ab@")
        composeRule.onNodeWithTag("reg_confirm_password_input").performScrollTo().performTextInput("Ab@")
        composeRule.onNodeWithTag("reg_submit_button").performScrollTo().performClick()

        assertEquals("123456Ab@", submittedPassword)
        assertEquals("صنعاء", submittedCity)
    }

    @Test
    fun `customer register rejects mismatched confirm password`() {
        var submittedPassword: String? = null

        composeRule.setContent {
            SmartSolarTheme {
                CustomerRegisterScreen(
                    cities = serverCities,
                    citiesLoading = false,
                    citiesUsingFallback = false,
                    citiesErrorMessage = null,
                    authActionState = UiState.Idle,
                    onNeedCities = {},
                    onRegister = { _, _, _, password, _, _, _ ->
                        submittedPassword = password
                    },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("reg_password_input").performScrollTo().performTextInput("Solar@2026")
        composeRule.onNodeWithTag("reg_confirm_password_input").performScrollTo().performTextInput("Solar@9999")
        composeRule.onNodeWithTag("reg_submit_button").performScrollTo().performClick()

        assertNull(submittedPassword)
        composeRule.onNodeWithText("كلمتا المرور غير متطابقتين.").assertIsDisplayed()
    }

    @Test
    fun `login allows legacy account with password shorter than 8 characters`() {
        var loggedEmail: String? = null
        var loggedPassword: String? = null

        composeRule.setContent {
            SmartSolarTheme {
                LoginScreen(
                    serverBaseUrl = "http://10.134.253.35/smart-solar-234/api/",
                    sessionExpiredMessage = null,
                    authActionState = UiState.Idle,
                    onLogin = { email, password ->
                        loggedEmail = email
                        loggedPassword = password
                    },
                    onNavigateCustomerRegister = {},
                    onNavigatePartnerRegister = {},
                    onOpenServerSettings = {},
                    onContinueAsGuest = {},
                )
            }
        }

        composeRule.onNodeWithTag("login_email_input").performScrollTo().performTextInput("legacy@example.com")
        composeRule.onNodeWithTag("login_password_input").performScrollTo().performTextInput("123456")
        composeRule.onNodeWithTag("login_submit_button").performScrollTo().performClick()

        assertEquals("legacy@example.com", loggedEmail)
        assertEquals("123456", loggedPassword)
    }
}
