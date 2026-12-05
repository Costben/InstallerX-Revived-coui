// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.installer

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.engine.exception.ModuleInstallException
import com.rosan.installer.domain.engine.model.install.MmzSelectionMode
import com.rosan.installer.domain.engine.model.packageinfo.AppEntity
import com.rosan.installer.domain.engine.model.source.DataType
import com.rosan.installer.domain.session.model.ConfirmationRequestType
import com.rosan.installer.domain.session.repository.InstallerSessionRepository
import com.rosan.installer.domain.settings.model.preferences.RootMode
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallChoiceContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallCompletedContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallConfirmContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallExtendedMenuContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallFailedContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallModuleContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallPrepareContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallPreparePermissionContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallPreparingContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallSuccessContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiInstallingContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiLoadingContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiNonInstallFailedContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiPrepareSettingsContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiUnarchiveErrorContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiUnarchivePrepareContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiUninstallFailedContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiUninstallPrepareContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiUninstallSuccessContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.CouiUninstallingContent
import com.rosan.installer.ui.page.coui.installer.sheetcontent.couiUnarchiveErrorTitle
import com.rosan.installer.ui.page.coui.widgets.CouiBackButton
import com.rosan.installer.ui.page.coui.widgets.CouiDropdownItem
import com.rosan.installer.ui.page.coui.widgets.CouiToolbarActionButton
import com.rosan.installer.ui.page.coui.widgets.couiSheetBackgroundColor
import com.rosan.installer.ui.page.main.installer.InstallerStage
import com.rosan.installer.ui.page.main.installer.InstallerViewAction
import com.rosan.installer.ui.page.main.installer.InstallerViewModel
import com.rosan.installer.ui.page.main.installer.rememberUnknownSourcePermissionActionVisible
import com.rosan.installer.ui.page.main.widget.util.InstallerEventCollector
import com.rosan.installer.ui.page.miuix.installer.components.rememberAppInfoState
import com.rosan.installer.ui.theme.InstallerCouiTheme
import com.rosan.installer.ui.theme.InstallerTheme
import com.rosan.installer.ui.theme.LocalInstallerColorScheme
import com.rosan.installer.ui.theme.material.dynamicColorScheme
import com.rosan.installer.ui.util.WindowBlurEffect
import com.rosan.installer.ui.util.getSupportTitle
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.ListPopupDefaults
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.blur.LocalBlurEnabled
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.window.WindowBottomSheet
import io.github.suqi8.coui.kmp.window.WindowListPopup
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CouiInstallerPage(
    session: InstallerSessionRepository,
    viewModel: InstallerViewModel = koinViewModel { parametersOf(session) },
) {
    val context = LocalContext.current
    val showBottomSheet = remember { mutableStateOf(true) }
    val pendingDismissAction = remember { mutableStateOf<(() -> Unit)?>(null) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val stage = uiState.stage
    val settings = uiState.viewSettings
    val showSettings = uiState.showMiuixSheetRightActionSettings
    val showPermissions = uiState.showMiuixPermissionList
    val temporarySeedColor = uiState.seedColor
    val currentPackageName = uiState.currentPackageName
    val displayIcons = uiState.displayIcons
    val error = uiState.error

    val globalSeedColor = InstallerTheme.seedColor
    val themeMode = InstallerTheme.themeMode
    val useCouiMonet = InstallerTheme.useCouiMonet
    val useDynamicColor = InstallerTheme.useDynamicColor
    val isDark = InstallerTheme.isDark
    val paletteStyle = InstallerTheme.paletteStyle
    val colorSpec = InstallerTheme.colorSpec
    val globalColorScheme = InstallerTheme.colorScheme

    val activeSeedColor = temporarySeedColor ?: globalSeedColor
    val activeMd3ColorScheme = remember(activeSeedColor, globalColorScheme, isDark, paletteStyle, colorSpec) {
        temporarySeedColor?.let {
            dynamicColorScheme(keyColor = it, isDark = isDark, style = paletteStyle, colorSpec = colorSpec)
        } ?: globalColorScheme
    }

    val analysisResults = uiState.analysisResults
    val sourceType = analysisResults.firstOrNull()?.appEntities?.firstOrNull()?.app?.sourceType ?: DataType.NONE
    var selectionMode by remember(session.id, sourceType) { mutableStateOf(MmzSelectionMode.INITIAL_CHOICE) }
    var preparedFromTypeChoice by remember(session.id, sourceType) { mutableStateOf(false) }
    var returnedToTypeChoice by remember(session.id, sourceType) { mutableStateOf(false) }
    val isApkChoice = sourceType == DataType.MIXED_MODULE_ZIP && selectionMode == MmzSelectionMode.APK_CHOICE
    val packageName = currentPackageName ?: analysisResults.firstOrNull()?.packageName ?: ""
    val appInfoState = rememberAppInfoState(
        analysisResults = analysisResults,
        currentPackageName = currentPackageName,
        displayIcons = displayIcons,
    )

    LaunchedEffect(session.id) {
        viewModel.dispatch(InstallerViewAction.CollectSession(session))
    }

    InstallerEventCollector(viewModel)

    val sheetTitle = when (stage) {
        is InstallerStage.Preparing -> stringResource(R.string.installer_preparing)

        is InstallerStage.InstallWaitingUnknownSource -> stringResource(R.string.installer_waiting_unknown_source)

        is InstallerStage.InstallChoice -> sourceType.getSupportTitle()

        is InstallerStage.InstallExtendedMenu -> stringResource(R.string.config_label_install_options)

        is InstallerStage.InstallPrepare -> when {
            showSettings -> stringResource(R.string.installer_settings)

            showPermissions -> stringResource(R.string.permission_list)

            else -> stringResource(
                if (viewModel.isInstallingModule) {
                    R.string.installer_install_module
                } else {
                    R.string.installer_install_app
                },
            )
        }

        is InstallerStage.InstallingModule -> if (stage.isFinished) {
            stringResource(R.string.installer_install_complete)
        } else {
            stringResource(R.string.installer_installing_module)
        }

        is InstallerStage.InstallConfirm -> stringResource(
            when (stage.requestType) {
                ConfirmationRequestType.PRE_APPROVAL -> R.string.installer_install_pre_approval
                ConfirmationRequestType.PERMISSIONS -> R.string.installer_permissions_confirm
                ConfirmationRequestType.INSTALL -> R.string.installer_install_confirm
            },
        )

        is InstallerStage.Installing -> stringResource(R.string.installer_installing)

        is InstallerStage.InstallCompleted -> stringResource(R.string.installer_install_success)

        is InstallerStage.InstallSuccess -> stringResource(R.string.installer_install_success)

        is InstallerStage.InstallFailed -> stringResource(R.string.installer_install_failed)

        is InstallerStage.UninstallReady -> stringResource(
            if (uiState.uiUninstallInfo?.isArchived == true) R.string.uninstall_archive else R.string.installer_uninstall_app,
        )

        is InstallerStage.Uninstalling -> stringResource(R.string.installer_uninstalling)

        is InstallerStage.UninstallSuccess -> stringResource(R.string.uninstall_success_message)

        is InstallerStage.UninstallFailed -> stringResource(R.string.uninstall_failed_message)

        is InstallerStage.UnarchiveReady -> stringResource(R.string.unarchive_restore)

        is InstallerStage.Unarchiving -> stringResource(R.string.unarchive_restoring)

        is InstallerStage.UnarchiveError -> couiUnarchiveErrorTitle(stage.status, stage.installerLabel)

        is InstallerStage.UnarchiveFailed -> stringResource(R.string.unarchive_failed)

        is InstallerStage.AnalyseFailed -> stringResource(R.string.installer_analyse_failed)

        is InstallerStage.ResolveFailed -> stringResource(R.string.installer_resolve_failed)

        is InstallerStage.Resolving -> stringResource(R.string.installer_resolving)

        is InstallerStage.Analysing -> stringResource(R.string.installer_analysing)

        else -> stringResource(R.string.loading)
    }

    fun dismissSheet(afterDismiss: () -> Unit) {
        pendingDismissAction.value = afterDismiss
        showBottomSheet.value = false
    }

    val closeSheet: () -> Unit = {
        dismissSheet {
            viewModel.dispatch(InstallerViewAction.Close)
        }
    }

    val backToTypeChoice: () -> Unit = {
        viewModel.dispatch(InstallerViewAction.SetApkSelection(false))
        analysisResults.flatMap { it.appEntities }
            .filter { it.selected && it.app is AppEntity.ModuleEntity }
            .forEach { entity ->
                viewModel.dispatch(InstallerViewAction.ToggleSelection(entity.app.packageName, entity, true))
            }
        selectionMode = MmzSelectionMode.INITIAL_CHOICE
        preparedFromTypeChoice = false
        returnedToTypeChoice = true
        if (stage !is InstallerStage.InstallChoice) {
            viewModel.dispatch(InstallerViewAction.InstallChoice)
        }
    }

    CompositionLocalProvider(
        LocalInstallerColorScheme provides activeMd3ColorScheme,
    ) {
        InstallerCouiTheme(
            seedColor = activeSeedColor,
            paletteStyle = paletteStyle,
            colorSpec = colorSpec,
            darkTheme = isDark,
            themeMode = themeMode,
            colorScheme = activeMd3ColorScheme,
            useCouiMonet = useCouiMonet,
            useDynamicColor = useDynamicColor && temporarySeedColor == null,
            compatStatusBarColor = false,
        ) {
            val radius = if (showBottomSheet.value) 30 else 0
            AnimatedContent(
                targetState = radius,
                label = "CouiBlurTransition",
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 350)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 350))
                },
            ) { targetState ->
                WindowBlurEffect(useBlur = settings.useBlur, blurRadius = targetState)
            }

            // Translucent InstallerActivity has an empty host window layer, so keep WindowBottomSheet
            // opaque with authentic ColorOS panel colors while WindowBlurEffect blurs behind the sheet.
            CompositionLocalProvider(LocalBlurEnabled provides false) {
                WindowBottomSheet(
                    show = showBottomSheet.value,
                    backgroundColor = couiSheetBackgroundColor(),
                    showDragHandle = true,
                    startAction = {
                        when (stage) {
                            is InstallerStage.Preparing,
                            is InstallerStage.InstallWaitingUnknownSource,
                            -> {
                                CouiBackButton(
                                    icon = COUIIcons.Close,
                                    contentDescription = stringResource(R.string.close),
                                    onClick = {
                                        dismissSheet {
                                            viewModel.dispatch(InstallerViewAction.Cancel)
                                        }
                                    },
                                )
                            }

                            is InstallerStage.InstallChoice -> {
                                if (isApkChoice) {
                                    CouiBackButton(
                                        icon = COUIIcons.Back,
                                        onClick = backToTypeChoice,
                                    )
                                } else if (uiState.navigatedFromPrepareToChoice && !returnedToTypeChoice) {
                                    CouiBackButton(
                                        icon = COUIIcons.Back,
                                        onClick = { viewModel.dispatch(InstallerViewAction.InstallPrepare) },
                                    )
                                } else {
                                    CouiBackButton(
                                        icon = COUIIcons.Close,
                                        contentDescription = stringResource(R.string.close),
                                        onClick = closeSheet,
                                    )
                                }
                            }

                            is InstallerStage.InstallConfirm -> {
                                CouiBackButton(
                                    icon = COUIIcons.Close,
                                    contentDescription = stringResource(R.string.close),
                                    onClick = {
                                        if (stage.isSelfSession) {
                                            viewModel.dispatch(InstallerViewAction.ApproveSession(stage.sessionId, false))
                                        } else {
                                            dismissSheet {
                                                viewModel.dispatch(InstallerViewAction.ApproveSession(stage.sessionId, false))
                                            }
                                        }
                                    },
                                )
                            }

                            is InstallerStage.InstallCompleted,
                            is InstallerStage.InstallFailed,
                            is InstallerStage.InstallSuccess,
                            is InstallerStage.UninstallReady,
                            is InstallerStage.UninstallSuccess,
                            is InstallerStage.UninstallFailed,
                            is InstallerStage.UnarchiveReady,
                            is InstallerStage.UnarchiveError,
                            is InstallerStage.UnarchiveFailed,
                            is InstallerStage.AnalyseFailed,
                            is InstallerStage.ResolveFailed,
                            -> {
                                CouiBackButton(
                                    icon = COUIIcons.Close,
                                    contentDescription = stringResource(R.string.close),
                                    onClick = {
                                        if (uiState.isDismissible) {
                                            dismissSheet {
                                                viewModel.dispatch(InstallerViewAction.Close)
                                            }
                                        }
                                    },
                                )
                            }

                            is InstallerStage.InstallPrepare -> {
                                val showBackIcon = showSettings || showPermissions || preparedFromTypeChoice
                                CouiBackButton(
                                    icon = if (showBackIcon) COUIIcons.Back else COUIIcons.Close,
                                    contentDescription = stringResource(if (showBackIcon) R.string.back else R.string.close),
                                    onClick = {
                                        if (showSettings) {
                                            viewModel.dispatch(InstallerViewAction.HideMiuixSheetRightActionSettings)
                                        } else if (showPermissions) {
                                            viewModel.dispatch(InstallerViewAction.HideMiuixPermissionList)
                                        } else if (preparedFromTypeChoice) {
                                            backToTypeChoice()
                                        } else {
                                            dismissSheet {
                                                viewModel.dispatch(InstallerViewAction.Close)
                                            }
                                        }
                                    },
                                )
                            }

                            is InstallerStage.InstallExtendedMenu -> {
                                CouiBackButton(
                                    icon = COUIIcons.Back,
                                    onClick = { viewModel.dispatch(InstallerViewAction.InstallPrepare) },
                                )
                            }

                            else -> {}
                        }
                    },
                    endAction = {
                        when (stage) {
                            is InstallerStage.InstallPrepare -> {
                                if (!showSettings && !showPermissions) {
                                    CouiToolbarActionButton(
                                        icon = COUIIcons.Settings,
                                        contentDescription = stringResource(R.string.installer_settings),
                                        onClick = {
                                            viewModel.dispatch(InstallerViewAction.ShowMiuixSheetRightActionSettings)
                                        },
                                    )
                                } else {
                                    Spacer(Modifier.size(40.dp))
                                }
                            }

                            is InstallerStage.InstallSuccess -> {
                                CouiToolbarActionButton(
                                    icon = COUIIcons.Info,
                                    contentDescription = stringResource(R.string.installer_settings),
                                    onClick = {
                                        if (packageName.isNotEmpty()) {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                                .setData(Uri.fromParts("package", packageName, null))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            context.startActivity(intent)
                                        }
                                        viewModel.dispatch(InstallerViewAction.Close)
                                    },
                                )
                            }

                            is InstallerStage.InstallingModule -> {
                                if (stage.isFinished) {
                                    CouiRebootListPopup(
                                        rootMode = uiState.rootMode,
                                        onReboot = { reason ->
                                            viewModel.dispatch(InstallerViewAction.Reboot(reason))
                                        },
                                    )
                                }
                            }

                            else -> {}
                        }
                    },
                    title = sheetTitle,
                    insideMargin = DpSize(16.dp, 14.dp),
                    allowDismiss = uiState.isDismissible,
                    onDismissFinished = {
                        val action = pendingDismissAction.value
                        pendingDismissAction.value = null
                        action?.invoke()
                    },
                    onDismissRequest = {
                        if (uiState.isDismissible) {
                            if (stage is InstallerStage.InstallConfirm) {
                                dismissSheet {
                                    viewModel.dispatch(InstallerViewAction.ApproveSession(stage.sessionId, false))
                                }
                                return@WindowBottomSheet
                            }

                            dismissSheet {
                                val disableNotif = settings.disableNotificationOnDismiss
                                val isModule = stage is InstallerStage.InstallingModule
                                val isUninstall =
                                    stage is InstallerStage.UninstallReady || stage is InstallerStage.UninstallResolveFailed ||
                                        stage is InstallerStage.UninstallSuccess || stage is InstallerStage.UninstallFailed
                                val isUnarchive =
                                    stage is InstallerStage.UnarchiveReady || stage is InstallerStage.UnarchiveError ||
                                        stage is InstallerStage.UnarchiveFailed

                                val action = if (isModule || disableNotif || isUninstall || isUnarchive) {
                                    InstallerViewAction.Close
                                } else {
                                    InstallerViewAction.Background
                                }

                                viewModel.dispatch(action)
                            }
                        }
                    },
                ) {
                    AnimatedContent(
                        targetState = stage.javaClass,
                        label = "CouiSheetContentAnimation",
                        transitionSpec = {
                            fadeIn(animationSpec = tween(durationMillis = 150)) togetherWith
                                fadeOut(animationSpec = tween(durationMillis = 150))
                        },
                    ) { _ ->
                        when (stage) {
                            is InstallerStage.InstallConfirm -> {
                                CouiInstallConfirmContent(
                                    viewModel = viewModel,
                                    onCancel = {
                                        if (stage.isSelfSession) {
                                            viewModel.dispatch(
                                                InstallerViewAction.ApproveSession(stage.sessionId, false),
                                            )
                                        } else {
                                            dismissSheet {
                                                viewModel.dispatch(
                                                    InstallerViewAction.ApproveSession(stage.sessionId, false),
                                                )
                                            }
                                        }
                                    },
                                    onConfirm = {
                                        if (stage.isSelfSession) {
                                            viewModel.dispatch(
                                                InstallerViewAction.ApproveSession(stage.sessionId, true),
                                            )
                                        } else {
                                            dismissSheet {
                                                viewModel.dispatch(
                                                    InstallerViewAction.ApproveSession(stage.sessionId, true),
                                                )
                                            }
                                        }
                                    },
                                )
                            }

                            is InstallerStage.InstallChoice -> {
                                CouiInstallChoiceContent(
                                    viewModel = viewModel,
                                    selectionMode = selectionMode,
                                    onSelectionModeChange = { selectionMode = it },
                                    onSelectMixedModuleType = { isModule ->
                                        analysisResults.flatMap { it.appEntities }
                                            .filter { (it.app is AppEntity.ModuleEntity) != isModule && it.selected }
                                            .forEach { entity ->
                                                viewModel.dispatch(InstallerViewAction.ToggleSelection(entity.app.packageName, entity, true))
                                            }
                                        val target = analysisResults.flatMap { it.appEntities }
                                            .firstOrNull { (it.app is AppEntity.ModuleEntity) == isModule }
                                        if (target != null && !target.selected) {
                                            viewModel.dispatch(InstallerViewAction.ToggleSelection(target.app.packageName, target, true))
                                        }
                                        preparedFromTypeChoice = true
                                        viewModel.dispatch(InstallerViewAction.InstallPrepare)
                                    },
                                    onBackToTypeChoice = backToTypeChoice,
                                    onCancel = closeSheet,
                                )
                            }

                            is InstallerStage.InstallExtendedMenu -> {
                                CouiInstallExtendedMenuContent(viewModel = viewModel)
                            }

                            is InstallerStage.InstallPrepare -> {
                                AnimatedContent(
                                    targetState = when {
                                        showSettings -> 1
                                        showPermissions -> 2
                                        else -> 0
                                    },
                                    label = "CouiPrepareSubPageAnimation",
                                    transitionSpec = {
                                        fadeIn(animationSpec = tween(durationMillis = 150)) togetherWith
                                            fadeOut(animationSpec = tween(durationMillis = 150))
                                    },
                                ) { target ->
                                    when (target) {
                                        1 -> CouiPrepareSettingsContent(viewModel = viewModel)

                                        2 -> CouiInstallPreparePermissionContent(
                                            viewModel = viewModel,
                                            onBack = { viewModel.dispatch(InstallerViewAction.HideMiuixPermissionList) },
                                        )

                                        else -> CouiInstallPrepareContent(
                                            viewModel = viewModel,
                                            appInfo = appInfoState,
                                            onCancel = closeSheet,
                                            onInstall = {
                                                viewModel.dispatch(InstallerViewAction.Install(triggerAuth = true))
                                                if (settings.autoSilentInstall && !viewModel.isInstallingModule) {
                                                    dismissSheet { viewModel.dispatch(InstallerViewAction.Background) }
                                                }
                                            },
                                            onLongInstall = if (settings.longClickBackgroundInstall) {
                                                {
                                                    viewModel.dispatch(InstallerViewAction.Install(triggerAuth = true))
                                                    if (!viewModel.isInstallingModule) {
                                                        dismissSheet { viewModel.dispatch(InstallerViewAction.Background) }
                                                    }
                                                }
                                            } else {
                                                null
                                            },
                                        )
                                    }
                                }
                            }

                            is InstallerStage.Preparing -> {
                                CouiInstallPreparingContent(
                                    viewModel = viewModel,
                                    onBackground = {
                                        dismissSheet { viewModel.dispatch(InstallerViewAction.Background) }
                                    },
                                )
                            }

                            is InstallerStage.InstallWaitingUnknownSource -> {
                                val sourceAppLabel = uiState.unknownSourcePermissionAppLabel
                                    ?: uiState.initiatorAppLabel
                                    ?: stringResource(R.string.installer_label_unknown)
                                val showPermissionAction = rememberUnknownSourcePermissionActionVisible(
                                    isWaitingUnknownSource = true,
                                )
                                CouiInstallPreparingContent(
                                    viewModel = viewModel,
                                    onBackground = {
                                        viewModel.dispatch(InstallerViewAction.RequestUnknownSourcePermission)
                                    },
                                    descriptionText = stringResource(
                                        R.string.installer_waiting_unknown_source_desc,
                                        sourceAppLabel,
                                    ),
                                    buttonTextRes = R.string.suggestion_allow_unknown_source,
                                    showButton = showPermissionAction,
                                )
                            }

                            is InstallerStage.Installing -> {
                                CouiInstallingContent(
                                    stage = stage,
                                    appInfo = appInfoState,
                                    onButtonClick = {
                                        if (!settings.disableNotificationOnDismiss) {
                                            dismissSheet { viewModel.dispatch(InstallerViewAction.Background) }
                                        }
                                    },
                                )
                            }

                            is InstallerStage.InstallSuccess -> {
                                CouiInstallSuccessContent(
                                    appInfo = appInfoState,
                                    viewModel = viewModel,
                                    closeSessionCountDown = settings.closeSessionCountDown,
                                    onClose = closeSheet,
                                )
                            }

                            is InstallerStage.InstallCompleted -> {
                                CouiInstallCompletedContent(
                                    results = stage.results,
                                    onClose = closeSheet,
                                )
                            }

                            is InstallerStage.InstallFailed -> {
                                if (error is ModuleInstallException) {
                                    CouiNonInstallFailedContent(
                                        error = error,
                                        onClose = closeSheet,
                                    )
                                } else {
                                    CouiInstallFailedContent(
                                        appInfo = appInfoState,
                                        viewModel = viewModel,
                                        onClose = closeSheet,
                                    )
                                }
                            }

                            is InstallerStage.InstallingModule -> {
                                CouiInstallModuleContent(
                                    outputLines = stage.output,
                                    isFinished = stage.isFinished,
                                    onClose = closeSheet,
                                )
                            }

                            is InstallerStage.UninstallReady -> {
                                CouiUninstallPrepareContent(
                                    viewModel = viewModel,
                                    onCancel = closeSheet,
                                    onUninstall = { viewModel.dispatch(InstallerViewAction.Uninstall) },
                                )
                            }

                            is InstallerStage.Uninstalling -> {
                                CouiUninstallingContent(viewModel = viewModel)
                            }

                            is InstallerStage.UninstallSuccess -> {
                                CouiUninstallSuccessContent(viewModel = viewModel, onClose = closeSheet)
                            }

                            is InstallerStage.UninstallFailed -> {
                                CouiUninstallFailedContent(
                                    viewModel = viewModel,
                                    onClose = closeSheet,
                                )
                            }

                            is InstallerStage.UnarchiveReady -> {
                                CouiUnarchivePrepareContent(
                                    appLabel = stage.appLabel,
                                    installerLabel = stage.installerLabel,
                                    onCancel = closeSheet,
                                    onRestore = { viewModel.dispatch(InstallerViewAction.StartUnarchive) },
                                )
                            }

                            is InstallerStage.Unarchiving -> {
                                CouiLoadingContent(statusText = stringResource(R.string.unarchive_restoring))
                            }

                            is InstallerStage.UnarchiveError -> {
                                CouiUnarchiveErrorContent(
                                    status = stage.status,
                                    requiredBytes = stage.requiredBytes,
                                    installerLabel = stage.installerLabel,
                                    onClose = closeSheet,
                                    onPrimaryAction = { viewModel.dispatch(InstallerViewAction.OpenUnarchiveErrorAction) },
                                )
                            }

                            is InstallerStage.UnarchiveFailed -> {
                                CouiNonInstallFailedContent(
                                    error = error,
                                    onClose = closeSheet,
                                )
                            }

                            is InstallerStage.AnalyseFailed, is InstallerStage.ResolveFailed -> {
                                CouiNonInstallFailedContent(
                                    error = error,
                                    onClose = closeSheet,
                                )
                            }

                            is InstallerStage.Resolving, is InstallerStage.Analysing -> {
                                CouiLoadingContent(
                                    statusText = if (stage is InstallerStage.Resolving) {
                                        stringResource(R.string.installer_resolving)
                                    } else {
                                        stringResource(R.string.installer_analysing)
                                    },
                                )
                            }

                            else -> {
                                CouiLoadingContent(statusText = stringResource(R.string.loading))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouiRebootListPopup(
    modifier: Modifier = Modifier,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.TopEnd,
    rootMode: RootMode,
    onReboot: (String) -> Unit,
) {
    val showTopPopup = remember { mutableStateOf(false) }

    CouiToolbarActionButton(
        icon = COUIIcons.Refresh,
        contentDescription = stringResource(id = R.string.reboot),
        modifier = modifier,
        onClick = { showTopPopup.value = true },
    )

    WindowListPopup(
        show = showTopPopup.value,
        popupPositionProvider = ListPopupDefaults.ContextMenuPositionProvider,
        alignment = alignment,
        onDismissRequest = { showTopPopup.value = false },
    ) {
        val context = LocalContext.current
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager?

        @Suppress("DEPRECATION")
        val isRebootingUserspaceSupported =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && pm?.isRebootingUserspaceSupported == true

        ListPopupColumn {
            val rebootOptions = remember(isRebootingUserspaceSupported, rootMode) {
                val options = mutableListOf(
                    Pair(R.string.reboot, ""),
                    Pair(R.string.reboot_recovery, "recovery"),
                    Pair(R.string.reboot_bootloader, "bootloader"),
                    Pair(R.string.reboot_download, "download"),
                    Pair(R.string.reboot_edl, "edl"),
                )
                if (isRebootingUserspaceSupported) {
                    options.add(1, Pair(R.string.reboot_userspace, "userspace"))
                }
                if (rootMode == RootMode.KernelSU) {
                    options.add(1, Pair(R.string.reboot_soft_reboot, "ksud_soft_reboot"))
                }
                options
            }

            rebootOptions.forEachIndexed { idx, (id, reason) ->
                CouiDropdownItem(
                    text = stringResource(id),
                    optionSize = rebootOptions.size,
                    index = idx,
                    onSelectedIndexChange = {
                        onReboot(reason)
                        showTopPopup.value = false
                    },
                )
            }
        }
    }
}
