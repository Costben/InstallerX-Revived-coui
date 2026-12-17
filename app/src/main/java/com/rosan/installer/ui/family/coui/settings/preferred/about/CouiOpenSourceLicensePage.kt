// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.preferred.about

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.rosan.installer.R
import com.rosan.installer.ui.navigation.LocalNavigator
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiScaffold
import com.rosan.installer.ui.family.coui.widgets.CouiSmallTopAppBar
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouiOpenSourceLicensePage(useBlur: Boolean) {
    val navigator = LocalNavigator.current
    val libraries by produceLibraries(R.raw.aboutlibraries)
    val scrollBehavior = COUIScrollBehavior()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    CouiScaffold(
        useBlur = useBlur,
        topBar = {
            CouiSmallTopAppBar(
                title = stringResource(id = R.string.open_source_license),
                useBlur = useBlur,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    CouiBackButton(onClick = { navigator.pop() })
                },
            )
        },
    ) { paddingValues ->
        CouiLibrariesContainer(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = horizontalSafeInsets.calculateStartPadding(layoutDirection),
                top = paddingValues.calculateTopPadding(),
                end = horizontalSafeInsets.calculateEndPadding(layoutDirection),
                bottom = paddingValues.calculateBottomPadding(),
            ),
            libraries = libraries,
        )
    }
}
