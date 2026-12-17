// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.widgets

import androidx.compose.runtime.Composable
import io.github.suqi8.coui.kmp.window.WindowLoadingDialog

@Composable
fun CouiBlockingLoadingDialog(visible: Boolean, text: String) {
    WindowLoadingDialog(
        show = visible,
        text = text,
    )
}
