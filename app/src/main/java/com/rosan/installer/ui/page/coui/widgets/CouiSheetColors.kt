// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.rosan.installer.ui.theme.InstallerTheme
import io.github.suqi8.coui.kmp.basic.CardColors
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * Resolves the background color for COUI bottom sheets.
 * In default non-Monet light mode, COUI's `COUITheme.colorScheme.background` is pure white, which
 * would match card `surfaceContainer` white; therefore we use COUI's neutral panel gray `0xFFF0F1F2`
 * in light mode and `0xFF242424` in dark mode for crisp card-on-sheet separation.
 */
@Composable
fun couiSheetBackgroundColor(): Color {
    val isDark = InstallerTheme.isDark
    return if (InstallerTheme.useCouiMonet) {
        COUITheme.colorScheme.surface
    } else if (isDark) {
        Color(0xFF242424)
    } else {
        Color(0xFFF0F1F2)
    }
}

/**
 * Resolves card colors rendered inside a COUI bottom sheet so cards visually lift off
 * [couiSheetBackgroundColor].
 */
@Composable
fun couiSheetCardColors(): CardColors {
    val isDark = InstallerTheme.isDark
    val container = if (InstallerTheme.useCouiMonet) {
        COUITheme.colorScheme.surfaceContainerHigh
    } else if (isDark) {
        Color(0xFF333336)
    } else {
        Color.White
    }
    return CardDefaults.defaultColors(
        color = container,
        contentColor = COUITheme.colorScheme.onSurface,
    )
}
