package com.cococopi.mchost.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cococopi.mchost.R

val Bg = Color(0xFF0D0F0D)
val Bg2 = Color(0xFF121512)
val Surface = Color(0xFF171A17)
val Surface2 = Color(0xFF222722)
val Surface3 = Color(0xFF2C322C)
val Line = Color(0xFF2E352E)
val Green = Color(0xFF63D64F)
val GreenBright = Color(0xFF8BF06F)
val GreenDim = Color(0xFF2F7D2A)
val GreenSoft = Color(0xFF1B331A)
val Text = Color(0xFFEDF1EC)
val Muted = Color(0xFF98A498)
val Red = Color(0xFFE2564C)
val RedDark = Color(0xFF7C2A25)
val Gold = Color(0xFFEFC24A)
val Cyan = Color(0xFF5CC8DA)
val Purple = Color(0xFFB07CE8)

val PixelFont = FontFamily(
    Font(R.font.silkscreen_regular, FontWeight.Normal),
    Font(R.font.silkscreen_bold, FontWeight.Bold)
)

val ConsoleFont = FontFamily.Monospace

private val McColors = darkColorScheme(
    primary = Green,
    onPrimary = Color(0xFF08210A),
    primaryContainer = GreenSoft,
    onPrimaryContainer = GreenBright,
    secondary = Green,
    onSecondary = Color(0xFF08210A),
    background = Bg,
    onBackground = Text,
    surface = Surface,
    onSurface = Text,
    surfaceVariant = Surface2,
    onSurfaceVariant = Muted,
    outline = Line,
    error = Red,
    onError = Color.White
)

private val McTypography = Typography(
    displayLarge = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
    displayMedium = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    displaySmall = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    headlineLarge = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 29.sp),
    headlineMedium = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    headlineSmall = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp),
    titleLarge = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    titleMedium = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    titleSmall = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 11.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = PixelFont, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = PixelFont, fontSize = 11.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = PixelFont, fontSize = 9.sp, lineHeight = 14.sp)
)

private val McShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(9.dp),
    medium = RoundedCornerShape(13.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun McHostTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = McColors,
        typography = McTypography,
        shapes = McShapes,
        content = content
    )
}
