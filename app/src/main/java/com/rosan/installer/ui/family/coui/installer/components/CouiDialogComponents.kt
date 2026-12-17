// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.components

import android.content.ClipData
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.util.toast
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.MaterialStrokeParams
import io.github.suqi8.coui.kmp.basic.SpotLightDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.core.ExperimentalCOUIApi
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogButtonBarDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Single-tier 50dp COUI 17 dialog header for subpages (settings, permissions, split choice,
 * extended options), avoiding the double-header stack between `WindowDialog(title)` and action rows.
 */
@Composable
fun CouiDialogTopHeader(
    title: String,
    modifier: Modifier = Modifier,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            startAction?.invoke()
        }
        Text(
            text = title,
            style = COUITheme.textStyles.title4,
            fontWeight = FontWeight.SemiBold,
            color = COUITheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
        )
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            endAction?.invoke()
        }
    }
}

/**
 * COUI 17 dialog capsule button bar matching [DialogButtonBarDefaults] geometry (44dp stadium
 * capsules, 8dp gap, 16dp horizontal & bottom insets), with optional long-press support for the
 * primary action.
 */
@OptIn(ExperimentalCOUIApi::class)
@Composable
fun CouiInstallerButtonBar(
    positiveText: String,
    onPositiveClick: () -> Unit,
    modifier: Modifier = Modifier,
    positiveEnabled: Boolean = true,
    positiveRecommended: Boolean = true,
    positiveDanger: Boolean = false,
    onPositiveLongClick: (() -> Unit)? = null,
    negativeText: String? = null,
    onNegativeClick: (() -> Unit)? = null,
    negativeEnabled: Boolean = true,
) {
    val negativeAction = if (negativeText != null && onNegativeClick != null) {
        DialogButtonBarAction(
            text = negativeText,
            enabled = negativeEnabled,
            onClick = onNegativeClick,
            recommended = false,
        )
    } else {
        null
    }

    if (onPositiveLongClick == null) {
        val recommendColors = if (positiveDanger) {
            DialogButtonBarDefaults.dangerButtonColors()
        } else {
            ButtonDefaults.textButtonColorsPrimary()
        }
        DialogButtonBar(
            negative = negativeAction,
            positive = DialogButtonBarAction(
                text = positiveText,
                enabled = positiveEnabled,
                onClick = onPositiveClick,
                recommended = positiveRecommended,
            ),
            modifier = modifier,
            recommendColors = recommendColors,
        )
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var hasLongPressed by remember { mutableStateOf(false) }
    val viewConfiguration = LocalViewConfiguration.current
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(isPressed) {
        if (isPressed && positiveEnabled) {
            hasLongPressed = false
            delay(viewConfiguration.longPressTimeoutMillis.milliseconds)
            hasLongPressed = true
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            onPositiveLongClick()
        }
    }

    val isDark = COUITheme.colorScheme.background.luminance() < 0.5f
    val secondaryColors = DialogButtonBarDefaults.buttonColors()
    val primaryColors = if (positiveDanger) {
        DialogButtonBarDefaults.dangerButtonColors()
    } else if (positiveRecommended) {
        ButtonDefaults.textButtonColorsPrimary()
    } else {
        secondaryColors
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = DialogButtonBarDefaults.ButtonBarPaddingHorizontal,
                top = DialogButtonBarDefaults.ButtonBarPaddingTop,
                end = DialogButtonBarDefaults.ButtonBarPaddingHorizontal,
                bottom = DialogButtonBarDefaults.ButtonBarPaddingBottom,
            ),
        horizontalArrangement = Arrangement.spacedBy(DialogButtonBarDefaults.ButtonBarGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (negativeAction != null) {
            TextButton(
                text = negativeAction.text,
                onClick = negativeAction.onClick,
                enabled = negativeAction.enabled,
                pressScaleEnabled = true,
                cornerRadius = DialogButtonBarDefaults.ButtonHeight / 2,
                minWidth = 0.dp,
                minHeight = DialogButtonBarDefaults.ButtonHeight,
                colors = secondaryColors,
                insideMargin = DialogButtonBarDefaults.ButtonInsideMargin,
                textStyle = COUITheme.textStyles.button,
                edgeStroke = MaterialStrokeParams.contentCapsule5(isDark),
                spotLight = SpotLightDefaults.opaqueMedium2(isDark),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = DialogButtonBarDefaults.ButtonHeight),
            )
        }

        TextButton(
            text = positiveText,
            onClick = {
                if (!hasLongPressed) onPositiveClick()
                hasLongPressed = false
            },
            enabled = positiveEnabled,
            pressScaleEnabled = true,
            cornerRadius = DialogButtonBarDefaults.ButtonHeight / 2,
            minWidth = 0.dp,
            minHeight = DialogButtonBarDefaults.ButtonHeight,
            colors = primaryColors,
            insideMargin = DialogButtonBarDefaults.ButtonInsideMargin,
            textStyle = COUITheme.textStyles.button,
            edgeStroke = if (positiveRecommended && !positiveDanger) {
                MaterialStrokeParams.contentCapsule4(isDark)
            } else {
                MaterialStrokeParams.contentCapsule5(isDark)
            },
            spotLight = if (positiveRecommended && !positiveDanger) {
                SpotLightDefaults.opaqueMedium1(isDark)
            } else {
                SpotLightDefaults.opaqueMedium2(isDark)
            },
            interactionSource = interactionSource,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = DialogButtonBarDefaults.ButtonHeight),
        )
    }
}

/**
 * Compact horizontal app identity row for Plan A result states (success / failure), placing
 * the icon, title, subtitle, and optional trailing action on a single line.
 */
@Composable
fun CouiCompactIdentityRow(
    icon: ImageBitmap?,
    title: String,
    modifier: Modifier = Modifier,
    iconSize: Dp = 48.dp,
    copyTitleLabel: String = "App Name",
    onIconClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    subtitleContent: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .then(if (onIconClick != null) Modifier.clickable(onClick = onIconClick) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = "App Icon",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = COUITheme.textStyles.title4,
                fontWeight = FontWeight.SemiBold,
                color = COUITheme.colorScheme.onSurface,
                modifier = Modifier
                    .basicMarquee()
                    .pointerInput(title) {
                        detectTapGestures(
                            onLongPress = {
                                scope.launch {
                                    val clipData = ClipData.newPlainText(copyTitleLabel, title)
                                    clipboard.setClipEntry(clipData.toClipEntry())
                                    context.toast(R.string.copied_format, title)
                                }
                            },
                        )
                    },
            )
            subtitleContent()
        }
        trailingContent?.invoke()
    }
}
