// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.Checkbox
import io.github.suqi8.coui.kmp.basic.CheckboxDefaults
import io.github.suqi8.coui.kmp.basic.DividerDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.CheckboxPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiCardDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = DividerDefaults.CardInset),
    )
}

@Composable
fun CouiSwitchWidget(
    icon: ImageVector? = null,
    title: String,
    description: String? = null,
    enabled: Boolean = true,
    checked: Boolean,
    cardListPosition: CardListPosition = CardListPosition.None,
    onCheckedChange: (Boolean) -> Unit,
) {
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        summary = description,
        cardListPosition = cardListPosition,
        enabled = enabled,
    )
}

@Composable
fun CouiCheckboxWidget(
    icon: ImageVector? = null,
    title: String? = null,
    description: String? = null,
    enabled: Boolean = true,
    checked: Boolean,
    cardListPosition: CardListPosition = CardListPosition.None,
    onCheckedChange: (Boolean) -> Unit,
) {
    if (title != null) {
        CheckboxPreference(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            summary = description,
            cardListPosition = cardListPosition,
            enabled = enabled,
        )
    } else {
        BasicComponent(
            summary = description,
            enabled = enabled,
            cardListPosition = cardListPosition,
            onClick = { if (enabled) onCheckedChange(!checked) },
            endActions = {
                Checkbox(
                    state = ToggleableState(checked),
                    onClick = { onCheckedChange(!checked) },
                    colors = CheckboxDefaults.checkboxColors(),
                    enabled = enabled,
                )
            },
        )
    }
}

@Composable
fun CouiMultiApkCheckboxWidget(
    title: String,
    summary: String? = null,
    enabled: Boolean = true,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val toggleAction = {
        if (enabled) {
            onCheckedChange(!checked)
        }
    }
    val contentAlpha = if (enabled) 1f else 0.4f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 64.dp)
            .clickable(
                enabled = enabled,
                onClick = toggleAction,
                role = Role.Checkbox,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = COUITheme.textStyles.subtitle,
                color = COUITheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            summary?.let {
                Text(
                    text = it,
                    style = COUITheme.textStyles.body2,
                    color = COUITheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(modifier = Modifier.padding(start = 16.dp)) {
            Checkbox(
                state = ToggleableState(value = checked),
                onClick = toggleAction,
                colors = CheckboxDefaults.checkboxColors(),
                enabled = enabled,
            )
        }
    }
}

@Composable
fun CouiNavigationItemWidget(
    icon: ImageVector? = null,
    title: String,
    description: String? = null,
    statusText: String? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    cardListPosition: CardListPosition = CardListPosition.None,
    onClick: () -> Unit,
) {
    ArrowPreference(
        title = title,
        summary = description,
        statusText = statusText,
        insideMargin = insideMargin,
        cardListPosition = cardListPosition,
        onClick = onClick,
    )
}
