package com.rahat.clovergrid.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Shared font family stack for Clover Grid.
 *
 * Uses the platform geometric/humanist sans fallback which renders both Latin and Bengali
 * glyphs cleanly across Android API 26–37 with zero APK bloat and crisp legibility.
 */
private val CloverSansFamily: FontFamily = FontFamily.SansSerif

/**
 * Builds a [TextStyle] with a generous Bengali-safe line-height ratio so vowel signs
 * (কার) and conjunct descenders (ফলা) never clip vertically.
 */
private fun cloverTextStyle(
    fontSize: TextUnit,
    lineHeightMultiplier: Float,
    fontWeight: FontWeight,
    letterSpacing: TextUnit = 0.sp,
    fontFeatureSettings: String? = null,
): TextStyle = TextStyle(
    fontFamily = CloverSansFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = (fontSize.value * lineHeightMultiplier).sp,
    letterSpacing = letterSpacing,
    fontFeatureSettings = fontFeatureSettings,
)

private const val HEADING_LINE_HEIGHT_RATIO = 1.35f
private const val BODY_LINE_HEIGHT_RATIO = 1.60f
private const val LABEL_LINE_HEIGHT_RATIO = 1.40f
private const val TABULAR_NUMBERS = "tnum"

/**
 * Material 3 Expressive baseline 15-style [Typography] scale for Clover Grid.
 *
 * Tuned to a balanced Major Second–inspired vertical rhythm and paired with
 * [EmphasizedTextStyles], this delivers the full 30-style M3 Expressive hierarchy
 * while maintaining generous Bengali-safe vertical metrics (`1.35x` headings, `1.6x` body)
 * so matras/kars (কার) and conjunct descenders (ফলা) never clip.
 */
val CloverTypography: Typography = Typography(
    displayLarge = cloverTextStyle(
        fontSize = 57.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.25).sp,
    ),
    displayMedium = cloverTextStyle(
        fontSize = 45.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    displaySmall = cloverTextStyle(
        fontSize = 36.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    headlineLarge = cloverTextStyle(
        fontSize = 32.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    headlineMedium = cloverTextStyle(
        fontSize = 28.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    headlineSmall = cloverTextStyle(
        fontSize = 24.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    titleLarge = cloverTextStyle(
        fontSize = 22.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
    titleMedium = cloverTextStyle(
        fontSize = 16.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = cloverTextStyle(
        fontSize = 14.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = cloverTextStyle(
        fontSize = 16.sp,
        lineHeightMultiplier = BODY_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.5.sp,
    ),
    bodyMedium = cloverTextStyle(
        fontSize = 14.sp,
        lineHeightMultiplier = BODY_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.25.sp,
    ),
    bodySmall = cloverTextStyle(
        fontSize = 12.sp,
        lineHeightMultiplier = BODY_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.4.sp,
    ),
    labelLarge = cloverTextStyle(
        fontSize = 14.sp,
        lineHeightMultiplier = LABEL_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = cloverTextStyle(
        fontSize = 12.sp,
        lineHeightMultiplier = LABEL_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = cloverTextStyle(
        fontSize = 11.sp,
        lineHeightMultiplier = LABEL_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
    ),
)

/**
 * Material 3 Expressive emphasized 15-style companion typography scale.
 *
 * Designed for high-energy game moments: hero titles, turn banners, win declarations,
 * primary call-to-action pills, and selected navigation labels. Every style preserves
 * the same Bengali-safe line heights as [CloverTypography].
 */
object EmphasizedTextStyles {
    val displayLarge: TextStyle = cloverTextStyle(
        fontSize = 57.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
    )
    val displayMedium: TextStyle = cloverTextStyle(
        fontSize = 45.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.25).sp,
    )
    val displaySmall: TextStyle = cloverTextStyle(
        fontSize = 36.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.15).sp,
    )
    val headlineLarge: TextStyle = cloverTextStyle(
        fontSize = 32.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.15).sp,
    )
    val headlineMedium: TextStyle = cloverTextStyle(
        fontSize = 28.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp,
    )
    val headlineSmall: TextStyle = cloverTextStyle(
        fontSize = 24.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp,
    )
    val titleLarge: TextStyle = cloverTextStyle(
        fontSize = 22.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    )
    val titleMedium: TextStyle = cloverTextStyle(
        fontSize = 16.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    )
    val titleSmall: TextStyle = cloverTextStyle(
        fontSize = 14.sp,
        lineHeightMultiplier = HEADING_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    )
    val bodyLarge: TextStyle = cloverTextStyle(
        fontSize = 16.sp,
        lineHeightMultiplier = BODY_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp,
    )
    val bodyMedium: TextStyle = cloverTextStyle(
        fontSize = 14.sp,
        lineHeightMultiplier = BODY_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp,
    )
    val bodySmall: TextStyle = cloverTextStyle(
        fontSize = 12.sp,
        lineHeightMultiplier = BODY_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp,
    )
    val labelLarge: TextStyle = cloverTextStyle(
        fontSize = 14.sp,
        lineHeightMultiplier = LABEL_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.1.sp,
    )
    val labelMedium: TextStyle = cloverTextStyle(
        fontSize = 12.sp,
        lineHeightMultiplier = LABEL_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.4.sp,
    )
    val labelSmall: TextStyle = cloverTextStyle(
        fontSize = 11.sp,
        lineHeightMultiplier = LABEL_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.4.sp,
    )
}

/**
 * Tabular numeral (`tnum`) helper styles for live scoreboards, win streaks, move counters,
 * and match timers so digits never jitter horizontally when incrementing.
 */
object TabularTextStyles {
    val scoreHero: TextStyle = EmphasizedTextStyles.displaySmall.copy(
        fontFeatureSettings = TABULAR_NUMBERS,
    )
    val scoreCard: TextStyle = EmphasizedTextStyles.headlineMedium.copy(
        fontFeatureSettings = TABULAR_NUMBERS,
    )
    val scoreCompact: TextStyle = EmphasizedTextStyles.titleLarge.copy(
        fontFeatureSettings = TABULAR_NUMBERS,
    )
    val counter: TextStyle = EmphasizedTextStyles.titleMedium.copy(
        fontFeatureSettings = TABULAR_NUMBERS,
    )
    val timer: TextStyle = cloverTextStyle(
        fontSize = 15.sp,
        lineHeightMultiplier = LABEL_LINE_HEIGHT_RATIO,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = TABULAR_NUMBERS,
    )
    val statBadge: TextStyle = EmphasizedTextStyles.labelLarge.copy(
        fontFeatureSettings = TABULAR_NUMBERS,
    )
    val statCaption: TextStyle = CloverTypography.labelSmall.copy(
        fontFeatureSettings = TABULAR_NUMBERS,
    )
}

/** Returns a copy of this [TextStyle] with fixed-width tabular numerals (`tnum`) enabled. */
fun TextStyle.withTabularNumbers(): TextStyle = copy(fontFeatureSettings = TABULAR_NUMBERS)
