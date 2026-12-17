// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
@file:OptIn(ExperimentalCOUIApi::class)

package com.rosan.installer.ui.family.coui.settings.preferred.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.util.author
import com.rosan.installer.R
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.core.ExperimentalCOUIApi
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalDismissState
import io.github.suqi8.coui.kmp.window.WindowDialog

@Composable
fun CouiLibrariesContainer(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    libraries: Libs?,
) {
    val uriHandler = LocalUriHandler.current
    var selectedLibrary by remember { mutableStateOf<Library?>(null) }
    var showLicenseDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
    ) {
        item { Spacer(modifier = Modifier.size(16.dp)) }
        items(libraries?.libraries ?: listOf()) { library ->
            CouiLibraryCard(
                library = library,
                onClick = {
                    selectedLibrary = library
                    showLicenseDialog = true
                },
            )
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }

    selectedLibrary?.let { library ->
        val licenseSummary = stringResource(
            R.string.license,
            library.licenses.joinToString(", ") { it.name },
        )

        WindowDialog(
            show = showLicenseDialog,
            title = library.name,
            summary = licenseSummary,
            onDismissRequest = { showLicenseDialog = false },
            onDismissFinished = { selectedLibrary = null },
        ) {
            val dismissState = LocalDismissState.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DialogDefaults.insideMargin.width)
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(library.licenses.toList()) { license ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.defaultColors(
                                color = COUITheme.colorScheme.secondaryContainer,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = license.name,
                                    style = COUITheme.textStyles.title4,
                                    color = COUITheme.colorScheme.primary,
                                    modifier = Modifier.clickable {
                                        license.url?.let { uriHandler.openUri(it) }
                                    },
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = license.licenseContent ?: stringResource(R.string.no_license_text),
                                    style = COUITheme.textStyles.body2,
                                    color = COUITheme.colorScheme.onSurfaceContainer,
                                )
                            }
                        }
                    }
                }

                DialogButtonBar(
                    modifier = Modifier.padding(top = 8.dp),
                    negative = if (!library.website.isNullOrBlank()) {
                        DialogButtonBarAction(
                            text = stringResource(R.string.visit_home_page),
                            onClick = { uriHandler.openUri(library.website!!) },
                        )
                    } else {
                        null
                    },
                    positive = DialogButtonBarAction(
                        text = stringResource(R.string.close),
                        onClick = { dismissState?.invoke() ?: run { showLicenseDialog = false } },
                        recommended = true,
                    ),
                )
            }
        }
    }
}

@Composable
private fun CouiLibraryCard(library: Library, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
        cornerRadius = CardDefaults.GroupCornerRadius,
        weight = CardDefaults.GroupWeight,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = library.name,
                    style = COUITheme.textStyles.title3,
                    fontWeight = FontWeight.SemiBold,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp),
                )
                library.artifactVersion?.let {
                    Text(
                        text = it,
                        style = COUITheme.textStyles.body2,
                        color = COUITheme.colorScheme.onSurfaceSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = library.author,
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.onSurfaceVariantSummary,
            )

            Spacer(modifier = Modifier.height(10.dp))

            library.licenses.forEach { license ->
                Card(
                    colors = CardDefaults.defaultColors(
                        color = COUITheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                        contentColor = COUITheme.colorScheme.onSurface,
                    ),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(
                            text = license.name,
                            color = COUITheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
