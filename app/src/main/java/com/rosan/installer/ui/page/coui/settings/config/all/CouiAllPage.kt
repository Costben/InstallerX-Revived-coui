// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.settings.config.all

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.config.ConfigModel
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.page.coui.widgets.CouiBadgeChip
import com.rosan.installer.ui.page.coui.widgets.CouiLargeTopAppBar
import com.rosan.installer.ui.page.coui.widgets.CouiScaffold
import com.rosan.installer.ui.page.coui.widgets.CouiScopeTipCard
import com.rosan.installer.ui.page.main.settings.config.all.AllViewAction
import com.rosan.installer.ui.page.main.settings.config.all.AllViewModel
import com.rosan.installer.ui.page.main.settings.config.all.AllViewState
import com.rosan.installer.ui.page.main.widget.util.AllViewEventCollector
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.SnackbarResult
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Edit
import io.github.suqi8.coui.kmp.icon.extended.SelectAll
import io.github.suqi8.coui.kmp.theme.COUITheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiAllPage(
    useBlur: Boolean,
    viewModel: AllViewModel = koinViewModel(),
    title: String,
    outerPadding: PaddingValues,
    snackbarHostState: SnackbarHostState,
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyGridState()
    val scrollBehavior = COUIScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current

    AllViewEventCollector(
        viewModel = viewModel,
        navigator = navigator,
        onShowSnackbar = { message, actionLabel ->
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                withDismissAction = true,
            )
            result == SnackbarResult.ActionPerformed
        },
    )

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
        when (uiState.data.progress) {
            is AllViewState.Data.Progress.Loading if uiState.data.configs.isEmpty() -> {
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
            }

            is AllViewState.Data.Progress.Loaded if uiState.data.configs.isEmpty() -> Unit

            else -> {
                val configs = uiState.data.configs
                val minId = configs.minByOrNull { it.id }?.id

                LazyVerticalGrid(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    columns = GridCells.Adaptive(350.dp),
                    contentPadding = PaddingValues(
                        start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                        end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                        top = innerPadding.calculateTopPadding() + 14.dp,
                        bottom = outerPadding.calculateBottomPadding() + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    state = listState,
                ) {
                    if (!uiState.userReadScopeTips) {
                        item {
                            CouiScopeTipCard(viewModel = viewModel)
                        }
                    }

                    items(configs) {
                        CouiConfigItemCard(viewModel, it, it.id == minId)
                    }
                }
            }
        }
    }
}

@Composable
private fun CouiConfigItemCard(viewModel: AllViewModel, entity: ConfigModel, isDefault: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = CardDefaults.GroupCornerRadius,
        weight = CardDefaults.GroupWeight,
    ) {
        Column(
            modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = entity.name,
                        style = COUITheme.textStyles.title4,
                        fontWeight = FontWeight.SemiBold,
                        color = COUITheme.colorScheme.onSurface,
                    )
                    if (isDefault) {
                        Spacer(modifier = Modifier.size(8.dp))
                        CouiBadgeChip(
                            text = stringResource(id = R.string.config_global_default),
                            containerColor = COUITheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                            contentColor = COUITheme.colorScheme.primary,
                        )
                    } else if (entity.scopeCount == 0) {
                        Spacer(modifier = Modifier.size(8.dp))
                        CouiBadgeChip(
                            text = stringResource(id = R.string.config_status_inactive),
                            containerColor = COUITheme.colorScheme.error.copy(alpha = 0.16f),
                            contentColor = COUITheme.colorScheme.error,
                        )
                    }
                }
                if (entity.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = entity.description,
                        color = COUITheme.colorScheme.onSurfaceVariantSummary,
                        style = COUITheme.textStyles.body2,
                    )
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            color = COUITheme.colorScheme.dividerLine,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconButton(
                minHeight = 36.dp,
                minWidth = 36.dp,
                backgroundColor = COUITheme.colorScheme.secondaryContainer,
                onClick = { viewModel.dispatch(AllViewAction.EditDataConfig(entity)) },
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = COUIIcons.Edit,
                    tint = COUITheme.colorScheme.onSurface,
                    contentDescription = stringResource(id = R.string.edit),
                )
            }
            if (!isDefault) {
                IconButton(
                    minHeight = 36.dp,
                    minWidth = 36.dp,
                    backgroundColor = COUITheme.colorScheme.secondaryContainer,
                    onClick = { viewModel.dispatch(AllViewAction.DeleteDataConfig(entity)) },
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        imageVector = COUIIcons.Delete,
                        tint = COUITheme.colorScheme.onSurface,
                        contentDescription = stringResource(id = R.string.delete),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    minHeight = 36.dp,
                    minWidth = 36.dp,
                    backgroundColor = COUITheme.colorScheme.secondaryContainer,
                    onClick = { viewModel.dispatch(AllViewAction.ApplyConfig(entity)) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            modifier = Modifier.size(18.dp),
                            imageVector = COUIIcons.SelectAll,
                            tint = COUITheme.colorScheme.onSurface,
                            contentDescription = stringResource(id = R.string.apply),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.config_scope),
                            color = COUITheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}
