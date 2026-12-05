// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.settings.preferred.about

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.BuildConfig
import com.rosan.installer.R
import com.rosan.installer.core.device.model.Level
import com.rosan.installer.core.env.AppConfig
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.navigation.Route
import com.rosan.installer.ui.page.coui.widgets.CouiBackButton
import com.rosan.installer.ui.page.coui.widgets.CouiCardDivider
import com.rosan.installer.ui.page.coui.widgets.CouiErrorDisplaySheet
import com.rosan.installer.ui.page.coui.widgets.CouiNavigationItemWidget
import com.rosan.installer.ui.page.coui.widgets.CouiScaffold
import com.rosan.installer.ui.page.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.page.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.page.coui.widgets.CouiUpdateDialog
import com.rosan.installer.ui.page.main.settings.preferred.about.AboutAction
import com.rosan.installer.ui.page.main.settings.preferred.about.AboutEvent
import com.rosan.installer.ui.page.main.settings.preferred.about.AboutViewModel
import com.rosan.installer.ui.page.main.widget.util.LogEventCollector
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.squircle.isSquircleEnabled
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.window.WindowDialog
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiAboutPage(
    useBlur: Boolean,
    viewModel: AboutViewModel = koinViewModel(),
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()

    val showUpdateDialog = remember { mutableStateOf(false) }
    val showLoadingDialog = remember { mutableStateOf(false) }
    val showUpdateErrorDialog = remember { mutableStateOf(false) }
    var updateErrorInfo by remember { mutableStateOf<AboutEvent.ShowInAppUpdateErrorDetail?>(null) }

    LogEventCollector(viewModel)

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is AboutEvent.ShowUpdateLoading -> showLoadingDialog.value = true

                is AboutEvent.HideUpdateLoading -> showLoadingDialog.value = false

                is AboutEvent.ShowInAppUpdateErrorDetail -> {
                    showLoadingDialog.value = false
                    updateErrorInfo = event
                    showUpdateErrorDialog.value = true
                }

                else -> {}
            }
        }
    }

    val level = when (AppConfig.LEVEL) {
        Level.STABLE -> stringResource(id = R.string.stable)
        Level.PREVIEW -> stringResource(id = R.string.preview)
        Level.UNSTABLE -> stringResource(id = R.string.unstable)
    }

    val versionInfoText = stringResource(
        id = R.string.app_version_info_format,
        level,
        AppConfig.VERSION_NAME,
        AppConfig.VERSION_CODE,
    )

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()
    val iconShape = SquircleShape(22.dp, squircleEnabled = isSquircleEnabled())

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(id = R.string.about),
                useBlur = useBlur,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    CouiBackButton(onClick = { navigator.pop() })
                },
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (uiState.appIcon != null) {
                        Image(
                            bitmap = uiState.appIcon!!,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(iconShape),
                            contentDescription = stringResource(id = R.string.app_name),
                        )
                    } else {
                        Spacer(modifier = Modifier.size(82.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(id = R.string.app_name),
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = COUITheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = versionInfoText,
                        style = COUITheme.textStyles.body2,
                        color = COUITheme.colorScheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.Center,
                    )
                    if (uiState.hasUpdate) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.update_available, uiState.remoteVersion),
                            style = COUITheme.textStyles.body2,
                            fontWeight = FontWeight.Medium,
                            color = COUITheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            item { SmallTitle(stringResource(R.string.about)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.get_source_code),
                        description = stringResource(R.string.get_source_code_detail),
                        cardListPosition = CardListPosition.Head,
                        onClick = { uriHandler.openUri("https://github.com/wxxsfxyzm/InstallerX-Revived") },
                    )
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.open_source_license),
                        description = stringResource(R.string.open_source_license_settings_description),
                        cardListPosition = CardListPosition.Middle,
                        onClick = { navigator.push(Route.OpenSourceLicense) },
                    )
                    CouiNavigationItemWidget(
                        title = stringResource(R.string.get_update),
                        description = stringResource(R.string.get_update_detail),
                        cardListPosition = if (uiState.hasUpdate) CardListPosition.Middle else CardListPosition.Tail,
                        onClick = { showUpdateDialog.value = true },
                    )
                    if (uiState.hasUpdate) {
                        CouiNavigationItemWidget(
                            title = stringResource(R.string.get_update_directly),
                            description = stringResource(R.string.get_update_directly_desc),
                            cardListPosition = CardListPosition.Tail,
                            onClick = { viewModel.dispatch(AboutAction.PerformUpdate) },
                        )
                    }
                }
            }

            if (AppConfig.isLogEnabled && context.packageName == BuildConfig.APPLICATION_ID) {
                item { SmallTitle(stringResource(R.string.debug)) }
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(R.string.save_logs),
                            description = stringResource(R.string.save_logs_desc),
                            checked = uiState.enableFileLogging,
                            cardListPosition = if (uiState.enableFileLogging) CardListPosition.Head else CardListPosition.Full,
                            onCheckedChange = { viewModel.dispatch(AboutAction.SetEnableFileLogging(it)) },
                        )
                        AnimatedVisibility(
                            visible = uiState.enableFileLogging,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            Column {
                                CouiCardDivider()
                                BasicComponent(
                                    title = stringResource(R.string.export_logs),
                                    summary = stringResource(R.string.export_logs_desc),
                                    cardListPosition = CardListPosition.Tail,
                                    onClick = { viewModel.dispatch(AboutAction.ShareLog) },
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }

    CouiUpdateDialog(
        showState = showUpdateDialog,
        onDismiss = { showUpdateDialog.value = false },
    )

    WindowDialog(show = showLoadingDialog.value) {
        BackHandler { /* Block Input */ }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InfiniteProgressIndicator()
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = stringResource(R.string.updating))
        }
    }

    updateErrorInfo?.let { sheetInfo ->
        CouiErrorDisplaySheet(
            title = sheetInfo.title,
            showState = showUpdateErrorDialog,
            exception = sheetInfo.exception,
            onDismissRequest = {
                showUpdateErrorDialog.value = false
                updateErrorInfo = null
            },
        )
    }
}
