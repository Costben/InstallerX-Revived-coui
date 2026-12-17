// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.engine.model.packageinfo.AppEntity
import com.rosan.installer.domain.engine.model.packageinfo.sortedBest
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.util.isGestureNavigation
import com.rosan.installer.util.pm.getBestPermissionLabel
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.cardListPositionOf

@Composable
fun CouiInstallPreparePermissionContent(
    viewModel: InstallerViewModel,
    onBack: () -> Unit,
    isDialog: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentPackageName = uiState.currentPackageName
    val currentPackage = uiState.analysisResults.find { it.packageName == currentPackageName }

    val entity = currentPackage?.appEntities
        ?.filter { it.selected }
        ?.map { it.app }
        ?.sortedBest()
        ?.firstOrNull()
    val permissionList = remember(entity) {
        (entity as? AppEntity.BaseEntity)?.permissions?.sorted()?.toMutableStateList()
            ?: mutableStateListOf()
    }

    BackHandler {
        onBack()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .then(if (isDialog) Modifier.padding(horizontal = 16.dp, vertical = 6.dp) else Modifier.padding(vertical = 6.dp)),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = couiSheetCardColors(),
        ) {
            LazyColumn {
                itemsIndexed(permissionList) { index, permission ->
                    val context = LocalContext.current
                    val permissionLabel = remember(permission) {
                        context.getBestPermissionLabel(permission)
                    }

                    BasicComponent(
                        title = permissionLabel,
                        summary = permission,
                        cardListPosition = cardListPositionOf(index, permissionList.size),
                    )
                }
            }
        }

        if (isDialog) {
            CouiInstallerButtonBar(
                positiveText = stringResource(R.string.back),
                onPositiveClick = onBack,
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
                    onClick = onBack,
                    text = stringResource(R.string.back),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
