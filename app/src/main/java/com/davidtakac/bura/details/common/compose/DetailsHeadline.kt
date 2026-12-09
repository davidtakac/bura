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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.common.compose.TextSkeleton
import com.davidtakac.bura.theme.AppTheme

@Composable
fun DetailsHeadline(
    title: @Composable () -> Unit,
    subtitle: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // TODO: Why does this work to size the icon properly? Investigate
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(IntrinsicSize.Min)
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.displaySmall,
                content = title
            )
        }
        CompositionLocalProvider(
            LocalTextStyle provides MaterialTheme.typography.bodyLarge,
            LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
            content = subtitle
        )
    }
}

@Composable
fun DetailsHeadlineSkeleton(
    shimmerColor: State<Color>,
    modifier: Modifier = Modifier
) {
    DetailsHeadline(
        title = {
            TextSkeleton(
                color = shimmerColor,
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.width(120.dp)
            )
        },
        subtitle = {
            TextSkeleton(
                color = shimmerColor,
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.width(150.dp)
            )
        },
        modifier = modifier,
    )
}

@Preview
@Composable
private fun DetailsHeadlinePreview() {
    AppTheme {
        DetailsHeadline(
            title = { Text("20°") },
            subtitle = { Text("Celsius (°C)") }
        )
    }
}
