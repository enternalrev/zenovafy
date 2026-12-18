package com.zenovafy.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zenovafy.app.R

// UI UX Pro Max design system — "Dark audio + play green", Liquid Glass surfaces
val ZenBg = Color(0xFF0F0F23)
val ZenBgDeep = Color(0xFF0A0A1A)
val ZenCard = Color(0xFF1B1B30)
val ZenInk = Color(0xFF1E1B4B)
val ZenIndigo = Color(0xFF4338CA)
val ZenViolet = Color(0xFF6D5DF6)
val ZenAccent = Color(0xFF22C55E)
val ZenAccentLight = Color(0xFF4ADE80)
val ZenAccentDeep = Color(0xFF16A34A)
val ZenSky = Color(0xFF38BDF8)
val ZenFg = Color(0xFFF8FAFC)
val ZenMuted = Color(0xFF94A3B8)
val ZenMutedDim = Color(0xFF64748B)
val ZenBorder = Color(0xFF312E81)
val ZenMutedSurface = Color(0xFF27273B)
val ZenDanger = Color(0xFFEF4444)

val Righteous = FontFamily(Font(R.font.righteous_regular, FontWeight.Normal))
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

private val ZenColorScheme = darkColorScheme(
    primary = ZenIndigo,
    onPrimary = Color.White,
    primaryContainer = ZenInk,
    onPrimaryContainer = ZenFg,
    secondary = ZenAccent,
    onSecondary = Color(0xFF0F172A),
    tertiary = ZenSky,
    onTertiary = ZenBgDeep,
    background = ZenBg,
    onBackground = ZenFg,
    surface = ZenCard,
    onSurface = ZenFg,
    surfaceVariant = ZenMutedSurface,
    onSurfaceVariant = ZenMuted,
    outline = ZenBorder,
    error = ZenDanger,
    onError = Color.Black,
)

private val ZenTypography = Typography(
    displayLarge = TextStyle(fontFamily = Righteous, fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = 0.5.sp),
    displayMedium = TextStyle(fontFamily = Righteous, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = 0.4.sp),
    headlineLarge = TextStyle(fontFamily = Righteous, fontSize = 28.sp, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontFamily = Righteous, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.6.sp),
)

@Composable
fun ZenovafyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ZenColorScheme,
        typography = ZenTypography,
        content = content,
    )
}
