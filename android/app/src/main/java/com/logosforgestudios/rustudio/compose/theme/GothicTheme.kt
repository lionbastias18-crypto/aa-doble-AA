package com.logosforgestudios.rustudio.compose.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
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
import com.logosforgestudios.rustudio.R

object GothicPalette {
    val VoidBlack = Color(0xFF040405)
    val Obsidian = Color(0xFF0A0A0D)
    val Velvet = Color(0xFF111116)
    val CryptSurface = Color(0xFF16161C)
    val ElevatedSlate = Color(0xFF1E1E26)
    val Hairline = Color(0xFF282832)
    val SilverRim = Color(0xFF454554)
    val AshMuted = Color(0xFF757584)
    val SilverText = Color(0xFFB8B8C4)
    val BoneWhite = Color(0xFFF3F3F7)
    val PureIvory = Color(0xFFFFFFFF)
}

val GothicCursiveFontFamily = FontFamily(
    Font(R.font.great_vibes, FontWeight.Normal)
)

private val GothicDarkColorScheme = darkColorScheme(
    primary = GothicPalette.BoneWhite,
    onPrimary = GothicPalette.VoidBlack,
    primaryContainer = GothicPalette.ElevatedSlate,
    onPrimaryContainer = GothicPalette.PureIvory,
    secondary = GothicPalette.SilverText,
    onSecondary = GothicPalette.VoidBlack,
    secondaryContainer = GothicPalette.CryptSurface,
    onSecondaryContainer = GothicPalette.BoneWhite,
    tertiary = GothicPalette.AshMuted,
    onTertiary = GothicPalette.VoidBlack,
    background = GothicPalette.VoidBlack,
    onBackground = GothicPalette.BoneWhite,
    surface = GothicPalette.Obsidian,
    onSurface = GothicPalette.BoneWhite,
    surfaceVariant = GothicPalette.CryptSurface,
    onSurfaceVariant = GothicPalette.SilverText,
    surfaceContainerLowest = GothicPalette.VoidBlack,
    surfaceContainerLow = GothicPalette.Obsidian,
    surfaceContainer = GothicPalette.Velvet,
    surfaceContainerHigh = GothicPalette.CryptSurface,
    surfaceContainerHighest = GothicPalette.ElevatedSlate,
    outline = GothicPalette.SilverRim,
    outlineVariant = GothicPalette.Hairline,
    error = Color(0xFFD0C4C8),
    onError = GothicPalette.VoidBlack
)

private val GothicShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private val GothicTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = GothicCursiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 54.sp,
        lineHeight = 60.sp,
        letterSpacing = 1.sp
    ),
    displayMedium = TextStyle(
        fontFamily = GothicCursiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = 0.5.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.4.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.3.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.8.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp
    )
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RustudioGothicTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = GothicDarkColorScheme,
        shapes = GothicShapes,
        typography = GothicTypography,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}
