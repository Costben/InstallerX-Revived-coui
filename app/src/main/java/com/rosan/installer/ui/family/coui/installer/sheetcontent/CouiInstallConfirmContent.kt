// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.session.model.ConfirmationRequestType
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.CouiInstallerTipCard
import com.rosan.installer.ui.feature.installer.InstallerStage
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.squircle.isSquircleEnabled
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiInstallConfirmContent(
    viewModel: InstallerViewModel,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionInfo = uiState.stage as? InstallerStage.InstallConfirm ?: return
    val iconShape = SquircleShape(if (isDialog) 16.dp else 20.dp, squircleEnabled = isSquircleEnabled())

    val tipMessage = when {
        sessionInfo.requestType == ConfirmationRequestType.PRE_APPROVAL -> {
            val initiator = sessionInfo.sourceAppLabel ?: stringResource(R.string.installer_label_unknown)
            stringResource(R.string.install_confirm_pre_approval_tip, initiator)
        }

        sessionInfo.requestType == ConfirmationRequestType.PERMISSIONS -> {
            val initiator = sessionInfo.sourceAppLabel ?: stringResource(R.string.installer_label_unknown)
            stringResource(R.string.install_confirm_permissions_tip, initiator)
        }

        sessionInfo.isOwnershipConflict -> {
            val owner = sessionInfo.sourceAppLabel ?: stringResource(R.string.installer_label_unknown)
            stringResource(R.string.install_confirm_question_update_owner_reminder, owner)
        }

        !sessionInfo.isSelfSession -> {
            val initiator = sessionInfo.sourceAppLabel ?: stringResource(R.string.installer_label_unknown)
            stringResource(R.string.install_confirm_external_request_tip, initiator)
        }

        else -> stringResource(R.string.installer_prepare_type_unknown_confirm)
    }

    val confirmText = if (sessionInfo.isOwnershipConflict) {
        stringResource(R.string.install_anyway)
    } else if (sessionInfo.requestType == ConfirmationRequestType.PRE_APPROVAL) {
        stringResource(R.string.pre_approve)
    } else {
        stringResource(R.string.confirm)
    }

    if (isDialog) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 8.dp),
            ) {
                if (sessionInfo.appIcon != null) {
                    Image(
                        bitmap = sessionInfo.appIcon.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(iconShape),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = sessionInfo.appLabel.toString(),
                    style = COUITheme.textStyles.title3,
                    color = COUITheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )

                Spacer(modifier = Modifier.height(8.dp))
                CouiInstallerTipCard(tipMessage)
            }

            CouiInstallerButtonBar(
                negativeText = stringResource(R.string.cancel),
                onNegativeClick = onCancel,
                negativeEnabled = !uiState.isConfirmationSubmitting,
                positiveText = confirmText,
                onPositiveClick = onConfirm,
                positiveEnabled = !uiState.isConfirmationSubmitting,
            )
        }
        return
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
            ) {
                if (sessionInfo.appIcon != null) {
                    Image(
                        bitmap = sessionInfo.appIcon.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(iconShape),
                    )
                } else {
                    Spacer(modifier = Modifier.size(80.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = sessionInfo.appLabel.toString(),
                    style = COUITheme.textStyles.title2,
                    color = COUITheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
        }

        item {
            CouiInstallerTipCard(tipMessage)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onCancel,
                    enabled = !uiState.isConfirmationSubmitting,
                    text = stringResource(R.string.cancel),
                    modifier = Modifier.weight(1f),
                )

                TextButton(
                    onClick = onConfirm,
                    enabled = !uiState.isConfirmationSubmitting,
                    text = confirmText,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
