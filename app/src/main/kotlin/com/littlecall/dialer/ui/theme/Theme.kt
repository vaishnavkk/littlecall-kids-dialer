package com.littlecall.dialer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LittleCallStorybookScheme = lightColorScheme(
    primary = LittleCallColors.ParentBlue,
    onPrimary = Color.White,
    primaryContainer = LittleCallColors.ParentBlueSoft,
    onPrimaryContainer = LittleCallColors.ParentBlue,
    secondary = LittleCallColors.CallGreen,
    onSecondary = Color.White,
    secondaryContainer = LittleCallColors.CallGreenSoftBg,
    onSecondaryContainer = LittleCallColors.CallGreenDarkText,
    tertiary = LittleCallColors.AmberBottom,
    onTertiary = LittleCallColors.DeepInk,
    background = LittleCallColors.CreamBackground,
    onBackground = LittleCallColors.DeepInk,
    surface = LittleCallColors.SurfaceWhite,
    onSurface = LittleCallColors.DeepInk,
    surfaceVariant = Color(0xFFF1ECE2),
    onSurfaceVariant = LittleCallColors.MutedSlate,
    outline = LittleCallColors.SubtleBorder,
    outlineVariant = LittleCallColors.WarmDivider,
    error = LittleCallColors.CancelRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFEDED),
    onErrorContainer = LittleCallColors.CancelRedLip,
)

@Composable
fun LittleCallTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LittleCallStorybookScheme,
        typography = Typography,
        content = content,
    )
}
