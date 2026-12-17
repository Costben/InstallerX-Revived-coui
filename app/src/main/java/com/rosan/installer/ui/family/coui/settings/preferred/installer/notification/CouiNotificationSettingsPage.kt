// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.preferred.installer.notification

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.device.provider.DeviceCapabilityProvider
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiCardDivider
import com.rosan.installer.ui.family.coui.widgets.CouiIntNumberPickerWidget
import com.rosan.installer.ui.family.coui.widgets.CouiScaffold
import com.rosan.installer.ui.family.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.feature.settings.preferred.installer.notification.NotificationSettingsAction
import com.rosan.installer.ui.feature.settings.preferred.installer.notification.NotificationSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.installer.notification.NotificationStyle
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.preference.WindowSpinnerPreference
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun CouiNotificationSettingsPage(
    useBlur: Boolean,
    viewModel: NotificationSettingsViewModel = koinViewModel(),
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val capabilityProvider = koinInject<DeviceCapabilityProvider>()
    val scrollBehavior = COUIScrollBehavior()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    val isModernEligible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA
    val isMiIslandSupported = capabilityProvider.isSupportMiIsland

    val styleOptions = remember(isModernEligible, isMiIslandSupported) {
        val list = mutableListOf(NotificationStyle.STANDARD)
        if (isModernEligible) list.add(NotificationStyle.LIVE_ACTIVITY)
        if (isMiIslandSupported) list.add(NotificationStyle.MI_ISLAND)
        list
    }

    val styleNames = styleOptions.map { style ->
        when (style) {
            NotificationStyle.STANDARD -> stringResource(R.string.notification_style_standard)
            NotificationStyle.LIVE_ACTIVITY -> stringResource(R.string.notification_style_live_activity)
            NotificationStyle.MI_ISLAND -> stringResource(R.string.notification_style_mi_island)
        }
    }

    val spinnerEntries = remember(styleNames) {
        styleNames.map { DropdownItem(title = it) }
    }

    val activeStyle = if (styleOptions.contains(uiState.currentStyle)) {
        uiState.currentStyle
    } else {
        NotificationStyle.STANDARD
    }
    val selectedIndex = styleOptions.indexOf(activeStyle).coerceAtLeast(0)

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.notification_settings),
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
            item { SmallTitle(stringResource(R.string.notification_style)) }

            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    val isStyleSelectionEnabled = isModernEligible || isMiIslandSupported

                    WindowSpinnerPreference(
                        title = stringResource(R.string.notification_style),
                        summary = if (isStyleSelectionEnabled) {
                            styleNames.getOrNull(selectedIndex) ?: ""
                        } else {
                            stringResource(R.string.notification_style_unsupported_desc)
                        },
                        enabled = isStyleSelectionEnabled,
                        items = spinnerEntries,
                        selectedIndex = selectedIndex,
                        onSelectedIndexChange = { index ->
                            val selectedStyle = styleOptions[index]
                            viewModel.dispatch(NotificationSettingsAction.ChangeStyle(selectedStyle))
                        },
                    )
                    AnimatedVisibility(
                        visible = activeStyle == NotificationStyle.MI_ISLAND,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(id = R.string.lab_mi_island_bypass_restriction),
                                description = stringResource(id = R.string.lab_mi_island_bypass_restriction_desc),
                                checked = uiState.miIslandBypassRestriction,
                                onCheckedChange = {
                                    viewModel.dispatch(NotificationSettingsAction.ChangeMiIslandBypassRestriction(it))
                                },
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = activeStyle == NotificationStyle.MI_ISLAND && uiState.miIslandBypassRestriction,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiIntNumberPickerWidget(
                                title = stringResource(R.string.lab_mi_island_countdown),
                                description = stringResource(R.string.lab_mi_island_countdown_desc),
                                value = uiState.miIslandBlockingInterval,
                                startInt = 50,
                                endInt = 350,
                            ) {
                                viewModel.dispatch(NotificationSettingsAction.ChangeMiIslandBlockingInterval(it))
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = activeStyle == NotificationStyle.MI_ISLAND,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(id = R.string.lab_mi_island_outer_glow),
                                description = stringResource(id = R.string.lab_mi_island_outer_glow_desc),
                                checked = uiState.miIslandOuterGlow,
                                onCheckedChange = {
                                    viewModel.dispatch(NotificationSettingsAction.ChangeMiIslandOuterGlow(it))
                                },
                            )
                        }
                    }
                }
            }
            item { SmallTitle(stringResource(R.string.config_label_preferences)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiSwitchWidget(
                        title = stringResource(id = R.string.show_dialog_when_pressing_notification),
                        description = stringResource(id = R.string.change_notification_touch_behavior),
                        checked = uiState.showDialogOnPress,
                        cardListPosition = CardListPosition.Head,
                        onCheckedChange = {
                            viewModel.dispatch(NotificationSettingsAction.ChangeShowDialogOnPress(it))
                        },
                    )

                    CouiAutoClearNotificationTimeWidget(
                        currentValue = uiState.successAutoClearSeconds,
                        cardListPosition = CardListPosition.Tail,
                        onValueChange = { seconds ->
                            viewModel.dispatch(NotificationSettingsAction.ChangeAutoClearSeconds(seconds))
                        },
                    )
                }
            }

            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun CouiAutoClearNotificationTimeWidget(
    modifier: Modifier = Modifier,
    currentValue: Int,
    cardListPosition: CardListPosition = CardListPosition.None,
    onValueChange: (Int) -> Unit,
) {
    val context = LocalContext.current
    val options = remember { listOf(0, 3, 5, 10, 15, 20, 30) }

    val entries = remember(options) {
        options.map { time ->
            val text = if (time == 0) {
                context.getString(R.string.installer_settings_auto_clear_time_never)
            } else {
                context.getString(R.string.installer_settings_auto_clear_time_seconds_format, time)
            }
            DropdownItem(title = text)
        }
    }

    val selectedIndex = remember(currentValue, options) {
        options.indexOf(currentValue).coerceAtLeast(0)
    }

    WindowSpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.installer_settings_auto_clear_success_notification),
        summary = stringResource(id = R.string.installer_settings_auto_clear_success_notification_desc),
        items = entries,
        selectedIndex = selectedIndex,
        cardListPosition = cardListPosition,
        onSelectedIndexChange = { newIndex ->
            val newValue = options[newIndex]
            if (currentValue != newValue) {
                onValueChange(newValue)
            }
        },
    )
}
