package com.example.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Semantic colors extending Material 3 for Soft Amber warning & Soft Mint accent states.
 */
data class SwaDehExtendedColors(
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val mint: Color,
    val mintContainer: Color,
    val onMintContainer: Color,
    val studioDarkCanvas: Color = Color(0xFF0E1624),
    val studioLightCanvas: Color = Color(0xFFEAF3FC),
)

private val LightExtended = SwaDehExtendedColors(
    warning = WarningAmber,
    warningContainer = WarningAmberContainer,
    onWarningContainer = OnWarningAmberContainer,
    mint = SoftMintAccent,
    mintContainer = SoftMintContainer,
    onMintContainer = OnSoftMintContainer,
)

private val DarkExtended = SwaDehExtendedColors(
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF4A2E04),
    onWarningContainer = Color(0xFFFEF0C7),
    mint = DarkMintAccent,
    mintContainer = DarkMintContainer,
    onMintContainer = DarkOnMintContainer,
)

val LocalSwaDehColors = staticCompositionLocalOf { LightExtended }
val LocalReducedMotion = staticCompositionLocalOf { false }

val MaterialTheme.swadehColors: SwaDehExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalSwaDehColors.current

fun isSystemReducedMotion(context: Context): Boolean = try {
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    scale == 0f
} catch (_: Exception) {
    false
}

private val SwaDehLightColorScheme = lightColorScheme(
    primary = MedicalBluePrimary,
    onPrimary = Color.White,
    primaryContainer = MedicalBlueContainer,
    onPrimaryContainer = OnMedicalBlueContainer,
    secondary = SoftTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = SoftTealContainer,
    onSecondaryContainer = OnSoftTealContainer,
    tertiary = SoftMintAccent,
    onTertiary = Color.White,
    tertiaryContainer = SoftMintContainer,
    onTertiaryContainer = OnSoftMintContainer,
    background = ClinicalBackground,
    onBackground = InkPrimary,
    surface = ClinicalSurface,
    onSurface = InkPrimary,
    surfaceVariant = ClinicalSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = ClinicalOutline,
    outlineVariant = ClinicalOutlineVariant,
    error = EmergencyRed,
    onError = Color.White,
    errorContainer = EmergencyRedContainer,
    onErrorContainer = OnEmergencyRedContainer,
)

private val SwaDehDarkColorScheme = darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = Color(0xFF072351),
    primaryContainer = DarkBlueContainer,
    onPrimaryContainer = DarkOnBlueContainer,
    secondary = DarkTealSecondary,
    onSecondary = Color(0xFF042D2B),
    secondaryContainer = DarkTealContainer,
    onSecondaryContainer = DarkOnTealContainer,
    tertiary = DarkMintAccent,
    onTertiary = Color(0xFF052E1E),
    tertiaryContainer = DarkMintContainer,
    onTertiaryContainer = DarkOnMintContainer,
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF4F0909),
    errorContainer = Color(0xFF5D1313),
    onErrorContainer = Color(0xFFFFDAD6),
)

val SwaDehShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun SwaDehTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotionPref: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val effectiveReducedMotion = reducedMotionPref || isSystemReducedMotion(context)
    val colorScheme = if (darkTheme) SwaDehDarkColorScheme else SwaDehLightColorScheme
    val extended = if (darkTheme) DarkExtended else LightExtended

    CompositionLocalProvider(
        LocalSwaDehColors provides extended,
        LocalReducedMotion provides effectiveReducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SwaDehTypography,
            shapes = SwaDehShapes,
            content = content
        )
    }
}
