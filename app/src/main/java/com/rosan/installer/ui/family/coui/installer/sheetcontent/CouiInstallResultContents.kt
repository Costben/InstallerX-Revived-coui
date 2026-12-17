// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.device.provider.DeviceCapabilityProvider
import com.rosan.installer.domain.engine.model.packageinfo.AppEntity
import com.rosan.installer.domain.privileged.usecase.OpenAppUseCase
import com.rosan.installer.domain.privileged.usecase.OpenAppUseCase.Companion.PRIVILEGED_START_TIMEOUT_MS
import com.rosan.installer.domain.privileged.usecase.OpenLSPosedUseCase
import com.rosan.installer.domain.session.model.InstallResult
import com.rosan.installer.domain.settings.model.config.isPrivileged
import com.rosan.installer.ui.family.coui.installer.components.CouiAppInfoSlot
import com.rosan.installer.ui.family.coui.installer.components.CouiCompactIdentityRow
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.CouiErrorTextBlock
import com.rosan.installer.ui.family.coui.widgets.CouiNavigationItemWidget
import com.rosan.installer.ui.family.coui.widgets.CouiToolbarActionButton
import com.rosan.installer.ui.family.coui.widgets.CouiUninstallConfirmationDialog
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.feature.installer.InstallerViewAction
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.family.miuix.installer.components.AppInfoState
import com.rosan.installer.ui.util.isGestureNavigation
import com.rosan.installer.ui.util.rememberErrorSuggestions
import com.rosan.installer.util.help
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.Check
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

@Composable
fun CouiInstallSuccessContent(
    appInfo: AppInfoState,
    viewModel: InstallerViewModel,
    closeSessionCountDown: Int,
    onClose: () -> Unit,
    isDialog: Boolean = false,
    onAppInfoClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val config = uiState.config
    val coroutineScope = rememberCoroutineScope()
    val capabilityProvider: DeviceCapabilityProvider = koinInject()
    val openAppUseCase: OpenAppUseCase = koinInject()
    val openLSPosedUseCase: OpenLSPosedUseCase = koinInject()

    val isXposedModule =
        uiState.viewSettings.detectXposedModule && (appInfo.primaryEntity as? AppEntity.BaseEntity)?.isXposedModule == true
    val hasPrivilege = config.isPrivileged(capabilityProvider)

    val launchIntent = remember(appInfo.packageName) {
        if (appInfo.packageName.isNotEmpty()) {
            context.packageManager.getLaunchIntentForPackage(appInfo.packageName)
        } else {
            null
        }
    }

    val onOpenLSPosed: () -> Unit = {
        viewModel.dispatch(InstallerViewAction.PrepareClose)
        coroutineScope.launch(Dispatchers.IO) {
            val success = openLSPosedUseCase(config)
            if (success) {
                withContext(Dispatchers.Main) {
                    viewModel.dispatch(InstallerViewAction.Close)
                }
            }
        }
    }

    val onOpenApp: (Intent) -> Unit = { intent ->
        viewModel.dispatch(InstallerViewAction.PrepareClose)
        coroutineScope.launch(Dispatchers.IO) {
            val result = openAppUseCase(
                config = config,
                launchIntent = intent,
            )

            when (result) {
                is OpenAppUseCase.Result.SuccessPrivileged -> {
                    withContext(Dispatchers.Main) {
                        viewModel.dispatch(InstallerViewAction.Close)
                    }
                }

                is OpenAppUseCase.Result.FallbackRequired -> {
                    withContext(Dispatchers.Main) {
                        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

                        if (!hasPrivilege) {
                            delay(closeSessionCountDown * 1000L)
                        } else {
                            delay(PRIVILEGED_START_TIMEOUT_MS)
                        }
                        viewModel.dispatch(InstallerViewAction.Close)
                    }
                }
            }
        }
    }

    if (isDialog) {
        val versionName = (appInfo.primaryEntity as? AppEntity.BaseEntity)?.versionName
        Column(modifier = Modifier.fillMaxWidth()) {
            CouiCompactIdentityRow(
                icon = appInfo.icon,
                title = appInfo.label,
                iconSize = 48.dp,
                trailingContent = onAppInfoClick?.let { click ->
                    {
                        CouiToolbarActionButton(
                            icon = COUIIcons.Info,
                            contentDescription = stringResource(R.string.installer_settings),
                            onClick = click,
                        )
                    }
                },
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
                        text = buildString {
                            append(stringResource(R.string.installer_install_success))
                            if (!versionName.isNullOrBlank()) {
                                append(" · ")
                                append(versionName)
                            }
                        },
                        style = COUITheme.textStyles.footnote1,
                        fontWeight = FontWeight.SemiBold,
                        color = COUITheme.colorScheme.primary,
                    )
                }
            }

            if (isXposedModule && uiState.viewSettings.quickOpenLSPosed && hasPrivilege) {
                TextButton(
                    text = stringResource(R.string.open_lsposed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp),
                    onClick = onOpenLSPosed,
                )
            }

            if (launchIntent != null) {
                CouiInstallerButtonBar(
                    negativeText = stringResource(R.string.finish),
                    onNegativeClick = onClose,
                    positiveText = stringResource(R.string.open),
                    onPositiveClick = { onOpenApp(launchIntent) },
                )
            } else {
                CouiInstallerButtonBar(
                    positiveText = stringResource(R.string.finish),
                    onPositiveClick = onClose,
                )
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
                text = stringResource(R.string.installer_install_success),
                style = COUITheme.textStyles.title2,
                fontWeight = FontWeight.SemiBold,
                color = COUITheme.colorScheme.primary,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isXposedModule && uiState.viewSettings.quickOpenLSPosed && hasPrivilege) {
            TextButton(
                text = stringResource(R.string.open_lsposed),
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenLSPosed,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                text = stringResource(R.string.finish),
                modifier = Modifier.weight(1f),
                onClick = onClose,
            )
            if (launchIntent != null) {
                TextButton(
                    text = stringResource(R.string.open),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    onClick = { onOpenApp(launchIntent) },
                )
            }
        }
    }
}

@Composable
fun CouiInstallCompletedContent(
    results: List<InstallResult>,
    onClose: () -> Unit,
    isDialog: Boolean = false,
) {
    val filteredResults = remember(results) {
        results
            .groupBy { it.entity.app.packageName }
            .flatMap { (_, groupResults) ->
                val baseResult = groupResults.find { it.entity.app is AppEntity.BaseEntity }
                if (baseResult != null) listOf(baseResult) else listOfNotNull(groupResults.firstOrNull())
            }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .then(if (isDialog) Modifier.padding(horizontal = 16.dp) else Modifier),
        ) {
            LazyColumn(
                modifier = Modifier.wrapContentSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(filteredResults, key = { it.entity.app.packageName + it.entity.app.name }) { result ->
                    CouiResultItemCard(result = result)
                }
            }
        }

        if (isDialog) {
            CouiInstallerButtonBar(
                positiveText = stringResource(R.string.finish),
                onPositiveClick = onClose,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
            ) {
                TextButton(
                    onClick = onClose,
                    text = stringResource(R.string.finish),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CouiResultItemCard(result: InstallResult) {
    val app = result.entity.app
    val appLabel = (app as? AppEntity.BaseEntity)?.label ?: app.packageName

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = CardDefaults.GroupCornerRadius,
        weight = CardDefaults.GroupWeight,
        colors = couiSheetCardColors(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column {
                Text(
                    text = appLabel,
                    style = COUITheme.textStyles.title4,
                    fontWeight = FontWeight.SemiBold,
                    color = COUITheme.colorScheme.onSurface,
                )
                Text(
                    text = app.packageName,
                    style = COUITheme.textStyles.body2,
                    color = COUITheme.colorScheme.onSurfaceVariantSummary,
                )
            }

            if (result.success) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = COUIIcons.Basic.Check,
                        contentDescription = "Success",
                        tint = COUITheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.installer_install_success),
                        style = COUITheme.textStyles.body1,
                        fontWeight = FontWeight.Medium,
                        color = COUITheme.colorScheme.primary,
                    )
                }
            } else if (result.error != null) {
                CouiCompletedErrorCardContent(error = result.error)
            }
        }
    }
}

@Composable
private fun CouiCompletedErrorCardContent(error: Throwable, modifier: Modifier = Modifier) {
    val contentColor = COUITheme.colorScheme.error

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = COUIIcons.Close,
                contentDescription = stringResource(R.string.installer_install_failed),
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = error.help(),
                fontWeight = FontWeight.SemiBold,
                style = COUITheme.textStyles.body2,
                color = contentColor,
            )
        }

        HorizontalDivider(color = COUITheme.colorScheme.dividerLine)

        Text(
            text = (error.message ?: "An unknown error occurred.").trim(),
            style = COUITheme.textStyles.footnote1,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )
    }
}

@Composable
fun CouiInstallFailedContent(
    appInfo: AppInfoState,
    viewModel: InstallerViewModel,
    onClose: () -> Unit,
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentError = uiState.error

    if (isDialog) {
        val showUninstallConfirmDialogState = remember { mutableStateOf(false) }
        var confirmKeepData by remember { mutableStateOf(false) }
        var pendingConflictingPackage by remember { mutableStateOf<String?>(null) }

        val visibleSuggestions = rememberErrorSuggestions(
            error = currentError,
            viewModel = viewModel,
            onShowUninstallConfirm = { keepData, conflictingPkg ->
                confirmKeepData = keepData
                pendingConflictingPackage = conflictingPkg
                showUninstallConfirmDialogState.value = true
            },
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 20.dp, bottom = 8.dp),
            ) {
                CouiCompactIdentityRow(
                    icon = appInfo.icon,
                    title = stringResource(R.string.installer_install_failed),
                    iconSize = 44.dp,
                ) {
                    Text(
                        text = appInfo.packageName.ifEmpty { appInfo.label },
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

                    if (visibleSuggestions.isNotEmpty()) {
                        visibleSuggestions.forEach { suggestion ->
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = COUITheme.colorScheme.dividerLine,
                            )
                            CouiNavigationItemWidget(
                                title = stringResource(id = suggestion.labelRes),
                                description = suggestion.descriptionRes?.let { stringResource(id = it) },
                                onClick = suggestion.onClick,
                            )
                        }
                    }
                }
            }

            CouiInstallerButtonBar(
                positiveText = stringResource(R.string.close),
                onPositiveClick = onClose,
                positiveRecommended = false,
            )
        }

        CouiUninstallConfirmationDialog(
            showState = showUninstallConfirmDialogState,
            onDismiss = { showUninstallConfirmDialogState.value = false },
            onConfirm = {
                viewModel.dispatch(
                    InstallerViewAction.UninstallAndRetryInstall(
                        keepData = confirmKeepData,
                        conflictingPackage = pendingConflictingPackage,
                    ),
                )
            },
            keepData = confirmKeepData,
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CouiAppInfoSlot(appInfo = appInfo)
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
        CouiErrorSuggestions(
            error = currentError,
            viewModel = viewModel,
        )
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
private fun CouiErrorSuggestions(
    error: Throwable,
    viewModel: InstallerViewModel,
) {
    val showUninstallConfirmDialogState = remember { mutableStateOf(false) }
    var confirmKeepData by remember { mutableStateOf(false) }
    var pendingConflictingPackage by remember { mutableStateOf<String?>(null) }

    val visibleSuggestions = rememberErrorSuggestions(
        error = error,
        viewModel = viewModel,
        onShowUninstallConfirm = { keepData, conflictingPkg ->
            confirmKeepData = keepData
            pendingConflictingPackage = conflictingPkg
            showUninstallConfirmDialogState.value = true
        },
    )

    if (visibleSuggestions.isNotEmpty()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SmallTitle(text = stringResource(R.string.smart_suggestions))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                cornerRadius = CardDefaults.GroupCornerRadius,
                weight = CardDefaults.GroupWeight,
                colors = couiSheetCardColors(),
            ) {
                visibleSuggestions.forEach { suggestion ->
                    CouiNavigationItemWidget(
                        title = stringResource(id = suggestion.labelRes),
                        description = suggestion.descriptionRes?.let { stringResource(id = it) },
                        onClick = suggestion.onClick,
                    )
                }
            }
        }
    }

    CouiUninstallConfirmationDialog(
        showState = showUninstallConfirmDialogState,
        onDismiss = { showUninstallConfirmDialogState.value = false },
        onConfirm = {
            viewModel.dispatch(
                InstallerViewAction.UninstallAndRetryInstall(
                    keepData = confirmKeepData,
                    conflictingPackage = pendingConflictingPackage,
                ),
            )
        },
        keepData = confirmKeepData,
    )
}

@Composable
fun CouiNonInstallFailedContent(
    error: Throwable,
    onClose: () -> Unit,
    isDialog: Boolean = false,
) {
    if (isDialog) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 8.dp),
                cornerRadius = CardDefaults.GroupCornerRadius,
                weight = CardDefaults.GroupWeight,
                colors = couiSheetCardColors(),
            ) {
                CouiErrorTextBlock(
                    error = error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .padding(16.dp),
                )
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
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = couiSheetCardColors(),
        ) {
            CouiErrorTextBlock(
                error = error,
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
                text = stringResource(R.string.close),
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
