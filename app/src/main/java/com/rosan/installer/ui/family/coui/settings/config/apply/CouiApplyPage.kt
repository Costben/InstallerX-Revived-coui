// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.config.apply

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.ui.core.icons.AppIcons
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiDropdown
import com.rosan.installer.ui.family.coui.widgets.CouiScaffold
import com.rosan.installer.ui.family.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.family.coui.widgets.CouiToolbarActionButton
import com.rosan.installer.ui.feature.settings.config.apply.ApplyViewAction
import com.rosan.installer.ui.feature.settings.config.apply.ApplyViewApp
import com.rosan.installer.ui.feature.settings.config.apply.ApplyViewModel
import com.rosan.installer.ui.feature.settings.config.apply.ApplyViewState
import com.rosan.installer.ui.feature.settings.config.apply.ViewContent
import com.rosan.installer.ui.feature.settings.config.apply.rememberApplyAppIcon
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.InputField
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.ListPopupDefaults
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.PullToRefresh
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.More
import io.github.suqi8.coui.kmp.icon.line.ArrowUp
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.squircle.isSquircleEnabled
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.window.WindowListPopup
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CouiApplyPage(id: Long, useBlur: Boolean, viewModel: ApplyViewModel = koinViewModel { parametersOf(id) }) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    val scrollBehavior = COUIScrollBehavior()

    val showFloating by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0
        }
    }

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.config_scope),
                useBlur = useBlur,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    CouiBackButton(
                        icon = COUIIcons.Close,
                        contentDescription = stringResource(R.string.close),
                        onClick = { navigator.pop() },
                    )
                },
                actions = { CouiApplyTopAppBarActions(viewModel = viewModel, uiState = uiState) },
                bottomContent = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) { detectTapGestures(onTap = {}) },
                    ) {
                        InputField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 16.dp + horizontalSafeInsets.calculateStartPadding(layoutDirection),
                                    end = 16.dp + horizontalSafeInsets.calculateEndPadding(layoutDirection),
                                    bottom = 6.dp,
                                ),
                            query = uiState.search,
                            onQueryChange = { viewModel.dispatch(ApplyViewAction.Search(it)) },
                            label = stringResource(R.string.search),
                            expanded = false,
                            onExpandedChange = {},
                            onSearch = {},
                        )

                        data class OrderData(val labelResId: Int, val type: ApplyViewState.OrderType)

                        val orderOptions = remember {
                            listOf(
                                OrderData(R.string.sort_by_label, ApplyViewState.OrderType.Label),
                                OrderData(R.string.sort_by_package_name, ApplyViewState.OrderType.PackageName),
                                OrderData(R.string.sort_by_install_time, ApplyViewState.OrderType.FirstInstallTime),
                            )
                        }

                        val dropdownItems = orderOptions.map { stringResource(it.labelResId) }
                        val selectedIndex = orderOptions.indexOfFirst { it.type == uiState.orderType }.coerceAtLeast(0)

                        Box(
                            modifier = Modifier
                                .padding(
                                    start = horizontalSafeInsets.calculateStartPadding(layoutDirection),
                                    end = horizontalSafeInsets.calculateEndPadding(layoutDirection),
                                    bottom = 4.dp,
                                ),
                        ) {
                            CouiDropdown(
                                items = dropdownItems,
                                selectedIndex = selectedIndex,
                                onSelectedIndexChange = { newIndex ->
                                    val newOrderType = orderOptions[newIndex].type
                                    viewModel.dispatch(ApplyViewAction.Order(newOrderType))
                                },
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showFloating,
                enter = scaleIn(),
                exit = scaleOut(),
                modifier = Modifier.padding(bottom = 16.dp),
            ) {
                FloatingActionButton(
                    modifier = Modifier.padding(end = 16.dp),
                    containerColor = COUITheme.colorScheme.surfaceContainer,
                    onClick = {
                        coroutineScope.launch {
                            lazyListState.animateScrollToItem(0)
                        }
                    },
                ) {
                    Icon(
                        imageVector = COUIIcons.Line.ArrowUp,
                        contentDescription = null,
                        tint = COUITheme.colorScheme.primary,
                    )
                }
            }
        },
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.apps.progress is ViewContent.Progress.Loading && uiState.apps.data.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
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
                }

                else -> {
                    val refreshing = uiState.apps.progress is ViewContent.Progress.Loading

                    val appliedPackageSet by remember(uiState.appEntities.data) {
                        derivedStateOf {
                            uiState.appEntities.data.map { it.packageName }.toHashSet()
                        }
                    }
                    val unknownLabel = stringResource(R.string.config_scope_unknown)

                    PullToRefresh(
                        isRefreshing = refreshing,
                        onRefresh = { viewModel.dispatch(ApplyViewAction.LoadApps) },
                        modifier = Modifier.fillMaxSize(),
                        topAppBarScrollBehavior = scrollBehavior,
                        contentPadding = paddingValues,
                        refreshTexts = listOf(
                            stringResource(R.string.pull_to_refresh_hint1),
                            stringResource(R.string.pull_to_refresh_hint2),
                            stringResource(R.string.pull_to_refresh_hint3),
                            stringResource(R.string.pull_to_refresh_hint4),
                        ),
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(scrollBehavior.nestedScrollConnection),
                            state = lazyListState,
                            contentPadding = PaddingValues(
                                start = horizontalSafeInsets.calculateStartPadding(layoutDirection),
                                top = paddingValues.calculateTopPadding() + 8.dp,
                                end = horizontalSafeInsets.calculateEndPadding(layoutDirection),
                                bottom = paddingValues.calculateBottomPadding(),
                            ),
                        ) {
                            val apps = uiState.checkedApps
                            val showUnknown = uiState.showUnknownScope &&
                                (uiState.search.isBlank() || unknownLabel.contains(uiState.search, ignoreCase = true))

                            if (showUnknown) {
                                item(
                                    key = "unknown_scope",
                                    contentType = "scope_item",
                                ) {
                                    val isApplied = appliedPackageSet.contains(null)
                                    CouiUnknownScopeItemWidget(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        title = unknownLabel,
                                        isApplied = isApplied,
                                        onToggle = { isChecked ->
                                            viewModel.dispatch(ApplyViewAction.ApplyPackageName(null, isChecked))
                                        },
                                        onClick = {
                                            viewModel.dispatch(ApplyViewAction.ApplyPackageName(null, !isApplied))
                                        },
                                    )
                                }
                            }

                            if (showUnknown && apps.isNotEmpty()) {
                                item(
                                    key = "unknown_apps_group_spacing",
                                    contentType = "scope_group_spacing",
                                ) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }

                            itemsIndexed(
                                items = apps,
                                key = { _, app -> app.packageName },
                                contentType = { _, _ -> "app_item" },
                            ) { index, app ->
                                val cardRadius = CardDefaults.GroupCornerRadius
                                val shape = when {
                                    apps.size == 1 -> RoundedCornerShape(cardRadius)

                                    index == 0 -> RoundedCornerShape(
                                        topStart = cardRadius,
                                        topEnd = cardRadius,
                                        bottomStart = 0.dp,
                                        bottomEnd = 0.dp,
                                    )

                                    index == apps.lastIndex -> RoundedCornerShape(
                                        topStart = 0.dp,
                                        topEnd = 0.dp,
                                        bottomStart = cardRadius,
                                        bottomEnd = cardRadius,
                                    )

                                    else -> RoundedCornerShape(0.dp)
                                }

                                val isApplied = appliedPackageSet.contains(app.packageName)
                                val iconBitmap by rememberApplyAppIcon(viewModel, app)

                                CouiApplyAppItemWidget(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .zIndex(-index.toFloat())
                                        .animateItem(
                                            fadeInSpec = null,
                                            fadeOutSpec = null,
                                            placementSpec = spring(
                                                stiffness = Spring.StiffnessMediumLow,
                                                visibilityThreshold = IntOffset.VisibilityThreshold,
                                            ),
                                        ),
                                    app = app,
                                    icon = iconBitmap,
                                    isApplied = isApplied,
                                    shape = shape,
                                    showDivider = index < apps.lastIndex,
                                    onToggle = { isChecked ->
                                        viewModel.dispatch(ApplyViewAction.ApplyPackageName(app.packageName, isChecked))
                                    },
                                    onClick = {
                                        viewModel.dispatch(ApplyViewAction.ApplyPackageName(app.packageName, !isApplied))
                                    },
                                    showPackageName = uiState.showPackageName,
                                )
                            }
                            item { Spacer(modifier = Modifier.navigationBarsPadding()) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouiApplyAppItemWidget(
    modifier: Modifier = Modifier,
    app: ApplyViewApp,
    icon: ImageBitmap?,
    isApplied: Boolean,
    shape: Shape,
    showDivider: Boolean = false,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    showPackageName: Boolean,
) {
    val iconShape = SquircleShape(10.dp, squircleEnabled = isSquircleEnabled())
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardDefaults.defaultColors().color),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = onClick,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = COUITheme.colorScheme.primary),
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(iconShape)
                        .align(Alignment.CenterVertically),
                    contentDescription = null,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(iconShape)
                        .background(COUITheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                        .align(Alignment.CenterVertically),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .weight(1f),
            ) {
                Text(
                    text = app.label ?: app.packageName,
                    style = COUITheme.textStyles.title4,
                    color = COUITheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AnimatedVisibility(showPackageName) {
                    Text(
                        text = app.packageName,
                        fontSize = COUITheme.textStyles.body2.fontSize,
                        color = COUITheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
            Switch(
                modifier = Modifier.align(Alignment.CenterVertically),
                checked = isApplied,
                onCheckedChange = onToggle,
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 72.dp, end = 16.dp),
            )
        }
    }
}

@Composable
private fun CouiUnknownScopeItemWidget(
    modifier: Modifier = Modifier,
    title: String,
    isApplied: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardDefaults.GroupCornerRadius))
            .background(CardDefaults.defaultColors().color),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = onClick,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = COUITheme.colorScheme.primary),
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = AppIcons.InstallSource,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = COUITheme.colorScheme.primary,
            )

            Text(
                modifier = Modifier.weight(1f),
                text = title,
                style = COUITheme.textStyles.title4,
                color = COUITheme.colorScheme.onSurface,
            )

            Switch(
                checked = isApplied,
                onCheckedChange = onToggle,
            )
        }
    }
}

@Composable
private fun CouiApplyTopAppBarActions(viewModel: ApplyViewModel, uiState: ApplyViewState) {
    var showMenu by remember { mutableStateOf(false) }

    val reverseText = stringResource(R.string.sort_by_reverse_order)
    val selectedFirstText = stringResource(R.string.sort_by_selected_first)
    val systemAppText = stringResource(R.string.sort_by_show_system_app)
    val packageNameText = stringResource(R.string.sort_by_show_package_name)
    val unknownScopeText = stringResource(R.string.sort_by_show_unknown_scope)

    val options = remember(
        uiState.orderInReverse,
        uiState.selectedFirst,
        uiState.showSystemApp,
        uiState.showPackageName,
        uiState.showUnknownScope,
        reverseText,
        selectedFirstText,
        systemAppText,
        packageNameText,
        unknownScopeText,
    ) {
        listOf(
            Triple(reverseText, uiState.orderInReverse) {
                viewModel.dispatch(ApplyViewAction.OrderInReverse(!uiState.orderInReverse))
            },
            Triple(selectedFirstText, uiState.selectedFirst) {
                viewModel.dispatch(ApplyViewAction.SelectedFirst(!uiState.selectedFirst))
            },
            Triple(systemAppText, uiState.showSystemApp) {
                viewModel.dispatch(ApplyViewAction.ShowSystemApp(!uiState.showSystemApp))
            },
            Triple(packageNameText, uiState.showPackageName) {
                viewModel.dispatch(ApplyViewAction.ShowPackageName(!uiState.showPackageName))
            },
            Triple(unknownScopeText, uiState.showUnknownScope) {
                viewModel.dispatch(ApplyViewAction.ShowUnknownScope(!uiState.showUnknownScope))
            },
        )
    }

    Box {
        CouiToolbarActionButton(
            icon = COUIIcons.More,
            contentDescription = stringResource(R.string.menu),
            onClick = { showMenu = true },
        )

        WindowListPopup(
            show = showMenu,
            alignment = PopupPositionProvider.Align.TopEnd,
            popupPositionProvider = ListPopupDefaults.ContextMenuPositionProvider,
            onDismissRequest = { showMenu = false },
        ) {
            ListPopupColumn {
                options.forEachIndexed { index, (label, isSelected, onClick) ->
                    DropdownImpl(
                        item = DropdownItem(text = label),
                        optionSize = options.size,
                        isSelected = isSelected,
                        index = index,
                        onSelectedIndexChange = { onClick() },
                    )
                }
            }
        }
    }
}
