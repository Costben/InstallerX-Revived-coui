// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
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
     * Solid ColorOS 17 six-tooth settings gear matching [COUIIcons.Settings]'s silhouette and optical bounds,
     * built from [COUIIcons.DualTone.SettingsGear]'s outer contour with an EvenOdd circular center cutout.
     */
    private val SettingsFill: ImageVector by lazy {
        val gearOuter = "M9.226,5.302Q9.586,3.85 10.223,2.413Q12.0,1.9 13.777,2.413Q14.414,3.85 14.774,5.302" +
            "Q15.55,5.851 16.414,6.248Q17.851,5.834 19.414,5.668Q20.747,6.95 21.191,8.745" +
            "Q20.265,10.016 19.188,11.054Q19.1,12.0 19.188,12.946Q20.265,13.984 21.191,15.255" +
            "Q20.747,17.05 19.414,18.332Q17.851,18.166 16.414,17.752Q15.55,18.149 14.774,18.698" +
            "Q14.414,20.15 13.777,21.587Q12.0,22.1 10.223,21.587Q9.586,20.15 9.226,18.698" +
            "Q8.45,18.149 7.586,17.752Q6.149,18.166 4.586,18.332Q3.253,17.05 2.809,15.255" +
            "Q3.735,13.984 4.812,12.946Q4.9,12.0 4.812,11.054Q3.735,10.016 2.809,8.745" +
            "Q3.253,6.95 4.586,5.668Q6.149,5.834 7.586,6.248Q8.45,5.851 9.226,5.302Z"
        val centerHole = "M8.15,12A3.85,3.85 0 1,0 15.85,12A3.85,3.85 0 1,0 8.15,12Z"
        ImageVector.Builder(
            name = "CouiNavIcons.SettingsFill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            group(
                pivotX = 12f,
                pivotY = 12f,
                scaleX = 0.96f,
                scaleY = 0.96f,
            ) {
                addPath(
                    pathData = addPathNodes(gearOuter + centerHole),
                    fill = SolidColor(Color.Black),
                    fillAlpha = 1f,
                    pathFillType = PathFillType.EvenOdd,
                )
            }
        }.build()
    }
}
