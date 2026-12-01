package com.h9smartdrive.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.h9smartdrive.app.R

@Immutable
internal data class H9SemanticColors(
    val secondaryBackground: Color,
    val ambient: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
    val critical: Color,
)

private val DarkSemanticColors = H9SemanticColors(
    secondaryBackground = Color(0xFF14161A),
    ambient = Color(0xFF292D34),
    divider = Color(0xFF292D33),
    success = Color(0xFF34C759),
    warning = Color(0xFFFFB340),
    critical = Color(0xFFFF453A),
)

private val LightSemanticColors = H9SemanticColors(
    secondaryBackground = Color(0xFFFFFFFF),
    ambient = Color(0xFFDDE1E6),
    divider = Color(0xFFE2E5E9),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    critical = Color(0xFFDC2626),
)

internal val LocalH9SemanticColors = staticCompositionLocalOf { DarkSemanticColors }

internal object H9Theme {
    val colors: H9SemanticColors
        @Composable get() = LocalH9SemanticColors.current
}

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF4599E8),
    onPrimary = Color(0xFF07131E),
    primaryContainer = Color(0xFF17283A),
    onPrimaryContainer = Color(0xFFDCEEFF),
    secondary = Color(0xFF9298A1),
    onSecondary = Color(0xFF08090B),
    secondaryContainer = Color(0xFF20242A),
    onSecondaryContainer = Color(0xFFF5F5F7),
    tertiary = Color(0xFF34C759),
    onTertiary = Color(0xFF041B0A),
    tertiaryContainer = Color(0xFF15331E),
    onTertiaryContainer = Color(0xFFD9F9E1),
    background = Color(0xFF08090B),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF08090B),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF14161A),
    onSurfaceVariant = Color(0xFF9298A1),
    outline = Color(0xFF292D33),
    outlineVariant = Color(0xFF292D33),
    error = Color(0xFFFF453A),
    onError = Color(0xFF1E0000),
    errorContainer = Color(0xFF42110E),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F0FF),
    onPrimaryContainer = Color(0xFF102A65),
    secondary = Color(0xFF6B7280),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFF1F4),
    onSecondaryContainer = Color(0xFF15181D),
    tertiary = Color(0xFF15803D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE1F4E7),
    onTertiaryContainer = Color(0xFF0A3C1D),
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF15181D),
    surface = Color(0xFFF7F8FA),
    onSurface = Color(0xFF15181D),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF6B7280),
    outline = Color(0xFFE2E5E9),
    outlineVariant = Color(0xFFE2E5E9),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFDE7E7),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val ArabicFont = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
)

private val NumericStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontFeatureSettings = "tnum",
)

private val H9Typography = Typography(
    displayLarge = NumericStyle.copy(fontSize = 92.sp, lineHeight = 96.sp, fontWeight = FontWeight.Medium),
    displayMedium = NumericStyle.copy(fontSize = 64.sp, lineHeight = 68.sp, fontWeight = FontWeight.Medium),
    displaySmall = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.SemiBold, fontSize = 44.sp, lineHeight = 50.sp),
    headlineLarge = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 44.sp),
    headlineMedium = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 38.sp),
    headlineSmall = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 30.sp),
    titleMedium = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 26.sp),
    titleSmall = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Normal, fontSize = 18.sp, lineHeight = 28.sp),
    bodyMedium = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodySmall = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelSmall = TextStyle(fontFamily = ArabicFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp),
)

private val H9Shapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
)

@Composable
internal fun H9AutomotiveTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalH9SemanticColors provides if (darkTheme) DarkSemanticColors else LightSemanticColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = H9Typography,
            shapes = H9Shapes,
            content = content,
        )
    }
}
