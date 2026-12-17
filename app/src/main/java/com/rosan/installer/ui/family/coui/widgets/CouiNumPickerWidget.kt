// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Slider
import io.github.suqi8.coui.kmp.basic.SliderDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.roundToInt

@Composable
fun CouiIntNumberPickerWidget(
    title: String,
    description: String? = null,
    enabled: Boolean = true,
    value: Int,
    startInt: Int,
    endInt: Int,
    valueSuffix: String = "",
    subduedValue: Boolean = false,
    onValueClick: (() -> Unit)? = null,
    onValueChange: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        color = COUITheme.colorScheme.onSurface,
                        style = COUITheme.textStyles.subtitle,
                    )
                    description?.let {
                        Text(
                            text = it,
                            color = COUITheme.colorScheme.onSurfaceVariantSummary,
                            style = COUITheme.textStyles.body2,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val steps = (endInt - startInt - 1).coerceAtLeast(0)

            Slider(
                value = value.toFloat(),
                onValueChange = { onValueChange(it.roundToInt()) },
                modifier = Modifier.weight(1f),
                enabled = enabled,
                valueRange = startInt.toFloat()..endInt.toFloat(),
                steps = steps,
                hapticEffect = SliderDefaults.SliderHapticEffect.Step,
            )

            Spacer(modifier = Modifier.width(16.dp))

            val valueModifier = Modifier
                .defaultMinSize(minWidth = 36.dp)
                .then(
                    if (onValueClick != null) {
                        Modifier.clickable(onClick = onValueClick)
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 4.dp, vertical = 8.dp)
            Text(
                text = "$value$valueSuffix",
                modifier = valueModifier,
                style = if (subduedValue) {
                    COUITheme.textStyles.body2
                } else {
                    COUITheme.textStyles.button
                },
                color = if (subduedValue) {
                    COUITheme.colorScheme.onSurfaceVariantSummary
                } else {
                    COUITheme.colorScheme.primary
                },
            )
        }
    }
}
