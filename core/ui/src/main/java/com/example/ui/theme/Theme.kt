package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.util.constants.AppColors

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00D2FF),
    onPrimary = Color(0xFF071018),
    primaryContainer = Color(0xFF12303A),
    onPrimaryContainer = Color(0xFFA5F0FF),

    secondary = Color(0xFFFF9F2E),
    onSecondary = Color(0xFF201307),
    secondaryContainer = Color(0xFF3A2614),
    onSecondaryContainer = Color(0xFFFFD7A8),

    tertiary = Color(0xFF2EE59D),
    onTertiary = Color(0xFF041C14),
    tertiaryContainer = Color(0xFF12382A),
    onTertiaryContainer = Color(0xFFA8F5D3),

    background = AppColors.BlackBackground,
    onBackground = AppColors.WhiteLetter,

    surface = Color(0xFF141921),
    onSurface = AppColors.WhiteLetter,

    surfaceVariant = Color(0xFF1C232E),
    onSurfaceVariant = Color(0xFF9FB0C4),

    surfaceContainerLowest = Color(0xFF070A0D),
    surfaceContainerLow = Color(0xFF0B0E12),
    surfaceContainer = Color(0xFF141921),
    surfaceContainerHigh = Color(0xFF1C232E),
    surfaceContainerHighest = Color(0xFF283241),

    outline = Color(0xFF283241),
    outlineVariant = Color(0xFF1F2733),

    error = Color(0xFFFF6B6B),
    onError = AppColors.WhiteLetter,
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0369A1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8F4FF),
    onPrimaryContainer = Color(0xFF083344),
    secondary = Color(0xFFC2410C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4C7),
    onSecondaryContainer = Color(0xFF431407),
    tertiary = Color(0xFF047857),
    onTertiary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE6EDF5),
    onSurfaceVariant = Color(0xFF334155),

    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F8FC),
    surfaceContainer = Color(0xFFEFF3F9),
    surfaceContainerHigh = Color(0xFFE8EEF7),
    surfaceContainerHighest = Color(0xFFE0E8F4),

    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),

    error = Color(0xFFBA1A1A),
    onError = AppColors.WhiteLetter,
)

@Composable
fun TransposeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
