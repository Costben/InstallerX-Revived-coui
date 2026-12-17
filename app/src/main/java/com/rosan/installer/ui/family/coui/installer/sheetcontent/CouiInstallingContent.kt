// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.domain.engine.model.install.InstallPhase
import com.rosan.installer.ui.family.coui.installer.components.CouiAppInfoSlot
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.CouiProgressButton
import com.rosan.installer.ui.family.coui.widgets.CouiProgressButtonDefaults
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.feature.installer.InstallerStage
import com.rosan.installer.ui.family.miuix.installer.components.AppInfoState
import com.rosan.installer.ui.theme.InstallerTheme
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.roundToInt

@Composable
fun CouiInstallingContent(
    stage: InstallerStage.Installing,
    appInfo: AppInfoState,
    onButtonClick: () -> Unit,
    isDialog: Boolean = false,
    canBackground: Boolean = true,
) {
    val displayLabel = stage.appLabel ?: appInfo.label
    val animatedProgress by animateFloatAsState(
        targetValue = stage.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "CouiInstallProgress",
    )
    val phaseText = stringResource(
        if (stage.total == 1 && stage.phase == InstallPhase.WRITING) {
            R.string.installer_writing
        } else {
            R.string.installer_installing
        },
    )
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

    if (isDialog) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 22.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CouiAppInfoSlot(
                    appInfo = appInfo,
                    iconSize = 56.dp,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                    colors = couiSheetCardColors(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = progressText ?: phaseText,
                                style = COUITheme.textStyles.footnote1,
                                color = COUITheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.weight(1f),
                            )
                            if (stage.progress > 0f) {
                                Text(
                                    text = "${(animatedProgress * 100).roundToInt()}%",
                                    style = COUITheme.textStyles.footnote1,
                                    fontWeight = FontWeight.SemiBold,
                                    color = COUITheme.colorScheme.primary,
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = if (stage.progress > 0f) animatedProgress else null,
                            height = 5.dp,
                        )
                    }
                }
            }

            if (canBackground) {
                CouiInstallerButtonBar(
                    positiveText = stringResource(R.string.installer_move_to_background),
                    onPositiveClick = onButtonClick,
                    positiveRecommended = false,
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CouiAppInfoSlot(appInfo = appInfo)

        Spacer(modifier = Modifier.height(28.dp))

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
                    text = phaseText,
                )
            }
        }
    }
}
