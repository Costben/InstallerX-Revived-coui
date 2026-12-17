// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.home.installer

import android.annotation.SuppressLint
import android.os.SystemClock
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.config.Authorizer
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiBlockingLoadingDialog
import com.rosan.installer.ui.family.coui.widgets.CouiErrorDisplaySheet
import com.rosan.installer.ui.family.coui.widgets.CouiScaffold
import com.rosan.installer.ui.family.coui.widgets.CouiSettingsTipCard
import com.rosan.installer.ui.family.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.feature.settings.home.HomePageViewAction
import com.rosan.installer.ui.feature.settings.home.HomePageViewEvent
import com.rosan.installer.ui.feature.settings.home.HomePageViewModel
import com.rosan.installer.ui.feature.settings.home.delayDefaultInstallerProgressIfNeeded
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.BasicComponentColors
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.theme.COUITheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiDefaultInstallerPage(useBlur: Boolean, viewModel: HomePageViewModel = koinViewModel()) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    var errorSheetInfo by remember {
        mutableStateOf<HomePageViewEvent.ShowDefaultInstallerErrorDetail?>(null)
    }
    val showErrorSheet = remember { mutableStateOf(false) }
    var showDefaultInstallerProgress by remember { mutableStateOf(false) }
    var defaultInstallerProgressStartedAt by remember { mutableLongStateOf(0L) }
    var defaultInstallerProgressTextResId by remember {
        mutableIntStateOf(R.string.locking_default_installer)
    }

    fun dispatchSetDefaultInstaller(lock: Boolean) {
        defaultInstallerProgressStartedAt = SystemClock.elapsedRealtime()
        defaultInstallerProgressTextResId =
            if (lock) R.string.locking_default_installer else R.string.unlocking_default_installer
        showDefaultInstallerProgress = true
        viewModel.dispatch(HomePageViewAction.SetDefaultInstaller(lock))
    }

    suspend fun dismissDefaultInstallerProgress() {
        if (showDefaultInstallerProgress) {
            delayDefaultInstallerProgressIfNeeded(defaultInstallerProgressStartedAt)
            showDefaultInstallerProgress = false
        }
    }

    @SuppressLint("LocalContextGetResourceValueCall")
    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is HomePageViewEvent.ShowDefaultInstallerResult -> {
                    dismissDefaultInstallerProgress()
                    Toast.makeText(context, context.getString(event.messageResId), Toast.LENGTH_SHORT).show()
                }

                is HomePageViewEvent.ShowDefaultInstallerErrorDetail -> {
                    dismissDefaultInstallerProgress()
                    errorSheetInfo = event
                    showErrorSheet.value = true
                }
            }
        }
    }

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.default_installer),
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
            item {
                val tip = when {
                    uiState.isSystemApp -> stringResource(R.string.config_authorizer_none_system_app_tips)
                    uiState.globalAuthorizer == Authorizer.None -> stringResource(R.string.config_authorizer_none_tips)
                    else -> stringResource(R.string.working_status_default_installer_tip)
                }
                CouiSettingsTipCard(text = tip)
            }

            item { SmallTitle(stringResource(R.string.basic)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    val defaultInstallerActionsEnabled =
                        uiState.globalAuthorizer != Authorizer.None && !uiState.userSetLSPosedActive
                    CouiDefaultInstallerItem(
                        lock = true,
                        enabled = defaultInstallerActionsEnabled,
                        cardListPosition = CardListPosition.Head,
                    ) { dispatchSetDefaultInstaller(true) }
                    CouiDefaultInstallerItem(
                        lock = false,
                        enabled = defaultInstallerActionsEnabled,
                        cardListPosition = CardListPosition.Tail,
                    ) { dispatchSetDefaultInstaller(false) }
                }
            }

            if (!uiState.isSystemApp) {
                item { SmallTitle(stringResource(R.string.advanced)) }
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(R.string.setting_lsposed_module_title),
                            description = stringResource(R.string.setting_lsposed_module_desc),
                            checked = uiState.userSetLSPosedActive,
                            cardListPosition = CardListPosition.Full,
                            onCheckedChange = { viewModel.dispatch(HomePageViewAction.ChangeUserSetLSPosedActive(it)) },
                        )
                    }
                }

                item { SmallTitle(stringResource(R.string.home_label_lsp_link)) }
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                    ) {
                        BasicComponent(
                            title = stringResource(R.string.home_lsp_inxlocker_title),
                            titleColor = BasicComponentColors(
                                color = COUITheme.colorScheme.primary,
                                disabledColor = COUITheme.colorScheme.disabledOnSecondaryVariant,
                            ),
                            cardListPosition = CardListPosition.Full,
                            onClick = { uriHandler.openUri("https://github.com/Chimioo/InxLocker") },
                        )
                    }
                }
            }

            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }

    errorSheetInfo?.let { info ->
        CouiErrorDisplaySheet(
            showState = showErrorSheet,
            exception = info.exception,
            onDismissRequest = { showErrorSheet.value = false },
            onDismissFinished = { errorSheetInfo = null },
            onRetry = {
                showErrorSheet.value = false
                val action = info.retryAction
                if (action is HomePageViewAction.SetDefaultInstaller) {
                    dispatchSetDefaultInstaller(action.lock)
                } else {
                    viewModel.dispatch(action)
                }
            },
            title = stringResource(info.titleResId),
        )
    }

    CouiBlockingLoadingDialog(
        visible = showDefaultInstallerProgress,
        text = stringResource(defaultInstallerProgressTextResId),
    )
}

@Composable
private fun CouiDefaultInstallerItem(
    lock: Boolean,
    enabled: Boolean,
    cardListPosition: CardListPosition = CardListPosition.None,
    onClick: () -> Unit,
) {
    BasicComponent(
        title = stringResource(
            if (lock) R.string.lock_default_installer else R.string.unlock_default_installer,
        ),
        summary = stringResource(
            if (lock) R.string.lock_default_installer_desc else R.string.unlock_default_installer_desc,
        ),
        enabled = enabled,
        cardListPosition = cardListPosition,
        onClick = onClick,
    )
}
