// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.preferences.ThemeState
import com.rosan.installer.domain.settings.repository.ConfigRepository
import com.rosan.installer.ui.family.coui.icons.CouiNavIcons
import com.rosan.installer.ui.family.coui.settings.CouiNavigationItem
import com.rosan.installer.ui.family.coui.settings.CouiSettingsCompactLayout
import com.rosan.installer.ui.family.coui.settings.CouiSettingsWideScreenLayout
import com.rosan.installer.ui.feature.settings.SettingsSharedViewModel
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.navigation.MainScreenBackHandler
import com.rosan.installer.ui.navigation.rememberMainPagerState
import com.rosan.installer.ui.theme.LocalWindowLayoutInfo
import com.rosan.installer.ui.theme.WindowLayoutType
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import kotlinx.coroutines.flow.map
import org.koin.compose.koinInject

@Composable
fun CouiMainPageWrapper(uiState: ThemeState, sharedViewModel: SettingsSharedViewModel) {
    val layoutInfo = LocalWindowLayoutInfo.current
    val sharedState by sharedViewModel.state.collectAsStateWithLifecycle()
    val useBlur = uiState.useBlur

    val configRepo = koinInject<ConfigRepository>()
    val configCountFlow = remember { configRepo.flowAll().map { it.size } }
    val configCount by configCountFlow.collectAsStateWithLifecycle(initialValue = 0)
    val homeLabel = stringResource(R.string.home)
    val configLabel = stringResource(R.string.config)
    val historyLabel = stringResource(R.string.history)
    val preferredLabel = stringResource(R.string.preferred)

    val navigationItems = remember(homeLabel, configLabel, historyLabel, preferredLabel) {
        listOf(
            CouiNavigationItem(
                label = homeLabel,
                icon = CouiNavIcons.HomeUnselected,
                selectedIcon = CouiNavIcons.HomeSelected,
            ),
            CouiNavigationItem(
                label = configLabel,
                icon = CouiNavIcons.ConfigUnselected,
                selectedIcon = CouiNavIcons.ConfigSelected,
            ),
            CouiNavigationItem(
                label = historyLabel,
                icon = CouiNavIcons.HistoryUnselected,
                selectedIcon = CouiNavIcons.HistorySelected,
            ),
            CouiNavigationItem(
                label = preferredLabel,
                icon = CouiNavIcons.SettingsUnselected,
                selectedIcon = CouiNavIcons.SettingsSelected,
            ),
        )
    }

    val pagerState = rememberPagerState(
        initialPage = sharedState.lastMainPageIndex,
        pageCount = { navigationItems.size },
    )
    val mainPagerState = rememberMainPagerState(pagerState)
    val currentPage = mainPagerState.pagerState.currentPage
    val settledPage = mainPagerState.pagerState.settledPage
    LaunchedEffect(currentPage) {
        mainPagerState.syncPage()
    }
    LaunchedEffect(settledPage) {
        if (sharedState.lastMainPageIndex != settledPage) {
            sharedViewModel.updateLastMainPageIndex(settledPage)
        }
    }
    MainScreenBackHandler(
        mainPagerState = mainPagerState,
        navController = LocalNavigator.current,
    )

    val snackbarHostState = remember { SnackbarHostState() }

    if (layoutInfo.type == WindowLayoutType.EXPANDED || layoutInfo.showNavigationRail) {
        CouiSettingsWideScreenLayout(
            configCount = configCount,
            mainPagerState = mainPagerState,
            navigationItems = navigationItems,
            snackbarHostState = snackbarHostState,
            useBlur = useBlur,
        )
    } else {
        CouiSettingsCompactLayout(
            configCount = configCount,
            mainPagerState = mainPagerState,
            navigationItems = navigationItems,
            snackbarHostState = snackbarHostState,
            useBlur = useBlur,
        )
    }
}
