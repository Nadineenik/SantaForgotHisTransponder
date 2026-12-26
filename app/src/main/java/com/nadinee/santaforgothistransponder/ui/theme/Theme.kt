package com.nadinee.santaforgothistransponder.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AvionicsColors {
    val SkyTop = Color(0xFF1E6091)
    val SkyHorizon = Color(0xFF89C2D9)
    val RadarBg = Color(0xFF071A0E)
    val RadarGrid = Color(0xFF123D22)
    val ChristmasRed = Color(0xFFDC2626)
    val ChristmasGold = Color(0xFFF59E0B)
    val InstrumentBezel = Color(0xFF0F1216)

    val Primary = Color(0xFF4BE277)
    val OnPrimary = Color(0xFF003915)
    val PrimaryContainer = Color(0xFF22C55E)
    val OnPrimaryContainer = Color(0xFF004B1E)

    val Secondary = Color(0xFFFFB95F)
    val OnSecondary = Color(0xFF472A00)

    val Tertiary = Color(0xFFFFB4AC)
    val ErrorContainer = Color(0xFF93000A)
    val OnErrorContainer = Color(0xFFFFDAD6)

    val SurfaceLowest = Color(0xFF0A0E14)
    val Surface = Color(0xFF101419)
    val SurfaceLow = Color(0xFF181C22)
    val SurfaceContainer = Color(0xFF1C2026)
    val SurfaceHigh = Color(0xFF262A30)
    val SurfaceBright = Color(0xFF353940)
    val OnSurface = Color(0xFFDFE2EB)
    val OnSurfaceVariant = Color(0xFFBCCBB9)
    val OutlineVariant = Color(0xFF3D4A3D)
}

private val AvionicsDarkColorScheme = darkColorScheme(
    primary = AvionicsColors.Primary,
    onPrimary = AvionicsColors.OnPrimary,
    primaryContainer = AvionicsColors.PrimaryContainer,
    onPrimaryContainer = AvionicsColors.OnPrimaryContainer,
    secondary = AvionicsColors.Secondary,
    onSecondary = AvionicsColors.OnSecondary,
    tertiary = AvionicsColors.Tertiary,
    errorContainer = AvionicsColors.ErrorContainer,
    onErrorContainer = AvionicsColors.OnErrorContainer,
    background = AvionicsColors.Surface,
    onBackground = AvionicsColors.OnSurface,
    surface = AvionicsColors.Surface,
    onSurface = AvionicsColors.OnSurface,
    surfaceVariant = AvionicsColors.SurfaceContainer,
    onSurfaceVariant = AvionicsColors.OnSurfaceVariant,
    outlineVariant = AvionicsColors.OutlineVariant
)

val AvionicsTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun SantaFlightTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AvionicsDarkColorScheme,
        typography = AvionicsTypography,
        content = content
    )
}
