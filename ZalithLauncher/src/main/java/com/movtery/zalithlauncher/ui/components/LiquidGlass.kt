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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass

@Composable
fun Modifier.liquidGlassReflection(): Modifier {
    val reflection = remember {
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.11f),
            0.18f to Color.White.copy(alpha = 0.025f),
            0.58f to Color(0xFFB58BFF).copy(alpha = 0.025f),
            1f to Color.Transparent
        )
    }
    return drawBehind { drawRect(reflection) }
}

@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape,
    color: Color,
    tintOpacity: Float = 0.46f,
    shadowElevation: Dp = 8.dp,
    enabled: Boolean = true
): Modifier {
    val surfaceColor = influencedByBackgroundColor(
        color = color,
        influencedAlpha = LauncherSettings.launcherBackgroundOpacity.state / 100f * tintOpacity,
        enabled = enabled
    )
    val reflection = remember {
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.13f),
            0.16f to Color.White.copy(alpha = 0.045f),
            0.52f to Color(0xFFB58BFF).copy(alpha = 0.035f),
            1f to Color.Black.copy(alpha = 0.09f)
        )
    }
    val edge = remember {
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.28f),
            0.48f to Color.White.copy(alpha = 0.07f),
            1f to Color(0xFFB58BFF).copy(alpha = 0.18f)
        )
    }

    return this
        .shadow(shadowElevation, shape, clip = false)
        .clip(shape)
        .background(surfaceColor, shape)
        .backgroundGlass(
            blur = LauncherSettings.backgroundBlur.state,
            color = surfaceColor,
            enabled = enabled
        )
        .drawBehind { drawRect(reflection) }
        .border(1.dp, edge, shape)
}

