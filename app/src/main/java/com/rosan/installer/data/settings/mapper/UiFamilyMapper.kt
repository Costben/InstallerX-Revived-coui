// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.data.settings.mapper

import com.rosan.installer.domain.settings.model.preferences.theme.UiFamily

/**
 * Resolve the stored UI family.
 *
 * Older versions and their backups may only store [legacyUiStyle] (v2.4.x COUI builds) or
 * [legacyUseMiuix] (earlier upstream builds), so they are consulted in order when [storedFamily]
 * is missing or unknown. Fresh installs default to [UiFamily.COUI].
 */
internal fun resolveUiFamily(
    storedFamily: String?,
    legacyUseMiuix: Boolean?,
    legacyUiStyle: String? = null,
): UiFamily = UiFamily.fromValueOrNull(storedFamily)
    ?: UiFamily.fromValueOrNull(legacyUiStyle)
    ?: when (legacyUseMiuix) {
        true -> UiFamily.MIUIX
        false -> UiFamily.MATERIAL3
        null -> UiFamily.COUI
    }

/** The value written to the legacy Miuix key so older versions and their restores keep the same UI family. */
internal fun UiFamily.toLegacyUseMiuix(): Boolean = this == UiFamily.MIUIX
