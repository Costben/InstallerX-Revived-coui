// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.domain.settings.model.preferences.theme

/**
 * Options that only apply to the COUI 17 UI family.
 *
 * @property useMonet Whether COUI generates its palette from the key color.
 * @property useDialog Whether the COUI installer is shown as a centered dialog instead of a bottom sheet.
 */
data class CouiOptions(
    val useMonet: Boolean = false,
    val useDialog: Boolean = false,
)
