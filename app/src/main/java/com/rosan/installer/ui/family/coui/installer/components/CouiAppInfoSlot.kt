// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.components

import android.content.ClipData
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.ui.family.miuix.installer.components.AppInfoState
import com.rosan.installer.util.toast
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.launch

/**
 * ColorOS 17 styled centered application summary block showing the app icon as the launcher draws
 * it, with long-press-to-copy for app name and package name.
 */
@Composable
fun CouiAppInfoSlot(
    modifier: Modifier = Modifier,
    appInfo: AppInfoState,
    iconSize: Dp = 68.dp,
    onIconClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .then(
                    if (onIconClick != null) Modifier.clickable { onIconClick() } else Modifier,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (appInfo.icon != null) {
                Image(
                    bitmap = appInfo.icon,
                    contentDescription = "App Icon",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Text(
            modifier = Modifier
                .basicMarquee()
                .pointerInput(appInfo.label) {
                    detectTapGestures(
                        onLongPress = {
                            scope.launch {
                                val clipData = ClipData.newPlainText("App Name", appInfo.label)
                                clipboard.setClipEntry(clipData.toClipEntry())
                                context.toast(R.string.copied_format, appInfo.label)
                            }
                        },
                    )
                },
            text = appInfo.label,
            style = COUITheme.textStyles.title2,
            fontWeight = FontWeight.SemiBold,
            color = COUITheme.colorScheme.onSurface,
        )
        Text(
            modifier = Modifier
                .basicMarquee()
                .pointerInput(appInfo.packageName) {
                    detectTapGestures(
                        onLongPress = {
                            scope.launch {
                                val clipData = ClipData.newPlainText("Package Name", appInfo.packageName)
                                clipboard.setClipEntry(clipData.toClipEntry())
                                context.toast(R.string.copied_format, appInfo.packageName)
                            }
                        },
                    )
                },
            text = appInfo.packageName,
            style = COUITheme.textStyles.body2,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}
