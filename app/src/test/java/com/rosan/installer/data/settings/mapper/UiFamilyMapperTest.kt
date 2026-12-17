// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.data.settings.mapper

import com.rosan.installer.domain.settings.model.preferences.theme.UiFamily
import kotlin.test.Test
import kotlin.test.assertEquals

class UiFamilyMapperTest {
    @Test
    fun storedFamilyTakesPrecedenceOverLegacyKeys() {
        assertEquals(
            UiFamily.MATERIAL3,
            resolveUiFamily(storedFamily = "MATERIAL3", legacyUseMiuix = true, legacyUiStyle = "COUI"),
        )
        assertEquals(
            UiFamily.MIUIX,
            resolveUiFamily(storedFamily = "MIUIX", legacyUseMiuix = false, legacyUiStyle = "COUI"),
        )
        assertEquals(
            UiFamily.COUI,
            resolveUiFamily(storedFamily = "COUI", legacyUseMiuix = true, legacyUiStyle = "MATERIAL3"),
        )
    }

    @Test
    fun legacyUiStyleMigratesWhenFamilyIsMissing() {
        assertEquals(UiFamily.COUI, resolveUiFamily(storedFamily = null, legacyUseMiuix = false, legacyUiStyle = "COUI"))
        assertEquals(UiFamily.MIUIX, resolveUiFamily(storedFamily = null, legacyUseMiuix = false, legacyUiStyle = "MIUIX"))
        assertEquals(
            UiFamily.MATERIAL3,
            resolveUiFamily(storedFamily = null, legacyUseMiuix = true, legacyUiStyle = "MATERIAL3"),
        )
    }

    @Test
    fun legacyMiuixKeySelectsMiuixWhenFamilyIsMissing() {
        assertEquals(UiFamily.MIUIX, resolveUiFamily(storedFamily = null, legacyUseMiuix = true))
    }

    @Test
    fun legacyMaterialKeySelectsMaterial3WhenFamilyIsMissing() {
        assertEquals(UiFamily.MATERIAL3, resolveUiFamily(storedFamily = null, legacyUseMiuix = false))
    }

    @Test
    fun missingKeysSelectCoui() {
        assertEquals(UiFamily.COUI, resolveUiFamily(storedFamily = null, legacyUseMiuix = null))
    }

    @Test
    fun unknownFamilyFallsBackToLegacyKey() {
        assertEquals(UiFamily.MIUIX, resolveUiFamily(storedFamily = "COLOROS", legacyUseMiuix = true))
        assertEquals(UiFamily.COUI, resolveUiFamily(storedFamily = "COLOROS", legacyUseMiuix = null))
    }

    @Test
    fun legacyKeyMirrorsMiuixSelection() {
        assertEquals(true, UiFamily.MIUIX.toLegacyUseMiuix())
        assertEquals(false, UiFamily.MATERIAL3.toLegacyUseMiuix())
        assertEquals(false, UiFamily.COUI.toLegacyUseMiuix())
    }
}
