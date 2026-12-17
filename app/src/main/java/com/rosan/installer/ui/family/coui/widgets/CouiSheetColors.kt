// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.rosan.installer.ui.theme.InstallerTheme
import io.github.suqi8.coui.kmp.basic.CardColors
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * Resolves the background color for COUI sheets hosted over standard opaque pages.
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
 * Resolves a translucent ColorOS 17 panel background color for [WindowBottomSheet] and
 * [WindowDialog] inside the translucent [InstallerActivity] window.
 *
 * Because [InstallerActivity] has an empty host window layer, [WindowBlurEffect] blurs the content
 * behind the activity at the window-compositor level, and this translucent surface lets that
 * blurred backdrop shine through both the bottom sheet and the dialog.
 */
@Composable
fun couiInstallerPanelBackgroundColor(useBlur: Boolean): Color {
    val isDark = InstallerTheme.isDark
    val lightAlpha = if (useBlur) 0.78f else 0.92f
    val darkAlpha = if (useBlur) 0.74f else 0.90f
    return when {
        InstallerTheme.useCouiMonet && isDark -> {
            // Avoid pure black (AMOLED surface) on translucent glass so frosted depth stays visible.
            val base = COUITheme.colorScheme.surfaceContainer.takeIf { it != Color.Transparent }
                ?: Color(0xFF222327)
            val lifted = if (base.red < 0.04f && base.green < 0.04f && base.blue < 0.04f) {
                Color(0xFF222327)
            } else {
                base
            }
            lifted.copy(alpha = darkAlpha)
        }

        InstallerTheme.useCouiMonet -> COUITheme.colorScheme.surface.copy(alpha = lightAlpha)

        isDark -> Color(0xFF222327).copy(alpha = darkAlpha)

        else -> Color(0xFFF2F4F8).copy(alpha = lightAlpha)
    }
}

/**
 * Resolves card colors rendered inside a COUI bottom sheet or frosted installer dialog so cards
 * lift cleanly off the panel surface.
 */
@Composable
fun couiSheetCardColors(): CardColors {
    val isDark = InstallerTheme.isDark
    val container = if (InstallerTheme.useCouiMonet) {
        if (isDark) {
            COUITheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.76f)
        } else {
            COUITheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f)
        }
    } else if (isDark) {
        Color(0x26FFFFFF)
    } else {
        Color(0xEAFFFFFF)
    }
    return CardDefaults.defaultColors(
        color = container,
        contentColor = COUITheme.colorScheme.onSurface,
    )
}
