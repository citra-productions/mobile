package com.citraproductions.citrapoint.core.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Design tokens dari Figma (colors/primary/*) ----
val Navy = Color(0xFF1A3673)       // primary/500
val NavyDark = Color(0xFF0E214C)   // primary/700
val NavyDeep = Color(0xFF030B22)   // primary/900
val CitraBlue = Color(0xFF3B82C4)
val CitraRed = Color(0xFFD93A2B)
val WaGreen = Color(0xFF25D366)

private val Light = lightColorScheme(
    primary = Navy, onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EDF5), onPrimaryContainer = Color(0xFF304F85),
    secondary = CitraBlue, onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F0FB), onSecondaryContainer = Color(0xFF0B4A7A),
    tertiary = CitraRed, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDE7E4), onTertiaryContainer = Color(0xFF5C140D),
    background = Color.White, onBackground = NavyDeep,
    surface = Color.White, onSurface = NavyDeep,
    surfaceVariant = Color(0xFFF4F5F7), onSurfaceVariant = Color(0xFF525252), // gray-1
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8F9FB),
    surfaceContainer = Color(0xFFF2F4F7),
    surfaceContainerHigh = Color(0xFFE9EDF3),
    surfaceContainerHighest = Color(0xFFE1E7EF),
    outline = Color(0xFFC7CEDB),        // gray-3
    outlineVariant = Color(0xFFE2E6EE)  // primary/100
)

private val Dark = darkColorScheme(
    primary = Color(0xFF9DB4FF), onPrimary = Color(0xFF0B1B4D),
    primaryContainer = Color(0xFF1F2B4D), onPrimaryContainer = Color(0xFFC7D4FF),
    secondary = Color(0xFF8FC7F5), onSecondary = Color(0xFF062B4A),
    secondaryContainer = Color(0xFF123A5A), onSecondaryContainer = Color(0xFFCBE6FF),
    tertiary = Color(0xFFFFB4A8), onTertiary = Color(0xFF690005),
    tertiaryContainer = Color(0xFF5C140D), onTertiaryContainer = Color(0xFFFFDAD4),
    background = Color(0xFF0F1320), onBackground = Color(0xFFE6E9F2),
    surface = Color(0xFF0F1320), onSurface = Color(0xFFE6E9F2),
    surfaceVariant = Color(0xFF1B2030), onSurfaceVariant = Color(0xFFA9B0C0),
    surfaceContainerLowest = Color(0xFF0B0F1A),
    surfaceContainerLow = Color(0xFF151A28),
    surfaceContainer = Color(0xFF1A2030),
    surfaceContainerHigh = Color(0xFF222A3D),
    surfaceContainerHighest = Color(0xFF2B344A),
    outline = Color(0xFF3A4157), outlineVariant = Color(0xFF2B3248)
)

private val CitraTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp, lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 13.sp, lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 16.sp
    )
)

private val CitraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val ColorScheme.isLight get() = background.luminance() > 0.5f

val ColorScheme.navInactive get() = if (isLight) Color(0xFF8791A3) else Color(0xFF8E97AB)
val ColorScheme.navBorder get() = if (isLight) Color(0xFFEBEDF2) else outlineVariant
val ColorScheme.priceColor get() = if (isLight) NavyDark else primary

@Composable
fun CitraTheme(dark: Boolean, english: Boolean = false, content: @Composable () -> Unit) =
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        typography = CitraTypography,
        shapes = CitraShapes
    ) {
        CompositionLocalProvider(LocalEnglish provides english, content = content)
    }
