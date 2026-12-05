// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.page.coui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.core.env.AppConfig
import com.rosan.installer.ui.page.main.settings.config.all.AllViewAction
import com.rosan.installer.ui.page.main.settings.config.all.AllViewModel
import com.rosan.installer.ui.theme.InstallerTheme
import com.rosan.installer.util.help
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardColors
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
private fun CouiTipCard(
    modifier: Modifier = Modifier,
    tipContent: @Composable () -> Unit,
    actionContent: @Composable (() -> Unit)? = null,
) {
    val endPadding = if (actionContent == null) 16.dp else 12.dp

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(
            color = COUITheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
            contentColor = COUITheme.colorScheme.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = endPadding, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                tipContent()
            }

            if (actionContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                actionContent()
            }
        }
    }
}

@Composable
fun CouiWarningCard(isDark: Boolean, message: String) {
    val useMonet = InstallerTheme.useCouiMonet
    Card(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth(),
        colors = CardDefaults.defaultColors(
            color = when {
                useMonet -> COUITheme.colorScheme.errorContainer
                isDark -> Color(0xFF331414)
                else -> Color(0xFFFDEAEA)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = message,
                style = COUITheme.textStyles.body2,
                color = if (useMonet) COUITheme.colorScheme.onErrorContainer else Color(0xFFEA3323),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun CouiScopeTipCard(viewModel: AllViewModel) {
    CouiTipCard(
        tipContent = {
            Text(
                text = stringResource(R.string.scope_tips),
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        },
    ) {
        IconButton(
            modifier = Modifier
                .size(24.dp)
                .padding(start = 2.dp),
            onClick = { viewModel.dispatch(AllViewAction.UserReadScopeTips) },
        ) {
            Icon(
                imageVector = COUIIcons.Close,
                contentDescription = null,
                tint = COUITheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun CouiSettingsTipCard(text: String) {
    CouiTipCard(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        tipContent = {
            Text(
                text = text,
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        },
    )
}

@Composable
fun CouiInstallerTipCard(text: String) {
    CouiTipCard(
        modifier = Modifier.padding(vertical = 8.dp),
        tipContent = {
            Text(
                text = text,
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        },
    )
}

@Composable
fun CouiErrorTextBlock(
    error: Throwable,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = error.help(),
            style = COUITheme.textStyles.body2,
            fontWeight = FontWeight.SemiBold,
            color = COUITheme.colorScheme.error,
        )
        if (AppConfig.isDebug) {
            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = error.stackTraceToString().trim(),
                style = COUITheme.textStyles.footnote1,
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
            )
        }
    }
}

@Composable
fun CouiErrorDisplayCard(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.defaultColors(),
    summary: (@Composable () -> Unit)? = null,
    error: Throwable,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = colors,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (summary != null) {
                summary()
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = COUITheme.colorScheme.dividerLine,
                )
            }
            CouiErrorTextBlock(error = error)
        }
    }
}
