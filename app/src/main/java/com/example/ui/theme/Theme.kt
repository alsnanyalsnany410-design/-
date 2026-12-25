package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.api.ThemeSettings

data class SmartSolarExtras(
    val buttonColor: Color = SolarEmerald,
    val primarySoft: Color = SolarEmeraldSecondary,
    val primaryContainerSoft: Color = SolarEmeraldContainer,
    val navy: Color = SolarTextLight,
    val gold: Color = SolarGold,
    val goldDark: Color = SolarGoldDark,
    val goldContainer: Color = SolarGoldContainer,
    val alertColor: Color = SolarAlert,
    val successColor: Color = SolarSuccess,
    val warningColor: Color = SolarWarning,
    val infoColor: Color = SolarInfo,
    val cardColor: Color = SolarCardLight,
    val borderSoft: Color = SolarOutlineLight,
)

val LocalSmartSolarExtras = staticCompositionLocalOf { SmartSolarExtras() }

private val SmartSolarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

fun parseHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        val cleaned = hex.trim().removePrefix("#")
        when (cleaned.length) {
            6 -> Color(("FF$cleaned").toLong(16))
            8 -> Color(cleaned.toLong(16))
            else -> fallback
        }
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

/**
 * Ensures the app always preserves the comfortable light visual identity
 * even if an older PHP admin theme sent very dark background/card values.
 */
@Composable
fun SmartSolarTheme(
    serverTheme: ThemeSettings? = null,
    content: @Composable () -> Unit,
) {
    val parsedPrimary = parseHexColor(serverTheme?.primaryColor, SolarEmerald)
    // Guard against legacy dark green server colors (luminance < 0.14) overriding our new light identity
    val primary = if (parsedPrimary.luminance() < 0.14f) SolarEmerald else parsedPrimary
    val parsedSecondary = parseHexColor(serverTheme?.secondaryColor, SolarGold)
    val secondary = if (parsedSecondary.luminance() < 0.15f) SolarGold else parsedSecondary

    val parsedButton = parseHexColor(serverTheme?.buttonColor, primary)
    val buttonColor = if (parsedButton.luminance() < 0.14f) primary else parsedButton
    val alert = parseHexColor(serverTheme?.alertColor, SolarAlert)

    val parsedBg = parseHexColor(serverTheme?.backgroundColor, SolarBgLight)
    val lightBg = if (parsedBg.luminance() < 0.78f) SolarBgLight else parsedBg
    val parsedCard = parseHexColor(serverTheme?.cardColor, SolarCardLight)
    val lightCard = if (parsedCard.luminance() < 0.85f) SolarCardLight else parsedCard
    val parsedText = parseHexColor(serverTheme?.textColor, SolarTextLight)
    val lightText = if (parsedText.luminance() > 0.45f) SolarTextLight else parsedText

    val colorScheme = lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = SolarEmeraldContainer,
        onPrimaryContainer = SolarTextLight,
        secondary = secondary,
        onSecondary = SolarTextLight,
        secondaryContainer = SolarGoldContainer,
        onSecondaryContainer = SolarGoldDark,
        tertiary = SolarEmeraldSecondary,
        onTertiary = Color.White,
        tertiaryContainer = SolarEmeraldContainer,
        onTertiaryContainer = SolarEmeraldDark,
        background = lightBg,
        onBackground = lightText,
        surface = lightCard,
        onSurface = lightText,
        surfaceVariant = SolarSurfaceVariantLight,
        onSurfaceVariant = SolarTextSecondaryLight,
        outline = SolarOutlineLight,
        outlineVariant = SolarOutlineLight.copy(alpha = 0.7f),
        error = alert,
        onError = Color.White,
        errorContainer = SolarAlertContainer,
        onErrorContainer = alert,
    )

    val extras = SmartSolarExtras(
        buttonColor = buttonColor,
        primarySoft = SolarEmeraldSecondary,
        primaryContainerSoft = SolarEmeraldContainer,
        navy = lightText,
        gold = secondary,
        goldDark = SolarGoldDark,
        goldContainer = SolarGoldContainer,
        alertColor = alert,
        cardColor = lightCard,
        borderSoft = SolarOutlineLight,
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalSmartSolarExtras provides extras,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SmartSolarTypography,
            shapes = SmartSolarShapes,
            content = content,
        )
    }
}
