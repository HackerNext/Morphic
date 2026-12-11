package com.morphic.studio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.morphic.studio.R

object MechColors {
    val Canvas = Color(0xFF0A0B0D)         // Matte carbon black
    val Chassis = Color(0xFF121418)        // Machined dark aluminum card
    val Plate = Color(0xFF191C22)          // Raised interactive plate
    val RecessedWell = Color(0xFF0D0F13)   // Recessed search / code well
    val Hairline = Color(0xFF252A34)       // Razor-sharp 1dp divider
    val HairlineBright = Color(0xFF363D4B) // Active frame border
    val SignalOrange = Color(0xFFFF5500)   // Precision mechanical accent
    val SignalAmber = Color(0xFFFFA52F)    // Secondary tactile highlight
    val PhosphorMint = Color(0xFF00E5A0)   // Live telemetry / sync LED
    val CyanSpec = Color(0xFF38BDF8)       // Technical spec tag accent
    val DangerRed = Color(0xFFFF4D4F)
    val TextPrimary = Color(0xFFEEF1F6)    // Crisp titanium off-white
    val TextSecondary = Color(0xFF8C94A6)  // Steel secondary
    val TextMuted = Color(0xFF565E6F)      // Coordinate & index dim
}

private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val SpaceGroteskFamily = FontFamily(
    Font(googleFont = GoogleFont("Space Grotesk"), fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Space Grotesk"), fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Space Grotesk"), fontProvider = fontProvider, weight = FontWeight.Bold)
)

val PlusJakartaFamily = FontFamily(
    Font(googleFont = GoogleFont("Plus Jakarta Sans"), fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Plus Jakarta Sans"), fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Plus Jakarta Sans"), fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Plus Jakarta Sans"), fontProvider = fontProvider, weight = FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(googleFont = GoogleFont("JetBrains Mono"), fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("JetBrains Mono"), fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("JetBrains Mono"), fontProvider = fontProvider, weight = FontWeight.SemiBold)
)

private val MorphicMechScheme = darkColorScheme(
    primary = MechColors.SignalOrange,
    onPrimary = Color(0xFF0A0B0D),
    secondary = MechColors.PhosphorMint,
    onSecondary = Color(0xFF041A12),
    tertiary = MechColors.CyanSpec,
    background = MechColors.Canvas,
    onBackground = MechColors.TextPrimary,
    surface = MechColors.Chassis,
    onSurface = MechColors.TextPrimary,
    surfaceVariant = MechColors.RecessedWell,
    onSurfaceVariant = MechColors.TextSecondary,
    outline = MechColors.Hairline,
    error = MechColors.DangerRed
)

val MorphicTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 9.5.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun MorphicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MorphicMechScheme,
        typography = MorphicTypography,
        content = content
    )
}
