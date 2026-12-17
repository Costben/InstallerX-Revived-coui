// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.rosan.installer.ui.core.color.ColorPaletteStyle
import com.rosan.installer.ui.core.color.ColorSpecVersion
import com.rosan.installer.ui.core.color.ColorThemeConfig
import com.rosan.installer.ui.core.color.ColorThemeMode
import com.rosan.installer.ui.core.color.rememberKeyColor
import com.rosan.installer.ui.md3.theme.Material3InstallerTheme
import io.github.suqi8.coui.kmp.blur.LocalBlurEnabled
import io.github.suqi8.coui.kmp.squircle.LocalSquircleEnabled
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode as CouiColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeColorSpec as CouiColorSpec
import io.github.suqi8.coui.kmp.theme.ThemeController as CouiThemeController
import io.github.suqi8.coui.kmp.theme.ThemePaletteStyle as CouiPaletteStyle

/**
 * Create a COUI 17 theme controller for [config].
 *
 * @param useMonet Whether COUI generates its palette from the key color. When off, COUI uses its default colors.
 */
@Composable
fun rememberCouiThemeController(config: ColorThemeConfig, useMonet: Boolean): CouiThemeController {
    val isDark = config.isDark
    return if (useMonet) {
        val keyColor = config.rememberKeyColor()
        val colorSchemeMode = when (config.mode) {
            ColorThemeMode.System -> CouiColorSchemeMode.MonetSystem
            ColorThemeMode.Light -> CouiColorSchemeMode.MonetLight
            ColorThemeMode.Dark -> CouiColorSchemeMode.MonetDark
        }
        val style = config.paletteStyle.toCoui()
        val preferredColorSpec = when (config.preferredSpec) {
            ColorSpecVersion.Spec2021 -> CouiColorSpec.Spec2021
            else -> CouiColorSpec.Spec2025
        }

        remember(colorSchemeMode, keyColor, style, preferredColorSpec, isDark) {
            CouiThemeController(
                colorSchemeMode = colorSchemeMode,
                keyColor = keyColor,
                paletteStyle = style,
                colorSpec = preferredColorSpec,
                isDark = isDark,
            )
        }
    } else {
        val colorSchemeMode = when (config.mode) {
            ColorThemeMode.System -> CouiColorSchemeMode.System
            ColorThemeMode.Light -> CouiColorSchemeMode.Light
            ColorThemeMode.Dark -> CouiColorSchemeMode.Dark
        }

        remember(colorSchemeMode, isDark) {
            CouiThemeController(
                colorSchemeMode = colorSchemeMode,
                isDark = isDark,
            )
        }
    }
}

/**
 * Apply the COUI 17 theme from [controller], wrapped in [Material3InstallerTheme] for shared Material tokens.
 *
 * @param useAmoledSurface Whether to replace dark surface and background colors with pure black.
 * @param useBlur Whether COUI blur effects are enabled on Android 13+.
 */
@Composable
fun CouiInstallerTheme(
    controller: CouiThemeController,
    colorScheme: ColorScheme,
    useAmoledSurface: Boolean = false,
    useBlur: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
    content: @Composable () -> Unit,
) {
    Material3InstallerTheme(colorScheme = colorScheme) {
        COUITheme(controller = controller) {
            val colors = COUITheme.colorScheme
            val resolvedColors = if (useAmoledSurface) {
                colors.copy(surface = Color.Black, background = Color.Black)
            } else {
                colors
            }
            CompositionLocalProvider(
                LocalBlurEnabled provides (useBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU),
                LocalSquircleEnabled provides true,
            ) {
                COUITheme(colors = resolvedColors, content = content)
            }
        }
    }
}

private fun ColorPaletteStyle.toCoui(): CouiPaletteStyle = when (this) {
    ColorPaletteStyle.TonalSpot -> CouiPaletteStyle.TonalSpot
    ColorPaletteStyle.Neutral -> CouiPaletteStyle.Neutral
    ColorPaletteStyle.Vibrant -> CouiPaletteStyle.Vibrant
    ColorPaletteStyle.Expressive -> CouiPaletteStyle.Expressive
    ColorPaletteStyle.Rainbow -> CouiPaletteStyle.Rainbow
    ColorPaletteStyle.FruitSalad -> CouiPaletteStyle.FruitSalad
    ColorPaletteStyle.Monochrome -> CouiPaletteStyle.Monochrome
    ColorPaletteStyle.Fidelity -> CouiPaletteStyle.Fidelity
    ColorPaletteStyle.Content -> CouiPaletteStyle.Content
    ColorPaletteStyle.Cmf -> CouiPaletteStyle.Expressive
}
