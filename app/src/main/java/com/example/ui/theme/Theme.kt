package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = BrightCobalt,
    onPrimary = Color.White,
    primaryContainer = MistBlue,
    onPrimaryContainer = DeepSapphire,
    secondary = ElectricCyan,
    onSecondary = DeepSapphire,
    secondaryContainer = IceCyan,
    onSecondaryContainer = DeepSapphire,
    tertiary = OceanTeal,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkMuted,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorCoral,
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FBFF),
    surfaceContainer = Color(0xFFEFF6FF),
    surfaceContainerHigh = Color(0xFFE4F0FE),
    surfaceContainerHighest = Color(0xFFD8E9FD)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4BA3FF),
    onPrimary = DeepSapphire,
    primaryContainer = Color(0xFF0E3A78),
    onPrimaryContainer = Color(0xFFD6ECFF),
    secondary = SkyAqua,
    onSecondary = DeepSapphire,
    secondaryContainer = Color(0xFF084B66),
    onSecondaryContainer = IceCyan,
    tertiary = Color(0xFF2DD4BF),
    onTertiary = DeepSapphire,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorCoralDark,
    onError = DeepSapphire,
    surfaceContainerLowest = Color(0xFF030C18),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF0E233F),
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF19365E)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun DailyTranslatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
