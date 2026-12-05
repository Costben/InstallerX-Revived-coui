// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
@file:OptIn(ExperimentalCOUIApi::class)

package com.rosan.installer.ui.page.coui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rosan.installer.R
import com.rosan.installer.ui.page.main.widget.chip.NoticeModel
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.TagView
import io.github.suqi8.coui.kmp.basic.TagViewDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.core.ExperimentalCOUIApi
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.window.WindowDialog

@Composable
fun CouiBadgeChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = COUITheme.colorScheme.secondaryContainer,
    contentColor: Color = COUITheme.colorScheme.onSecondaryContainer,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
fun CouiInfoChipGroup(
    modifier: Modifier = Modifier,
    notices: List<NoticeModel>,
) {
    var selectedNotice by remember { mutableStateOf<NoticeModel?>(null) }
    val showDialog = remember { mutableStateOf(false) }

    if (notices.isEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        return
    }

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        notices.forEach { item ->
            val tagColors = TagViewDefaults.tagViewColors(
                containerColor = item.color.copy(alpha = 0.14f),
                contentColor = item.color,
                strokeColor = item.color.copy(alpha = 0.25f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(TagViewDefaults.CornerRadius))
                    .clickable {
                        selectedNotice = item
                        showDialog.value = true
                    },
            ) {
                TagView(
                    text = item.shortLabel,
                    colors = tagColors,
                )
            }
        }
    }

    selectedNotice?.let { notice ->
        WindowDialog(
            show = showDialog.value,
            title = notice.shortLabel,
            titleColor = notice.color,
            onDismissRequest = { showDialog.value = false },
            onDismissFinished = { selectedNotice = null },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SelectionContainer(
                    modifier = Modifier
                        .padding(horizontal = DialogDefaults.insideMargin.width)
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = notice.fullDescription,
                        color = COUITheme.colorScheme.onSurface,
                        style = COUITheme.textStyles.body2,
                    )
                }

                DialogButtonBar(
                    modifier = Modifier.padding(top = 8.dp),
                    negative = null,
                    positive = DialogButtonBarAction(
                        text = stringResource(R.string.confirm),
                        onClick = { showDialog.value = false },
                        recommended = true,
                    ),
                )
            }
        }
    }
}

@Composable
fun CouiInfoChip(
    selected: Boolean = false,
    onClick: () -> Unit,
    label: String,
    icon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(10.dp),
) {
    val containerColor = if (selected) {
        COUITheme.colorScheme.primary.copy(alpha = 0.14f)
    } else {
        COUITheme.colorScheme.secondaryContainer
    }
    val contentColor = if (selected) {
        COUITheme.colorScheme.primary
    } else {
        COUITheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .clip(shape)
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            style = COUITheme.textStyles.footnote1,
            color = contentColor,
            fontWeight = FontWeight.Medium,
        )
    }
}
