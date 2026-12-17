// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.core.device.model.Manufacturer
import com.rosan.installer.core.env.DeviceConfig
import com.rosan.installer.ui.family.coui.widgets.CouiInstallerTipCard
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.feature.installer.InstallerViewAction
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.util.isGestureNavigation
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition

@Composable
fun CouiPrepareSettingsContent(
    viewModel: InstallerViewModel,
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.viewSettings
    val config = uiState.config

    BackHandler {
        viewModel.dispatch(InstallerViewAction.HideMiuixSheetRightActionSettings)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDialog) {
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp)
                } else {
                    Modifier.padding(bottom = if (isGestureNavigation()) 20.dp else 8.dp)
                },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CouiInstallerTipCard(stringResource(R.string.installer_temp_settings_tip))
        Card(
            modifier = Modifier.padding(top = 8.dp, bottom = 10.dp),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = couiSheetCardColors(),
        ) {
            val showOemSpecial = DeviceConfig.currentManufacturer == Manufacturer.OPPO ||
                DeviceConfig.currentManufacturer == Manufacturer.ONEPLUS
            CouiSwitchWidget(
                title = stringResource(R.string.config_display_sdk_version),
                description = stringResource(
                    id = R.string.combined_description_format,
                    stringResource(id = R.string.config_display_sdk_version_desc),
                    stringResource(id = R.string.config_display_module_extra_info_desc),
                ),
                checked = config.displaySdk,
                cardListPosition = CardListPosition.Head,
                onCheckedChange = { newValue ->
                    viewModel.updateConfig { it.copy(displaySdk = newValue) }
                },
            )
            CouiSwitchWidget(
                title = stringResource(R.string.config_display_size),
                description = stringResource(R.string.config_display_size_desc),
                checked = config.displaySize,
                cardListPosition = CardListPosition.Middle,
                onCheckedChange = { newValue ->
                    viewModel.updateConfig { it.copy(displaySize = newValue) }
                },
            )
            CouiSwitchWidget(
                title = stringResource(R.string.config_auto_delete),
                description = stringResource(R.string.config_auto_delete_desc),
                checked = config.autoDelete,
                cardListPosition = if (showOemSpecial) CardListPosition.Middle else CardListPosition.Tail,
                onCheckedChange = { newValue ->
                    viewModel.updateConfig { it.copy(autoDelete = newValue) }
                },
            )

            if (showOemSpecial) {
                CouiSwitchWidget(
                    title = stringResource(R.string.installer_show_oem_special),
                    description = stringResource(R.string.installer_show_oem_special_desc),
                    checked = settings.showOPPOSpecial,
                    cardListPosition = CardListPosition.Tail,
                    onCheckedChange = { newValue ->
                        viewModel.dispatch(InstallerViewAction.SetTempShowOPPOSpecial(newValue))
                    },
                )
            }
        }
        Card(
            modifier = Modifier.padding(bottom = 6.dp),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = couiSheetCardColors(),
        ) {
            CouiSwitchWidget(
                title = stringResource(R.string.lab_show_apk_path),
                description = stringResource(R.string.lab_show_apk_path_desc),
                checked = settings.labShowFilePath,
                cardListPosition = CardListPosition.Head,
                onCheckedChange = { newValue ->
                    viewModel.dispatch(InstallerViewAction.SetTempLabShowFilePath(newValue))
                },
            )

            CouiSwitchWidget(
                title = stringResource(R.string.lab_show_install_initiator),
                description = stringResource(R.string.lab_show_install_initiator_desc),
                checked = settings.labShowInstallInitiator,
                cardListPosition = CardListPosition.Tail,
                onCheckedChange = { newValue ->
                    viewModel.dispatch(InstallerViewAction.SetTempLabShowInstallInitiator(newValue))
                },
            )
        }
        if (!isDialog) {
            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(if (isGestureNavigation()) 20.dp else 0.dp),
            )
        }
    }
}
