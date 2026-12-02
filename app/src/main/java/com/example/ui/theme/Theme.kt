package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val WaslDarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = Color.White,
    primaryContainer = DeepVioletContainer,
    onPrimaryContainer = SoftLavender,
    secondary = VibrantOrange,
    onSecondary = Color.White,
    secondaryContainer = DeepAmberContainer,
    onSecondaryContainer = WarmSunset,
    tertiary = AquaMint,
    onTertiary = PureDark,
    background = DeepObsidian,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PureDark,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = ElevatedSurface,
    surfaceContainerHigh = CardSurface,
    surfaceContainerHighest = Color(0xFF2A2A46),
    outline = SubtleBorder,
    outlineVariant = Color(0xFF23233A),
    error = SkipCrimson,
    onError = Color.White
)

private val WaslShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WaslTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = WaslDarkColorScheme,
            typography = WaslTypography,
            shapes = WaslShapes,
            content = content
        )
    }
}
