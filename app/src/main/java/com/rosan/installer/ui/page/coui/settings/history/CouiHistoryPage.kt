// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.settings.history

import android.content.ClipData
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.history.model.InstallMethod
import com.rosan.installer.domain.history.model.OperationHistoryModel
import com.rosan.installer.domain.history.model.OperationStatus
import com.rosan.installer.ui.page.coui.widgets.CouiBackButton
import com.rosan.installer.ui.page.coui.widgets.CouiBadgeChip
import com.rosan.installer.ui.page.coui.widgets.CouiLargeTopAppBar
import com.rosan.installer.ui.page.coui.widgets.CouiScaffold
import com.rosan.installer.ui.page.coui.widgets.CouiToolbarActionButton
import com.rosan.installer.ui.page.coui.widgets.couiSheetBackgroundColor
import com.rosan.installer.ui.page.main.settings.history.HistoryBadgeType
import com.rosan.installer.ui.page.main.settings.history.HistoryViewAction
import com.rosan.installer.ui.page.main.settings.history.HistoryViewModel
import com.rosan.installer.ui.page.main.settings.history.formatHistoryTime
import com.rosan.installer.ui.page.main.settings.history.historyAuthorizerText
import com.rosan.installer.ui.page.main.settings.history.historyBadgeType
import com.rosan.installer.ui.page.main.settings.history.labelRes
import com.rosan.installer.util.toast
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.ListPopupDefaults
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.blur.LocalBlurEnabled
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Tune
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalDismissState
import io.github.suqi8.coui.kmp.window.WindowBottomSheet
import io.github.suqi8.coui.kmp.window.WindowDialog
import io.github.suqi8.coui.kmp.window.WindowListPopup
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiHistoryPage(
    useBlur: Boolean,
    viewModel: HistoryViewModel = koinViewModel(),
    title: String,
    outerPadding: PaddingValues,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scrollBehavior = COUIScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current

    var showHistoryMenu by remember { mutableStateOf(false) }
    var selectedRecord by remember { mutableStateOf<OperationHistoryModel?>(null) }
    var showRecordDetailSheet by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showDisableConfirmDialog by remember { mutableStateOf(false) }

    val historyEnableText = stringResource(R.string.history_enable)
    val historyShowIndicatorsText = stringResource(R.string.history_show_indicators)

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiLargeTopAppBar(
                title = title,
                scrollBehavior = scrollBehavior,
                useBlur = useBlur,
                actions = {
                    val canClearHistory = state.isHistoryEnabled && state.records.isNotEmpty()
                    CouiToolbarActionButton(
                        icon = COUIIcons.Delete,
                        contentDescription = stringResource(R.string.history_clear),
                        enabled = canClearHistory,
                        onClick = { showClearConfirmDialog = true },
                    )
                    Box {
                        CouiToolbarActionButton(
                            icon = COUIIcons.Tune,
                            contentDescription = stringResource(R.string.history_recording),
                            onClick = { showHistoryMenu = !showHistoryMenu },
                        )

                        WindowListPopup(
                            show = showHistoryMenu,
                            alignment = PopupPositionProvider.Align.TopEnd,
                            popupPositionProvider = ListPopupDefaults.ContextMenuPositionProvider,
                            onDismissRequest = { showHistoryMenu = false },
                        ) {
                            ListPopupColumn {
                                DropdownImpl(
                                    item = DropdownItem(text = historyEnableText),
                                    optionSize = 2,
                                    isSelected = state.isHistoryEnabled,
                                    index = 0,
                                    onSelectedIndexChange = {
                                        if (state.isHistoryEnabled) {
                                            showDisableConfirmDialog = true
                                        } else {
                                            viewModel.dispatch(HistoryViewAction.SetHistoryEnabled(enabled = true))
                                        }
                                    },
                                )
                                DropdownImpl(
                                    item = DropdownItem(text = historyShowIndicatorsText),
                                    optionSize = 2,
                                    isSelected = state.areIndicatorsEnabled,
                                    index = 1,
                                    onSelectedIndexChange = {
                                        viewModel.dispatch(
                                            HistoryViewAction.SetIndicatorsEnabled(
                                                enabled = !state.areIndicatorsEnabled,
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (state.isLoading && state.records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = outerPadding.calculateBottomPadding(),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    InfiniteProgressIndicator()
                    Text(
                        text = stringResource(id = R.string.loading),
                        style = COUITheme.textStyles.body1,
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection) + outerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                    top = innerPadding.calculateTopPadding() + 14.dp,
                    end = innerPadding.calculateEndPadding(layoutDirection) + outerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                    bottom = outerPadding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!state.isHistoryEnabled || state.records.isEmpty()) {
                    item {
                        CouiEmptyHistory(
                            isHistoryEnabled = state.isHistoryEnabled,
                            modifier = Modifier
                                .fillParentMaxSize()
                                .padding(horizontal = 8.dp),
                        )
                    }
                } else {
                    items(state.records, key = { it.id }) { record ->
                        CouiHistoryRecordBriefCard(
                            record = record,
                            showIndicator = state.areIndicatorsEnabled,
                            onClick = {
                                selectedRecord = record
                                showRecordDetailSheet = true
                            },
                        )
                    }
                }
            }
        }
    }

    CouiHistoryClearConfirmDialog(
        show = showClearConfirmDialog,
        onDismiss = { showClearConfirmDialog = false },
        onConfirm = {
            showClearConfirmDialog = false
            viewModel.dispatch(HistoryViewAction.ClearHistory)
        },
    )

    CouiHistoryDisableConfirmDialog(
        show = showDisableConfirmDialog,
        onDismiss = { showDisableConfirmDialog = false },
        onDisableAndKeep = {
            showDisableConfirmDialog = false
            viewModel.dispatch(HistoryViewAction.SetHistoryEnabled(enabled = false))
        },
        onDisableAndClear = {
            showDisableConfirmDialog = false
            viewModel.dispatch(
                HistoryViewAction.SetHistoryEnabled(
                    enabled = false,
                    clearHistory = true,
                ),
            )
        },
    )

    selectedRecord?.let { record ->
        CompositionLocalProvider(LocalBlurEnabled provides false) {
            WindowBottomSheet(
                show = showRecordDetailSheet,
                backgroundColor = couiSheetBackgroundColor(),
                showDragHandle = true,
                startAction = {
                    val dismissState = LocalDismissState.current
                    CouiBackButton(
                        icon = COUIIcons.Close,
                        contentDescription = stringResource(R.string.close),
                        onClick = { dismissState?.invoke() ?: run { showRecordDetailSheet = false } },
                    )
                },
                title = record.appLabel ?: record.packageName,
                insideMargin = DpSize(24.dp, 0.dp),
                onDismissRequest = { showRecordDetailSheet = false },
                onDismissFinished = { selectedRecord = null },
            ) {
                CouiHistoryRecordDetailContent(
                    record = record,
                    isSystemApp = state.isSystemApp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CouiEmptyHistory(isHistoryEnabled: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(
                if (isHistoryEnabled) R.string.history_empty_title else R.string.history_disabled_title,
            ),
            style = COUITheme.textStyles.title2,
            color = COUITheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = stringResource(
                if (isHistoryEnabled) R.string.history_empty_desc else R.string.history_disabled_desc,
            ),
            style = COUITheme.textStyles.subtitle,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}

@Composable
private fun CouiHistoryRecordBriefCard(record: OperationHistoryModel, showIndicator: Boolean, onClick: () -> Unit) {
    val statusColor = if (record.status == OperationStatus.SUCCESS) {
        COUITheme.colorScheme.primary
    } else {
        COUITheme.colorScheme.error
    }
    val badgeType = record.historyBadgeType(LocalContext.current.packageName)
    val badgeColor = if (badgeType == HistoryBadgeType.DOWNGRADE) {
        COUITheme.colorScheme.error
    } else {
        COUITheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = CardDefaults.GroupCornerRadius,
        weight = CardDefaults.GroupWeight,
        insideMargin = PaddingValues(16.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = record.appLabel ?: record.packageName,
                    fontSize = COUITheme.textStyles.title4.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (showIndicator && badgeType != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    CouiBadgeChip(
                        text = stringResource(badgeType.labelRes()),
                        contentColor = badgeColor,
                        containerColor = badgeColor.copy(alpha = 0.16f),
                    )
                }
            }
            Text(
                text = stringResource(record.status.labelRes()),
                style = COUITheme.textStyles.subtitle,
                color = statusColor,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 12.dp),
            )
        }

        Spacer(modifier = Modifier.size(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = record.packageName,
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = record.timestamp.formatHistoryTime(),
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Composable
private fun CouiHistoryRecordDetailContent(
    record: OperationHistoryModel,
    isSystemApp: Boolean,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            CouiHistoryInfoLine(
                title = stringResource(R.string.history_package_name),
                value = record.packageName,
            )
        }
        item {
            CouiHistoryInfoLine(
                title = stringResource(R.string.history_operation_type),
                value = stringResource(record.operationType.labelRes()),
            )
        }
        item {
            CouiHistoryInfoLine(
                title = stringResource(R.string.history_time),
                value = record.timestamp.formatHistoryTime(),
            )
        }
        if (record.installMethod != InstallMethod.SESSION) {
            item {
                CouiHistoryInfoLine(
                    title = stringResource(R.string.history_version_change),
                    value = stringResource(record.versionChange.labelRes()),
                )
            }
            item {
                CouiHistoryInfoLine(
                    title = stringResource(R.string.history_version_name),
                    value = couiVersionNameText(record),
                )
            }
            item {
                CouiHistoryInfoLine(
                    title = stringResource(R.string.history_version_code),
                    value = couiVersionCodeText(record),
                )
            }
        }
        item {
            CouiHistoryInfoLine(
                title = stringResource(R.string.history_initiator),
                value = record.initiatorPackageName ?: stringResource(R.string.history_unknown),
            )
        }
        item {
            CouiHistoryInfoLine(
                title = stringResource(R.string.history_installer_package),
                value = record.installerPackageName ?: stringResource(R.string.history_unknown),
            )
        }
        if (record.installMethod != InstallMethod.SESSION) {
            item {
                CouiHistoryInfoLine(
                    title = stringResource(R.string.history_apk_path),
                    value = couiSourcePathText(record),
                )
            }
        }
        item {
            CouiHistoryInfoLine(
                title = stringResource(R.string.history_method),
                value = stringResource(record.installMethod.labelRes()),
            )
        }
        item {
            CouiHistoryInfoLine(
                title = stringResource(R.string.history_authorizer),
                value = historyAuthorizerText(record.authorizer, isSystemApp),
            )
        }
        if (record.status == OperationStatus.FAILED) {
            item {
                CouiHistoryInfoLine(
                    title = stringResource(R.string.history_error),
                    value = listOfNotNull(record.errorType, record.errorSummary).joinToString(": ")
                        .ifBlank { stringResource(R.string.history_unknown) },
                    valueColor = COUITheme.colorScheme.error,
                )
            }
        }
        item {
            Spacer(
                modifier = Modifier
                    .padding(
                        bottom = 24.dp +
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                            WindowInsets.captionBar.asPaddingValues().calculateBottomPadding(),
                    ),
            )
        }
    }
}

@Composable
private fun CouiHistoryInfoLine(
    title: String,
    value: String,
    valueColor: Color = COUITheme.colorScheme.onSurface,
) {
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(value) {
                detectTapGestures(
                    onLongPress = {
                        coroutineScope.launch {
                            clipboard.setClipEntry(ClipData.newPlainText(title, value).toClipEntry())
                        }
                        context.toast(R.string.copied_format, value)
                    },
                )
            },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = COUITheme.textStyles.subtitle,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = value,
            style = COUITheme.textStyles.body1,
            color = valueColor,
        )
    }
}

@Composable
private fun couiVersionNameText(record: OperationHistoryModel): String = stringResource(
    R.string.history_version_pair,
    record.oldVersionName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.history_none),
    record.newVersionName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.history_none),
)

@Composable
private fun couiVersionCodeText(record: OperationHistoryModel): String = stringResource(
    R.string.history_version_pair,
    record.oldVersionCode?.toString() ?: stringResource(R.string.history_none),
    record.newVersionCode?.toString() ?: stringResource(R.string.history_none),
)

@Composable
private fun couiSourcePathText(record: OperationHistoryModel): String = record.sourcePaths.takeIf { it.isNotEmpty() }?.joinToString(separator = "\n")
    ?: stringResource(R.string.history_none)

@Composable
private fun CouiHistoryClearConfirmDialog(show: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    WindowDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.history_clear_confirm_title),
    ) {
        Column {
            Text(
                text = stringResource(R.string.history_clear_confirm_desc),
                color = COUITheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.size(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss,
                    text = stringResource(R.string.cancel),
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onConfirm,
                    text = stringResource(R.string.clear),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

@Composable
private fun CouiHistoryDisableConfirmDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onDisableAndKeep: () -> Unit,
    onDisableAndClear: () -> Unit,
) {
    WindowDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.history_disable_confirm_title),
    ) {
        Column {
            Text(
                text = stringResource(R.string.history_disable_confirm_desc),
                color = COUITheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.size(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDisableAndKeep,
                    text = stringResource(R.string.history_disable_and_keep),
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDisableAndClear,
                    text = stringResource(R.string.history_disable_and_clear),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}
