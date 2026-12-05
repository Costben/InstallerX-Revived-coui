// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.preferences.GithubUpdateChannel
import com.rosan.installer.domain.settings.model.preferences.RootMode
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.blur.LocalBlurEnabled
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.Check
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalDismissState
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
    val dialogTitle = if (hasSpecificErrors) {
        stringResource(R.string.config_dialog_title_invalid)
    } else {
        stringResource(R.string.config_dialog_title_unsaved_changes)
    }

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = dialogTitle,
    ) {
        Column {
            if (hasSpecificErrors) {
                Column {
                    errorMessages.forEach { message ->
                        Text(
                            text = message,
                            color = COUITheme.colorScheme.onSurface,
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.config_dialog_message_unsaved_changes),
                    color = COUITheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss,
                    text = stringResource(R.string.back),
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onConfirm,
                    text = stringResource(R.string.discard),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

@Composable
fun CouiUpdateDialog(showState: MutableState<Boolean>, onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.get_update),
    ) {
        Column {
            Card(
                modifier = Modifier.padding(bottom = 12.dp),
                colors = CardDefaults.defaultColors(
                    color = COUITheme.colorScheme.secondaryContainer,
                    contentColor = COUITheme.colorScheme.onSurface,
                ),
            ) {
                BasicComponent(
                    title = "GitHub",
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
            TextButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onDismiss,
                text = stringResource(R.string.cancel),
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
    WindowDialog(
        show = showState.value,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.suggestion_uninstall_alert_dialog_confirm_action),
    ) {
        Column {
            val message = if (keepData) {
                stringResource(R.string.suggestion_uninstall_alert_dialog_confirm_uninstall_keep_data_message)
            } else {
                stringResource(R.string.suggestion_uninstall_alert_dialog_confirm_uninstall_no_data_message)
            }

            Text(
                text = message,
                color = COUITheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(24.dp))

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
                    text = stringResource(R.string.confirm),
                    colors = ButtonDefaults.textButtonColors(
                        color = COUITheme.colorScheme.errorContainer,
                        textColor = COUITheme.colorScheme.error,
                    ),
                )
            }
        }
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
    CompositionLocalProvider(LocalBlurEnabled provides false) {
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
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (onRetry != null) {
                        TextButton(
                            text = stringResource(R.string.cancel),
                            onClick = dismissSheet,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            text = stringResource(R.string.retry),
                            onClick = onRetry,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                        )
                    } else {
                        TextButton(
                            text = stringResource(R.string.close),
                            onClick = dismissSheet,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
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
        insideMargin = DpSize(0.dp, 24.dp),
    ) {
        Column {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                rootModes.forEach { impl ->
                    CouiSelectableRow(
                        text = implementationNames[impl] ?: impl.name,
                        isSelected = selectedImpl == impl,
                        onClick = { selectedImpl = impl },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss,
                    text = stringResource(R.string.cancel),
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onConfirm(selectedImpl)
                        onDismiss()
                    },
                    text = stringResource(R.string.confirm),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

@Composable
private fun CouiSelectableRow(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) COUITheme.colorScheme.tertiaryContainer else Color.Transparent
    val contentColor = if (isSelected) COUITheme.colorScheme.onTertiaryContainer else COUITheme.colorScheme.onSurface
    val indicatorColor = if (isSelected) COUITheme.colorScheme.primary else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(backgroundColor)
            .padding(horizontal = 28.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = text,
            color = contentColor,
        )

        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = COUIIcons.Basic.Check,
            contentDescription = if (isSelected) "Selected" else null,
            tint = indicatorColor,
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
        Column {
            Spacer(modifier = Modifier.height(8.dp))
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
                    onClick = {
                        onConfirm(packageName)
                        packageName = ""
                    },
                    enabled = isConfirmEnabled,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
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
        insideMargin = DpSize(0.dp, 24.dp),
    ) {
        Column {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                channels.forEach { channel ->
                    CouiSelectableRow(
                        text = stringResource(channelNames[channel]!!),
                        isSelected = selectedChannel == channel,
                        onClick = { selectedChannel = channel },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss,
                    text = stringResource(R.string.cancel),
                )
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onConfirm(selectedChannel)
                        onDismiss()
                    },
                    text = stringResource(R.string.confirm),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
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
        Column {
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = url,
                onValueChange = { url = it },
                backgroundMode = TextFieldMode.Line,
                label = "GHProxy URL",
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
                    onClick = {
                        onConfirm(url)
                        onDismiss()
                    },
                    enabled = isConfirmEnabled,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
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
        Column {
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = authorizer,
                onValueChange = { authorizer = it },
                backgroundMode = TextFieldMode.Line,
                label = stringResource(R.string.config_authorizer_customize),
                useLabelAsPlaceholder = true,
                singleLine = false,
                maxLines = 4,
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
                        onConfirm(authorizer)
                        onDismiss()
                    },
                    enabled = authorizer.isNotBlank(),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}
