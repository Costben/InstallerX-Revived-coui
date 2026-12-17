// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.basic.AppBarBlurOverlayDefaults
import io.github.suqi8.coui.kmp.basic.FabPosition
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.ScrollBehavior
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.ToastHost
import io.github.suqi8.coui.kmp.basic.ToastHostState
import io.github.suqi8.coui.kmp.basic.ToolbarPosition
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.TopAppBarSearchBar
import io.github.suqi8.coui.kmp.basic.TopAppBarSearchState
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.blur.LocalBlurEnabled
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * Shared COUI 17 page scaffold that wires edge-to-edge scrolling with a page-sampled
 * [rememberLayerBackdrop] so [TopAppBar] / [SmallTopAppBar] (`gradientGlass = true`),
 * [HighlightedIconButton], and floating bars sample scrolled content cleanly without feedback loops.
 */
@Composable
fun CouiScaffold(
    modifier: Modifier = Modifier,
    useBlur: Boolean = true,
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    snackbarHostState: SnackbarHostState? = null,
    toastHostState: ToastHostState? = null,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    floatingToolbar: @Composable () -> Unit = {},
    floatingToolbarPosition: ToolbarPosition = ToolbarPosition.BottomCenter,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    content: @Composable (PaddingValues) -> Unit,
) {
    val barBackdrop = rememberLayerBackdrop {
        drawRect(containerColor)
        drawContent()
    }
    val activeBackdrop = barBackdrop.takeIf { useBlur }

    CompositionLocalProvider(
        LocalBlurEnabled provides useBlur,
        LocalBackdrop provides activeBackdrop,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                topBar = {
                    CompositionLocalProvider(LocalBackdrop provides activeBackdrop) {
                        topBar()
                    }
                },
                bottomBar = {
                    CompositionLocalProvider(LocalBackdrop provides activeBackdrop) {
                        bottomBar()
                    }
                },
                floatingActionButton = {
                    CompositionLocalProvider(LocalBackdrop provides activeBackdrop) {
                        floatingActionButton()
                    }
                },
                floatingActionButtonPosition = floatingActionButtonPosition,
                floatingToolbar = {
                    CompositionLocalProvider(LocalBackdrop provides activeBackdrop) {
                        floatingToolbar()
                    }
                },
                floatingToolbarPosition = floatingToolbarPosition,
                snackbarHost = {
                    snackbarHostState?.let { SnackbarHost(state = it) }
                },
                containerColor = containerColor,
                contentWindowInsets = contentWindowInsets,
                edgeToEdge = true,
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (useBlur) Modifier.layerBackdrop(barBackdrop) else Modifier),
                ) {
                    content(innerPadding)
                }
            }
            toastHostState?.let { ToastHost(state = it) }
        }
    }
}

/**
 * ColorOS 17 collapsible large-title top bar for top-level / primary screens.
 */
@Composable
fun CouiLargeTopAppBar(
    title: String,
    scrollBehavior: ScrollBehavior? = null,
    useBlur: Boolean = true,
    subtitle: String = "",
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    searchState: TopAppBarSearchState? = null,
    bottomContent: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = title,
        subtitle = subtitle,
        color = COUITheme.colorScheme.surface,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        gradientGlass = useBlur,
        searchState = searchState,
        bottomContent = bottomContent,
    )
}

/**
 * ColorOS 17 small toolbar for secondary pages carrying a back button.
 */
@Composable
fun CouiSmallTopAppBar(
    title: String,
    scrollBehavior: ScrollBehavior? = null,
    useBlur: Boolean = true,
    subtitle: String = "",
    centerTitle: Boolean = false,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
) {
    SmallTopAppBar(
        title = title,
        subtitle = subtitle,
        color = COUITheme.colorScheme.surface,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        centerTitle = centerTitle,
        gradientGlass = useBlur,
        bottomContent = bottomContent,
    )
}

/**
 * ColorOS 17 collapsible large-title top bar with integrated search expansion capsule.
 */
@Composable
fun CouiSearchTopAppBar(
    title: String,
    query: String,
    onQueryChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    placeholder: String,
    cancelText: String,
    scrollBehavior: ScrollBehavior? = null,
    showSearchButton: Boolean = true,
    extraActions: (@Composable RowScope.() -> Unit)? = null,
) {
    TopAppBarSearchBar(
        query = query,
        onQueryChange = onQueryChange,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        title = title,
        largeTitle = title,
        placeholder = placeholder,
        cancelText = cancelText,
        onCancel = {
            onQueryChange("")
            onExpandedChange(false)
        },
        showSearchButton = showSearchButton,
        extraActions = extraActions,
        scrollBehavior = scrollBehavior,
    )
}
