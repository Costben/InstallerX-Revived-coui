// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.installer.sheetcontent

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.core.bitmask.hasFlag
import com.rosan.installer.domain.archive.model.UnarchiveErrorAction
import com.rosan.installer.domain.archive.model.UnarchiveStatus
import com.rosan.installer.domain.engine.model.install.UninstallFlags
import com.rosan.installer.ui.page.coui.installer.components.CouiAppInfoSlot
import com.rosan.installer.ui.page.coui.widgets.CouiCheckboxWidget
import com.rosan.installer.ui.page.coui.widgets.CouiErrorTextBlock
import com.rosan.installer.ui.page.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.page.main.installer.InstallerViewAction
import com.rosan.installer.ui.page.main.installer.InstallerViewModel
import com.rosan.installer.ui.page.miuix.installer.components.AppInfoState
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.Check
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiUninstallPrepareContent(
    viewModel: InstallerViewModel,
    onCancel: () -> Unit,
    onUninstall: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val info = uiState.uiUninstallInfo ?: return
    val uninstallFlags = uiState.config.uninstallFlags
    val isArchived = info.isArchived

    val deleteKeepData = uninstallFlags.hasFlag(UninstallFlags.DELETE_KEEP_DATA)
    val deleteAllUsers = uninstallFlags.hasFlag(UninstallFlags.DELETE_ALL_USERS)
    val deleteSystemApp = uninstallFlags.hasFlag(UninstallFlags.DELETE_SYSTEM_APP)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CouiAppInfoSlot(
            appInfo = AppInfoState(
                icon = uiState.displayIcons[info.packageName],
                label = info.appLabel ?: "Unknown App",
                packageName = info.packageName,
            ),
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (isArchived) {
            Text(
                text = stringResource(R.string.uninstall_archive_message),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
                style = COUITheme.textStyles.body1,
            )
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                cornerRadius = CardDefaults.GroupCornerRadius,
                weight = CardDefaults.GroupWeight,
                colors = couiSheetCardColors(),
            ) {
                CouiCheckboxWidget(
                    title = stringResource(id = R.string.uninstall_keep_data),
                    description = stringResource(id = R.string.uninstall_keep_data_desc),
                    checked = deleteKeepData,
                    onCheckedChange = { isChecked ->
                        viewModel.dispatch(
                            InstallerViewAction.ToggleUninstallFlag(
                                flag = UninstallFlags.DELETE_KEEP_DATA,
                                enable = isChecked,
                            ),
                        )
                    },
                )
                CouiCheckboxWidget(
                    title = stringResource(id = R.string.uninstall_all_users),
                    description = stringResource(id = R.string.uninstall_all_users_desc),
                    checked = deleteAllUsers,
                    onCheckedChange = { isChecked ->
                        viewModel.dispatch(
                            InstallerViewAction.ToggleUninstallFlag(
                                flag = UninstallFlags.DELETE_ALL_USERS,
                                enable = isChecked,
                            ),
                        )
                    },
                )
                CouiCheckboxWidget(
                    title = stringResource(id = R.string.uninstall_delete_system_app),
                    description = stringResource(id = R.string.uninstall_delete_system_app_desc),
                    checked = deleteSystemApp,
                    onCheckedChange = { isChecked ->
                        viewModel.dispatch(
                            InstallerViewAction.ToggleUninstallFlag(
                                flag = UninstallFlags.DELETE_SYSTEM_APP,
                                enable = isChecked,
                            ),
                        )
                    },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                text = stringResource(R.string.cancel),
                modifier = Modifier.weight(1f),
                onClick = onCancel,
            )
            TextButton(
                text = stringResource(if (isArchived) R.string.uninstall_archive else R.string.uninstall),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColors(
                    color = COUITheme.colorScheme.errorContainer,
                    textColor = COUITheme.colorScheme.error,
                ),
                onClick = onUninstall,
            )
        }
    }
}

@Composable
fun CouiUninstallingContent(
    viewModel: InstallerViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val info = uiState.uiUninstallInfo ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CouiAppInfoSlot(
            appInfo = AppInfoState(
                icon = uiState.displayIcons[info.packageName],
                label = info.appLabel ?: "Unknown App",
                packageName = info.packageName,
            ),
        )
        Spacer(modifier = Modifier.height(28.dp))

        Button(
            enabled = false,
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 16.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfiniteProgressIndicator()
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = stringResource(R.string.installer_uninstalling))
            }
        }
    }
}

@Composable
fun CouiUninstallSuccessContent(
    viewModel: InstallerViewModel,
    onClose: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val info = uiState.uiUninstallInfo ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CouiAppInfoSlot(
            appInfo = AppInfoState(
                icon = uiState.displayIcons[info.packageName],
                label = info.appLabel ?: "Unknown App",
                packageName = info.packageName,
            ),
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = COUIIcons.Basic.Check,
                contentDescription = null,
                tint = COUITheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = stringResource(R.string.uninstall_success_message),
                style = COUITheme.textStyles.title2,
                fontWeight = FontWeight.SemiBold,
                color = COUITheme.colorScheme.primary,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
        ) {
            TextButton(
                text = stringResource(R.string.finish),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColorsPrimary(),
                onClick = onClose,
            )
        }
    }
}

@Composable
fun CouiUninstallFailedContent(
    viewModel: InstallerViewModel,
    onClose: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentError = uiState.error
    val info = uiState.uiUninstallInfo ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CouiAppInfoSlot(
            appInfo = AppInfoState(
                icon = uiState.displayIcons[info.packageName],
                label = info.appLabel ?: "Unknown App",
                packageName = info.packageName,
            ),
        )
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = couiSheetCardColors(),
        ) {
            CouiErrorTextBlock(
                error = currentError,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 12.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
        ) {
            TextButton(
                onClick = onClose,
                text = stringResource(R.string.close),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun CouiUnarchivePrepareContent(
    appLabel: CharSequence,
    installerLabel: CharSequence,
    onCancel: () -> Unit,
    onRestore: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.unarchive_title, appLabel),
            style = COUITheme.textStyles.title3,
            color = COUITheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
        Text(
            text = stringResource(R.string.unarchive_message, installerLabel),
            style = COUITheme.textStyles.body1,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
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
                text = stringResource(R.string.cancel),
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onRestore,
                text = stringResource(R.string.unarchive_restore),
                colors = ButtonDefaults.textButtonColorsPrimary(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun CouiUnarchiveErrorContent(
    status: UnarchiveStatus,
    requiredBytes: Long,
    installerLabel: CharSequence?,
    onClose: () -> Unit,
    onPrimaryAction: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = couiUnarchiveErrorTitle(status, installerLabel),
            style = COUITheme.textStyles.title3,
            color = COUITheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
        Text(
            text = couiUnarchiveErrorMessage(status, requiredBytes, installerLabel),
            style = COUITheme.textStyles.body1,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onClose,
                text = stringResource(R.string.close),
                modifier = Modifier.weight(1f),
            )
            if (status.primaryAction != UnarchiveErrorAction.CLOSE) {
                TextButton(
                    onClick = onPrimaryAction,
                    text = stringResource(status.actionLabelResId),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun couiUnarchiveErrorTitle(
    status: UnarchiveStatus,
    installerLabel: CharSequence?,
): String = when (status) {
    UnarchiveStatus.InstallerDisabled,
    UnarchiveStatus.InstallerUninstalled,
    -> stringResource(
        status.titleResId,
        installerLabel ?: stringResource(R.string.installer_label_unknown),
    )

    else -> stringResource(status.titleResId)
}

@Composable
private fun couiUnarchiveErrorMessage(
    status: UnarchiveStatus,
    requiredBytes: Long,
    installerLabel: CharSequence?,
): String {
    val context = LocalContext.current
    return when (status) {
        UnarchiveStatus.InsufficientStorage -> stringResource(
            status.messageResId,
            Formatter.formatShortFileSize(context, requiredBytes),
        )

        UnarchiveStatus.InstallerDisabled,
        UnarchiveStatus.InstallerUninstalled,
        -> stringResource(
            status.messageResId,
            installerLabel ?: stringResource(R.string.installer_label_unknown),
        )

        else -> stringResource(status.messageResId)
    }
}
