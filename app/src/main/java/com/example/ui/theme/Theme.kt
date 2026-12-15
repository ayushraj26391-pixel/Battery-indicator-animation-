package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticBatteryColors(
    val chargeGreen: Color,
    val neonCyan: Color,
    val solarAmber: Color,
    val emberRed: Color,
    val plasmaPurple: Color,
    val iosBlue: Color
)

val LocalSemanticBatteryColors = staticCompositionLocalOf {
    SemanticBatteryColors(
        chargeGreen = EmeraldCharge,
        neonCyan = ElectricCyan,
        solarAmber = SolarAmber,
        emberRed = EmberCoral,
        plasmaPurple = PlasmaViolet,
        iosBlue = DeepAzure
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnElectricCyan,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = OnElectricCyanContainer,
    secondary = EmeraldCharge,
    onSecondary = OnEmeraldCharge,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = OnEmeraldContainer,
    tertiary = PlasmaViolet,
    onTertiary = OnPlasmaViolet,
    tertiaryContainer = PlasmaContainer,
    onTertiaryContainer = OnPlasmaContainer,
    background = ObsidianCanvas,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline.copy(alpha = 0.5f),
    error = EmberCoral,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = CyanPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = OnElectricCyanContainer,
    onPrimaryContainer = OnElectricCyan,
    secondary = EmeraldSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = OnEmeraldContainer,
    onSecondaryContainer = OnEmeraldCharge,
    tertiary = VioletTertiaryLight,
    onTertiary = Color.White,
    tertiaryContainer = OnPlasmaContainer,
    onTertiaryContainer = OnPlasmaViolet,
    background = CloudCanvas,
    onBackground = TextPrimaryLight,
    surface = CloudSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = CloudSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = CloudSurface,
    surfaceContainer = CloudSurfaceHigh,
    surfaceContainerHigh = CloudOutline,
    outline = CloudOutline,
    outlineVariant = CloudOutline.copy(alpha = 0.6f),
    error = EmberCoral,
    onError = Color.White
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BatteryIndicatorTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = darkTheme || systemDark
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        useDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val semanticColors = SemanticBatteryColors(
        chargeGreen = EmeraldCharge,
        neonCyan = ElectricCyan,
        solarAmber = SolarAmber,
        emberRed = EmberCoral,
        plasmaPurple = PlasmaViolet,
        iosBlue = DeepAzure
    )

    CompositionLocalProvider(LocalSemanticBatteryColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
