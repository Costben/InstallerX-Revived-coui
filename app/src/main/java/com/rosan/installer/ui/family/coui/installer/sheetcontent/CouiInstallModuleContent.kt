// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rosan.installer.R
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.util.KeyEventBlocker
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.layout.DialogButtonBarDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiInstallModuleContent(
    outputLines: List<String>,
    isFinished: Boolean,
    onClose: () -> Unit,
    isDialog: Boolean = false,
) {
    KeyEventBlocker {
        it.key == Key.VolumeDown || it.key == Key.VolumeUp
    }
    val lazyListState = rememberLazyListState()

    LaunchedEffect(outputLines.size, isFinished) {
        if (outputLines.isNotEmpty()) {
            if (!isFinished) {
                lazyListState.animateScrollToItem(index = outputLines.size - 1)
            } else {
                lazyListState.scrollToItem(index = outputLines.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (isDialog) 220.dp else 280.dp)
                .weight(1f, fill = false)
                .then(if (isDialog) Modifier.padding(horizontal = 16.dp, vertical = 6.dp) else Modifier),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = couiSheetCardColors(),
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
            ) {
                items(outputLines) { line ->
                    Text(
                        text = line,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = if (line.startsWith("ERROR:")) COUITheme.colorScheme.error else COUITheme.colorScheme.onSurface,
                    )
                }
            }
        }

        if (isDialog) {
            if (isFinished) {
                CouiInstallerButtonBar(
                    positiveText = stringResource(R.string.close),
                    onPositiveClick = onClose,
                    positiveRecommended = false,
                )
            } else {
                Button(
                    enabled = false,
                    onClick = {},
                    cornerRadius = DialogButtonBarDefaults.ButtonHeight / 2,
                    minHeight = DialogButtonBarDefaults.ButtonHeight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = DialogButtonBarDefaults.ButtonBarPaddingHorizontal,
                            top = DialogButtonBarDefaults.ButtonBarPaddingTop,
                            end = DialogButtonBarDefaults.ButtonBarPaddingHorizontal,
                            bottom = DialogButtonBarDefaults.ButtonBarPaddingBottom,
                        ),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InfiniteProgressIndicator()
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = stringResource(R.string.installer_installing))
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))

            if (isFinished) {
                TextButton(
                    text = stringResource(R.string.close),
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
                )
            } else {
                Button(
                    enabled = false,
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InfiniteProgressIndicator()
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = stringResource(R.string.installer_installing))
                    }
                }
            }
        }
    }
}
