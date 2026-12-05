// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.settings.preferred.installer

import android.annotation.SuppressLint
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.core.device.model.Manufacturer
import com.rosan.installer.core.env.DeviceConfig
import com.rosan.installer.domain.settings.model.app.NamedPackage
import com.rosan.installer.domain.settings.model.app.SharedUid
import com.rosan.installer.domain.settings.model.config.BiometricAuthMode
import com.rosan.installer.ui.icons.AppIcons
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.navigation.Route
import com.rosan.installer.ui.page.coui.widgets.CouiBackButton
import com.rosan.installer.ui.page.coui.widgets.CouiCardDivider
import com.rosan.installer.ui.page.coui.widgets.CouiNavigationItemWidget
import com.rosan.installer.ui.page.coui.widgets.CouiScaffold
import com.rosan.installer.ui.page.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.page.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.page.main.settings.preferred.installer.InstallerSettingsAction
import com.rosan.installer.ui.page.main.settings.preferred.installer.InstallerSettingsViewModel
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.preference.WindowSpinnerPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.window.WindowDialog
import org.koin.androidx.compose.koinViewModel

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun CouiInstallerGlobalSettingsPage(useBlur: Boolean, viewModel: InstallerSettingsViewModel = koinViewModel()) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.installer_settings),
                useBlur = useBlur,
                navigationIcon = {
                    CouiBackButton(onClick = { navigator.pop() })
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = horizontalSafeInsets.calculateStartPadding(layoutDirection),
                top = paddingValues.calculateTopPadding(),
                end = horizontalSafeInsets.calculateEndPadding(layoutDirection),
                bottom = paddingValues.calculateBottomPadding(),
            ),
        ) {
            item { Spacer(modifier = Modifier.size(8.dp)) }
            item { SmallTitle(stringResource(R.string.installer_settings_global_installer)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    val isBiometricAvailable = BiometricManager
                        .from(context)
                        .canAuthenticate(BIOMETRIC_WEAK or BIOMETRIC_STRONG or DEVICE_CREDENTIAL) ==
                        BiometricManager.BIOMETRIC_SUCCESS
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.dialog_settings),
                        description = stringResource(R.string.dialog_settings_desc),
                        cardListPosition = CardListPosition.Head,
                        onClick = { navigator.push(Route.DialogSettings) },
                    )
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.notification_settings),
                        description = stringResource(R.string.notification_settings_desc),
                        cardListPosition = CardListPosition.Middle,
                        onClick = { navigator.push(Route.NotificationSettings) },
                    )
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.authorizer_customization),
                        description = stringResource(R.string.authorizer_customization_desc),
                        cardListPosition = if (isBiometricAvailable) CardListPosition.Middle else CardListPosition.Tail,
                        onClick = { navigator.push(Route.AuthorizerCust) },
                    )

                    if (isBiometricAvailable) {
                        val biometricModes = remember {
                            listOf(
                                BiometricAuthMode.Disable,
                                BiometricAuthMode.Enable,
                                BiometricAuthMode.FollowConfig,
                            )
                        }

                        val entries = remember(biometricModes) {
                            biometricModes.map { mode ->
                                val text = when (mode) {
                                    BiometricAuthMode.Disable -> context.getString(R.string.installer_biometric_auth_mode_disable)
                                    BiometricAuthMode.Enable -> context.getString(R.string.installer_biometric_auth_mode_enable)
                                    BiometricAuthMode.FollowConfig -> context.getString(R.string.installer_biometric_auth_mode_follow_config)
                                }
                                DropdownItem(title = text)
                            }
                        }

                        val selectedIndex = remember(uiState.installerRequireBiometricAuth, biometricModes) {
                            biometricModes.indexOf(uiState.installerRequireBiometricAuth).coerceAtLeast(0)
                        }

                        val dynamicSummary = when (biometricModes[selectedIndex]) {
                            BiometricAuthMode.Disable -> stringResource(R.string.installer_biometric_auth_mode_disable_desc)
                            BiometricAuthMode.Enable -> stringResource(R.string.installer_biometric_auth_mode_enable_desc)
                            BiometricAuthMode.FollowConfig -> stringResource(R.string.installer_biometric_auth_mode_follow_config_desc)
                        }

                        WindowSpinnerPreference(
                            title = stringResource(R.string.installer_settings_require_biometric_auth),
                            summary = dynamicSummary,
                            items = entries,
                            selectedIndex = selectedIndex,
                            cardListPosition = CardListPosition.Tail,
                            onSelectedIndexChange = { index ->
                                viewModel.dispatch(
                                    InstallerSettingsAction.ChangeBiometricAuth(biometricModes[index]),
                                )
                            },
                        )
                    }
                }
            }

            item { SmallTitle(stringResource(R.string.installer_settings_signature_check)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiSwitchWidget(
                        title = stringResource(R.string.config_check_app_signature),
                        description = stringResource(R.string.config_check_app_signature_desc),
                        checked = uiState.checkAppSignature,
                        onCheckedChange = { viewModel.dispatch(InstallerSettingsAction.ChangeCheckAppSignature(it)) },
                    )

                    AnimatedVisibility(
                        visible = uiState.checkAppSignature,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(R.string.config_check_source_stamp),
                                description = stringResource(R.string.config_check_source_stamp_desc),
                                checked = uiState.checkSourceStamp,
                                onCheckedChange = {
                                    viewModel.dispatch(InstallerSettingsAction.ChangeCheckSourceStamp(it))
                                },
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = uiState.checkAppSignature,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(R.string.config_show_signature_info_on_match),
                                description = stringResource(R.string.config_show_signature_info_on_match_desc),
                                checked = uiState.showSignatureInfoOnMatch,
                                onCheckedChange = {
                                    viewModel.dispatch(InstallerSettingsAction.ChangeShowSignatureInfoOnMatch(it))
                                },
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = uiState.checkAppSignature,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(R.string.config_show_signature_details),
                                description = stringResource(R.string.config_show_signature_details_desc),
                                checked = uiState.showSignatureDetails,
                                onCheckedChange = {
                                    viewModel.dispatch(InstallerSettingsAction.ChangeShowSignatureDetails(it))
                                },
                            )
                        }
                    }
                }
            }

            item { SmallTitle(stringResource(R.string.installer_settings_xposed_detection)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiSwitchWidget(
                        title = stringResource(R.string.config_detect_xposed_module),
                        description = stringResource(R.string.config_detect_xposed_module_desc),
                        checked = uiState.detectXposedModule,
                        onCheckedChange = { viewModel.dispatch(InstallerSettingsAction.ChangeDetectXposedModule(it)) },
                    )

                    AnimatedVisibility(
                        visible = uiState.detectXposedModule,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(R.string.config_quick_open_lsposed),
                                description = stringResource(R.string.config_quick_open_lsposed_desc),
                                checked = uiState.quickOpenLSPosed,
                                onCheckedChange = { viewModel.dispatch(InstallerSettingsAction.ChangeQuickOpenLSPosed(it)) },
                            )
                        }
                    }
                }
            }

            if (DeviceConfig.currentManufacturer == Manufacturer.OPPO ||
                DeviceConfig.currentManufacturer == Manufacturer.ONEPLUS
            ) {
                item { SmallTitle(stringResource(R.string.installer_oppo_related)) }
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(id = R.string.installer_show_oem_special),
                            description = stringResource(id = R.string.installer_show_oem_special_desc),
                            checked = uiState.showOPPOSpecial,
                            cardListPosition = CardListPosition.Full,
                            onCheckedChange = { viewModel.dispatch(InstallerSettingsAction.ChangeShowOPPOSpecial(it)) },
                        )
                    }
                }
            }

            item { SmallTitle(stringResource(R.string.config_managed_installer_packages_title)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiManagedPackagesWidget(
                        noContentTitle = stringResource(R.string.config_no_preset_install_sources),
                        packages = uiState.managedInstallerPackages,
                        onAddPackage = { viewModel.dispatch(InstallerSettingsAction.AddManagedInstallerPackage(it)) },
                        onRemovePackage = {
                            viewModel.dispatch(InstallerSettingsAction.RemoveManagedInstallerPackage(it))
                        },
                    )
                }
            }

            item { SmallTitle(stringResource(R.string.config_managed_blacklist_by_package_name_title)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiManagedPackagesWidget(
                        noContentTitle = stringResource(R.string.config_no_managed_blacklist),
                        packages = uiState.managedBlacklistPackages,
                        onAddPackage = { viewModel.dispatch(InstallerSettingsAction.AddManagedBlacklistPackage(it)) },
                        onRemovePackage = {
                            viewModel.dispatch(InstallerSettingsAction.RemoveManagedBlacklistPackage(it))
                        },
                    )
                }
            }

            item { SmallTitle(stringResource(R.string.config_managed_blacklist_by_shared_user_id_title)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiManagedUidsWidget(
                        noContentTitle = stringResource(R.string.config_no_managed_shared_user_id_blacklist),
                        uids = uiState.managedSharedUserIdBlacklist,
                        onAddUid = {
                            viewModel.dispatch(InstallerSettingsAction.AddManagedSharedUserIdBlacklist(it))
                        },
                        onRemoveUid = {
                            viewModel.dispatch(InstallerSettingsAction.RemoveManagedSharedUserIdBlacklist(it))
                        },
                    )
                    AnimatedVisibility(
                        visible = uiState.managedSharedUserIdBlacklist.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                color = COUITheme.colorScheme.dividerLine,
                            )
                            CouiManagedPackagesWidget(
                                noContentTitle = stringResource(R.string.config_no_managed_shared_user_id_exempted_packages),
                                noContentDescription = stringResource(R.string.config_shared_uid_prior_to_pkgname_desc),
                                packages = uiState.managedSharedUserIdExemptedPackages,
                                infoText = stringResource(R.string.config_no_managed_shared_user_id_exempted_packages),
                                isInfoVisible = uiState.managedSharedUserIdExemptedPackages.isNotEmpty(),
                                onAddPackage = {
                                    viewModel.dispatch(InstallerSettingsAction.AddManagedSharedUserIdExemptedPackages(it))
                                },
                                onRemovePackage = {
                                    viewModel.dispatch(InstallerSettingsAction.RemoveManagedSharedUserIdExemptedPackages(it))
                                },
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun CouiManagedPackagesWidget(
    modifier: Modifier = Modifier,
    noContentTitle: String,
    noContentDescription: String = stringResource(R.string.config_add_one_to_get_started),
    packages: List<NamedPackage>,
    infoText: String? = null,
    isInfoVisible: Boolean = false,
    infoColor: Color = COUITheme.colorScheme.primary,
    onAddPackage: (NamedPackage) -> Unit,
    onRemovePackage: (NamedPackage) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf<NamedPackage?>(null) }

    Column(modifier = modifier) {
        if (packages.isEmpty()) {
            BasicComponent(
                title = noContentTitle,
                summary = noContentDescription,
            )
        } else {
            packages.forEach { item ->
                BasicComponent(
                    title = item.name,
                    summary = item.packageName,
                    endActions = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(COUITheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                                .clickable { showDeleteConfirmation = item }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.delete),
                                color = COUITheme.colorScheme.primary,
                                style = COUITheme.textStyles.button,
                            )
                        }
                    },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            AnimatedVisibility(
                visible = isInfoVisible && !infoText.isNullOrBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(infoColor.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = infoText!!,
                        color = infoColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                modifier = Modifier.padding(bottom = 8.dp),
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(color = COUITheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = null,
                    tint = COUITheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.add),
                    color = COUITheme.colorScheme.primary,
                )
            }
        }
    }

    if (showAddDialog) {
        CouiAddPackageDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { newItem ->
                onAddPackage(newItem)
                showAddDialog = false
            },
        )
    }

    showDeleteConfirmation?.let { itemToDelete ->
        CouiDeleteNamedPackageConfirmationDialog(
            item = itemToDelete,
            onDismiss = { showDeleteConfirmation = null },
            onConfirm = {
                onRemovePackage(itemToDelete)
                showDeleteConfirmation = null
            },
        )
    }
}

@Composable
private fun CouiAddPackageDialog(onDismiss: () -> Unit, onConfirm: (NamedPackage) -> Unit) {
    var name by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("") }
    val isConfirmEnabled = name.isNotBlank() && packageName.isNotBlank()

    WindowDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.config_add_new_package),
    ) {
        Column {
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = name,
                onValueChange = { name = it },
                backgroundMode = TextFieldMode.Line,
                label = stringResource(R.string.config_name),
                useLabelAsPlaceholder = true,
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = packageName,
                onValueChange = { packageName = it },
                backgroundMode = TextFieldMode.Line,
                label = stringResource(R.string.config_package_name),
                useLabelAsPlaceholder = true,
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.confirm),
                    onClick = { onConfirm(NamedPackage(name, packageName)) },
                    enabled = isConfirmEnabled,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

@Composable
private fun CouiDeleteNamedPackageConfirmationDialog(
    item: NamedPackage,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    WindowDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.config_confirm_deletion),
    ) {
        Column {
            Text(stringResource(R.string.config_confirm_deletion_desc, item.name))
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.delete),
                    colors = ButtonDefaults.textButtonColors(
                        textColor = COUITheme.colorScheme.error,
                    ),
                    onClick = onConfirm,
                )
            }
        }
    }
}

@Composable
private fun CouiManagedUidsWidget(
    modifier: Modifier = Modifier,
    noContentTitle: String,
    uids: List<SharedUid>,
    onAddUid: (SharedUid) -> Unit,
    onRemoveUid: (SharedUid) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf<SharedUid?>(null) }

    Column(modifier = modifier) {
        if (uids.isEmpty()) {
            BasicComponent(
                title = noContentTitle,
                summary = stringResource(R.string.config_add_one_to_get_started),
            )
        } else {
            uids.forEach { item ->
                BasicComponent(
                    title = item.uidName,
                    summary = "UID: ${item.uidValue}",
                    endActions = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(COUITheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                                .clickable { showDeleteConfirmation = item }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.delete),
                                color = COUITheme.colorScheme.primary,
                                style = COUITheme.textStyles.button,
                            )
                        }
                    },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            Button(
                modifier = Modifier.padding(bottom = 8.dp),
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(color = COUITheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = null,
                    tint = COUITheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.add),
                    color = COUITheme.colorScheme.primary,
                )
            }
        }
    }

    if (showAddDialog) {
        CouiAddUidDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { newUID ->
                onAddUid(newUID)
                showAddDialog = false
            },
        )
    }

    showDeleteConfirmation?.let { uidToDelete ->
        CouiDeleteSharedUidConfirmationDialog(
            item = uidToDelete,
            onDismiss = { showDeleteConfirmation = null },
            onConfirm = {
                onRemoveUid(uidToDelete)
                showDeleteConfirmation = null
            },
        )
    }
}

@Composable
private fun CouiAddUidDialog(onDismiss: () -> Unit, onConfirm: (SharedUid) -> Unit) {
    var uidName by remember { mutableStateOf("") }
    var uidValueString by remember { mutableStateOf("") }
    val isConfirmEnabled = uidName.isNotBlank() && uidValueString.toIntOrNull() != null

    WindowDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.config_add_new_shared_uid),
    ) {
        Column {
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = uidName,
                onValueChange = { uidName = it },
                backgroundMode = TextFieldMode.Line,
                label = stringResource(R.string.config_shared_uid_name),
                useLabelAsPlaceholder = true,
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = uidValueString,
                onValueChange = { uidValueString = it },
                backgroundMode = TextFieldMode.Line,
                label = stringResource(R.string.config_shared_uid_value),
                useLabelAsPlaceholder = true,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.confirm),
                    onClick = {
                        val uidValue = uidValueString.toInt()
                        onConfirm(SharedUid(uidName, uidValue))
                    },
                    enabled = isConfirmEnabled,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

@Composable
private fun CouiDeleteSharedUidConfirmationDialog(
    item: SharedUid,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    WindowDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.config_confirm_deletion),
    ) {
        Column {
            Text(stringResource(R.string.config_confirm_deletion_desc, item.uidName))
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.delete),
                    colors = ButtonDefaults.textButtonColors(
                        textColor = COUITheme.colorScheme.error,
                    ),
                    onClick = onConfirm,
                )
            }
        }
    }
}
