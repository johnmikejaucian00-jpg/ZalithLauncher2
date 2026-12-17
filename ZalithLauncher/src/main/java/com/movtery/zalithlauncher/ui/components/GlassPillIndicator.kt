/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TabIndicatorScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass

@Composable
fun GlassPillIndicator(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    color: Color = MaterialTheme.colorScheme.secondaryContainer,
    blur: Int = LauncherSettings.backgroundBlur.state,
) {
    val glassColor = color.copy(alpha = color.alpha * 0.58f)
    val highlight = remember {
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.12f),
            0.48f to Color.Transparent,
            1f to Color.Black.copy(alpha = 0.08f)
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(glassColor, shape)
            .backgroundGlass(blur, glassColor)
            .drawWithContent {
                drawContent()
                drawRect(highlight)
            }
            .border(
                1.dp,
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.28f),
                    0.5f to Color.White.copy(alpha = 0.07f),
                    1f to Color(0xFFB58BFF).copy(alpha = 0.18f)
                ),
                shape
            )
    )
}

@Composable
fun TabIndicatorScope.GlassTabIndicator(
    selectedTabIndex: Int,
) {
    GlassPillIndicator(
        modifier = Modifier
            .tabIndicatorOffset(selectedTabIndex)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 3.dp)
    )
}
