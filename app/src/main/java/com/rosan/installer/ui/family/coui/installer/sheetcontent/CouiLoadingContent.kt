// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiLoadingContent(
    statusText: String,
    isDialog: Boolean = false,
) {
    Box(
        modifier = if (isDialog) {
            Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp, max = 240.dp)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
        },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = statusText,
                color = COUITheme.colorScheme.onSurface,
                style = COUITheme.textStyles.body1,
            )
        }
    }
}
