package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.api.ThemeSettings

data class SmartSolarExtras(
    val buttonColor: Color = SolarEmerald,
    val navy: Color = SolarNavy,
    val gold: Color = SolarGold,
    val alertColor: Color = SolarAlert,
    val successColor: Color = SolarSuccess,
    val warningColor: Color = SolarWarning,
    val infoColor: Color = SolarInfo,
    val cardColor: Color = SolarCardLight,
)

val LocalSmartSolarExtras = staticCompositionLocalOf { SmartSolarExtras() }

private val SmartSolarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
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

@Composable
fun SmartSolarTheme(
    serverTheme: ThemeSettings? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val primary = parseHexColor(serverTheme?.primaryColor, SolarEmerald)
    val secondary = parseHexColor(serverTheme?.secondaryColor, SolarGold)
    val buttonColor = parseHexColor(serverTheme?.buttonColor, primary)
    val alert = parseHexColor(serverTheme?.alertColor, SolarAlert)

    val lightBg = parseHexColor(serverTheme?.backgroundColor, SolarBgLight)
    val lightCard = parseHexColor(serverTheme?.cardColor, SolarCardLight)
    val lightText = parseHexColor(serverTheme?.textColor, SolarTextLight)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = if (serverTheme?.primaryColor != null) primary else SolarEmeraldLight,
            onPrimary = Color.White,
            primaryContainer = SolarEmeraldDark,
            onPrimaryContainer = SolarEmeraldContainer,
            secondary = secondary,
            onSecondary = SolarNavy,
            secondaryContainer = SolarGoldDark.copy(alpha = 0.25f),
            onSecondaryContainer = SolarGoldContainer,
            tertiary = SolarNavyLight,
            onTertiary = Color.White,
            background = SolarBgDark,
            onBackground = SolarTextDark,
            surface = SolarCardDark,
            onSurface = SolarTextDark,
            surfaceVariant = SolarSurfaceVariantDark,
            onSurfaceVariant = SolarTextSecondaryDark,
            outline = SolarOutlineDark,
            error = alert,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = SolarEmeraldContainer,
            onPrimaryContainer = SolarEmeraldDark,
            secondary = secondary,
            onSecondary = SolarNavy,
            secondaryContainer = SolarGoldContainer,
            onSecondaryContainer = SolarNavy,
            tertiary = SolarNavy,
            onTertiary = Color.White,
            background = lightBg,
            onBackground = lightText,
            surface = lightCard,
            onSurface = lightText,
            surfaceVariant = SolarSurfaceVariantLight,
            onSurfaceVariant = SolarTextSecondaryLight,
            outline = SolarOutlineLight,
            error = alert,
            onError = Color.White,
            errorContainer = SolarAlertContainer,
            onErrorContainer = alert,
        )
    }

    val extras = SmartSolarExtras(
        buttonColor = buttonColor,
        navy = if (darkTheme) SolarNavyContainer else SolarNavy,
        gold = secondary,
        alertColor = alert,
        cardColor = if (darkTheme) SolarCardDark else lightCard,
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
