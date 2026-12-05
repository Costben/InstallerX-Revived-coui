// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.settings.preferred.theme

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.settings.model.preferences.PredictiveBackAnimation
import com.rosan.installer.domain.settings.model.preferences.PredictiveBackExitDirection
import com.rosan.installer.domain.settings.model.preferences.theme.PaletteStyle
import com.rosan.installer.domain.settings.model.preferences.theme.ThemeColorSpec
import com.rosan.installer.domain.settings.model.preferences.theme.ThemeMode
import com.rosan.installer.domain.settings.model.preferences.theme.UiStyle
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.page.coui.widgets.CouiBackButton
import com.rosan.installer.ui.page.coui.widgets.CouiCardDivider
import com.rosan.installer.ui.page.coui.widgets.CouiScaffold
import com.rosan.installer.ui.page.coui.widgets.CouiSmallTopAppBar
import com.rosan.installer.ui.page.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.page.main.settings.preferred.theme.ThemeSettingsAction
import com.rosan.installer.ui.page.main.settings.preferred.theme.ThemeSettingsViewModel
import com.rosan.installer.ui.page.main.widget.card.ColorSwatchPreview
import com.rosan.installer.ui.theme.material.PresetColors
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.preference.WindowSpinnerPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiThemeSettingsPage(
    viewModel: ThemeSettingsViewModel = koinViewModel(),
) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()
    val listState = rememberLazyListState()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    CouiScaffold(
        useBlur = uiState.useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(R.string.theme_settings),
                useBlur = uiState.useBlur,
                navigationIcon = {
                    CouiBackButton(onClick = { navigator.pop() })
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        LazyColumn(
            state = listState,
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
            item { Spacer(modifier = Modifier.size(12.dp)) }
            item { SmallTitle(stringResource(R.string.theme_settings_ui_style)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiThemeEngineWidget(
                        currentUiStyle = uiState.uiStyle,
                        cardListPosition = CardListPosition.Full,
                        onThemeChange = { style ->
                            viewModel.dispatch(ThemeSettingsAction.SetUiStyle(style))
                        },
                    )
                }
            }
            item { SmallTitle(stringResource(R.string.theme_settings_coui_ui)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiThemeModeWidget(
                        currentThemeMode = uiState.themeMode,
                        onThemeModeChange = { newMode ->
                            viewModel.dispatch(ThemeSettingsAction.SetThemeMode(newMode))
                        },
                    )
                    CouiCardDivider()
                    CouiSwitchWidget(
                        title = stringResource(R.string.theme_settings_use_amoled),
                        description = stringResource(R.string.theme_settings_use_amoled_desc),
                        checked = uiState.useAmoled,
                        onCheckedChange = { viewModel.dispatch(ThemeSettingsAction.SetUseAmoled(it)) },
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        CouiCardDivider()
                        CouiSwitchWidget(
                            title = stringResource(R.string.theme_settings_use_blur),
                            description = stringResource(R.string.theme_settings_use_blur_desc),
                            checked = uiState.useBlur,
                            onCheckedChange = { viewModel.dispatch(ThemeSettingsAction.SetUseBlur(it)) },
                        )
                    }
                    CouiCardDivider()
                    CouiSwitchWidget(
                        title = stringResource(R.string.theme_settings_coui_custom_colors),
                        description = stringResource(R.string.theme_settings_coui_custom_colors_desc),
                        checked = uiState.useCouiMonet,
                        onCheckedChange = {
                            viewModel.dispatch(ThemeSettingsAction.SetUseCouiMonet(it))
                        },
                    )
                    CouiCardDivider()
                    CouiSwitchWidget(
                        title = stringResource(R.string.theme_settings_coui_dialog),
                        description = stringResource(R.string.theme_settings_coui_dialog_desc),
                        checked = uiState.useCouiDialog,
                        onCheckedChange = {
                            viewModel.dispatch(ThemeSettingsAction.SetUseCouiDialog(it))
                        },
                    )
                    AnimatedVisibility(
                        visible = uiState.useCouiMonet,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(R.string.theme_settings_dynamic_color),
                                description = stringResource(R.string.theme_settings_dynamic_color_desc),
                                checked = uiState.useDynamicColor,
                                onCheckedChange = {
                                    viewModel.dispatch(ThemeSettingsAction.SetUseDynamicColor(it))
                                },
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = uiState.useCouiMonet,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiPaletteStyleWidget(
                                currentPaletteStyle = uiState.paletteStyle,
                                onPaletteStyleChange = { newStyle ->
                                    viewModel.dispatch(ThemeSettingsAction.SetPaletteStyle(newStyle))
                                },
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = uiState.useCouiMonet,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiColorSpecWidget(
                                currentColorSpec = uiState.colorSpec,
                                currentPaletteStyle = uiState.paletteStyle,
                                onColorSpecChange = { newSpec ->
                                    viewModel.dispatch(ThemeSettingsAction.SetColorSpec(newSpec))
                                },
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = uiState.useCouiMonet,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            CouiCardDivider()
                            CouiSwitchWidget(
                                title = stringResource(R.string.theme_settings_dynamic_color_follow_icon),
                                description = stringResource(R.string.theme_settings_dynamic_color_follow_icon_desc),
                                checked = uiState.useDynColorFollowPkgIcon,
                                onCheckedChange = {
                                    viewModel.dispatch(ThemeSettingsAction.SetDynColorFollowPkgIcon(it))
                                },
                            )
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && uiState.showLiveActivity) {
                        CouiCardDivider()
                        CouiSwitchWidget(
                            title = stringResource(R.string.theme_settings_live_activity_dynamic_color_follow_icon),
                            description = stringResource(R.string.theme_settings_live_activity_dynamic_color_follow_icon_desc),
                            checked = uiState.useDynColorFollowPkgIconForLiveActivity,
                            onCheckedChange = {
                                viewModel.dispatch(ThemeSettingsAction.SetDynColorFollowPkgIconForLiveActivity(it))
                            },
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = uiState.useCouiMonet && (!uiState.useDynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S),
                    enter = fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) +
                        expandVertically(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)),
                    exit = fadeOut(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)) +
                        shrinkVertically(animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)),
                ) {
                    Column {
                        SmallTitle(stringResource(R.string.theme_settings_theme_color))
                        Card(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 12.dp),
                            cornerRadius = CardDefaults.GroupCornerRadius,
                            weight = CardDefaults.GroupWeight,
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 16.dp),
                            ) {
                                val itemMinWidth = 88.dp
                                val columns = (this.maxWidth / itemMinWidth).toInt().coerceAtLeast(1)
                                val chunkedColors = uiState.availableColors.chunked(columns)

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    chunkedColors.forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            rowItems.forEach { rawColor ->
                                                Box(
                                                    modifier = Modifier.weight(1f),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    ColorSwatchPreview(
                                                        rawColor = rawColor,
                                                        currentStyle = uiState.paletteStyle,
                                                        colorSpec = uiState.colorSpec,
                                                        textStyle = COUITheme.textStyles.footnote1,
                                                        textColor = COUITheme.colorScheme.onSurface,
                                                        isSelected = uiState.seedColor == rawColor.color,
                                                    ) {
                                                        viewModel.dispatch(
                                                            ThemeSettingsAction.SetSeedColor(
                                                                rawColor.color,
                                                                uiState.useDynamicColor &&
                                                                    Build.VERSION.SDK_INT < Build.VERSION_CODES.S &&
                                                                    uiState.availableColors != PresetColors,
                                                            ),
                                                        )
                                                    }
                                                }
                                            }

                                            val remaining = columns - rowItems.size
                                            if (remaining > 0) {
                                                repeat(remaining) {
                                                    Spacer(Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                item { SmallTitle(stringResource(R.string.theme_settings_predictive_back)) }
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                    ) {
                        CouiPredictiveBackAnimationWidget(
                            currentAnimation = uiState.predictiveBackAnimation,
                            onAnimationChange = { newAnim ->
                                viewModel.dispatch(ThemeSettingsAction.SetPredictiveBackAnimation(newAnim))
                            },
                        )

                        AnimatedVisibility(
                            visible = uiState.predictiveBackAnimation == PredictiveBackAnimation.Scale,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            Column {
                                CouiCardDivider()
                                CouiPredictiveBackExitDirectionWidget(
                                    currentDirection = uiState.predictiveBackExitDirection,
                                    onDirectionChange = {
                                        viewModel.dispatch(ThemeSettingsAction.SetPredictiveBackExitDirection(it))
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item { SmallTitle(stringResource(R.string.theme_settings_package_icons)) }
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                ) {
                    CouiSwitchWidget(
                        title = stringResource(R.string.theme_settings_prefer_system_icon),
                        description = stringResource(R.string.theme_settings_prefer_system_icon_desc),
                        checked = uiState.preferSystemIcon,
                        cardListPosition = CardListPosition.Full,
                        onCheckedChange = {
                            viewModel.dispatch(ThemeSettingsAction.ChangePreferSystemIcon(it))
                        },
                    )
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun CouiPredictiveBackAnimationWidget(
    modifier: Modifier = Modifier,
    currentAnimation: PredictiveBackAnimation,
    onAnimationChange: (PredictiveBackAnimation) -> Unit,
) {
    val options = remember { PredictiveBackAnimation.entries }
    val spinnerEntries = options.map { anim ->
        val title = when (anim) {
            PredictiveBackAnimation.None -> stringResource(R.string.theme_settings_predictive_back_animation_none)
            PredictiveBackAnimation.AOSP -> stringResource(R.string.theme_settings_predictive_back_animation_aosp)
            PredictiveBackAnimation.MIUIX -> stringResource(R.string.theme_settings_predictive_back_animation_miuix)
            PredictiveBackAnimation.Scale -> stringResource(R.string.theme_settings_predictive_back_animation_scale)
            PredictiveBackAnimation.Classic -> stringResource(R.string.theme_settings_predictive_back_animation_ksu_classic)
        }
        DropdownItem(title = title)
    }

    val selectedIndex = remember(currentAnimation, options) {
        options.indexOf(currentAnimation).coerceAtLeast(0)
    }

    WindowSpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.theme_settings_predictive_back_animation),
        items = spinnerEntries,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { newIndex ->
            val newAnim = options[newIndex]
            if (currentAnimation != newAnim) {
                onAnimationChange(newAnim)
            }
        },
    )
}

@Composable
private fun CouiPredictiveBackExitDirectionWidget(
    modifier: Modifier = Modifier,
    currentDirection: PredictiveBackExitDirection,
    onDirectionChange: (PredictiveBackExitDirection) -> Unit,
) {
    val options = remember { PredictiveBackExitDirection.entries }
    val spinnerEntries = options.map { dir ->
        val title = when (dir) {
            PredictiveBackExitDirection.FOLLOW_GESTURE -> stringResource(R.string.theme_settings_predictive_back_exit_direction_follow_gesture)
            PredictiveBackExitDirection.ALWAYS_RIGHT -> stringResource(R.string.theme_settings_predictive_back_exit_direction_always_right)
            PredictiveBackExitDirection.ALWAYS_LEFT -> stringResource(R.string.theme_settings_predictive_back_exit_direction_always_left)
        }
        DropdownItem(title = title)
    }

    val selectedIndex = remember(currentDirection, options) {
        options.indexOf(currentDirection).coerceAtLeast(0)
    }

    WindowSpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.theme_settings_predictive_back_exit_direction),
        items = spinnerEntries,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { newIndex ->
            val newDir = options[newIndex]
            if (currentDirection != newDir) {
                onDirectionChange(newDir)
            }
        },
    )
}

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
private fun CouiThemeEngineWidget(
    modifier: Modifier = Modifier,
    currentUiStyle: UiStyle,
    cardListPosition: CardListPosition = CardListPosition.None,
    onThemeChange: (UiStyle) -> Unit,
) {
    val context = LocalContext.current
    val themeOptions = remember {
        listOf(
            UiStyle.COUI to R.string.theme_settings_coui_ui,
            UiStyle.MIUIX to R.string.theme_settings_miuix_ui,
            UiStyle.MATERIAL3 to R.string.theme_settings_google_ui,
        )
    }

    val spinnerEntries = remember(themeOptions) {
        themeOptions.map { (_, resId) ->
            DropdownItem(title = context.getString(resId))
        }
    }

    val selectedIndex = remember(currentUiStyle, themeOptions) {
        themeOptions.indexOfFirst { it.first == currentUiStyle }.coerceAtLeast(0)
    }

    WindowSpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.theme_settings_ui_engine),
        items = spinnerEntries,
        selectedIndex = selectedIndex,
        cardListPosition = cardListPosition,
        onSelectedIndexChange = { newIndex ->
            val newStyle = themeOptions.getOrNull(newIndex)?.first ?: UiStyle.COUI
            if (currentUiStyle != newStyle) {
                onThemeChange(newStyle)
            }
        },
    )
}

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun CouiThemeModeWidget(
    modifier: Modifier = Modifier,
    currentThemeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val context = LocalContext.current
    val themeModeOptions = remember {
        mapOf(
            ThemeMode.LIGHT to R.string.theme_settings_theme_mode_light,
            ThemeMode.DARK to R.string.theme_settings_theme_mode_dark,
            ThemeMode.SYSTEM to R.string.theme_settings_theme_mode_system,
        )
    }

    val spinnerEntries = remember(themeModeOptions) {
        themeModeOptions.entries.map { entry ->
            DropdownItem(title = context.getString(entry.value))
        }
    }

    val selectedIndex = remember(currentThemeMode, themeModeOptions) {
        themeModeOptions.keys.indexOf(currentThemeMode).coerceAtLeast(0)
    }

    WindowSpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.theme_settings_theme_mode),
        items = spinnerEntries,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { newIndex ->
            val newMode = themeModeOptions.keys.elementAt(newIndex)
            if (currentThemeMode != newMode) {
                onThemeModeChange(newMode)
            }
        },
    )
}

@Composable
fun CouiPaletteStyleWidget(
    modifier: Modifier = Modifier,
    currentPaletteStyle: PaletteStyle,
    onPaletteStyleChange: (PaletteStyle) -> Unit,
) {
    val options = remember { PaletteStyle.entries }
    val spinnerEntries = remember(options) {
        options.map { DropdownItem(title = it.displayName) }
    }
    val selectedIndex = remember(currentPaletteStyle, options) {
        options.indexOf(currentPaletteStyle).coerceAtLeast(0)
    }

    WindowSpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.theme_settings_palette_style),
        items = spinnerEntries,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { newIndex ->
            val newStyle = options[newIndex]
            if (currentPaletteStyle != newStyle) {
                onPaletteStyleChange(newStyle)
            }
        },
    )
}

@Composable
fun CouiColorSpecWidget(
    modifier: Modifier = Modifier,
    currentColorSpec: ThemeColorSpec,
    currentPaletteStyle: PaletteStyle,
    onColorSpecChange: (ThemeColorSpec) -> Unit,
) {
    val availableSpecs = currentPaletteStyle.supportedSpecs
    val activeSpec = currentPaletteStyle.effectiveSpec(currentColorSpec)
    val descriptionText = if (availableSpecs.size == 1) {
        stringResource(
            id = when (activeSpec) {
                ThemeColorSpec.SPEC_2026 -> R.string.theme_settings_color_spec_only_2026
                else -> R.string.theme_settings_color_spec_only_2021
            },
        )
    } else {
        null
    }

    val spinnerEntries = remember(availableSpecs) {
        availableSpecs.map { DropdownItem(title = it.displayName) }
    }
    val selectedIndex = remember(activeSpec, availableSpecs) {
        availableSpecs.indexOf(activeSpec).coerceAtLeast(0)
    }

    WindowSpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.theme_settings_color_spec),
        summary = descriptionText,
        enabled = availableSpecs.size > 1,
        items = spinnerEntries,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { newIndex ->
            val selectedSpec = availableSpecs[newIndex]
            if (currentColorSpec != selectedSpec) {
                onColorSpecChange(selectedSpec)
            }
        },
    )
}
