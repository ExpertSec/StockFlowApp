package com.example.warehousemanagement.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ─── Color Palette ─────────────────────────────────────────────────────────────
object WMSColors {
    val Primary        = Color(0xFF1A73E8)
    val PrimaryDark    = Color(0xFF1557B0)
    val Secondary      = Color(0xFF00BCD4)
    val Accent         = Color(0xFFFF6D00)

    val Success        = Color(0xFF4CAF50)
    val Warning        = Color(0xFFFF9800)
    val Error          = Color(0xFFF44336)
    val Info           = Color(0xFF2196F3)

    val Surface        = Color(0xFFF8FAFC)
    val SurfaceDark    = Color(0xFF1E2A3A)
    val Background     = Color(0xFFEEF2F7)
    val BackgroundDark = Color(0xFF0F1923)

    val CardLight      = Color(0xFFFFFFFF)
    val CardDark       = Color(0xFF1C2B3A)

    val TextPrimary    = Color(0xFF0D1B2A)
    val TextSecondary  = Color(0xFF4A6274)
    val TextLight      = Color(0xFF8FA8BC)

    val DividerLight   = Color(0xFFE5EAF0)
    val DividerDark    = Color(0xFF2A3D50)
}

private val LightColorScheme = lightColorScheme(
    primary           = WMSColors.Primary,
    onPrimary         = Color.White,
    primaryContainer  = Color(0xFFD6E4FF),
    secondary         = WMSColors.Secondary,
    onSecondary       = Color.White,
    tertiary          = WMSColors.Accent,
    background        = WMSColors.Background,
    onBackground      = WMSColors.TextPrimary,
    surface           = WMSColors.CardLight,
    onSurface         = WMSColors.TextPrimary,
    surfaceVariant    = WMSColors.Surface,
    outline           = WMSColors.DividerLight,
    error             = WMSColors.Error,
)

private val DarkColorScheme = darkColorScheme(
    primary           = Color(0xFF82B1FF),
    onPrimary         = Color(0xFF0D47A1),
    primaryContainer  = Color(0xFF1557B0),
    secondary         = Color(0xFF80DEEA),
    onSecondary       = Color(0xFF006064),
    tertiary          = Color(0xFFFFAB40),
    background        = WMSColors.BackgroundDark,
    onBackground      = Color(0xFFE8F0F7),
    surface           = WMSColors.CardDark,
    onSurface         = Color(0xFFE8F0F7),
    surfaceVariant    = WMSColors.SurfaceDark,
    outline           = WMSColors.DividerDark,
    error             = Color(0xFFEF9A9A),
)

@Composable
fun WMSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = WMSTypography,
        content     = content
    )
}

val WMSTypography = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 32.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 26.sp),
    displaySmall  = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    headlineMedium= TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp),
    titleLarge    = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    titleMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp),
    titleSmall    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 13.sp),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp),
    bodySmall     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 13.sp),
    labelMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 10.sp),
)