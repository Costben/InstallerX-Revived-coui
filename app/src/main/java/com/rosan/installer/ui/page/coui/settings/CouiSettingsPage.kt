// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.ui.icons.AppIcons
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.navigation.MainPagerState
import com.rosan.installer.ui.navigation.Route
import com.rosan.installer.ui.page.coui.settings.config.all.CouiAllPage
import com.rosan.installer.ui.page.coui.settings.history.CouiHistoryPage
import com.rosan.installer.ui.page.coui.settings.home.CouiHomePage
import com.rosan.installer.ui.page.coui.settings.preferred.CouiPreferredPage
import io.github.suqi8.coui.kmp.basic.BottomFloatingNavigationBar
import io.github.suqi8.coui.kmp.basic.BottomFloatingNavigationBarDefaults
import io.github.suqi8.coui.kmp.basic.BottomFloatingNavigationBarItem
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.NavigationRail
import io.github.suqi8.coui.kmp.basic.NavigationRailDisplayMode
import io.github.suqi8.coui.kmp.basic.NavigationRailItem
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.blur.LocalBlurEnabled
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.theme.COUITheme

@Immutable
data class CouiNavigationItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

/**
 * The compact bottom bar: four tabs in the capsule, with the "add profile" action melting out of the
 * capsule's end on the profiles tab.
 *
 * The melt-ball form is what keeps the capsule centred. An accessory slot keeps reserving its
 * footprint while it is collapsed, so with the action hidden the capsule would stay pushed towards
 * the start edge; the expansion view gives the width back as it retracts and the capsule slides to
 * the centre on its own.
 */
@Composable
private fun CouiFloatingBottomBar(
    mainPagerState: MainPagerState,
    navigationItems: List<CouiNavigationItem>,
) {
    val navigator = LocalNavigator.current
    val showAddAction = mainPagerState.selectedPage == 1

    Box(modifier = Modifier.fillMaxWidth()) {
        BottomFloatingNavigationBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = BottomFloatingNavigationBarDefaults.navigationBarPadding()),
            expanded = showAddAction,
            // The merged silhouette already carries the ball, so the slot draws the icon alone.
            expansion = {
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { navigator.push(Route.EditConfig(-1)) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = COUIIcons.Add,
                        contentDescription = stringResource(id = R.string.add),
                        modifier = Modifier.size(24.dp),
                        tint = COUITheme.colorScheme.onSurface,
                    )
                }
            },
        ) {
            navigationItems.forEachIndexed { index, item ->
                BottomFloatingNavigationBarItem(
                    selected = mainPagerState.selectedPage == index,
                    onClick = { mainPagerState.animateToPage(index) },
                    icon = item.icon,
                    selectedIcon = item.selectedIcon,
                    label = item.label,
                )
            }
        }
    }
}

@Composable
fun CouiSettingsCompactLayout(
    configCount: Int,
    mainPagerState: MainPagerState,
    navigationItems: List<CouiNavigationItem>,
    snackbarHostState: SnackbarHostState,
    useBlur: Boolean,
) {
    val surfaceColor = COUITheme.colorScheme.surface
    val pagerBackdrop = rememberLayerBackdrop {
        drawRect(surfaceColor)
        drawContent()
    }
    val activeBackdrop = pagerBackdrop.takeIf { useBlur }

    CompositionLocalProvider(LocalBlurEnabled provides useBlur) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = surfaceColor,
            edgeToEdge = true,
            bottomBar = {
                CompositionLocalProvider(LocalBackdrop provides activeBackdrop) {
                    CouiFloatingBottomBar(
                        mainPagerState = mainPagerState,
                        navigationItems = navigationItems,
                    )
                }
            },
            snackbarHost = { SnackbarHost(state = snackbarHostState) },
        ) { paddingValues ->
            CouiSettingsPagerContent(
                configCount = configCount,
                mainPagerState = mainPagerState,
                navigationItems = navigationItems,
                snackbarHostState = snackbarHostState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (useBlur) Modifier.layerBackdrop(pagerBackdrop) else Modifier),
                outerPadding = paddingValues,
                useBlur = useBlur,
            )
        }
    }
}

@Composable
fun CouiSettingsWideScreenLayout(
    configCount: Int,
    mainPagerState: MainPagerState,
    navigationItems: List<CouiNavigationItem>,
    snackbarHostState: SnackbarHostState,
    useBlur: Boolean,
) {
    val navigator = LocalNavigator.current
    val expandRail = couiShouldExpandNavigationRail()
    val contentWindowInsets = WindowInsets.systemBars.union(
        WindowInsets.displayCutout.exclude(
            WindowInsets.displayCutout.only(WindowInsetsSides.Start),
        ),
    )
    val startInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Start)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(COUITheme.colorScheme.surface),
    ) {
        NavigationRail(
            mode = if (expandRail) NavigationRailDisplayMode.IconAndText else NavigationRailDisplayMode.IconWithSelectedLabel,
        ) {
            navigationItems.forEachIndexed { index, item ->
                val selected = mainPagerState.selectedPage == index
                NavigationRailItem(
                    selected = selected,
                    onClick = { mainPagerState.animateToPage(index) },
                    icon = if (selected) item.selectedIcon else item.icon,
                    label = item.label,
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .consumeWindowInsets(startInsets),
        ) {
            CompositionLocalProvider(LocalBlurEnabled provides useBlur) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = COUITheme.colorScheme.surface,
                    contentWindowInsets = contentWindowInsets,
                    edgeToEdge = true,
                    snackbarHost = { SnackbarHost(state = snackbarHostState) },
                    floatingActionButton = {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = mainPagerState.selectedPage == 1,
                            enter = scaleIn(),
                            exit = scaleOut(),
                        ) {
                            FloatingActionButton(
                                modifier = Modifier.padding(end = 16.dp),
                                onClick = { navigator.push(Route.EditConfig(-1)) },
                            ) {
                                Icon(
                                    imageVector = AppIcons.Add,
                                    modifier = Modifier.size(28.dp),
                                    contentDescription = stringResource(id = R.string.add),
                                    tint = COUITheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    },
                ) { paddingValues ->
                    CouiSettingsPagerContent(
                        configCount = configCount,
                        mainPagerState = mainPagerState,
                        navigationItems = navigationItems,
                        snackbarHostState = snackbarHostState,
                        modifier = Modifier.fillMaxSize(),
                        outerPadding = paddingValues,
                        useBlur = useBlur,
                    )
                }
            }
        }
    }
}

@Composable
private fun couiShouldExpandNavigationRail(): Boolean {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    return with(density) {
        windowInfo.containerSize.width.toDp() >= 1200.dp
    }
}

@Composable
private fun CouiSettingsPagerContent(
    configCount: Int,
    mainPagerState: MainPagerState,
    navigationItems: List<CouiNavigationItem>,
    snackbarHostState: SnackbarHostState,
    outerPadding: PaddingValues,
    useBlur: Boolean,
    modifier: Modifier = Modifier,
) {
    HorizontalPager(
        state = mainPagerState.pagerState,
        userScrollEnabled = true,
        overscrollEffect = null,
        beyondViewportPageCount = 1,
        modifier = modifier,
    ) { page ->
        when (page) {
            0 -> CouiHomePage(
                useBlur = useBlur,
                title = navigationItems[page].label,
                configCount = configCount,
                outerPadding = outerPadding,
                snackbarHostState = snackbarHostState,
                onNavigateToProfiles = { mainPagerState.animateToPage(1) },
            )

            1 -> CouiAllPage(
                useBlur = useBlur,
                title = navigationItems[page].label,
                outerPadding = outerPadding,
                snackbarHostState = snackbarHostState,
            )

            2 -> CouiHistoryPage(
                useBlur = useBlur,
                title = navigationItems[page].label,
                outerPadding = outerPadding,
            )

            3 -> CouiPreferredPage(
                useBlur = useBlur,
                title = navigationItems[page].label,
                outerPadding = outerPadding,
                snackbarHostState = snackbarHostState,
            )
        }
    }
}
