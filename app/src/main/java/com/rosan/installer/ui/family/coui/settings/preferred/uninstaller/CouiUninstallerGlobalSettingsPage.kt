// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.preferred.uninstaller

import android.content.Intent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.core.bitmask.hasFlag
import com.rosan.installer.domain.engine.model.install.UninstallFlags
import com.rosan.installer.ui.activity.UninstallerActivity
import com.rosan.installer.ui.core.icons.AppIcons
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiNavigationItemWidget
import com.rosan.installer.ui.family.coui.widgets.CouiScaffold
import com.rosan.installer.ui.family.coui.widgets.CouiSettingsTipCard
import com.rosan.installer.ui.family.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.family.coui.widgets.CouiUninstallPackageDialog
import com.rosan.installer.ui.feature.settings.preferred.uninstaller.UninstallerSettingsAction
import com.rosan.installer.ui.feature.settings.preferred.uninstaller.UninstallerSettingsEvent
import com.rosan.installer.ui.feature.settings.preferred.uninstaller.UninstallerSettingsViewModel
import com.rosan.installer.util.toast
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.SmallTitle
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiUninstallerGlobalSettingsPage(useBlur: Boolean, viewModel: UninstallerSettingsViewModel = koinViewModel()) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()
    val showUninstallInputDialog = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is UninstallerSettingsEvent.ShowMessage -> context.toast(event.resId)
            }
        }
    }

    CouiUninstallPackageDialog(
        showState = showUninstallInputDialog,
        onDismiss = { showUninstallInputDialog.value = false },
        onConfirm = { packageName ->
            showUninstallInputDialog.value = false
            val intent = Intent(context, UninstallerActivity::class.java).apply {
                putExtra("package_name", packageName)
            }
            context.startActivity(intent)
        },
    )

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.uninstaller_settings),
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
            item { CouiSettingsTipCard(stringResource(R.string.uninstall_authorizer_tip)) }
            item { SmallTitle(stringResource(R.string.global)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    val isBiometricAvailable = BiometricManager
                        .from(LocalContext.current)
                        .canAuthenticate(BIOMETRIC_WEAK or BIOMETRIC_STRONG or DEVICE_CREDENTIAL) ==
                        BiometricManager.BIOMETRIC_SUCCESS
                    CouiSwitchWidget(
                        title = stringResource(id = R.string.uninstall_keep_data),
                        description = stringResource(id = R.string.uninstall_keep_data_desc),
                        checked = uiState.uninstallFlags.hasFlag(UninstallFlags.DELETE_KEEP_DATA),
                        cardListPosition = CardListPosition.Head,
                        onCheckedChange = {
                            viewModel.dispatch(
                                UninstallerSettingsAction.ToggleGlobalUninstallFlag(UninstallFlags.DELETE_KEEP_DATA, it),
                            )
                        },
                    )
                    CouiSwitchWidget(
                        title = stringResource(id = R.string.uninstall_all_users),
                        description = stringResource(id = R.string.uninstall_all_users_desc),
                        checked = uiState.uninstallFlags.hasFlag(UninstallFlags.DELETE_ALL_USERS),
                        cardListPosition = CardListPosition.Middle,
                        onCheckedChange = {
                            viewModel.dispatch(
                                UninstallerSettingsAction.ToggleGlobalUninstallFlag(UninstallFlags.DELETE_ALL_USERS, it),
                            )
                        },
                    )
                    CouiSwitchWidget(
                        title = stringResource(id = R.string.uninstall_delete_system_app),
                        description = stringResource(id = R.string.uninstall_delete_system_app_desc),
                        checked = uiState.uninstallFlags.hasFlag(UninstallFlags.DELETE_SYSTEM_APP),
                        cardListPosition = if (isBiometricAvailable) CardListPosition.Middle else CardListPosition.Tail,
                        onCheckedChange = {
                            viewModel.dispatch(
                                UninstallerSettingsAction.ToggleGlobalUninstallFlag(UninstallFlags.DELETE_SYSTEM_APP, it),
                            )
                        },
                    )
                    if (isBiometricAvailable) {
                        CouiSwitchWidget(
                            icon = AppIcons.BiometricAuth,
                            title = stringResource(R.string.uninstaller_settings_require_biometric_auth),
                            description = stringResource(R.string.uninstaller_settings_require_biometric_auth_desc),
                            checked = uiState.uninstallerRequireBiometricAuth,
                            cardListPosition = CardListPosition.Tail,
                            onCheckedChange = {
                                viewModel.dispatch(UninstallerSettingsAction.ChangeBiometricAuth(it))
                            },
                        )
                    }
                }
            }
            item { SmallTitle(stringResource(R.string.uninstall_call_uninstaller)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.uninstall_call_uninstaller_manually),
                        description = stringResource(R.string.uninstall_call_uninstaller_manually_desc),
                        cardListPosition = CardListPosition.Full,
                    ) {
                        showUninstallInputDialog.value = true
                    }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}
