package com.example.itshopapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = RedPrimary,
    onPrimary = Color.White,
    primaryContainer = RedSoftContainer,
    onPrimaryContainer = RedDarkText,
    secondary = Color(0xFF374151),
    onSecondary = Color.White,
    secondaryContainer = LightSlateContainer,
    onSecondaryContainer = InkBlack,
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = LightBackground,
    onBackground = InkBlack,
    surface = LightSurface,
    onSurface = InkBlack,
    onSurfaceVariant = MutedGray,
    surfaceContainerLowest = LightGrayCanvas,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSlateContainer,
    surfaceContainerHighest = Color(0xFFE5E7EB),
    outline = Color(0xFFD1D5DB),
    outlineVariant = LightGrayBorder,
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun ITShopAppTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
