// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
internal fun CouiAdaptiveInfoRow(
    @StringRes labelResId: Int,
    newValue: String,
    oldValue: String?,
    isUninstalled: Boolean = false,
    isArchived: Boolean = false,
    hideIdenticalComparison: Boolean = false,
) {
    val showComparison = oldValue != null && (!hideIdenticalComparison || newValue != oldValue)
    val oldTextContent = when {
        isArchived -> stringResource(R.string.old_version_archived)
        isUninstalled -> if (oldValue.isNullOrEmpty()) stringResource(R.string.old_version_uninstalled) else oldValue
        else -> oldValue.orEmpty()
    }

    Layout(
        content = {
            Text(
                text = stringResource(labelResId),
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
                fontWeight = FontWeight.Medium,
            )

            if (showComparison) {
                Text(
                    text = oldTextContent,
                    style = COUITheme.textStyles.body2,
                    color = COUITheme.colorScheme.onSurfaceSecondary,
                    textAlign = TextAlign.End,
                )
                Icon(
                    imageVector = COUIIcons.ChevronForward,
                    contentDescription = "to",
                    tint = COUITheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(16.dp),
                )
                Text(
                    text = newValue,
                    style = COUITheme.textStyles.body2,
                    color = COUITheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                )
            } else {
                Text(
                    text = newValue,
                    style = COUITheme.textStyles.body2,
                    color = COUITheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val spacing = 16.dp.roundToPx()
        val labelPlaceable = measurables[0].measure(Constraints(minWidth = 0, maxWidth = constraints.maxWidth))

        if (showComparison) {
            val oldMeasurable = measurables[1]
            val arrowMeasurable = measurables[2]
            val newMeasurable = measurables[3]

            val oldMaxWidthReq = oldMeasurable.maxIntrinsicWidth(constraints.maxHeight)
            val arrowMaxWidthReq = arrowMeasurable.maxIntrinsicWidth(constraints.maxHeight)
            val newMaxWidthReq = newMeasurable.maxIntrinsicWidth(constraints.maxHeight)

            val totalSingleLineWidth = labelPlaceable.width + spacing + oldMaxWidthReq + arrowMaxWidthReq + newMaxWidthReq

            if (totalSingleLineWidth <= constraints.maxWidth) {
                val oldPlaceable = oldMeasurable.measure(Constraints(minWidth = 0, maxWidth = oldMaxWidthReq))
                val arrowPlaceable = arrowMeasurable.measure(Constraints(minWidth = 0, maxWidth = arrowMaxWidthReq))
                val newPlaceable = newMeasurable.measure(Constraints(minWidth = 0, maxWidth = newMaxWidthReq))

                val height = maxOf(labelPlaceable.height, oldPlaceable.height, arrowPlaceable.height, newPlaceable.height)

                layout(constraints.maxWidth, height) {
                    labelPlaceable.placeRelative(
                        x = 0,
                        y = Alignment.CenterVertically.align(labelPlaceable.height, height),
                    )

                    var currentX = constraints.maxWidth
                    currentX -= newPlaceable.width
                    newPlaceable.placeRelative(
                        x = currentX,
                        y = Alignment.CenterVertically.align(newPlaceable.height, height),
                    )

                    currentX -= arrowPlaceable.width
                    arrowPlaceable.placeRelative(
                        x = currentX,
                        y = Alignment.CenterVertically.align(arrowPlaceable.height, height),
                    )

                    currentX -= oldPlaceable.width
                    oldPlaceable.placeRelative(
                        x = currentX,
                        y = Alignment.CenterVertically.align(oldPlaceable.height, height),
                    )
                }
            } else {
                val oldMaxWidth = maxOf(0, constraints.maxWidth - labelPlaceable.width - spacing)
                val oldPlaceable = oldMeasurable.measure(Constraints(minWidth = 0, maxWidth = oldMaxWidth))

                val arrowPlaceable = arrowMeasurable.measure(Constraints())
                val newMaxWidth = maxOf(0, constraints.maxWidth - arrowPlaceable.width)
                val newPlaceable = newMeasurable.measure(Constraints(minWidth = 0, maxWidth = newMaxWidth))

                val verticalSpacing = 4.dp.roundToPx()
                val line1Height = maxOf(labelPlaceable.height, oldPlaceable.height)
                val line2Height = maxOf(arrowPlaceable.height, newPlaceable.height)
                val totalHeight = line1Height + verticalSpacing + line2Height

                layout(constraints.maxWidth, totalHeight) {
                    labelPlaceable.placeRelative(
                        x = 0,
                        y = Alignment.CenterVertically.align(labelPlaceable.height, line1Height),
                    )
                    oldPlaceable.placeRelative(
                        x = constraints.maxWidth - oldPlaceable.width,
                        y = Alignment.CenterVertically.align(oldPlaceable.height, line1Height),
                    )

                    val line2Y = line1Height + verticalSpacing
                    newPlaceable.placeRelative(
                        x = constraints.maxWidth - newPlaceable.width,
                        y = line2Y + Alignment.CenterVertically.align(newPlaceable.height, line2Height),
                    )
                    arrowPlaceable.placeRelative(
                        x = constraints.maxWidth - newPlaceable.width - arrowPlaceable.width,
                        y = line2Y + Alignment.CenterVertically.align(arrowPlaceable.height, line2Height),
                    )
                }
            }
        } else {
            val valueMaxWidth = maxOf(0, constraints.maxWidth - labelPlaceable.width - spacing)
            val valuePlaceable = measurables[1].measure(Constraints(minWidth = 0, maxWidth = valueMaxWidth))

            val height = maxOf(labelPlaceable.height, valuePlaceable.height)
            layout(constraints.maxWidth, height) {
                labelPlaceable.placeRelative(
                    x = 0,
                    y = Alignment.CenterVertically.align(labelPlaceable.height, height),
                )
                valuePlaceable.placeRelative(
                    x = constraints.maxWidth - valuePlaceable.width,
                    y = Alignment.CenterVertically.align(valuePlaceable.height, height),
                )
            }
        }
    }
}
