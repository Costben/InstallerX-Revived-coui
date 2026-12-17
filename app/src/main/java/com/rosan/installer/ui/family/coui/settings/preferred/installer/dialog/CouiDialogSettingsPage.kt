// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.preferred.installer.dialog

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiScaffold
import com.rosan.installer.ui.family.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.feature.settings.preferred.installer.dialog.DialogSettingsAction
import com.rosan.installer.ui.feature.settings.preferred.installer.dialog.DialogSettingsViewModel
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.preference.WindowSpinnerPreference
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiDialogSettingsPage(useBlur: Boolean, viewModel: DialogSettingsViewModel = koinViewModel()) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.dialog_settings),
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
            item { SmallTitle(stringResource(id = R.string.installer_settings_dialog_mode_options)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    val comparisonOptions = listOf(
                        stringResource(R.string.install_comparison_show_all),
                        stringResource(R.string.install_comparison_show_differences_only),
                    )
                    WindowSpinnerPreference(
                        title = stringResource(id = R.string.install_comparison_display_behavior),
                        summary = stringResource(
                            id = if (uiState.hideIdenticalComparisons) {
                                R.string.install_comparison_show_differences_only_desc
                            } else {
                                R.string.install_comparison_show_all_desc
                            },
                        ),
                        items = comparisonOptions.map { DropdownItem(title = it) },
                        selectedIndex = if (uiState.hideIdenticalComparisons) 1 else 0,
                        cardListPosition = CardListPosition.Head,
                        onSelectedIndexChange = { index ->
                            viewModel.dispatch(
                                DialogSettingsAction.ChangeHideIdenticalComparisons(index == 1),
                            )
                        },
                    )

                    CouiSwitchWidget(
                        title = stringResource(id = R.string.show_dialog_install_extended_menu),
                        description = stringResource(id = R.string.show_dialog_install_extended_menu_desc),
                        checked = uiState.showDialogInstallExtendedMenu,
                        cardListPosition = CardListPosition.Middle,
                        onCheckedChange = {
                            viewModel.dispatch(DialogSettingsAction.ChangeShowDialogInstallExtendedMenu(it))
                        },
                    )

                    CouiSwitchWidget(
                        title = stringResource(id = R.string.show_intelligent_suggestion),
                        description = stringResource(id = R.string.show_intelligent_suggestion_desc),
                        checked = uiState.showSmartSuggestion,
                        cardListPosition = CardListPosition.Middle,
                        onCheckedChange = {
                            viewModel.dispatch(DialogSettingsAction.ChangeShowSuggestion(it))
                        },
                    )

                    CouiSwitchWidget(
                        title = stringResource(id = R.string.disable_notification_on_dismiss),
                        description = stringResource(id = R.string.close_notification_immediately_on_dialog_dismiss),
                        checked = uiState.disableNotificationForDialogInstall,
                        cardListPosition = CardListPosition.Tail,
                        onCheckedChange = {
                            viewModel.dispatch(DialogSettingsAction.ChangeShowDisableNotification(it))
                        },
                    )
                }
            }

            item { SmallTitle(stringResource(id = R.string.installer_settings_dialog_automation_options)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiSwitchWidget(
                        title = stringResource(id = R.string.auto_background_install),
                        description = stringResource(id = R.string.auto_background_install_desc),
                        checked = uiState.autoSilentInstall,
                        cardListPosition = CardListPosition.Head,
                        onCheckedChange = {
                            viewModel.dispatch(DialogSettingsAction.ChangeAutoSilentInstall(it))
                        },
                    )

                    CouiSwitchWidget(
                        title = stringResource(id = R.string.long_click_background_install),
                        description = stringResource(id = R.string.long_click_background_install_desc),
                        checked = uiState.longClickBackgroundInstall,
                        cardListPosition = CardListPosition.Tail,
                        onCheckedChange = {
                            viewModel.dispatch(DialogSettingsAction.ChangeLongClickBackgroundInstall(it))
                        },
                    )
                }
            }

            item { SmallTitle(stringResource(R.string.extras)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiSwitchWidget(
                        title = stringResource(R.string.lab_tap_icon_to_share),
                        description = stringResource(R.string.lab_tap_icon_to_share_desc),
                        checked = uiState.tapIconToShare,
                        cardListPosition = CardListPosition.Head,
                        onCheckedChange = { viewModel.dispatch(DialogSettingsAction.ChangeTapIconToShare(it)) },
                    )
                    CouiSwitchWidget(
                        title = stringResource(R.string.lab_show_apk_path),
                        description = stringResource(R.string.lab_show_apk_path_desc),
                        checked = uiState.showFilePath,
                        cardListPosition = CardListPosition.Middle,
                        onCheckedChange = { viewModel.dispatch(DialogSettingsAction.ChangeShowFilePath(it)) },
                    )
                    CouiSwitchWidget(
                        title = stringResource(R.string.lab_show_install_initiator),
                        description = stringResource(R.string.lab_show_install_initiator_desc),
                        checked = uiState.showInstallInitiator,
                        cardListPosition = CardListPosition.Tail,
                        onCheckedChange = { viewModel.dispatch(DialogSettingsAction.ChangeShowInstallInitiator(it)) },
                    )
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}
