// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import com.rosan.installer.ui.family.coui.installer.components.CouiAppInfoSlot
import com.rosan.installer.ui.family.coui.installer.components.CouiCompactIdentityRow
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.CouiCheckboxWidget
import com.rosan.installer.ui.family.coui.widgets.CouiErrorTextBlock
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.feature.installer.InstallerViewAction
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.family.miuix.installer.components.AppInfoState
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
import io.github.suqi8.coui.kmp.layout.DialogButtonBarDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiUninstallPrepareContent(
    viewModel: InstallerViewModel,
    onCancel: () -> Unit,
    onUninstall: () -> Unit,
    isDialog: Boolean = false,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isDialog) Modifier.padding(horizontal = 16.dp, vertical = 6.dp) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CouiAppInfoSlot(
                appInfo = AppInfoState(
                    icon = uiState.displayIcons[info.packageName],
                    label = info.appLabel ?: "Unknown App",
                    packageName = info.packageName,
                ),
                iconSize = if (isDialog) 56.dp else 68.dp,
            )
            Spacer(modifier = Modifier.height(if (isDialog) 12.dp else 20.dp))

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
        }

        if (isDialog) {
            CouiInstallerButtonBar(
                negativeText = stringResource(R.string.cancel),
                onNegativeClick = onCancel,
                positiveText = stringResource(if (isArchived) R.string.uninstall_archive else R.string.uninstall),
                onPositiveClick = onUninstall,
                positiveDanger = true,
            )
        } else {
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
}

@Composable
fun CouiUninstallingContent(
    viewModel: InstallerViewModel,
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val info = uiState.uiUninstallInfo ?: return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isDialog) Modifier.padding(horizontal = 16.dp, vertical = 16.dp) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CouiAppInfoSlot(
            appInfo = AppInfoState(
                icon = uiState.displayIcons[info.packageName],
                label = info.appLabel ?: "Unknown App",
                packageName = info.packageName,
            ),
            iconSize = if (isDialog) 56.dp else 68.dp,
        )
        Spacer(modifier = Modifier.height(if (isDialog) 20.dp else 28.dp))

        Button(
            enabled = false,
            onClick = {},
            cornerRadius = if (isDialog) DialogButtonBarDefaults.ButtonHeight / 2 else ButtonDefaults.CornerRadius,
            minHeight = if (isDialog) DialogButtonBarDefaults.ButtonHeight else ButtonDefaults.MinHeight,
            modifier = if (isDialog) {
                Modifier.fillMaxWidth()
            } else {
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 16.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp)
            },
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
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val info = uiState.uiUninstallInfo ?: return

    if (isDialog) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CouiCompactIdentityRow(
                icon = uiState.displayIcons[info.packageName],
                title = info.appLabel ?: "Unknown App",
                iconSize = 48.dp,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 20.dp, bottom = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = COUIIcons.Basic.Check,
                        contentDescription = null,
                        tint = COUITheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.uninstall_success_message),
                        style = COUITheme.textStyles.footnote1,
                        fontWeight = FontWeight.SemiBold,
                        color = COUITheme.colorScheme.primary,
                    )
                }
            }
            CouiInstallerButtonBar(
                positiveText = stringResource(R.string.finish),
                onPositiveClick = onClose,
            )
        }
        return
    }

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
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentError = uiState.error
    val info = uiState.uiUninstallInfo ?: return

    if (isDialog) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 20.dp, bottom = 8.dp),
            ) {
                CouiCompactIdentityRow(
                    icon = uiState.displayIcons[info.packageName],
                    title = info.appLabel ?: "Unknown App",
                    iconSize = 44.dp,
                ) {
                    Text(
                        text = info.packageName,
                        style = COUITheme.textStyles.body2,
                        color = COUITheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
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
                            .heightIn(max = 200.dp)
                            .padding(16.dp),
                    )
                }
            }
            CouiInstallerButtonBar(
                positiveText = stringResource(R.string.close),
                onPositiveClick = onClose,
                positiveRecommended = false,
            )
        }
        return
    }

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
    isDialog: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.unarchive_title, appLabel),
            style = COUITheme.textStyles.title3,
            color = COUITheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        Text(
            text = stringResource(R.string.unarchive_message, installerLabel),
            style = COUITheme.textStyles.body2,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        if (isDialog) {
            CouiInstallerButtonBar(
                negativeText = stringResource(R.string.cancel),
                onNegativeClick = onCancel,
                positiveText = stringResource(R.string.unarchive_restore),
                onPositiveClick = onRestore,
            )
        } else {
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
}

@Composable
fun CouiUnarchiveErrorContent(
    status: UnarchiveStatus,
    requiredBytes: Long,
    installerLabel: CharSequence?,
    onClose: () -> Unit,
    onPrimaryAction: () -> Unit,
    isDialog: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = couiUnarchiveErrorTitle(status, installerLabel),
            style = COUITheme.textStyles.title3,
            color = COUITheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        Text(
            text = couiUnarchiveErrorMessage(status, requiredBytes, installerLabel),
            style = COUITheme.textStyles.body2,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        if (isDialog) {
            if (status.primaryAction != UnarchiveErrorAction.CLOSE) {
                CouiInstallerButtonBar(
                    negativeText = stringResource(R.string.close),
                    onNegativeClick = onClose,
                    positiveText = stringResource(status.actionLabelResId),
                    onPositiveClick = onPrimaryAction,
                )
            } else {
                CouiInstallerButtonBar(
                    positiveText = stringResource(R.string.close),
                    onPositiveClick = onClose,
                    positiveRecommended = false,
                )
            }
        } else {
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
