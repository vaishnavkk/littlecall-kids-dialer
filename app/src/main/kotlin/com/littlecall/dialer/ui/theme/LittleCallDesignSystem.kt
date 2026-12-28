package com.littlecall.dialer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class TactileCardPalette(
    val name: String,
    val surface: Color,
    val surfaceHighlight: Color,
    val border: Color,
    val lip: Color,
    val secondaryText: Color,
)

object LittleCallColors {
    // Warm storybook base palette
    val CreamBackground = Color(0xFFFFFBF2)
    val ParentSurface = Color(0xFFF6F4EE)
    val SurfaceWhite = Color(0xFFFFFFFF)
    val DeepInk = Color(0xFF1E293B)
    val MutedSlate = Color(0xFF64748B)
    val SubtleBorder = Color(0xFFE7DFD0)
    val WarmDivider = Color(0xFFEDE6D8)

    // Tactile Call Pill (Duolingo-inspired crisp green)
    val CallGreenTop = Color(0xFF58CC02)
    val CallGreen = Color(0xFF46B500)
    val CallGreenLip = Color(0xFF2F8500)
    val CallGreenSoftBg = Color(0xFFE7F9D7)
    val CallGreenSoftBorder = Color(0xFF9FE06B)
    val CallGreenDarkText = Color(0xFF2C7A00)

    // Countdown Warm Sunset (Amber -> Orange -> Coral) & Connecting Emerald
    val AmberTop = Color(0xFFFFB32E)
    val AmberMid = Color(0xFFFF7A2F)
    val AmberBottom = Color(0xFFEF5941)
    val CallingTop = Color(0xFF58CC02)
    val CallingMid = Color(0xFF28B86A)
    val CallingBottom = Color(0xFF0D9488)

    // Cancel Red
    val CancelRed = Color(0xFFDC2626)
    val CancelRedLip = Color(0xFF991B1B)

    // Calm Parent Mode accent
    val ParentBlue = Color(0xFF1D4ED8)
    val ParentBlueSoft = Color(0xFFEFF6FF)
    val ParentBlueBorder = Color(0xFFBFDBFE)

    // Mascot Pip colors
    val PipBody = Color(0xFFFFD447)
    val PipBodyShade = Color(0xFFF5B800)
    val PipBelly = Color(0xFFFFF7D6)
    val PipWing = Color(0xFFFFC107)
    val PipBeak = Color(0xFFFF7A18)
    val PipBeakShade = Color(0xFFE05A00)
    val PipCheek = Color(0xFFFF9AA2)
    val PipFeet = Color(0xFFFF8C2B)

    // 6 curated pastel-vibrant 3D card pairs
    val CardPalettes: List<TactileCardPalette> = listOf(
        // Coral
        TactileCardPalette(
            name = "Coral",
            surface = Color(0xFFFFF0EE),
            surfaceHighlight = Color(0xFFFFF7F6),
            border = Color(0xFFFDBFB6),
            lip = Color(0xFFEB8B7E),
            secondaryText = Color(0xFF9A3E33),
        ),
        // Sky
        TactileCardPalette(
            name = "Sky",
            surface = Color(0xFFECF8FF),
            surfaceHighlight = Color(0xFFF5FBFF),
            border = Color(0xFFA9DCFA),
            lip = Color(0xFF5AB1E8),
            secondaryText = Color(0xFF1E5F8A),
        ),
        // Mint
        TactileCardPalette(
            name = "Mint",
            surface = Color(0xFFEBFAF2),
            surfaceHighlight = Color(0xFFF4FDF8),
            border = Color(0xFF9EE4BE),
            lip = Color(0xFF4BB87E),
            secondaryText = Color(0xFF1D6B44),
        ),
        // Lavender
        TactileCardPalette(
            name = "Lavender",
            surface = Color(0xFFF4F0FF),
            surfaceHighlight = Color(0xFFF9F7FF),
            border = Color(0xFFCBBBF8),
            lip = Color(0xFF9074DF),
            secondaryText = Color(0xFF4F3794),
        ),
        // Buttercup
        TactileCardPalette(
            name = "Buttercup",
            surface = Color(0xFFFFF9E6),
            surfaceHighlight = Color(0xFFFFFCF2),
            border = Color(0xFFF9DC82),
            lip = Color(0xFFDFAD24),
            secondaryText = Color(0xFF836000),
        ),
        // Peach
        TactileCardPalette(
            name = "Peach",
            surface = Color(0xFFFFF2E6),
            surfaceHighlight = Color(0xFFFFF8F2),
            border = Color(0xFFFAC697),
            lip = Color(0xFFE89045),
            secondaryText = Color(0xFF8D470F),
        ),
    )

    val AvatarFallbacks: List<Color> = listOf(
        Color(0xFF2563EB),
        Color(0xFF0D9488),
        Color(0xFFF59E0B),
        Color(0xFF7C3AED),
        Color(0xFFEC4899),
        Color(0xFF16A34A),
    )
}

object LittleCallDimens {
    val CardCornerRadius = 28.dp
    val CardLipHeight = 5.dp
    val CardMinHeight = 96.dp
    val AvatarSize = 76.dp
    val ParentCardRadius = 20.dp
    val ScreenHorizontalPadding = 16.dp
}

object LittleCallTextStyles {
    private val RoundedFallbackFamily = FontFamily.SansSerif

    val KidAppTitle = TextStyle(
        fontFamily = RoundedFallbackFamily,
        fontWeight = FontWeight.Black,
        fontSize = 23.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.2.sp,
        color = LittleCallColors.DeepInk,
    )

    val KidContactName = TextStyle(
        fontFamily = RoundedFallbackFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.25.sp,
        color = LittleCallColors.DeepInk,
    )

    val KidBadge = TextStyle(
        fontFamily = RoundedFallbackFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 13.sp,
        letterSpacing = 0.3.sp,
    )

    val MascotCaption = TextStyle(
        fontFamily = RoundedFallbackFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp,
        color = LittleCallColors.DeepInk,
    )

    val ParentSectionTitle = TextStyle(
        fontFamily = RoundedFallbackFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.6.sp,
        color = LittleCallColors.MutedSlate,
    )

    val ParentCardTitle = TextStyle(
        fontFamily = RoundedFallbackFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
        color = LittleCallColors.DeepInk,
    )
}
