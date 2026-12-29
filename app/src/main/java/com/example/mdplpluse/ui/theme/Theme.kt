package com.example.mdplpluse.ui.theme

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
import com.example.mdplpluse.R

val AlpineNight = Color(0xFF070B12)
val PhotoPlaceholderDark = Color(0xFF0A0A0C)
val ObsidianSlate = Color(0xFF0D1420)
val DeepFjord = Color(0xFF131D2D)
val GlacierCyan = Color(0xFF58C4FF)
val GlacierCyanSoft = Color(0xFF8CD9FF)
val SummitAmber = Color(0xFFFFB84D)
val FrostWhite = Color(0xFFF8FAFC)
val MistGray = Color(0xFFB4C2D4)
val SlateMuted = Color(0xFF7D8FA8)

val SafeEmerald = Color(0xFF34D399)
val CautionGold = Color(0xFFFBBF24)
val DangerCoral = Color(0xFFF87171)

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

private val MdplDarkScheme = darkColorScheme(
    primary = GlacierCyan,
    onPrimary = Color(0xFF04131E),
    primaryContainer = Color(0xFF113049),
    onPrimaryContainer = FrostWhite,
    secondary = SummitAmber,
    onSecondary = Color(0xFF211400),
    secondaryContainer = Color(0xFF3B280B),
    onSecondaryContainer = Color(0xFFFFDEA8),
    tertiary = SafeEmerald,
    onTertiary = Color(0xFF042117),
    background = AlpineNight,
    onBackground = FrostWhite,
    surface = ObsidianSlate,
    onSurface = FrostWhite,
    surfaceVariant = DeepFjord,
    onSurfaceVariant = MistGray,
    outline = Color(0x33FFFFFF),
    error = DangerCoral,
    onError = Color(0xFF2D0707)
)

val MdplTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.8).sp
    ),
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

val MdplShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MdplPluseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MdplDarkScheme,
        typography = MdplTypography,
        shapes = MdplShapes,
        content = content
    )
}
