// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.installer.sheetcontent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.app.NamedPackage
import com.rosan.installer.domain.settings.model.config.Authorizer
import com.rosan.installer.domain.settings.model.config.InstallerMode
import com.rosan.installer.ui.icons.AppIcons
import com.rosan.installer.ui.page.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.page.coui.widgets.CouiCardDivider
import com.rosan.installer.ui.page.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.page.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.page.main.installer.InstallerViewAction
import com.rosan.installer.ui.page.main.installer.InstallerViewAction.SetInstaller
import com.rosan.installer.ui.page.main.installer.InstallerViewAction.SetTargetUser
import com.rosan.installer.ui.page.main.installer.InstallerViewModel
import com.rosan.installer.ui.page.main.installer.components.rememberInstallOptions
import com.rosan.installer.ui.page.main.installer.dialog.ExtendedMenuEntity
import com.rosan.installer.ui.page.main.installer.dialog.ExtendedMenuItemEntity
import com.rosan.installer.ui.page.main.installer.dialog.inner.InstallExtendedMenuAction
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.preference.WindowSpinnerPreference

@Composable
fun CouiInstallExtendedMenuContent(
    viewModel: InstallerViewModel,
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val installFlags = uiState.config.installFlags
    val selectedInstallerPackageName = uiState.config.installer
    val selectedUserId = uiState.config.targetUserId
    val customizeUserEnabled = uiState.config.enableCustomizeUser
    val authorizer = uiState.config.authorizer

    val managedPackages = uiState.managedInstallerPackages
    val defaultInstallerFromSettings = uiState.defaultInstallerFromSettings
    val availableUsers = uiState.availableUsers
    val installOptions = rememberInstallOptions(authorizer)
    val installerMode = uiState.config.installerMode

    val selectedInstaller = remember(selectedInstallerPackageName, managedPackages) {
        managedPackages.find { it.packageName == selectedInstallerPackageName }
    }

    val menuEntities = remember(
        installOptions,
        selectedInstaller,
        installerMode,
        customizeUserEnabled,
        selectedUserId,
        availableUsers,
        authorizer,
    ) {
        buildList {
            if (authorizer == Authorizer.Root || authorizer == Authorizer.Shizuku) {
                add(
                    ExtendedMenuEntity(
                        action = InstallExtendedMenuAction.CustomizeInstallerMode,
                        menuItem = ExtendedMenuItemEntity(
                            nameResourceId = R.string.config_declare_installer,
                            icon = AppIcons.InstallSource,
                            action = null,
                        ),
                    ),
                )
            }

            if ((authorizer == Authorizer.Root || authorizer == Authorizer.Shizuku) && customizeUserEnabled) {
                add(
                    ExtendedMenuEntity(
                        action = InstallExtendedMenuAction.CustomizeUser,
                        menuItem = ExtendedMenuItemEntity(
                            nameResourceId = R.string.config_target_user,
                            icon = AppIcons.InstallUser,
                            action = null,
                        ),
                    ),
                )
            }

            if (authorizer == Authorizer.Root || authorizer == Authorizer.Shizuku) {
                installOptions.forEach { option ->
                    add(
                        ExtendedMenuEntity(
                            action = InstallExtendedMenuAction.InstallOption,
                            menuItem = ExtendedMenuItemEntity(
                                nameResourceId = option.labelResource,
                                descriptionResourceId = option.descResource,
                                icon = null,
                                action = option,
                            ),
                        ),
                    )
                }
            }
        }.toMutableStateList()
    }

    BackHandler {
        viewModel.dispatch(InstallerViewAction.InstallPrepare)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .then(if (isDialog) Modifier.padding(horizontal = 16.dp, vertical = 6.dp) else Modifier),
        ) {
            CouiExtendedMenuLazyList(
                entities = menuEntities,
                viewModel = viewModel,
                installFlags = installFlags,
                managedPackages = managedPackages,
                selectedInstallerPackageName = selectedInstallerPackageName,
                installerMode = installerMode,
                defaultInstallerFromSettings = defaultInstallerFromSettings,
                availableUsers = availableUsers,
                selectedUserId = selectedUserId,
                isDialog = isDialog,
            )
        }

        if (isDialog) {
            CouiInstallerButtonBar(
                positiveText = stringResource(R.string.back),
                onPositiveClick = { viewModel.dispatch(InstallerViewAction.InstallPrepare) },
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
                    onClick = { viewModel.dispatch(InstallerViewAction.InstallPrepare) },
                    text = stringResource(R.string.back),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CouiExtendedMenuLazyList(
    entities: SnapshotStateList<ExtendedMenuEntity>,
    viewModel: InstallerViewModel,
    installFlags: Int,
    managedPackages: List<NamedPackage>,
    selectedInstallerPackageName: String?,
    installerMode: InstallerMode,
    defaultInstallerFromSettings: String?,
    availableUsers: Map<Int, String>,
    selectedUserId: Int,
    isDialog: Boolean = false,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = CardDefaults.GroupCornerRadius,
        weight = CardDefaults.GroupWeight,
        colors = couiSheetCardColors(),
    ) {
        LazyColumn(
            modifier = if (isDialog) {
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .heightIn(max = 380.dp)
            } else {
                Modifier.fillMaxSize()
            },
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            itemsIndexed(entities, key = { _, item -> item.menuItem.nameResourceId }) { index, item ->
                if (index > 0) {
                    CouiCardDivider()
                }
                val option = item.menuItem.action
                val isSelected = option?.let { (installFlags and it.value) != 0 } ?: false

                when (item.action) {
                    is InstallExtendedMenuAction.InstallOption -> {
                        CouiSwitchWidget(
                            title = stringResource(item.menuItem.nameResourceId),
                            description = item.menuItem.descriptionResourceId?.let { stringResource(it) },
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                option?.let { opt ->
                                    viewModel.toggleInstallFlag(opt.value, checked)
                                }
                            },
                        )
                    }

                    is InstallExtendedMenuAction.CustomizeInstallerMode -> {
                        val modeSelf = stringResource(R.string.config_installer_mode_self)
                        val modeInitiator = stringResource(R.string.config_installer_mode_initiator)
                        val installerFollowSettingsText = stringResource(id = R.string.config_follow_settings)

                        val unifiedEntries = remember(modeSelf, modeInitiator, installerFollowSettingsText, managedPackages) {
                            buildList {
                                add(DropdownItem(title = modeSelf))
                                add(DropdownItem(title = modeInitiator))
                                add(DropdownItem(title = installerFollowSettingsText))
                                managedPackages.forEach { pkg -> add(DropdownItem(title = pkg.name)) }
                            }
                        }

                        val selectedUnifiedIndex = remember(
                            installerMode,
                            selectedInstallerPackageName,
                            defaultInstallerFromSettings,
                            managedPackages,
                        ) {
                            when (installerMode) {
                                InstallerMode.Self -> 0

                                InstallerMode.Initiator -> 1

                                InstallerMode.Custom -> {
                                    if (selectedInstallerPackageName == defaultInstallerFromSettings ||
                                        selectedInstallerPackageName == null
                                    ) {
                                        2
                                    } else {
                                        val pkgIndex = managedPackages.indexOfFirst {
                                            it.packageName == selectedInstallerPackageName
                                        }
                                        if (pkgIndex != -1) 3 + pkgIndex else 2
                                    }
                                }
                            }
                        }

                        WindowSpinnerPreference(
                            title = stringResource(R.string.config_declare_installer),
                            items = unifiedEntries,
                            selectedIndex = selectedUnifiedIndex,
                            onSelectedIndexChange = { newIndex ->
                                when (newIndex) {
                                    0 -> viewModel.dispatch(InstallerViewAction.SetInstallerMode(InstallerMode.Self))

                                    1 -> viewModel.dispatch(InstallerViewAction.SetInstallerMode(InstallerMode.Initiator))

                                    2 -> {
                                        viewModel.dispatch(InstallerViewAction.SetInstallerMode(InstallerMode.Custom))
                                        viewModel.dispatch(SetInstaller(defaultInstallerFromSettings))
                                    }

                                    else -> {
                                        viewModel.dispatch(InstallerViewAction.SetInstallerMode(InstallerMode.Custom))
                                        managedPackages.getOrNull(newIndex - 3)?.let {
                                            viewModel.dispatch(SetInstaller(it.packageName))
                                        }
                                    }
                                }
                            },
                        )
                    }

                    is InstallExtendedMenuAction.CustomizeUser -> {
                        val userEntries = remember(availableUsers) {
                            availableUsers.entries.sortedBy { it.key }.map { (id, name) ->
                                DropdownItem(title = "$name ($id)")
                            }
                        }
                        val userKeysSorted = remember(availableUsers) {
                            availableUsers.keys.sorted()
                        }
                        val selectedUserIndex = remember(selectedUserId, userKeysSorted) {
                            userKeysSorted.indexOf(selectedUserId).coerceAtLeast(0)
                        }

                        WindowSpinnerPreference(
                            title = stringResource(R.string.config_target_user),
                            items = userEntries,
                            selectedIndex = selectedUserIndex,
                            onSelectedIndexChange = { newIndex ->
                                userKeysSorted.getOrNull(newIndex)?.let { userId ->
                                    viewModel.dispatch(SetTargetUser(userId))
                                }
                            },
                        )
                    }

                    else -> Unit
                }
            }
        }
    }
}
