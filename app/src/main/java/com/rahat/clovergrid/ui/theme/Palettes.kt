package com.rahat.clovergrid.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Immutable palette definition for Clover Grid's Material 3 Expressive v3.0 theme engine.
 *
 * Every palette is engineered **Light-First** using a sunlit pastel-tonal surface system:
 * high-chroma joyful accents paired with crisp, airy tinted neutrals (zero muddy brown/coffee
 * surfaces) and high-contrast opposing player mark colors so X and O are unmistakably distinct
 * for all players.
 *
 * @property id Stable identifier used for persistence and lookup (e.g. `"matcha"`).
 * @property nameEn English display label shown in theme pickers.
 * @property nameBn Bengali display label shown when the app language is Bengali.
 * @property swatchColor Representative primary chip color for compact theme pickers.
 * @property lightColorScheme Material 3 color scheme for Light Mode (default).
 * @property darkColorScheme Material 3 color scheme for Dark Mode.
 * @property playerXColor Foreground stroke/icon color for Player X in light mode.
 * @property playerXContainer Soft tonal container behind Player X badges/active cards.
 * @property playerOColor Foreground stroke/icon color for Player O in light mode.
 * @property playerOContainer Soft tonal container behind Player O badges/active cards.
 * @property highlightContainer Warm/contrasting accent chip or winning highlight surface.
 * @property navContainer Tonal background for floating navigation pills and docked bars.
 * @property heroGradientStart Leading color for hero header gradients.
 * @property heroGradientEnd Trailing sunlit color for hero header gradients.
 * @property surfaceCanvas Main screen background canvas.
 * @property surfaceLowest Purest card surface (highest contrast against canvas in light mode).
 * @property surfaceLow Subtle elevated card surface.
 * @property surfaceHigh Controls, segmented tracks, and recessed board wells.
 * @property surfaceHighest Strongest tonal container for unselected chips/dividers.
 * @property outlineHairline Delicate 1dp structural divider / border tint.
 */
@Immutable
data class ExpressivePalette(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val swatchColor: Color,
    val lightColorScheme: ColorScheme,
    val darkColorScheme: ColorScheme,
    val playerXColor: Color,
    val playerXContainer: Color,
    val playerOColor: Color,
    val playerOContainer: Color,
    val highlightContainer: Color,
    val navContainer: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val surfaceCanvas: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val outlineHairline: Color,
) {
    /** Returns the localized palette display name. */
    val name: String get() = nameEn
    val primary: Color get() = lightColorScheme.primary
    val onPrimary: Color get() = lightColorScheme.onPrimary
    val secondary: Color get() = lightColorScheme.secondary
    val tertiary: Color get() = lightColorScheme.tertiary
    val accentColor: Color get() = playerOColor

    fun displayName(isBengali: Boolean): String = if (isBengali) nameBn else nameEn

    /** Returns the active Material 3 [ColorScheme] for the requested theme mode. */
    fun colorScheme(darkTheme: Boolean): ColorScheme =
        if (darkTheme) darkColorScheme else lightColorScheme

    /** Theme-aware foreground color for Player X. */
    fun resolvedPlayerXColor(darkTheme: Boolean): Color =
        if (darkTheme) lerp(playerXColor, Color.White, 0.42f) else playerXColor

    /** Theme-aware container color for Player X. */
    fun resolvedPlayerXContainer(darkTheme: Boolean): Color =
        if (darkTheme) lerp(playerXColor, Color(0xFF101314), 0.70f) else playerXContainer

    /** Theme-aware foreground color for Player O. */
    fun resolvedPlayerOColor(darkTheme: Boolean): Color =
        if (darkTheme) lerp(playerOColor, Color.White, 0.42f) else playerOColor

    /** Theme-aware container color for Player O. */
    fun resolvedPlayerOContainer(darkTheme: Boolean): Color =
        if (darkTheme) lerp(playerOColor, Color(0xFF101314), 0.70f) else playerOContainer

    /** Theme-aware highlight container (winning badges, streaks, celebratory chips). */
    fun resolvedHighlightContainer(darkTheme: Boolean): Color =
        if (darkTheme) lerp(highlightContainer, darkColorScheme.surfaceVariant, 0.68f) else highlightContainer

    /** Theme-aware floating navigation bar container. */
    fun resolvedNavContainer(darkTheme: Boolean): Color =
        if (darkTheme) darkColorScheme.surfaceContainer else navContainer

    /** Theme-aware main screen canvas surface. */
    fun resolvedSurfaceCanvas(darkTheme: Boolean): Color =
        if (darkTheme) darkColorScheme.background else surfaceCanvas

    /** Theme-aware lowest card surface. */
    fun resolvedSurfaceLowest(darkTheme: Boolean): Color =
        if (darkTheme) darkColorScheme.surfaceContainerLowest else surfaceLowest

    /** Theme-aware subtle elevated card surface. */
    fun resolvedSurfaceLow(darkTheme: Boolean): Color =
        if (darkTheme) darkColorScheme.surfaceContainerLow else surfaceLow

    /** Theme-aware recessed well / control surface. */
    fun resolvedSurfaceHigh(darkTheme: Boolean): Color =
        if (darkTheme) darkColorScheme.surfaceContainerHigh else surfaceHigh

    /** Theme-aware strongest tonal container surface. */
    fun resolvedSurfaceHighest(darkTheme: Boolean): Color =
        if (darkTheme) darkColorScheme.surfaceContainerHighest else surfaceHighest

    /** Theme-aware 1dp hairline outline. */
    fun resolvedOutlineHairline(darkTheme: Boolean): Color =
        if (darkTheme) darkColorScheme.outlineVariant else outlineHairline

    /** Theme-aware hero gradient start color. */
    fun resolvedHeroGradientStart(darkTheme: Boolean): Color =
        if (darkTheme) lerp(heroGradientStart, Color(0xFF0E1310), 0.35f) else heroGradientStart

    /** Theme-aware hero gradient end color. */
    fun resolvedHeroGradientEnd(darkTheme: Boolean): Color =
        if (darkTheme) lerp(heroGradientEnd, Color(0xFF141917), 0.52f) else heroGradientEnd
}

/** Computes WCAG 2.1 contrast ratio between two opaque colors. */
private fun contrastRatio(foreground: Color, background: Color): Float {
    val l1 = foreground.luminance()
    val l2 = background.luminance()
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

/** Darkens [color] incrementally toward black until it clears [minContrast] on [background]. */
private fun ensureDarkContrast(color: Color, background: Color, minContrast: Float): Color {
    var candidate = color
    repeat(24) {
        if (contrastRatio(candidate, background) >= minContrast) return candidate
        candidate = lerp(candidate, Color.Black, 0.08f)
    }
    return candidate
}

/**
 * Helper builder that constructs a cohesive sunlit Light + deep tinted Dark [ExpressivePalette]
 * from the 11 approved M3 Expressive v3.0 seed colors.
 */
private fun buildPalette(
    id: String,
    nameEn: String,
    nameBn: String,
    primary: Color,
    heroEnd: Color,
    surface: Color,
    highlight: Color,
    nav: Color,
    playerO: Color,
    darkTextOverride: Color? = null,
): ExpressivePalette {
    val white = Color(0xFFFFFFFF)
    val ink = Color(0xFF141A16)
    val inkMuted = Color(0xFF46514A)
    val onPrimaryLight = darkTextOverride ?: white

    // Luminous light surface ladder: pure #FFFFFF cards lifted cleanly off soft pastel canvas
    // with zero muddy brown/coffee tints.
    val surfaceLowest = white
    val surfaceLow = lerp(surface, white, 0.50f)
    val surfaceHigh = lerp(surface, nav, 0.58f)
    val surfaceHighest = lerp(nav, primary, 0.10f)

    val primaryContainerLight = lerp(primary, white, 0.84f)
    val onPrimaryContainerLight = ensureDarkContrast(
        color = lerp(primary, Color.Black, 0.44f),
        background = primaryContainerLight,
        minContrast = 6.0f,
    )

    val secondaryLight = ensureDarkContrast(
        color = lerp(lerp(primary, heroEnd, 0.34f), Color(0xFF1A241E), 0.28f),
        background = white,
        minContrast = 4.7f,
    )
    val secondaryContainerLight = lerp(heroEnd, white, 0.60f)
    val onSecondaryContainerLight = ensureDarkContrast(
        color = lerp(secondaryLight, Color.Black, 0.40f),
        background = secondaryContainerLight,
        minContrast = 6.0f,
    )

    val tertiaryLight = playerO
    val tertiaryContainerLight = lerp(playerO, white, 0.84f)
    val onTertiaryContainerLight = ensureDarkContrast(
        color = lerp(playerO, Color.Black, 0.44f),
        background = tertiaryContainerLight,
        minContrast = 6.0f,
    )

    val outlineLight = lerp(primary, Color(0xFF66716A), 0.65f)
    val outlineVariantLight = lerp(nav, ink, 0.12f)

    val lightScheme = lightColorScheme(
        primary = primary,
        onPrimary = onPrimaryLight,
        primaryContainer = primaryContainerLight,
        onPrimaryContainer = onPrimaryContainerLight,
        secondary = secondaryLight,
        onSecondary = white,
        secondaryContainer = secondaryContainerLight,
        onSecondaryContainer = onSecondaryContainerLight,
        tertiary = tertiaryLight,
        onTertiary = white,
        tertiaryContainer = tertiaryContainerLight,
        onTertiaryContainer = onTertiaryContainerLight,
        background = surface,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = inkMuted,
        surfaceContainerLowest = surfaceLowest,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = nav,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        outline = outlineLight,
        outlineVariant = outlineVariantLight,
        error = Color(0xFFB3261E),
        onError = white,
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        inverseSurface = Color(0xFF28302B),
        inverseOnSurface = Color(0xFFF1F5F2),
        inversePrimary = lerp(primary, white, 0.42f),
        scrim = Color(0xFF000000),
    )

    // Crisp, hue-tinted dark mode palette (zero muddy browns, WCAG AA+ contrast on every role).
    val darkBase = lerp(Color(0xFF0E1210), primary, 0.05f)
    val darkLowest = lerp(Color(0xFF090C0A), primary, 0.04f)
    val darkLow = lerp(Color(0xFF151A17), primary, 0.06f)
    val darkMid = lerp(Color(0xFF1B211E), primary, 0.08f)
    val darkHigh = lerp(Color(0xFF242B27), primary, 0.09f)
    val darkHighest = lerp(Color(0xFF2E3732), primary, 0.11f)

    val primaryDark = lerp(primary, white, 0.42f)
    val onPrimaryDark = lerp(primary, Color.Black, 0.72f)
    val primaryContainerDark = lerp(primary, darkBase, 0.56f)
    val onPrimaryContainerDark = lerp(primary, white, 0.82f)

    val secondaryDark = lerp(heroEnd, white, 0.28f)
    val onSecondaryDark = lerp(heroEnd, Color.Black, 0.80f)
    val secondaryContainerDark = lerp(heroEnd, darkBase, 0.68f)
    val onSecondaryContainerDark = lerp(heroEnd, white, 0.80f)

    val tertiaryDark = lerp(playerO, white, 0.42f)
    val onTertiaryDark = lerp(playerO, Color.Black, 0.72f)
    val tertiaryContainerDark = lerp(playerO, darkBase, 0.58f)
    val onTertiaryContainerDark = lerp(playerO, white, 0.82f)

    val onDark = Color(0xFFE7EDE9)
    val onDarkMuted = Color(0xFFB4BFB8)

    val darkScheme = darkColorScheme(
        primary = primaryDark,
        onPrimary = onPrimaryDark,
        primaryContainer = primaryContainerDark,
        onPrimaryContainer = onPrimaryContainerDark,
        secondary = secondaryDark,
        onSecondary = onSecondaryDark,
        secondaryContainer = secondaryContainerDark,
        onSecondaryContainer = onSecondaryContainerDark,
        tertiary = tertiaryDark,
        onTertiary = onTertiaryDark,
        tertiaryContainer = tertiaryContainerDark,
        onTertiaryContainer = onTertiaryContainerDark,
        background = darkBase,
        onBackground = onDark,
        surface = darkBase,
        onSurface = onDark,
        surfaceVariant = darkHigh,
        onSurfaceVariant = onDarkMuted,
        surfaceContainerLowest = darkLowest,
        surfaceContainerLow = darkLow,
        surfaceContainer = darkMid,
        surfaceContainerHigh = darkHigh,
        surfaceContainerHighest = darkHighest,
        outline = Color(0xFF839088),
        outlineVariant = Color(0xFF39423D),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
        inverseSurface = onDark,
        inverseOnSurface = Color(0xFF28302B),
        inversePrimary = primary,
        scrim = Color(0xFF000000),
    )

    return ExpressivePalette(
        id = id,
        nameEn = nameEn,
        nameBn = nameBn,
        swatchColor = primary,
        lightColorScheme = lightScheme,
        darkColorScheme = darkScheme,
        playerXColor = primary,
        playerXContainer = primaryContainerLight,
        playerOColor = playerO,
        playerOContainer = tertiaryContainerLight,
        highlightContainer = highlight,
        navContainer = nav,
        heroGradientStart = primary,
        heroGradientEnd = heroEnd,
        surfaceCanvas = surface,
        surfaceLowest = surfaceLowest,
        surfaceLow = surfaceLow,
        surfaceHigh = surfaceHigh,
        surfaceHighest = surfaceHighest,
        outlineHairline = outlineVariantLight,
    )
}

/** Registry of all 11 approved Sunlit Pastel-Tonal Light palettes for Clover Grid. */
object CloverPalettes {
    /** 1. Matcha — fresh clover green paired with sunlit lime and deep cyan O marks. */
    val Matcha: ExpressivePalette = buildPalette(
        id = "matcha",
        nameEn = "Matcha",
        nameBn = "মাচা",
        primary = Color(0xFF267D1B),
        heroEnd = Color(0xFFD8E15C),
        surface = Color(0xFFF4F9F2),
        highlight = Color(0xFFFBF2AE),
        nav = Color(0xFFE1EFE0),
        playerO = Color(0xFF007882),
    )

    /** 2. Solar Amber — energetic tangerine orange with golden sunbeam and teal O marks. */
    val SolarAmber: ExpressivePalette = buildPalette(
        id = "solar_amber",
        nameEn = "Solar Amber",
        nameBn = "সোলার",
        primary = Color(0xFFC44500),
        heroEnd = Color(0xFFFBC02D),
        surface = Color(0xFFFFF7EE),
        highlight = Color(0xFFFFE8A3),
        nav = Color(0xFFF8E5CE),
        playerO = Color(0xFF0D6E66),
    )

    /** 3. Rose — vibrant berry rose paired with sunlit marigold and indigo O marks. */
    val Rose: ExpressivePalette = buildPalette(
        id = "rose",
        nameEn = "Rose",
        nameBn = "গোলাপ",
        primary = Color(0xFFC9185B),
        heroEnd = Color(0xFFFFD54F),
        surface = Color(0xFFFFF5F8),
        highlight = Color(0xFFFFF0B8),
        nav = Color(0xFFF9E0EA),
        playerO = Color(0xFF3544A2),
    )

    /** 4. Coral — warm coral red blended with apricot glow and turquoise O marks. */
    val Coral: ExpressivePalette = buildPalette(
        id = "coral",
        nameEn = "Coral",
        nameBn = "কোরাল",
        primary = Color(0xFFC93E2D),
        heroEnd = Color(0xFFF7C278),
        surface = Color(0xFFFFF6F4),
        highlight = Color(0xFFECE1FF),
        nav = Color(0xFFF8E1DC),
        playerO = Color(0xFF007882),
    )

    /** 5. Turquoise — crisp coastal turquoise fading to mint foam with coral O marks. */
    val Turquoise: ExpressivePalette = buildPalette(
        id = "turquoise",
        nameEn = "Turquoise",
        nameBn = "ফিরোজা",
        primary = Color(0xFF007882),
        heroEnd = Color(0xFF9CF0CA),
        surface = Color(0xFFF0FAFB),
        highlight = Color(0xFFFFF2BF),
        nav = Color(0xFFDAF0F3),
        playerO = Color(0xFFC93E2D),
    )

    /** 6. Royal Indigo — stately indigo with airy periwinkle mist and rose O marks. */
    val RoyalIndigo: ExpressivePalette = buildPalette(
        id = "royal_indigo",
        nameEn = "Royal Indigo",
        nameBn = "নীলকণ্ঠ",
        primary = Color(0xFF3544A2),
        heroEnd = Color(0xFF9FA8DA),
        surface = Color(0xFFF3F5FC),
        highlight = Color(0xFFFFE7AD),
        nav = Color(0xFFE2E6F7),
        playerO = Color(0xFFC9185B),
    )

    /** 7. Lavender — expressive royal plum with petal blush and deep teal O marks. */
    val Lavender: ExpressivePalette = buildPalette(
        id = "lavender",
        nameEn = "Lavender",
        nameBn = "বেগুনি",
        primary = Color(0xFF751B9C),
        heroEnd = Color(0xFFF3B5D2),
        surface = Color(0xFFFAF3FC),
        highlight = Color(0xFFFDEBC4),
        nav = Color(0xFFEFE1F7),
        playerO = Color(0xFF0D6E66),
    )

    /** 8. Sunflower — bright golden ochre with lemon cream and royal indigo O marks. */
    val Sunflower: ExpressivePalette = buildPalette(
        id = "sunflower",
        nameEn = "Sunflower",
        nameBn = "সূর্যমুখী",
        primary = Color(0xFFCA8A04),
        heroEnd = Color(0xFFFEF08A),
        surface = Color(0xFFFEFCE8),
        highlight = Color(0xFFDCF0FE),
        nav = Color(0xFFFDF3C4),
        playerO = Color(0xFF3544A2),
        darkTextOverride = Color(0xFF1F1600),
    )

    /** 9. Olive Sage — botanical olive leaf with sunlit sage-lime and crimson O marks. */
    val OliveSage: ExpressivePalette = buildPalette(
        id = "olive_sage",
        nameEn = "Olive Sage",
        nameBn = "জলপাই",
        primary = Color(0xFF546613),
        heroEnd = Color(0xFFDAE394),
        surface = Color(0xFFF7F9F1),
        highlight = Color(0xFFFBE7D2),
        nav = Color(0xFFE9EFDA),
        playerO = Color(0xFFBE2424),
    )

    /** 10. Crimson Peach — cherry crimson melting into soft peach and deep teal O marks. */
    val CrimsonPeach: ExpressivePalette = buildPalette(
        id = "crimson_peach",
        nameEn = "Crimson Peach",
        nameBn = "চেরি",
        primary = Color(0xFFBE2424),
        heroEnd = Color(0xFFFFA88C),
        surface = Color(0xFFFFF4F4),
        highlight = Color(0xFFFFF0BF),
        nav = Color(0xFFFADEDE),
        playerO = Color(0xFF0D6E66),
    )

    /** 11. Deep Teal — peacock teal brightening to seafoam aqua with coral O marks. */
    val DeepTeal: ExpressivePalette = buildPalette(
        id = "deep_teal",
        nameEn = "Deep Teal",
        nameBn = "ময়ূর",
        primary = Color(0xFF0D6E66),
        heroEnd = Color(0xFF90F2DF),
        surface = Color(0xFFF0FAF8),
        highlight = Color(0xFFFEF0BF),
        nav = Color(0xFFD9F0EC),
        playerO = Color(0xFFC93E2D),
    )

    /** Ordered list of all 11 approved palettes for theme pickers. */
    val All: List<ExpressivePalette> = listOf(
        Matcha,
        SolarAmber,
        Rose,
        Coral,
        Turquoise,
        RoyalIndigo,
        Lavender,
        Sunflower,
        OliveSage,
        CrimsonPeach,
        DeepTeal,
    )

    /** Default light-first palette applied on fresh installs. */
    val Default: ExpressivePalette = Matcha

    private val byIdMap: Map<String, ExpressivePalette> = All.associateBy { it.id }

    /** Resolves a palette by [id], falling back cleanly to [Default] (`matcha`). */
    fun fromId(id: String): ExpressivePalette = byIdMap[id.lowercase()] ?: Default
}

/** Top-level alias for convenience across Compose UI files. */
val allPalettes: List<ExpressivePalette> = CloverPalettes.All

/** Top-level default palette alias. */
val defaultPalette: ExpressivePalette = CloverPalettes.Default

/** Resolves an [ExpressivePalette] by [id], falling back to [defaultPalette]. */
fun paletteById(id: String): ExpressivePalette = CloverPalettes.fromId(id)

/** Alias for UI galleries expecting ApprovedPalettes. */
val ApprovedPalettes: List<ExpressivePalette> = CloverPalettes.All
