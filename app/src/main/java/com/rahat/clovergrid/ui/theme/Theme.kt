package com.rahat.clovergrid.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Provides the active [ExpressivePalette] across the entire Compose hierarchy.
 *
 * Defaults to [CloverPalettes.Matcha] so previews and isolated components remain crisp.
 */
val LocalExpressivePalette = staticCompositionLocalOf<ExpressivePalette> {
    CloverPalettes.Default
}

/**
 * Indicates whether Clover Grid is currently rendering in Dark Mode.
 *
 * Clover Grid is **Light-First**, so this defaults to `false`.
 */
val LocalCloverDarkTheme = staticCompositionLocalOf { false }

/**
 * Indicates whether reduced motion mode is active for spring animations and orbiting borders.
 */
val LocalCloverReducedMotion = staticCompositionLocalOf { false }

/**
 * Ergonomic facade for accessing Clover Grid's Material 3 Expressive theme tokens
 * from inside any `@Composable` scope.
 */
object CloverTheme {
    val palette: ExpressivePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalExpressivePalette.current

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalCloverDarkTheme.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalCloverReducedMotion.current

    val colorScheme: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes
}

/**
 * Root theme composable for **Clover Grid** (Material 3 Expressive v3.0).
 *
 * Uses standard stable `MaterialTheme` + [CompositionLocalProvider] to guarantee rock-solid
 * compatibility with Material3 `1.5.0` without relying on fragile experimental theme APIs.
 *
 * @param paletteId Active palette identifier from [CloverPalettes] (defaults to `"matcha"`).
 * @param darkTheme Whether Dark Mode is enabled (defaults to `false` for Light-First design).
 * @param reducedMotion Optional accessibility flag to soften spatial spring bounce and orbits.
 * @param content Screen content rendered inside the themed hierarchy.
 */
@Composable
fun CloverGridTheme(
    paletteId: String = CloverPalettes.Default.id,
    darkTheme: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = CloverPalettes.fromId(paletteId)
    val colorScheme = palette.colorScheme(darkTheme)
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            val window = activity?.window
            if (window != null) {
                try {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !darkTheme
                    controller.isAppearanceLightNavigationBars = !darkTheme
                } catch (_: Exception) {
                    // Safely ignore on headless previews, detached windows, or legacy OEM quirks.
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalExpressivePalette provides palette,
        LocalCloverDarkTheme provides darkTheme,
        LocalCloverReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CloverTypography,
            shapes = CloverMaterialShapes,
            content = content,
        )
    }
}

/** Unwraps nested [ContextWrapper] instances safely to locate the hosting [Activity]. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
