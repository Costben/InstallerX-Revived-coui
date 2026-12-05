// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
@file:OptIn(ExperimentalCOUIApi::class)

package com.rosan.installer.ui.page.coui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.preferences.GithubUpdateChannel
import com.rosan.installer.domain.settings.model.preferences.RootMode
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.core.ExperimentalCOUIApi
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.Check
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.layout.AlertDialogButton
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogButtonBarDefaults
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalDismissState
import io.github.suqi8.coui.kmp.window.WindowAlertDialog
import io.github.suqi8.coui.kmp.window.WindowBottomSheet
import io.github.suqi8.coui.kmp.window.WindowDialog

@Composable
fun CouiUnsavedChangesDialog(
    showState: MutableState<Boolean>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    errorMessages: List<String>,
) {
    val hasSpecificErrors = errorMessages.isNotEmpty()

    WindowAlertDialog(
        show = showState.value,
        onConfirm = onConfirm,
        onCancel = onDismiss,
        title = stringResource(
            if (hasSpecificErrors) R.string.config_dialog_title_invalid else R.string.config_dialog_title_unsaved_changes,
        ),
        summary = if (hasSpecificErrors) {
            errorMessages.joinToString("\n")
        } else {
            stringResource(R.string.config_dialog_message_unsaved_changes)
        },
        cancelText = stringResource(R.string.back),
        confirmText = stringResource(R.string.discard),
        recommendedButton = AlertDialogButton.Positive,
    )
}

@Composable
fun CouiUpdateDialog(showState: MutableState<Boolean>, onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.get_update),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Card(
                modifier = Modifier.padding(
                    start = DialogDefaults.insideMargin.width,
                    end = DialogDefaults.insideMargin.width,
                    bottom = 12.dp,
                ),
                colors = CardDefaults.defaultColors(
                    color = COUITheme.colorScheme.secondaryContainer,
                    contentColor = COUITheme.colorScheme.onSurface,
                ),
            ) {
                BasicComponent(
                    title = "GitHub",
                    cardListPosition = CardListPosition.Head,
                    onClick = {
                        uriHandler.openUri("https://github.com/wxxsfxyzm/InstallerX-Revived/releases")
                        onDismiss()
                    },
                    endActions = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_link_icon),
                            contentDescription = null,
                        )
                    },
                )
                BasicComponent(
                    title = "Telegram",
                    cardListPosition = CardListPosition.Tail,
                    onClick = {
                        uriHandler.openUri("https://t.me/installerx_revived")
                        onDismiss()
                    },
                    endActions = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_link_icon),
                            contentDescription = null,
                        )
                    },
                )
            }

            DialogButtonBar(
                negative = null,
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
            )
        }
    }
}

@Composable
fun CouiUninstallConfirmationDialog(
    showState: MutableState<Boolean>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    keepData: Boolean,
) {
    val message = if (keepData) {
        stringResource(R.string.suggestion_uninstall_alert_dialog_confirm_uninstall_keep_data_message)
    } else {
        stringResource(R.string.suggestion_uninstall_alert_dialog_confirm_uninstall_no_data_message)
    }

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.suggestion_uninstall_alert_dialog_confirm_action),
        summary = message,
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(R.string.cancel),
                onClick = onDismiss,
            ),
            positive = DialogButtonBarAction(
                text = stringResource(R.string.confirm),
                onClick = onConfirm,
                recommended = true,
            ),
            recommendColors = DialogButtonBarDefaults.dangerButtonColors(),
        )
    }
}

@Composable
fun CouiErrorDisplaySheet(
    showState: MutableState<Boolean>,
    exception: Throwable,
    onDismissRequest: () -> Unit,
    onDismissFinished: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    title: String,
) {
    WindowBottomSheet(
        show = showState.value,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        title = title,
        backgroundColor = couiSheetBackgroundColor(),
        showDragHandle = true,
        startAction = {
            val dismissState = LocalDismissState.current
            CouiBackButton(
                icon = COUIIcons.Close,
                contentDescription = stringResource(R.string.close),
                onClick = { dismissState?.invoke() ?: onDismissRequest() },
            )
        },
    ) {
        val dismissState = LocalDismissState.current
        val dismissSheet = { dismissState?.invoke() ?: onDismissRequest() }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CouiErrorTextBlock(
                error = exception,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            )

            DialogButtonBar(
                modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
                negative = if (onRetry != null) {
                    DialogButtonBarAction(
                        text = stringResource(R.string.cancel),
                        onClick = dismissSheet,
                    )
                } else {
                    null
                },
                positive = DialogButtonBarAction(
                    text = stringResource(if (onRetry != null) R.string.retry else R.string.close),
                    onClick = onRetry ?: dismissSheet,
                    recommended = true,
                ),
            )
        }
    }
}

@Composable
fun CouiRootImplementationDialog(
    showState: MutableState<Boolean>,
    onDismiss: () -> Unit,
    onConfirm: (RootMode) -> Unit,
) {
    val rootModes = remember {
        listOf(
            RootMode.Magisk,
            RootMode.KernelSU,
            RootMode.APatch,
        )
    }
    val implementationNames = remember {
        mapOf(
            RootMode.Magisk to "Magisk",
            RootMode.KernelSU to "KernelSU",
            RootMode.APatch to "APatch",
        )
    }

    var selectedImpl by remember { mutableStateOf(rootModes.first()) }

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.lab_module_select_root_impl),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                rootModes.forEach { impl ->
                    CouiSelectableRow(
                        text = implementationNames[impl] ?: impl.name,
                        isSelected = selectedImpl == impl,
                        onClick = { selectedImpl = impl },
                    )
                }
            }

            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    onClick = {
                        onConfirm(selectedImpl)
                        onDismiss()
                    },
                    recommended = true,
                ),
            )
        }
    }
}

@Composable
private fun CouiSelectableRow(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = DialogDefaults.insideMargin.width,
                vertical = 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = text,
            style = COUITheme.textStyles.body1,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            color = if (isSelected) COUITheme.colorScheme.primary else COUITheme.colorScheme.onBackground,
        )

        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = COUIIcons.Basic.Check,
            contentDescription = if (isSelected) "Selected" else null,
            tint = if (isSelected) COUITheme.colorScheme.primary else Color.Transparent,
        )
    }
}

@Composable
fun CouiUninstallPackageDialog(
    showState: MutableState<Boolean>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var packageName by remember { mutableStateOf("") }
    val isConfirmEnabled = packageName.isNotBlank()

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.uninstall_enter_package_name),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = packageName,
                onValueChange = { packageName = it },
                modifier = Modifier.padding(horizontal = DialogDefaults.insideMargin.width),
                backgroundMode = TextFieldMode.Line,
                label = stringResource(R.string.config_package_name),
                useLabelAsPlaceholder = true,
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(18.dp))

            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    enabled = isConfirmEnabled,
                    onClick = {
                        onConfirm(packageName)
                        packageName = ""
                    },
                    recommended = true,
                ),
            )
        }
    }
}

@Composable
fun CouiGithubUpdateChannelSelectionDialog(
    showState: MutableState<Boolean>,
    currentSelection: GithubUpdateChannel,
    onDismiss: () -> Unit,
    onConfirm: (GithubUpdateChannel) -> Unit,
) {
    val channels = remember {
        listOf(
            GithubUpdateChannel.OFFICIAL,
            GithubUpdateChannel.PROXY_7ED,
            GithubUpdateChannel.CUSTOM,
        )
    }

    val channelNames = remember {
        mapOf(
            GithubUpdateChannel.OFFICIAL to R.string.lab_update_github_proxy_official,
            GithubUpdateChannel.PROXY_7ED to R.string.lab_update_github_proxy_7ed,
            GithubUpdateChannel.CUSTOM to R.string.lab_update_github_proxy_custom,
        )
    }

    var selectedChannel by remember { mutableStateOf(currentSelection) }

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.lab_update_github_proxy),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                channels.forEach { channel ->
                    CouiSelectableRow(
                        text = stringResource(channelNames[channel]!!),
                        isSelected = selectedChannel == channel,
                        onClick = { selectedChannel = channel },
                    )
                }
            }

            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    onClick = {
                        onConfirm(selectedChannel)
                        onDismiss()
                    },
                    recommended = true,
                ),
            )
        }
    }
}

@Composable
fun CouiCustomGithubProxyUrlDialog(
    showState: MutableState<Boolean>,
    initialUrl: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var url by remember { mutableStateOf(initialUrl) }
    val isConfirmEnabled = url.isNotBlank()

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.lab_update_github_proxy_custom),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = url,
                onValueChange = { url = it },
                modifier = Modifier.padding(horizontal = DialogDefaults.insideMargin.width),
                backgroundMode = TextFieldMode.Line,
                label = "GHProxy URL",
                useLabelAsPlaceholder = true,
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(18.dp))

            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    enabled = isConfirmEnabled,
                    onClick = {
                        onConfirm(url)
                        onDismiss()
                    },
                    recommended = true,
                ),
            )
        }
    }
}

@Composable
fun CouiCustomAuthorizerDialog(
    showState: MutableState<Boolean>,
    initialAuthorizer: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var authorizer by remember(initialAuthorizer) { mutableStateOf(initialAuthorizer) }

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.config_authorizer_customize),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = authorizer,
                onValueChange = { authorizer = it },
                modifier = Modifier.padding(horizontal = DialogDefaults.insideMargin.width),
                backgroundMode = TextFieldMode.Line,
                label = stringResource(R.string.config_authorizer_customize),
                useLabelAsPlaceholder = true,
                singleLine = false,
                maxLines = 4,
            )

            Spacer(modifier = Modifier.height(18.dp))

            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
                positive = DialogButtonBarAction(
                    text = stringResource(R.string.confirm),
                    enabled = authorizer.isNotBlank(),
                    onClick = {
                        onConfirm(authorizer)
                        onDismiss()
                    },
                    recommended = true,
                ),
            )
        }
    }
}
