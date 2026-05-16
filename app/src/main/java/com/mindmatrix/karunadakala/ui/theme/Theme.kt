package com.mindmatrix.karunadakala.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary           = Primary,
    onPrimary         = OnPrimary,
    primaryContainer  = PrimaryLight,
    onPrimaryContainer= PrimaryDark,
    secondary         = KarnatakaRed,
    onSecondary       = OnPrimary,
    secondaryContainer= Color(0xFFFFCDD2),
    onSecondaryContainer = KarnatakaDarkRed,
    tertiary          = KarnatakaYellow,
    onTertiary        = OnBackground,
    background        = Background,
    onBackground      = OnBackground,
    surface           = Surface,
    onSurface         = OnBackground,
    surfaceVariant    = SurfaceVariant,
    onSurfaceVariant  = OnSurfaceVariant,
    outline           = Divider,
    error             = KarnatakaRed
)

val AppTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 32.sp),
    displayMedium= TextStyle(fontWeight = FontWeight.Bold,   fontSize = 26.sp),
    headlineLarge= TextStyle(fontWeight = FontWeight.Bold,   fontSize = 22.sp),
    headlineMedium=TextStyle(fontWeight = FontWeight.SemiBold,fontSize=18.sp),
    titleLarge   = TextStyle(fontWeight = FontWeight.SemiBold,fontSize=16.sp),
    titleMedium  = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium   = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium  = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 10.sp),
)

@Composable
fun KarunadaKalaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,   // single scheme for internship demo clarity
        typography  = AppTypography,
        content     = content
    )
}
