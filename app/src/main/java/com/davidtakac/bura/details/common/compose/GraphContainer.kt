/*
 * Copyright 2024 David Takač
 *
 * This file is part of Bura.
 *
 * Bura is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
 *
 * Bura is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Bura. If not, see <https://www.gnu.org/licenses/>.
 */

package com.davidtakac.bura.details.common.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

private const val graphAspectRatio = 4f / 3f

@Composable
fun GraphContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .aspectRatio(graphAspectRatio)
            .border(
                width = Dp.Hairline,
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            .clip(MaterialTheme.shapes.large)
            .then(modifier),
    ) {
        content()
    }
}

@Composable
fun GraphSkeleton(
    shimmerColor: State<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .aspectRatio(graphAspectRatio)
            .background(shape = MaterialTheme.shapes.large, color = shimmerColor.value)
            .then(modifier)
    )
}
