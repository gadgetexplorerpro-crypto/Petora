package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// =========================================================
// 8dp Grid Spacing, Corner & 3-Level Soft Shadow Tokens
// =========================================================
object PetoraSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 16.dp
    val lg: Dp = 24.dp
    val xl: Dp = 32.dp
}

object PetoraCorners {
    val input: Dp = 12.dp
    val button: Dp = 12.dp
    val card: Dp = 16.dp
    val sheet: Dp = 24.dp
    val full: Dp = 999.dp
}

object PetoraElevation {
    val small: Dp = 2.dp
    val medium: Dp = 6.dp
    val large: Dp = 12.dp
}

@Immutable
data class PetoraExtendedColors(
    val isDark: Boolean = false,
    val accentHoney: Color = PetoraHoney,
    val accentHoneyContainer: Color = PetoraHoneyContainer,
    val onAccentHoneyContainer: Color = PetoraHoneyOnContainer,
    val success: Color = StatusSuccess,
    val successContainer: Color = StatusSuccessContainer,
    val warning: Color = StatusWarning,
    val warningContainer: Color = StatusWarningContainer,
    val danger: Color = StatusDanger,
    val dangerContainer: Color = StatusDangerContainer,
    val info: Color = StatusInfo,
    val infoContainer: Color = StatusInfoContainer,
    val cardBorder: Color = Neutral200,
    val shimmerBase: Color = Neutral100,
    val shimmerHighlight: Color = Neutral0
)

val LocalPetoraColors = staticCompositionLocalOf { PetoraExtendedColors() }

private val LightTealScheme = lightColorScheme(
    primary = PetoraTeal,
    onPrimary = Color.White,
    primaryContainer = PetoraTealContainer,
    onPrimaryContainer = PetoraTealOnContainer,
    secondary = PetoraCoral,
    onSecondary = Color.White,
    secondaryContainer = PetoraCoralContainer,
    onSecondaryContainer = PetoraCoralOnContainer,
    tertiary = PetoraHoney,
    onTertiary = PetoraHoneyOnContainer,
    tertiaryContainer = PetoraHoneyContainer,
    onTertiaryContainer = PetoraHoneyOnContainer,
    background = Neutral50,
    onBackground = Neutral900,
    surface = Neutral0,
    onSurface = Neutral900,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral700,
    outline = Neutral200,
    outlineVariant = Neutral200,
    error = StatusDanger,
    onError = Color.White,
    errorContainer = StatusDangerContainer,
    onErrorContainer = StatusDanger
)

private val DarkTealScheme = darkColorScheme(
    primary = PetoraTealDark,
    onPrimary = PetoraTealOnContainer,
    primaryContainer = PetoraTealDarkContainer,
    onPrimaryContainer = PetoraTealContainer,
    secondary = PetoraCoralDark,
    onSecondary = PetoraCoralOnContainer,
    secondaryContainer = PetoraCoralDarkContainer,
    onSecondaryContainer = PetoraCoralContainer,
    tertiary = PetoraHoneyDark,
    onTertiary = PetoraHoneyOnContainer,
    tertiaryContainer = PetoraHoneyDarkContainer,
    onTertiaryContainer = PetoraHoneyContainer,
    background = DarkNeutral950,
    onBackground = DarkInkPrimary,
    surface = DarkNeutral900,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkNeutral800,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkNeutral700,
    outlineVariant = DarkNeutral700,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = StatusDangerDarkContainer,
    onErrorContainer = Color(0xFFFECACA)
)

private val SoftOrangeLightScheme = LightTealScheme.copy(
    primary = Color(0xFFEA580C),
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF431407),
    secondary = PetoraTeal,
    secondaryContainer = PetoraTealContainer,
    onSecondaryContainer = PetoraTealOnContainer
)

private val BotanicalLightScheme = LightTealScheme.copy(
    primary = Color(0xFF2D6A4F),
    primaryContainer = Color(0xFFD8F3DC),
    onPrimaryContainer = Color(0xFF081C15),
    secondary = PetoraCoral,
    secondaryContainer = PetoraCoralContainer
)

private val OceanLightScheme = LightTealScheme.copy(
    primary = Color(0xFF0284C7),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = PetoraTeal,
    secondaryContainer = PetoraTealContainer
)

// Corner radii tokens: 12dp buttons/inputs (small), 16dp cards (medium/large), 24dp bottom sheets (extraLarge)
val PetoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(PetoraCorners.input),
    medium = RoundedCornerShape(PetoraCorners.card),
    large = RoundedCornerShape(PetoraCorners.card),
    extraLarge = RoundedCornerShape(PetoraCorners.sheet)
)

@Composable
fun PetoraTheme(
    themeMode: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    accentPalette: String = "TEAL", // TEAL (default), CORAL, BOTANICAL, OCEAN
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) {
        DarkTealScheme
    } else {
        when (accentPalette) {
            "CORAL" -> SoftOrangeLightScheme
            "BOTANICAL" -> BotanicalLightScheme
            "OCEAN" -> OceanLightScheme
            else -> LightTealScheme
        }
    }

    val extendedColors = if (isDark) {
        PetoraExtendedColors(
            isDark = true,
            accentHoney = PetoraHoneyDark,
            accentHoneyContainer = PetoraHoneyDarkContainer,
            onAccentHoneyContainer = PetoraHoneyContainer,
            success = Color(0xFF4ADE80),
            successContainer = StatusSuccessDarkContainer,
            warning = Color(0xFFFBBF24),
            warningContainer = StatusWarningDarkContainer,
            danger = Color(0xFFF87171),
            dangerContainer = StatusDangerDarkContainer,
            info = Color(0xFF38BDF8),
            infoContainer = StatusInfoDarkContainer,
            cardBorder = DarkNeutral700,
            shimmerBase = DarkNeutral800,
            shimmerHighlight = DarkNeutral700
        )
    } else {
        PetoraExtendedColors()
    }

    CompositionLocalProvider(LocalPetoraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = PetoraShapes,
            content = content
        )
    }
}
