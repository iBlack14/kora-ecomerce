package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode

private val KoraLightColorScheme = lightColorScheme(
    primary = KoraVioletPrimary,
    onPrimary = Color.White,
    primaryContainer = KoraLavenderSoft,
    onPrimaryContainer = KoraVioletPrimary,
    secondary = KoraCoralBright,
    onSecondary = Color.White,
    secondaryContainer = KoraPeachSoft,
    onSecondaryContainer = KoraPlumInk,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = EmeraldSuccess,
    background = KoraCreamBg,
    onBackground = KoraPlumInk,
    surface = KoraPureWhite,
    onSurface = KoraPlumInk,
    surfaceVariant = Color(0xFFF7F2FA),
    onSurfaceVariant = KoraPlumSecondary,
    surfaceContainerLowest = KoraPureWhite,
    surfaceContainerLow = KoraCreamBg,
    surfaceContainer = KoraLavenderSoft,
    surfaceContainerHigh = KoraPeachSoft,
    outline = KoraWarmOutline,
    outlineVariant = KoraLavenderSoft,
    error = KoraCoralBright,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFFB33224)
)

private val KoraDarkColorScheme = darkColorScheme(
    primary = KoraDarkViolet,
    onPrimary = KoraDarkBg,
    primaryContainer = KoraDarkLavenderContainer,
    onPrimaryContainer = KoraLavenderSoft,
    secondary = KoraCoralBright,
    onSecondary = KoraDarkBg,
    secondaryContainer = KoraDarkPeachContainer,
    onSecondaryContainer = KoraPeachSoft,
    tertiary = EmeraldSuccess,
    onTertiary = KoraDarkBg,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = Color(0xFF6EE7B7),
    background = KoraDarkBg,
    onBackground = KoraDarkTextPrimary,
    surface = KoraDarkSurface,
    onSurface = KoraDarkTextPrimary,
    surfaceVariant = KoraDarkElevated,
    onSurfaceVariant = KoraDarkTextSecondary,
    surfaceContainerLowest = KoraDarkBg,
    surfaceContainerLow = KoraDarkSurface,
    surfaceContainer = KoraDarkElevated,
    surfaceContainerHigh = KoraDarkBorder,
    outline = KoraDarkBorder,
    outlineVariant = KoraDarkElevated,
    error = KoraCoralBright,
    onError = KoraDarkBg,
    errorContainer = CoralContainerDark,
    onErrorContainer = KoraPeachSoft
)

val KoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KoraTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) KoraDarkColorScheme else KoraLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KoraTypography,
        shapes = KoraShapes,
        content = content
    )
}
