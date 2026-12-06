// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.settings.home

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.core.env.DeviceConfig
import com.rosan.installer.domain.settings.model.config.Authorizer
import com.rosan.installer.domain.settings.model.preferences.RootMode
import com.rosan.installer.ui.icons.AppIcons
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.navigation.Route
import com.rosan.installer.ui.page.coui.widgets.CouiLargeTopAppBar
import com.rosan.installer.ui.page.coui.widgets.CouiScaffold
import com.rosan.installer.ui.page.main.settings.home.HomePageViewAction
import com.rosan.installer.ui.page.main.settings.home.HomePageViewEvent
import com.rosan.installer.ui.page.main.settings.home.HomePageViewModel
import com.rosan.installer.ui.page.main.settings.home.HomePageViewState
import com.rosan.installer.ui.page.main.widget.util.OnLifecycleEvent
import com.rosan.installer.ui.theme.InstallerTheme
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Link
import io.github.suqi8.coui.kmp.theme.COUITheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiHomePage(
    useBlur: Boolean,
    viewModel: HomePageViewModel = koinViewModel(),
    title: String,
    configCount: Int = 0,
    outerPadding: PaddingValues,
    snackbarHostState: SnackbarHostState,
    onNavigateToProfiles: () -> Unit = {},
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scrollBehavior = COUIScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current

    OnLifecycleEvent(event = Lifecycle.Event.ON_RESUME) {
        viewModel.dispatch(HomePageViewAction.RefreshActivateStatus)
    }

    @SuppressLint("LocalContextGetResourceValueCall")
    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is HomePageViewEvent.ShowDefaultInstallerResult -> {
                    snackbarHostState.showSnackbar(context.getString(event.messageResId))
                }

                is HomePageViewEvent.ShowDefaultInstallerErrorDetail -> {
                    snackbarHostState.showSnackbar(context.getString(event.titleResId))
                }
            }
        }
    }

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiLargeTopAppBar(
                title = title,
                scrollBehavior = scrollBehavior,
                useBlur = useBlur,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = outerPadding.calculateBottomPadding() + 16.dp,
            ),
        ) {
            item {
                CouiStatusGrid(
                    uiState = uiState,
                    configCount = configCount,
                    onInstallerClick = { navigator.push(Route.DefaultInstaller) },
                    onAuthorizersClick = { navigator.push(Route.Priv) },
                    onProfilesClick = onNavigateToProfiles,
                )
            }

            item {
                Card(
                    modifier = Modifier.padding(vertical = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    BasicComponent(
                        title = stringResource(R.string.home_device_info_model),
                        summary = uiState.deviceName,
                        cardListPosition = CardListPosition.Head,
                    )
                    BasicComponent(
                        title = stringResource(R.string.home_device_info_system),
                        summary = DeviceConfig.systemVersion,
                        cardListPosition = CardListPosition.Middle,
                    )
                    val isCustomizeAuthorizer = uiState.globalAuthorizer == Authorizer.Customize
                    val authorizerText = when {
                        isCustomizeAuthorizer ->
                            uiState.customizeAuthorizer
                                .takeIf { it.isNotBlank() }
                                ?.let { stringResource(R.string.config_authorizer_command_desc, it) }
                                ?: stringResource(R.string.config_authorizer_customize)

                        uiState.isSystemApp -> stringResource(R.string.working_status_system_installer)

                        uiState.globalAuthorizer == Authorizer.Shizuku -> {
                            stringResource(R.string.config_authorizer_shizuku) + " " + when {
                                uiState.shizukuAuthorized -> "(${uiState.shizukuMode.desc})"
                                uiState.shizukuAvailable -> "(${stringResource(R.string.shizuku_not_authorized)})"
                                else -> "(${stringResource(R.string.shizuku_not_available)})"
                            }
                        }

                        uiState.globalAuthorizer == Authorizer.Root -> {
                            stringResource(R.string.config_authorizer_root) + " " + if (uiState.rootMode != RootMode.None) {
                                "(${uiState.rootMode.name})"
                            } else {
                                "(${stringResource(R.string.unavailable)})"
                            }
                        }

                        uiState.globalAuthorizer == Authorizer.Dhizuku -> {
                            stringResource(R.string.config_authorizer_dhizuku) + " " + when {
                                uiState.dhizukuAuthorized -> "(${stringResource(R.string.activate)})"
                                uiState.dhizukuAvailable -> "(${stringResource(R.string.dhizuku_not_authorized)})"
                                else -> "(${stringResource(R.string.dhizuku_not_available)})"
                            }
                        }

                        else -> stringResource(uiState.globalAuthorizer.displayNameRes)
                    }
                    BasicComponent(
                        title = stringResource(R.string.home_device_info_active_authorizer),
                        summary = authorizerText,
                        cardListPosition = CardListPosition.Middle,
                    )
                    BasicComponent(
                        title = stringResource(R.string.home_device_info_default_installer),
                        summary = uiState.defaultInstaller,
                        cardListPosition = CardListPosition.Tail,
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    BasicComponent(
                        title = stringResource(R.string.home_learn_more_installerx_title),
                        summary = stringResource(R.string.home_learn_more_installerx_desc),
                        cardListPosition = CardListPosition.Full,
                        endActions = {
                            Icon(
                                imageVector = COUIIcons.Link,
                                contentDescription = null,
                                tint = COUITheme.colorScheme.onSurfaceVariantActions,
                            )
                        },
                        onClick = { uriHandler.openUri("https://wxxsfxyzm.github.io/InstallerX-Revived-Website/") },
                    )
                }
            }

            item { Spacer(modifier = Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun CouiStatusGrid(
    uiState: HomePageViewState,
    configCount: Int,
    onInstallerClick: () -> Unit,
    onAuthorizersClick: () -> Unit,
    onProfilesClick: () -> Unit,
) {
    val isActive = uiState.isDefaultInstaller || uiState.isSystemApp
    val isSystemInstallerActive = uiState.isSystemApp && uiState.globalAuthorizer == Authorizer.None
    val useMonet = InstallerTheme.useCouiMonet
    val isDark = InstallerTheme.isDark

    val containerColor = if (isActive) {
        when {
            useMonet -> COUITheme.colorScheme.secondaryContainer
            isDark -> Color(0xFF1A3825)
            else -> Color(0xFFDFFAE4)
        }
    } else {
        when {
            useMonet -> COUITheme.colorScheme.errorContainer
            isDark -> Color(0xFF381A1A)
            else -> Color(0xFFFAEEEE)
        }
    }

    val textContentColor = if (isActive) {
        if (useMonet) COUITheme.colorScheme.onSecondaryContainer else COUITheme.colorScheme.onSurface
    } else {
        if (useMonet) COUITheme.colorScheme.onErrorContainer else COUITheme.colorScheme.onSurface
    }
    val descTextColor = textContentColor.copy(alpha = 0.78f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = CardDefaults.defaultColors(color = containerColor),
            onClick = onInstallerClick,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(48.dp, 36.dp),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Icon(
                        modifier = Modifier.size(164.dp),
                        imageVector = if (isActive) AppIcons.Active else Icons.Rounded.ErrorOutline,
                        tint = if (isActive) {
                            COUITheme.colorScheme.primary.copy(alpha = 0.75f)
                        } else {
                            COUITheme.colorScheme.error.copy(alpha = 0.75f)
                        },
                        contentDescription = null,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 18.dp),
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(
                            when {
                                uiState.isSystemApp -> R.string.working_status_system_installer
                                uiState.isDefaultInstaller -> R.string.working_status_default_installer
                                else -> R.string.working_status_not_default_installer
                            },
                        ),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textContentColor,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(
                            if (uiState.isSystemApp) {
                                R.string.working_status_system_installer_desc
                            } else if (uiState.isDefaultInstaller) {
                                R.string.working_status_default_installer_desc
                            } else {
                                R.string.working_status_not_default_installer_click_details
                            },
                        ),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = descTextColor,
                    )

                    Spacer(Modifier.height(34.dp))

                    if (!isSystemInstallerActive) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(uiState.globalAuthorizer.displayNameRes),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = descTextColor,
                        )
                    } else {
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CouiStatCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                title = stringResource(R.string.home_stat_authorizers),
                value = uiState.availableAuthorizerCount.toString(),
                onClick = onAuthorizersClick,
            )
            CouiStatCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                title = stringResource(R.string.home_stat_profiles),
                value = configCount.toString(),
                onClick = onProfilesClick,
            )
        }
    }
}

@Composable
private fun CouiStatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier,
        cornerRadius = CardDefaults.GroupCornerRadius,
        weight = CardDefaults.GroupWeight,
        insideMargin = PaddingValues(16.dp),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = COUITheme.colorScheme.onSurface,
            )
        }
    }
}
