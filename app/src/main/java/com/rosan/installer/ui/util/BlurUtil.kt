// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2025-2026 InstallerX Revived contributors
package com.rosan.installer.ui.util

import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import java.util.function.Consumer

/**
 * Applies a window-level blur-behind effect (Android 12+).
 * Correctly handles Activity and Dialog windows, and respects system settings.
 */
@Composable
fun WindowBlurEffect(useBlur: Boolean, blurRadius: Int = 30) {
    // Window-level blur is only supported on Android 12 (API 31) and above.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

    val window = findCurrentWindow() ?: return
    val blurEnabledBySystem = isCrossWindowBlurEnabled()

    // Clear blur only when leaving composition or switching windows so animated radius
    // updates smoothly without clearing and re-adding FLAG_BLUR_BEHIND each frame.
    DisposableEffect(window) {
        onDispose {
            // Ensure blur is removed when the composable leaves the tree.
            window.clearBlur()
        }
    }

    SideEffect {
        val targetRadius = blurRadius.coerceIn(0, 150)
        if (useBlur && blurEnabledBySystem && targetRadius > 0) {
            window.applyBlur(targetRadius)
        } else {
            window.clearBlur()
        }
    }
}

/**
 * Finds the [Window] instance for the current composition.
 */
@Composable
private fun findCurrentWindow(): Window? {
    val view = LocalView.current
    // 1. Check if we are in a Dialog (Compose Dialogs use DialogWindowProvider)
    val dialogWindow = (view.parent as? DialogWindowProvider)?.window
    if (dialogWindow != null) return dialogWindow

    // 2. Otherwise, find the Activity window
    return LocalActivity.current?.window
}

/**
 * Reactive check for system-wide blur support.
 * Blur might be disabled by the user in Accessibility or automatically in Battery Saver mode.
 */
@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun isCrossWindowBlurEnabled(): Boolean {
    val context = LocalContext.current
    val wm = remember(context) { context.getSystemService(WindowManager::class.java) }

    // Initialize with the current real-time state instead of 'false'.
    var isEnabled by remember { mutableStateOf(wm.isCrossWindowBlurEnabled) }

    DisposableEffect(wm) {
        val listener = Consumer<Boolean> { enabled ->
            isEnabled = enabled
        }

        wm.addCrossWindowBlurEnabledListener(listener)

        onDispose {
            wm.removeCrossWindowBlurEnabledListener(listener)
        }
    }

    return isEnabled
}

@RequiresApi(Build.VERSION_CODES.S)
private fun Window.applyBlur(radius: Int) {
    val targetRadius = radius.coerceIn(0, 150) // System usually clamps to 150.
    val current = attributes
    val hasFlag = (current.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0
    if (hasFlag && current.blurBehindRadius == targetRadius) return

    // FLAG_BLUR_BEHIND is required for window blur to work.
    attributes = current.apply {
        flags = flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
        blurBehindRadius = targetRadius
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun Window.clearBlur() {
    val current = attributes
    val hasFlag = (current.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0
    if (!hasFlag && current.blurBehindRadius == 0) return

    attributes = current.apply {
        flags = flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
        blurBehindRadius = 0
    }
}
