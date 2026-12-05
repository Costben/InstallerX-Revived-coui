// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.installer.sheetcontent

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.domain.engine.model.install.InstallPhase
import com.rosan.installer.ui.page.coui.installer.components.CouiAppInfoSlot
import com.rosan.installer.ui.page.coui.widgets.CouiProgressButton
import com.rosan.installer.ui.page.coui.widgets.CouiProgressButtonDefaults
import com.rosan.installer.ui.page.main.installer.InstallerStage
import com.rosan.installer.ui.page.miuix.installer.components.AppInfoState
import com.rosan.installer.ui.theme.InstallerTheme
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiInstallingContent(
    stage: InstallerStage.Installing,
    appInfo: AppInfoState,
    onButtonClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val displayLabel = stage.appLabel ?: appInfo.label

        CouiAppInfoSlot(appInfo = appInfo)

        Spacer(modifier = Modifier.height(28.dp))

        val progressText = if (stage.total > 1) {
            stringResource(
                R.string.installing_progress_text,
                displayLabel,
                stage.current,
                stage.total,
            )
        } else {
            null
        }

        progressText?.let {
            Text(
                text = it,
                style = COUITheme.textStyles.footnote1,
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            )
        }

        val animatedProgress by animateFloatAsState(
            targetValue = stage.progress,
            animationSpec = tween(durationMillis = 300),
            label = "CouiInstallProgress",
        )

        val useMonet = InstallerTheme.useCouiMonet
        val contentColor = if (animatedProgress < 0.45f) {
            if (useMonet) COUITheme.colorScheme.onSecondaryContainer else COUITheme.colorScheme.onSecondaryVariant
        } else {
            COUITheme.colorScheme.onPrimary
        }

        CouiProgressButton(
            progress = animatedProgress,
            onClick = onButtonClick,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 16.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
            colors = CouiProgressButtonDefaults.colors(
                trackColor = if (useMonet) COUITheme.colorScheme.secondaryContainer else COUITheme.colorScheme.secondaryVariant,
                progressColor = COUITheme.colorScheme.primary,
                contentColor = contentColor,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfiniteProgressIndicator(color = contentColor)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    color = contentColor,
                    text = stringResource(
                        if (stage.total == 1 && stage.phase == InstallPhase.WRITING) {
                            R.string.installer_writing
                        } else {
                            R.string.installer_installing
                        },
                    ),
                )
            }
        }
    }
}
