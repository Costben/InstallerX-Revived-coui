// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.ui.family.coui.widgets.CouiProgressButton
import com.rosan.installer.ui.family.coui.widgets.CouiProgressButtonDefaults
import com.rosan.installer.ui.feature.installer.InstallerStage
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.theme.InstallerTheme
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.layout.DialogButtonBarDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiInstallPreparingContent(
    viewModel: InstallerViewModel,
    onBackground: () -> Unit,
    @StringRes descriptionRes: Int = R.string.installer_preparing_desc,
    descriptionText: String? = null,
    @StringRes buttonTextRes: Int = R.string.loading,
    showButton: Boolean = true,
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val stage = uiState.stage
    val progress = if (stage is InstallerStage.Preparing) stage.progress else -1f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "CouiPreparingProgress",
    )

    val useMonet = InstallerTheme.useCouiMonet
    val contentColor = if (animatedProgress < 0.45f) {
        if (useMonet) COUITheme.colorScheme.onSecondaryContainer else COUITheme.colorScheme.onSecondaryVariant
    } else {
        COUITheme.colorScheme.onPrimary
    }

    if (isDialog) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                InfiniteProgressIndicator()
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = descriptionText ?: stringResource(descriptionRes),
                    color = COUITheme.colorScheme.onSurface,
                    style = COUITheme.textStyles.body2,
                    textAlign = TextAlign.Center,
                )
            }

            if (showButton) {
                CouiProgressButton(
                    progress = animatedProgress,
                    onClick = onBackground,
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
                    colors = CouiProgressButtonDefaults.colors(
                        trackColor = if (useMonet) COUITheme.colorScheme.secondaryContainer else COUITheme.colorScheme.secondaryVariant,
                        progressColor = COUITheme.colorScheme.primary,
                        contentColor = contentColor,
                    ),
                ) {
                    Text(
                        color = contentColor,
                        text = stringResource(buttonTextRes),
                    )
                }
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.45f),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 84.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            InfiniteProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = descriptionText ?: stringResource(descriptionRes),
                color = COUITheme.colorScheme.onSurface,
                style = COUITheme.textStyles.body1,
            )
        }

        if (showButton) {
            CouiProgressButton(
                progress = animatedProgress,
                onClick = onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(top = 20.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
                colors = CouiProgressButtonDefaults.colors(
                    trackColor = if (useMonet) COUITheme.colorScheme.secondaryContainer else COUITheme.colorScheme.secondaryVariant,
                    progressColor = COUITheme.colorScheme.primary,
                    contentColor = contentColor,
                ),
            ) {
                Text(
                    color = contentColor,
                    text = stringResource(buttonTextRes),
                )
            }
        }
    }
}
