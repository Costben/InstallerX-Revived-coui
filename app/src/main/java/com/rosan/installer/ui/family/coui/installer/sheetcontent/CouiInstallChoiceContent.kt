// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.data.engine.parser.getDisplayName
import com.rosan.installer.data.engine.parser.getSplitDisplayName
import com.rosan.installer.domain.engine.model.install.MmzSelectionMode
import com.rosan.installer.domain.engine.model.install.SessionMode
import com.rosan.installer.domain.engine.model.packageinfo.AppEntity
import com.rosan.installer.domain.engine.model.packageinfo.PackageAnalysisResult
import com.rosan.installer.domain.engine.model.source.DataType
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.CouiCheckboxWidget
import com.rosan.installer.ui.family.coui.widgets.CouiInstallerTipCard
import com.rosan.installer.ui.family.coui.widgets.CouiMultiApkCheckboxWidget
import com.rosan.installer.ui.family.coui.widgets.CouiNavigationItemWidget
import com.rosan.installer.ui.family.coui.widgets.CouiWarningCard
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.feature.installer.InstallerViewAction
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.theme.InstallerTheme
import com.rosan.installer.ui.util.getSupportSubtitle
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiInstallChoiceContent(
    viewModel: InstallerViewModel,
    selectionMode: MmzSelectionMode,
    onSelectionModeChange: (MmzSelectionMode) -> Unit,
    onSelectMixedModuleType: (Boolean) -> Unit,
    onBackToTypeChoice: () -> Unit,
    onCancel: () -> Unit,
    isDialog: Boolean = false,
) {
    val isDarkMode = InstallerTheme.isDark
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val analysisResults = uiState.analysisResults
    val sourceType = analysisResults.firstOrNull()?.appEntities?.firstOrNull()?.app?.sourceType ?: DataType.NONE
    val currentSessionMode = analysisResults.firstOrNull()?.sessionMode ?: SessionMode.Single
    val isMultiApk = currentSessionMode == SessionMode.Batch
    val isModuleApk = sourceType == DataType.MIXED_MODULE_APK
    val isMixedModuleZip = sourceType == DataType.MIXED_MODULE_ZIP
    val totalModuleCount = analysisResults.flatMap { it.appEntities }
        .count { it.app is AppEntity.ModuleEntity }
    val isInstallTypeChoice = isModuleApk ||
        (isMixedModuleZip && selectionMode == MmzSelectionMode.INITIAL_CHOICE && totalModuleCount == 1)
    val primaryButtonTextRes = if (isMultiApk) R.string.install else R.string.next
    val primaryButtonAction = if (isMultiApk) {
        { viewModel.dispatch(InstallerViewAction.InstallMultiple) }
    } else {
        { viewModel.dispatch(InstallerViewAction.InstallPrepare) }
    }

    val allSelectedEntities = analysisResults.flatMap { it.appEntities }.filter { it.selected }
    val selectedModuleCount = allSelectedEntities.count { it.app is AppEntity.ModuleEntity }
    val selectedAppCount = allSelectedEntities.count { it.app !is AppEntity.ModuleEntity }
    val isMixedError = selectedModuleCount > 0 && selectedAppCount > 0
    val isMultiModuleError = selectedModuleCount > 1

    val errorMessage = when {
        isMixedError -> stringResource(R.string.installer_error_mixed_selection)
        isMultiModuleError -> stringResource(R.string.installer_error_multiple_modules)
        else -> null
    }

    val isPrimaryActionEnabled = allSelectedEntities.isNotEmpty() && !isMixedError && !isMultiModuleError

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isDialog) Modifier else Modifier.navigationBarsPadding()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val cardText = sourceType.getSupportSubtitle(selectionMode = selectionMode)
        cardText?.let {
            Box(modifier = if (isDialog) Modifier.padding(horizontal = 16.dp) else Modifier) {
                CouiInstallerTipCard(it)
            }
        }

        AnimatedVisibility(
            visible = errorMessage != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Box(modifier = if (isDialog) Modifier.padding(horizontal = 16.dp) else Modifier) {
                CouiWarningCard(isDark = isDarkMode, message = errorMessage ?: "")
            }
        }

        if (isMixedModuleZip && selectionMode == MmzSelectionMode.INITIAL_CHOICE && totalModuleCount == 1) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .then(if (isDialog) Modifier.padding(horizontal = 16.dp, vertical = 4.dp) else Modifier),
            ) {
                CouiMixedModuleZipInitialChoice(
                    analysisResults = analysisResults,
                    viewModel = viewModel,
                    apkChooseAll = uiState.config.apkChooseAll,
                    onSelectMixedModuleType = onSelectMixedModuleType,
                ) { onSelectionModeChange(MmzSelectionMode.APK_CHOICE) }
            }
        } else {
            val resultsForList = if (isMixedModuleZip && selectionMode == MmzSelectionMode.APK_CHOICE) {
                analysisResults.mapNotNull { pkgResult ->
                    val apkEntities = pkgResult.appEntities.filter {
                        it.app is AppEntity.BaseEntity || it.app is AppEntity.SplitEntity || it.app is AppEntity.DexMetadataEntity
                    }
                    if (apkEntities.isEmpty()) null else pkgResult.copy(appEntities = apkEntities)
                }
            } else {
                analysisResults
            }

            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .then(if (isDialog) Modifier.padding(horizontal = 16.dp) else Modifier),
            ) {
                CouiChoiceLazyList(
                    analysisResults = resultsForList,
                    viewModel = viewModel,
                    isModuleApk = isModuleApk,
                    isMultiApk = isMultiApk || (isMixedModuleZip && selectionMode == MmzSelectionMode.APK_CHOICE),
                    onSelectMixedModuleType = onSelectMixedModuleType,
                )
            }
        }

        if (!isInstallTypeChoice) {
            val showNegativeButton = isMultiApk || isMixedModuleZip
            val isBack = isMixedModuleZip && selectionMode == MmzSelectionMode.APK_CHOICE
            val showPrimaryButton = isMultiApk ||
                (!isModuleApk && !isMixedModuleZip) ||
                (isMixedModuleZip && selectionMode == MmzSelectionMode.APK_CHOICE)

            val (currentPrimaryTextRes, currentPrimaryAction) =
                if (isMixedModuleZip && selectionMode == MmzSelectionMode.APK_CHOICE) {
                    R.string.install to { viewModel.dispatch(InstallerViewAction.InstallMultiple) }
                } else {
                    primaryButtonTextRes to primaryButtonAction
                }

            if (isDialog) {
                if (showPrimaryButton) {
                    CouiInstallerButtonBar(
                        negativeText = if (showNegativeButton) stringResource(if (isBack) R.string.back else R.string.cancel) else null,
                        onNegativeClick = if (showNegativeButton) {
                            { if (isBack) onBackToTypeChoice() else onCancel() }
                        } else {
                            null
                        },
                        positiveText = stringResource(currentPrimaryTextRes),
                        onPositiveClick = currentPrimaryAction,
                        positiveEnabled = isPrimaryActionEnabled,
                    )
                } else if (showNegativeButton) {
                    CouiInstallerButtonBar(
                        positiveText = stringResource(if (isBack) R.string.back else R.string.cancel),
                        onPositiveClick = { if (isBack) onBackToTypeChoice() else onCancel() },
                        positiveRecommended = false,
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showNegativeButton) {
                        TextButton(
                            onClick = {
                                if (isBack) onBackToTypeChoice() else onCancel()
                            },
                            text = stringResource(if (isBack) R.string.back else R.string.cancel),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (showPrimaryButton) {
                        TextButton(
                            onClick = currentPrimaryAction,
                            text = stringResource(currentPrimaryTextRes),
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                            enabled = isPrimaryActionEnabled,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CouiChoiceLazyList(
    analysisResults: List<PackageAnalysisResult>,
    viewModel: InstallerViewModel,
    isModuleApk: Boolean,
    isMultiApk: Boolean,
    onSelectMixedModuleType: (Boolean) -> Unit,
) {
    if (isModuleApk) {
        val allSelectableEntities = analysisResults.flatMap { it.appEntities }
        val baseSelectableEntity = allSelectableEntities.firstOrNull { it.app is AppEntity.BaseEntity }
        val moduleSelectableEntity = allSelectableEntities.firstOrNull { it.app is AppEntity.ModuleEntity }

        LazyColumn(
            modifier = Modifier.wrapContentSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                    colors = couiSheetCardColors(),
                ) {
                    if (baseSelectableEntity != null) {
                        val baseEntityInfo = baseSelectableEntity.app as AppEntity.BaseEntity
                        CouiNavigationItemWidget(
                            title = baseEntityInfo.label ?: "N/A",
                            description = stringResource(R.string.installer_package_name, baseEntityInfo.packageName),
                            onClick = { onSelectMixedModuleType(false) },
                        )
                    }

                    if (moduleSelectableEntity != null) {
                        val moduleEntityInfo = moduleSelectableEntity.app as AppEntity.ModuleEntity
                        CouiNavigationItemWidget(
                            title = moduleEntityInfo.name,
                            description = stringResource(R.string.installer_module_id, moduleEntityInfo.id),
                            onClick = { onSelectMixedModuleType(true) },
                        )
                    }
                }
            }
        }
    } else if (isMultiApk) {
        LazyColumn(
            modifier = Modifier.wrapContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            itemsIndexed(analysisResults, key = { _, it -> it.packageName }) { _, packageResult ->
                val itemsInGroup = packageResult.appEntities
                val baseEntities = remember(itemsInGroup) {
                    itemsInGroup.filter { it.app is AppEntity.BaseEntity }
                }
                val isTreatAsSingle = baseEntities.size <= 1
                val baseInfo = remember(itemsInGroup) {
                    itemsInGroup.firstNotNullOfOrNull { it.app as? AppEntity.BaseEntity }
                }
                val moduleInfo = remember(itemsInGroup) {
                    itemsInGroup.firstNotNullOfOrNull { it.app as? AppEntity.ModuleEntity }
                }
                val appLabel = baseInfo?.label ?: moduleInfo?.name ?: packageResult.packageName

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                    colors = couiSheetCardColors(),
                ) {
                    if (isTreatAsSingle) {
                        val displayItem = baseEntities.firstOrNull() ?: itemsInGroup.first()
                        val app = displayItem.app
                        val versionText = (app as? AppEntity.BaseEntity)?.let {
                            stringResource(R.string.installer_version, it.versionName, it.versionCode)
                        } ?: (app as? AppEntity.ModuleEntity)?.let {
                            stringResource(R.string.installer_version_code_label) + it.versionCode
                        } ?: ""

                        CouiCheckboxWidget(
                            title = appLabel,
                            description = "${packageResult.packageName}\n$versionText",
                            checked = displayItem.selected,
                            onCheckedChange = {
                                viewModel.dispatch(
                                    InstallerViewAction.TogglePackageSelection(
                                        packageName = packageResult.packageName,
                                        entity = displayItem,
                                    ),
                                )
                            },
                        )
                    } else {
                        BasicComponent(
                            title = appLabel,
                            summary = packageResult.packageName,
                        )
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            color = COUITheme.colorScheme.dividerLine,
                        )
                        itemsInGroup
                            .sortedByDescending { (it.app as? AppEntity.BaseEntity)?.versionCode ?: 0 }
                            .forEach { item ->
                                val appBaseEntity = item.app as? AppEntity.BaseEntity
                                val titleText = if (appBaseEntity != null) {
                                    stringResource(
                                        R.string.installer_version,
                                        appBaseEntity.versionName,
                                        appBaseEntity.versionCode,
                                    )
                                } else {
                                    item.app.name
                                }
                                val summaryText = appBaseEntity?.data?.getSourceTop()?.toString()?.removeSuffix("/")
                                    ?.substringAfterLast('/')

                                CouiMultiApkCheckboxWidget(
                                    title = titleText,
                                    summary = summaryText,
                                    checked = item.selected,
                                    onCheckedChange = {
                                        viewModel.dispatch(
                                            InstallerViewAction.ToggleSelection(
                                                packageName = packageResult.packageName,
                                                entity = item,
                                                isMultiSelect = false,
                                            ),
                                        )
                                    },
                                )
                            }
                    }
                }
            }
        }
    } else {
        val allEntities = analysisResults.firstOrNull()?.appEntities ?: emptyList()
        val baseEntities = allEntities.filter { it.app is AppEntity.BaseEntity || it.app is AppEntity.DexMetadataEntity }
        val splitEntities = allEntities.filter { it.app is AppEntity.SplitEntity }
        val groupedSplits = splitEntities
            .groupBy { (it.app as AppEntity.SplitEntity).type }
            .toSortedMap(compareBy { it.ordinal })

        LazyColumn(
            modifier = Modifier.wrapContentSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            if (baseEntities.isNotEmpty()) {
                item {
                    SmallTitle(text = stringResource(R.string.split_name_base_group_title))
                }
                itemsIndexed(baseEntities, key = { _, it -> it.app.name + it.app.packageName }) { _, item ->
                    val (title, description) = when (val app = item.app) {
                        is AppEntity.BaseEntity -> {
                            val desc =
                                "${app.packageName}\n${
                                    stringResource(
                                        R.string.installer_version,
                                        app.versionName,
                                        app.versionCode,
                                    )
                                }"
                            (app.label ?: app.packageName) to desc
                        }

                        is AppEntity.DexMetadataEntity -> app.dmName to app.packageName

                        else -> item.app.name to item.app.packageName
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                        colors = couiSheetCardColors(),
                    ) {
                        CouiCheckboxWidget(
                            title = title,
                            description = description,
                            checked = item.selected,
                            onCheckedChange = {
                                viewModel.dispatch(
                                    InstallerViewAction.ToggleSelection(
                                        packageName = item.app.packageName,
                                        entity = item,
                                        isMultiSelect = true,
                                    ),
                                )
                            },
                        )
                    }
                }
            }

            groupedSplits.forEach { (splitType, entitiesInGroup) ->
                if (entitiesInGroup.isEmpty()) return@forEach

                item {
                    SmallTitle(text = splitType.getDisplayName())
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                        colors = couiSheetCardColors(),
                    ) {
                        Column {
                            entitiesInGroup.forEach { item ->
                                val app = item.app as AppEntity.SplitEntity
                                val title = getSplitDisplayName(
                                    type = app.type,
                                    configValue = app.configValue,
                                    fallbackName = app.splitName,
                                )
                                val description = stringResource(R.string.installer_file_name, app.name)

                                CouiCheckboxWidget(
                                    title = title,
                                    description = description,
                                    checked = item.selected,
                                    onCheckedChange = {
                                        viewModel.dispatch(
                                            InstallerViewAction.ToggleSelection(
                                                packageName = item.app.packageName,
                                                entity = item,
                                                isMultiSelect = true,
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouiMixedModuleZipInitialChoice(
    analysisResults: List<PackageAnalysisResult>,
    viewModel: InstallerViewModel,
    apkChooseAll: Boolean,
    onSelectMixedModuleType: (Boolean) -> Unit,
    onSelectApk: () -> Unit,
) {
    val allSelectableEntities = analysisResults.flatMap { it.appEntities }
    val moduleSelectableEntity = allSelectableEntities.firstOrNull { it.app is AppEntity.ModuleEntity }
    val baseSelectableEntity = allSelectableEntities.firstOrNull { it.app is AppEntity.BaseEntity }

    LazyColumn(
        modifier = Modifier.wrapContentSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = CardDefaults.GroupCornerRadius,
                weight = CardDefaults.GroupWeight,
                colors = couiSheetCardColors(),
            ) {
                if (moduleSelectableEntity != null) {
                    val moduleEntityInfo = moduleSelectableEntity.app as AppEntity.ModuleEntity
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.installer_choice_install_as_module),
                        description = stringResource(R.string.installer_module_id, moduleEntityInfo.id),
                        onClick = { onSelectMixedModuleType(true) },
                    )
                }

                if (baseSelectableEntity != null) {
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.installer_choice_install_as_app),
                        description = stringResource(R.string.installer_choice_install_as_app_desc),
                        onClick = {
                            if (apkChooseAll) {
                                viewModel.dispatch(InstallerViewAction.SetApkSelection(true))
                            }
                            onSelectApk()
                        },
                    )
                }
            }
        }
    }
}
