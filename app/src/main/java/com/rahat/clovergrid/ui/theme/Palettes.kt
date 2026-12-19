package com.rahat.clovergrid.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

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

/**
 * Helper builder that constructs a cohesive sunlit Light + deep tinted Dark [ExpressivePalette]
 * from the 6 approved M3 Expressive v3.0 seed colors.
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
    val ink = Color(0xFF161C18)
    val inkMuted = Color(0xFF4A544E)
    val onPrimaryLight = darkTextOverride ?: white

    // Tonal light surface ladder derived cleanly from the pastel canvas (zero muddy brown tints).
    val surfaceLowest = white
    val surfaceLow = lerp(surface, white, 0.45f)
    val surfaceHigh = lerp(surface, nav, 0.58f)
    val surfaceHighest = lerp(nav, primary, 0.10f)

    val primaryContainerLight = lerp(primary, white, 0.80f)
    val onPrimaryContainerLight = lerp(primary, Color.Black, 0.42f)

    val secondaryLight = lerp(primary, heroEnd, 0.38f).let { lerp(it, Color(0xFF202A24), 0.18f) }
    val secondaryContainerLight = lerp(heroEnd, white, 0.52f)
    val onSecondaryContainerLight = lerp(secondaryLight, Color.Black, 0.42f)

    val tertiaryLight = playerO
    val tertiaryContainerLight = lerp(playerO, white, 0.82f)
    val onTertiaryContainerLight = lerp(playerO, Color.Black, 0.42f)

    val outlineLight = lerp(primary, Color(0xFF6B756E), 0.65f)
    val outlineVariantLight = lerp(nav, ink, 0.13f)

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
        inverseSurface = Color(0xFF2A312C),
        inverseOnSurface = Color(0xFFF0F4F0),
        inversePrimary = lerp(primary, white, 0.42f),
        scrim = Color(0xFF000000),
    )

    // Crisp, hue-tinted dark mode palette (no muddy browns, rich contrast).
    val darkBase = lerp(Color(0xFF0F1311), primary, 0.05f)
    val darkLowest = lerp(Color(0xFF0A0D0B), primary, 0.04f)
    val darkLow = lerp(Color(0xFF161B18), primary, 0.06f)
    val darkMid = lerp(Color(0xFF1C221F), primary, 0.08f)
    val darkHigh = lerp(Color(0xFF252C28), primary, 0.09f)
    val darkHighest = lerp(Color(0xFF2F3833), primary, 0.11f)

    val primaryDark = lerp(primary, white, 0.38f)
    val onPrimaryDark = lerp(primary, Color.Black, 0.62f)
    val primaryContainerDark = lerp(primary, darkBase, 0.56f)
    val onPrimaryContainerDark = lerp(primary, white, 0.80f)

    val secondaryDark = lerp(heroEnd, white, 0.25f)
    val onSecondaryDark = lerp(heroEnd, Color.Black, 0.72f)
    val secondaryContainerDark = lerp(heroEnd, darkBase, 0.68f)
    val onSecondaryContainerDark = lerp(heroEnd, white, 0.78f)

    val tertiaryDark = lerp(playerO, white, 0.38f)
    val onTertiaryDark = lerp(playerO, Color.Black, 0.62f)
    val tertiaryContainerDark = lerp(playerO, darkBase, 0.58f)
    val onTertiaryContainerDark = lerp(playerO, white, 0.80f)

    val onDark = Color(0xFFE6ECE8)
    val onDarkMuted = Color(0xFFB5C0B9)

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
        primary = Color(0xFF2E8B22),
        heroEnd = Color(0xFFDCE060),
        surface = Color(0xFFF5F8F3),
        highlight = Color(0xFFFBF1B3),
        nav = Color(0xFFE3EFE0),
        playerO = Color(0xFF00838F),
    )

    /** 2. Solar Amber — energetic tangerine orange with golden sunbeam and teal O marks. */
    val SolarAmber: ExpressivePalette = buildPalette(
        id = "solar_amber",
        nameEn = "Solar Amber",
        nameBn = "সোলার",
        primary = Color(0xFFD64D00),
        heroEnd = Color(0xFFFBC02D),
        surface = Color(0xFFFFF7EE),
        highlight = Color(0xFFFFE8A3),
        nav = Color(0xFFF8E6CF),
        playerO = Color(0xFF0F766E),
    )

    /** 3. Rose — vibrant berry rose paired with sunlit marigold and indigo O marks. */
    val Rose: ExpressivePalette = buildPalette(
        id = "rose",
        nameEn = "Rose",
        nameBn = "গোলাপ",
        primary = Color(0xFFD81B60),
        heroEnd = Color(0xFFFFD54F),
        surface = Color(0xFFFFF5F8),
        highlight = Color(0xFFFFF0B8),
        nav = Color(0xFFF9E1EA),
        playerO = Color(0xFF3949AB),
    )

    /** 4. Coral — warm coral red blended with apricot glow and turquoise O marks. */
    val Coral: ExpressivePalette = buildPalette(
        id = "coral",
        nameEn = "Coral",
        nameBn = "কোরাল",
        primary = Color(0xFFD94A38),
        heroEnd = Color(0xFFF7C278),
        surface = Color(0xFFFFF6F4),
        highlight = Color(0xFFEDE2FF),
        nav = Color(0xFFF7E3DE),
        playerO = Color(0xFF00838F),
    )

    /** 5. Turquoise — crisp coastal turquoise fading to mint foam with coral O marks. */
    val Turquoise: ExpressivePalette = buildPalette(
        id = "turquoise",
        nameEn = "Turquoise",
        nameBn = "ফিরোজা",
        primary = Color(0xFF00838F),
        heroEnd = Color(0xFFA7F3D0),
        surface = Color(0xFFF1FAFB),
        highlight = Color(0xFFFFF3C4),
        nav = Color(0xFFDCF1F4),
        playerO = Color(0xFFD94A38),
    )

    /** 6. Royal Indigo — stately indigo with airy periwinkle mist and rose O marks. */
    val RoyalIndigo: ExpressivePalette = buildPalette(
        id = "royal_indigo",
        nameEn = "Royal Indigo",
        nameBn = "নীলকণ্ঠ",
        primary = Color(0xFF3949AB),
        heroEnd = Color(0xFF9FA8DA),
        surface = Color(0xFFF4F5FC),
        highlight = Color(0xFFFFE8B3),
        nav = Color(0xFFE4E7F7),
        playerO = Color(0xFFD81B60),
    )

    /** 7. Lavender — expressive royal plum with petal blush and deep teal O marks. */
    val Lavender: ExpressivePalette = buildPalette(
        id = "lavender",
        nameEn = "Lavender",
        nameBn = "বেগুনি",
        primary = Color(0xFF7B1FA2),
        heroEnd = Color(0xFFF3B8D4),
        surface = Color(0xFFFAF4FC),
        highlight = Color(0xFFFDECC8),
        nav = Color(0xFFF0E3F7),
        playerO = Color(0xFF0F766E),
    )

    /** 8. Sunflower — bright golden ochre with lemon cream and royal indigo O marks. */
    val Sunflower: ExpressivePalette = buildPalette(
        id = "sunflower",
        nameEn = "Sunflower",
        nameBn = "সূর্যমুখী",
        primary = Color(0xFFCA8A04,
        darkTextOverride = Color(0xFF1F1600)
    ),
        heroEnd = Color(0xFFFEF08A),
        surface = Color(0xFFFEFCE8),
        highlight = Color(0xFFE0F2FE),
        nav = Color(0xFFFDF4C8),
        playerO = Color(0xFF3949AB),
    )

    /** 9. Olive Sage — botanical olive leaf with sunlit sage-lime and crimson O marks. */
    val OliveSage: ExpressivePalette = buildPalette(
        id = "olive_sage",
        nameEn = "Olive Sage",
        nameBn = "জলপাই",
        primary = Color(0xFF5C6F17),
        heroEnd = Color(0xFFDCE49A),
        surface = Color(0xFFF8F9F2),
        highlight = Color(0xFFFCE8D5),
        nav = Color(0xFFEBF0DC),
        playerO = Color(0xFFC62828),
    )

    /** 10. Crimson Peach — cherry crimson melting into soft peach and deep teal O marks. */
    val CrimsonPeach: ExpressivePalette = buildPalette(
        id = "crimson_peach",
        nameEn = "Crimson Peach",
        nameBn = "চেরি",
        primary = Color(0xFFC62828),
        heroEnd = Color(0xFFFFAB91),
        surface = Color(0xFFFFF5F5),
        highlight = Color(0xFFFFF0C2),
        nav = Color(0xFFFAE1E1),
        playerO = Color(0xFF0F766E),
    )

    /** 11. Deep Teal — peacock teal brightening to seafoam aqua with coral O marks. */
    val DeepTeal: ExpressivePalette = buildPalette(
        id = "deep_teal",
        nameEn = "Deep Teal",
        nameBn = "ময়ূর",
        primary = Color(0xFF0F766E),
        heroEnd = Color(0xFF99F6E4),
        surface = Color(0xFFF1FAF9),
        highlight = Color(0xFFFEF0C3),
        nav = Color(0xFFDCF1EE),
        playerO = Color(0xFFD94A38),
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
