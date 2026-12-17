// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.rosan.installer.domain.session.repository.InstallerSessionRepository
import com.rosan.installer.domain.settings.model.preferences.ThemeState
import com.rosan.installer.ui.family.UiFamilyHost
import com.rosan.installer.ui.family.UiFamilyPageTheme
import com.rosan.installer.ui.family.coui.installer.CouiInstallerPage
import com.rosan.installer.ui.family.coui.settings.config.apply.CouiApplyPage
import com.rosan.installer.ui.family.coui.settings.config.edit.CouiEditPage
import com.rosan.installer.ui.family.coui.settings.home.installer.CouiDefaultInstallerPage
import com.rosan.installer.ui.family.coui.settings.home.priv.CouiPrivPage
import com.rosan.installer.ui.family.coui.settings.preferred.about.CouiAboutPage
import com.rosan.installer.ui.family.coui.settings.preferred.about.CouiOpenSourceLicensePage
import com.rosan.installer.ui.family.coui.settings.preferred.installer.CouiInstallerGlobalSettingsPage
import com.rosan.installer.ui.family.coui.settings.preferred.installer.authorizer.CouiAuthorizerCustPage
import com.rosan.installer.ui.family.coui.settings.preferred.installer.dialog.CouiDialogSettingsPage
import com.rosan.installer.ui.family.coui.settings.preferred.installer.notification.CouiNotificationSettingsPage
import com.rosan.installer.ui.family.coui.settings.preferred.lab.CouiLabPage
import com.rosan.installer.ui.family.coui.settings.preferred.network.CouiNetworkPage
import com.rosan.installer.ui.family.coui.settings.preferred.theme.CouiThemeSettingsPage
import com.rosan.installer.ui.family.coui.settings.preferred.uninstaller.CouiUninstallerGlobalSettingsPage
import com.rosan.installer.ui.feature.settings.SettingsSharedViewModel
import com.rosan.installer.ui.navigation.Route
import com.rosan.installer.ui.theme.InstallerTheme

internal object CouiFamilyHost : UiFamilyHost {
    @Composable
    override fun rememberPageTheme(useAmoled: Boolean): UiFamilyPageTheme {
        val colorScheme = InstallerTheme.colorScheme
        val controller = rememberCouiThemeController(
            config = InstallerTheme.colorConfig,
            useMonet = InstallerTheme.useCouiMonet,
        )
        val useAmoledSurface = useAmoled && InstallerTheme.isDark
        val useBlur = InstallerTheme.useBlur
        val backdropColor = if (useAmoledSurface) Color.Black else controller.currentColors().surface
        return remember(controller, colorScheme, useAmoledSurface, useBlur, backdropColor) {
            UiFamilyPageTheme(backdropColor) { content ->
                CouiInstallerTheme(
                    controller = controller,
                    colorScheme = colorScheme,
                    useAmoledSurface = useAmoledSurface,
                    useBlur = useBlur,
                    content = content,
                )
            }
        }
    }

    @Composable
    override fun InstallerPage(session: InstallerSessionRepository) {
        CouiInstallerPage(session)
    }

    @Composable
    override fun RouteContent(route: Route, uiState: ThemeState, sharedViewModel: SettingsSharedViewModel) {
        val useBlur = uiState.useBlur
        when (route) {
            Route.Main -> CouiMainPageWrapper(uiState, sharedViewModel)
            is Route.EditConfig -> CouiEditPage(id = route.id.takeIf { it != -1L }, useBlur = useBlur)
            is Route.ApplyConfig -> CouiApplyPage(route.id, useBlur)
            Route.About -> CouiAboutPage(useBlur)
            Route.OpenSourceLicense -> CouiOpenSourceLicensePage(useBlur)
            Route.Theme -> CouiThemeSettingsPage()
            Route.Network -> CouiNetworkPage(useBlur)
            Route.InstallerGlobal -> CouiInstallerGlobalSettingsPage(useBlur)
            Route.AuthorizerCust -> CouiAuthorizerCustPage(useBlur)
            Route.DialogSettings -> CouiDialogSettingsPage(useBlur)
            Route.NotificationSettings -> CouiNotificationSettingsPage(useBlur)
            Route.UninstallerGlobal -> CouiUninstallerGlobalSettingsPage(useBlur)
            Route.Lab -> CouiLabPage(useBlur)
            Route.DefaultInstaller -> CouiDefaultInstallerPage(useBlur)
            Route.Priv -> CouiPrivPage(useBlur)
        }
    }
}
