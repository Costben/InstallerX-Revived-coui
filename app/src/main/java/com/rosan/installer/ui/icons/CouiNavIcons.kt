// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Notes
import io.github.suqi8.coui.kmp.icon.extended.NotesFill
import io.github.suqi8.coui.kmp.icon.extended.Recent
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.icon.line.History
import io.github.suqi8.coui.kmp.icon.line.NavHome
import io.github.suqi8.coui.kmp.icon.solid.NavHome

/**
 * Paired linear (unselected) and solid (selected) navigation icons for the COUI bottom bar and rail,
 * reusing native [COUIIcons] assets wherever both variants exist.
 */
object CouiNavIcons {
    val HomeUnselected: ImageVector get() = COUIIcons.Line.NavHome
    val HomeSelected: ImageVector get() = COUIIcons.Solid.NavHome

    val ConfigUnselected: ImageVector get() = COUIIcons.Notes
    val ConfigSelected: ImageVector get() = COUIIcons.NotesFill

    val HistoryUnselected: ImageVector get() = COUIIcons.Line.History
    val HistorySelected: ImageVector get() = COUIIcons.Recent

    val SettingsUnselected: ImageVector get() = COUIIcons.Settings
    val SettingsSelected: ImageVector get() = SettingsFill

    /**
     * Solid ColorOS hexagonal settings icon matching [COUIIcons.Settings]'s outer contour and center hole.
     */
    private val SettingsFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "CouiNavIcons.SettingsFill",
            defaultWidth = 24.0f.dp,
            defaultHeight = 24.0f.dp,
            viewportWidth = 1239.6f,
            viewportHeight = 1239.6f,
        ).apply {
            group(scaleY = -1.0f, translationY = 1239.6f) {
                addPath(
                    pathData = listOf(
                        // Outer rounded hexagon contour from COUIIcons.Regular.Settings
                        PathNode.MoveTo(643.8f, 108.3f),
                        PathNode.QuadTo(653.8f, 110.3f, 666.8f, 116.3f),
                        PathNode.QuadTo(679.8f, 122.3f, 694.8f, 131.3f),
                        PathNode.LineTo(712.8f, 141.3f),
                        PathNode.LineTo(993.8f, 299.3f),
                        PathNode.QuadTo(1023.8f, 316.3f, 1037.3f, 324.8f),
                        PathNode.QuadTo(1050.8f, 333.3f, 1059.8f, 343.3f),
                        PathNode.QuadTo(1077.8f, 362.3f, 1084.8f, 386.3f),
                        PathNode.QuadTo(1088.8f, 398.3f, 1089.8f, 418.3f),
                        PathNode.QuadTo(1090.8f, 438.3f, 1090.8f, 465.3f),
                        PathNode.VerticalTo(774.3f),
                        PathNode.QuadTo(1090.8f, 801.3f, 1089.8f, 820.8f),
                        PathNode.QuadTo(1088.8f, 840.3f, 1084.8f, 852.3f),
                        PathNode.QuadTo(1077.8f, 875.3f, 1059.8f, 896.3f),
                        PathNode.QuadTo(1051.8f, 905.3f, 1038.3f, 913.8f),
                        PathNode.QuadTo(1024.8f, 922.3f, 1005.8f, 932.3f),
                        PathNode.LineTo(993.8f, 939.3f),
                        PathNode.LineTo(712.8f, 1098.3f),
                        PathNode.QuadTo(690.8f, 1111.3f, 673.3f, 1119.8f),
                        PathNode.QuadTo(655.8f, 1128.3f, 643.8f, 1130.3f),
                        PathNode.QuadTo(619.8f, 1136.3f, 595.8f, 1130.3f),
                        PathNode.QuadTo(583.8f, 1128.3f, 566.3f, 1119.8f),
                        PathNode.QuadTo(548.8f, 1111.3f, 526.8f, 1098.3f),
                        PathNode.LineTo(245.8f, 939.3f),
                        PathNode.QuadTo(238.8f, 935.3f, 230.8f, 931.3f),
                        PathNode.QuadTo(213.8f, 921.3f, 200.3f, 912.8f),
                        PathNode.QuadTo(186.8f, 904.3f, 179.8f, 896.3f),
                        PathNode.QuadTo(161.8f, 875.3f, 154.8f, 852.3f),
                        PathNode.QuadTo(150.8f, 840.3f, 149.8f, 820.8f),
                        PathNode.QuadTo(148.8f, 801.3f, 148.8f, 774.3f),
                        PathNode.VerticalTo(465.3f),
                        PathNode.QuadTo(148.8f, 438.3f, 149.8f, 418.3f),
                        PathNode.QuadTo(150.8f, 398.3f, 154.8f, 386.3f),
                        PathNode.QuadTo(161.8f, 362.3f, 179.8f, 343.3f),
                        PathNode.QuadTo(187.8f, 334.3f, 201.8f, 325.3f),
                        PathNode.QuadTo(215.8f, 316.3f, 234.8f, 305.3f),
                        PathNode.LineTo(245.8f, 299.3f),
                        PathNode.LineTo(526.8f, 141.3f),
                        PathNode.LineTo(544.8f, 131.3f),
                        PathNode.QuadTo(559.8f, 122.3f, 572.8f, 116.3f),
                        PathNode.QuadTo(585.8f, 110.3f, 595.8f, 108.3f),
                        PathNode.QuadTo(619.8f, 103.3f, 643.8f, 108.3f),
                        PathNode.Close,
                        // Center circular cutout
                        PathNode.MoveTo(819.8f, 619.3f),
                        PathNode.QuadTo(819.8f, 674.3f, 792.8f, 719.8f),
                        PathNode.QuadTo(765.8f, 765.3f, 720.3f, 792.3f),
                        PathNode.QuadTo(674.8f, 819.3f, 619.8f, 819.3f),
                        PathNode.QuadTo(565.8f, 819.3f, 519.8f, 792.3f),
                        PathNode.QuadTo(473.8f, 765.3f, 446.8f, 719.8f),
                        PathNode.QuadTo(419.8f, 674.3f, 419.8f, 619.3f),
                        PathNode.QuadTo(419.8f, 565.3f, 446.8f, 519.3f),
                        PathNode.QuadTo(473.8f, 473.3f, 519.8f, 446.3f),
                        PathNode.QuadTo(565.8f, 419.3f, 619.8f, 419.3f),
                        PathNode.QuadTo(674.8f, 419.3f, 720.3f, 446.3f),
                        PathNode.QuadTo(765.8f, 473.3f, 792.8f, 519.3f),
                        PathNode.QuadTo(819.8f, 565.3f, 819.8f, 619.3f),
                        PathNode.Close,
                    ),
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1f,
                    pathFillType = PathFillType.EvenOdd,
                )
            }
        }.build()
    }
}
