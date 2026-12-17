// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
@file:OptIn(ExperimentalCOUIApi::class)

package com.rosan.installer.ui.family.coui.settings.preferred.network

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.config.NetworkSourceMode
import com.rosan.installer.domain.settings.model.preferences.GithubUpdateChannel
import com.rosan.installer.domain.settings.model.preferences.HttpProfile
import com.rosan.installer.domain.settings.model.preferences.NetworkAppNameSource
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiCardDivider
import com.rosan.installer.ui.family.coui.widgets.CouiCustomGithubProxyUrlDialog
import com.rosan.installer.ui.family.coui.widgets.CouiGithubUpdateChannelSelectionDialog
import com.rosan.installer.ui.family.coui.widgets.CouiNavigationItemWidget
import com.rosan.installer.ui.family.coui.widgets.CouiScaffold
import com.rosan.installer.ui.family.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.feature.settings.preferred.network.NetworkSettingsAction
import com.rosan.installer.ui.feature.settings.preferred.network.NetworkSettingsViewModel
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.core.ExperimentalCOUIApi
import io.github.suqi8.coui.kmp.layout.AlertDialogButton
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.preference.WindowSpinnerPreference
import io.github.suqi8.coui.kmp.window.WindowAlertDialog
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiNetworkPage(useBlur: Boolean, viewModel: NetworkSettingsViewModel = koinViewModel()) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Horizontal)
        .asPaddingValues()

    val showChannelDialog = remember { mutableStateOf(false) }
    val showCustomProxyDialog = remember { mutableStateOf(false) }
    var pendingNetworkSourceMode by rememberSaveable { mutableStateOf<NetworkSourceMode?>(null) }
    var exitAfterInternetDisable by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(exitAfterInternetDisable, uiState.allowInternetAccess) {
        if (exitAfterInternetDisable && !uiState.allowInternetAccess) {
            navigator.pop()
        }
    }

    CouiNetworkSourceModeWarningDialog(
        mode = pendingNetworkSourceMode,
        onDismiss = { pendingNetworkSourceMode = null },
        onConfirm = { mode ->
            pendingNetworkSourceMode = null
            viewModel.dispatch(NetworkSettingsAction.ConfirmNetworkSourceMode(mode))
        },
    )

    if (showChannelDialog.value) {
        CouiGithubUpdateChannelSelectionDialog(
            showState = showChannelDialog,
            currentSelection = uiState.githubUpdateChannel,
            onDismiss = { showChannelDialog.value = false },
            onConfirm = { channel ->
                showChannelDialog.value = false
                viewModel.dispatch(NetworkSettingsAction.ChangeGithubUpdateChannel(channel))
                if (channel == GithubUpdateChannel.CUSTOM) {
                    showCustomProxyDialog.value = true
                }
            },
        )
    }

    if (showCustomProxyDialog.value) {
        CouiCustomGithubProxyUrlDialog(
            showState = showCustomProxyDialog,
            initialUrl = uiState.customGithubProxyUrl,
            onDismiss = {
                showCustomProxyDialog.value = false
                if (uiState.customGithubProxyUrl.isEmpty()) {
                    viewModel.dispatch(
                        NetworkSettingsAction.ChangeGithubUpdateChannel(GithubUpdateChannel.OFFICIAL),
                    )
                }
            },
            onConfirm = { url ->
                showCustomProxyDialog.value = false
                viewModel.dispatch(NetworkSettingsAction.ChangeCustomGithubProxyUrl(url))
                if (url.isEmpty()) {
                    viewModel.dispatch(
                        NetworkSettingsAction.ChangeGithubUpdateChannel(GithubUpdateChannel.OFFICIAL),
                    )
                }
            },
        )
    }

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.network_settings),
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
            item { Spacer(modifier = Modifier.size(12.dp)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    SwitchPreference(
                        checked = uiState.allowInternetAccess,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                exitAfterInternetDisable = true
                            }
                            viewModel.dispatch(NetworkSettingsAction.ChangeInternetAccess(enabled))
                        },
                        title = stringResource(R.string.network_access),
                        cardListPosition = CardListPosition.Full,
                    )
                }
            }
            if (uiState.allowInternetAccess) {
                item { SmallTitle(stringResource(R.string.internet_access_enabled)) }
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                    ) {
                        CouiNetworkSourceModePreference(
                            currentMode = uiState.networkSourceMode,
                            onModeChange = { mode ->
                                if (mode != NetworkSourceMode.Cache &&
                                    !uiState.networkSourceModeWarningAcknowledged
                                ) {
                                    pendingNetworkSourceMode = mode
                                } else {
                                    viewModel.dispatch(NetworkSettingsAction.ChangeNetworkSourceMode(mode))
                                }
                            },
                        )
                        if (uiState.networkSourceMode == NetworkSourceMode.Automatic) {
                            CouiCardDivider()
                            CouiNetworkAppNameSourcePreference(
                                source = uiState.networkAppNameSource,
                                onChange = { viewModel.dispatch(NetworkSettingsAction.ChangeAppNameSource(it)) },
                            )
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(R.string.network_load_app_icon),
                                description = stringResource(R.string.network_load_app_icon_desc),
                                checked = uiState.networkLoadAppIcon,
                                onCheckedChange = {
                                    viewModel.dispatch(NetworkSettingsAction.ChangeLoadAppIcon(it))
                                },
                            )
                        }
                        CouiCardDivider()
                        val allowSecureString = stringResource(R.string.lab_http_profile_secure)
                        val allowLocalString = stringResource(R.string.lab_http_profile_local)
                        val allowAllString = stringResource(R.string.lab_http_profile_all)
                        val profileData = remember(allowSecureString, allowLocalString, allowAllString) {
                            linkedMapOf(
                                HttpProfile.ALLOW_SECURE to allowSecureString,
                                HttpProfile.ALLOW_LOCAL to allowLocalString,
                                HttpProfile.ALLOW_ALL to allowAllString,
                            )
                        }
                        val profileEntries = remember(profileData) {
                            profileData.values.map { DropdownItem(title = it) }
                        }
                        val profileIndex = profileData.keys.toList()
                            .indexOf(uiState.httpProfile)
                            .coerceAtLeast(0)

                        WindowSpinnerPreference(
                            title = stringResource(R.string.lab_http_profile),
                            items = profileEntries,
                            selectedIndex = profileIndex,
                            onSelectedIndexChange = { newIndex ->
                                profileData.keys.elementAtOrNull(newIndex)?.let { profile ->
                                    viewModel.dispatch(NetworkSettingsAction.ChangeHttpProfile(profile))
                                }
                            },
                        )

                        val channelSummary = when (uiState.githubUpdateChannel) {
                            GithubUpdateChannel.OFFICIAL -> stringResource(R.string.lab_update_github_proxy_official)

                            GithubUpdateChannel.PROXY_7ED -> stringResource(R.string.lab_update_github_proxy_7ed)

                            GithubUpdateChannel.CUSTOM -> uiState.customGithubProxyUrl.ifBlank {
                                stringResource(R.string.lab_update_github_proxy_custom)
                            }
                        }
                        CouiCardDivider()
                        CouiNavigationItemWidget(
                            title = stringResource(R.string.lab_update_github_proxy),
                            description = channelSummary,
                            onClick = { showChannelDialog.value = true },
                        )
                    }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun CouiNetworkSourceModeWarningDialog(
    mode: NetworkSourceMode?,
    onDismiss: () -> Unit,
    onConfirm: (NetworkSourceMode) -> Unit,
) {
    WindowAlertDialog(
        show = mode != null,
        onConfirm = { mode?.let(onConfirm) },
        onCancel = onDismiss,
        title = stringResource(R.string.network_source_mode_warning_title),
        summary = stringResource(R.string.network_source_mode_warning_desc),
        cancelText = stringResource(R.string.cancel),
        confirmText = stringResource(R.string.confirm),
        recommendedButton = AlertDialogButton.Positive,
    )
}

@Composable
private fun CouiNetworkAppNameSourcePreference(
    source: NetworkAppNameSource,
    onChange: (NetworkAppNameSource) -> Unit,
) {
    WindowSpinnerPreference(
        title = stringResource(R.string.network_app_name_source),
        summary = stringResource(
            if (source == NetworkAppNameSource.ServerFilename) {
                R.string.network_app_name_server_desc
            } else {
                R.string.network_app_name_resources_desc
            },
        ),
        items = listOf(
            DropdownItem(title = stringResource(R.string.network_app_name_server)),
            DropdownItem(title = stringResource(R.string.network_app_name_resources)),
        ),
        selectedIndex = NetworkAppNameSource.entries.indexOf(source),
        onSelectedIndexChange = { NetworkAppNameSource.entries.getOrNull(it)?.let(onChange) },
    )
}

@Composable
private fun CouiNetworkSourceModePreference(
    currentMode: NetworkSourceMode,
    onModeChange: (NetworkSourceMode) -> Unit,
) {
    val modes = linkedMapOf(
        NetworkSourceMode.Cache to stringResource(R.string.config_network_source_cache),
        NetworkSourceMode.Automatic to stringResource(R.string.config_network_source_smart),
        NetworkSourceMode.StreamOnly to stringResource(R.string.config_network_source_low_storage),
    )
    val descriptions = mapOf(
        NetworkSourceMode.Cache to stringResource(R.string.config_network_source_cache_desc),
        NetworkSourceMode.Automatic to stringResource(R.string.config_network_source_smart_desc),
        NetworkSourceMode.StreamOnly to stringResource(R.string.config_network_source_low_storage_desc),
    )
    val entries = modes.values.map { DropdownItem(title = it) }

    WindowSpinnerPreference(
        title = stringResource(R.string.config_network_source_mode),
        summary = descriptions.getValue(currentMode),
        items = entries,
        selectedIndex = modes.keys.indexOf(currentMode).coerceAtLeast(0),
        onSelectedIndexChange = { index ->
            modes.keys.elementAtOrNull(index)?.let(onModeChange)
        },
    )
}
