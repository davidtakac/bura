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

package com.davidtakac.bura.details.uvindex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.details.common.GraphArgs
import com.davidtakac.bura.details.common.compose.DetailsCredit
import com.davidtakac.bura.details.common.compose.DetailsCreditSkeleton
import com.davidtakac.bura.details.common.compose.DetailsHeadlineSkeleton
import com.davidtakac.bura.details.common.compose.GraphSkeleton
import com.davidtakac.bura.details.uvindex.compose.UvIndexGraph
import com.davidtakac.bura.details.uvindex.compose.UvIndexGraphSummary
import com.davidtakac.bura.details.uvindex.compose.UvIndexProtectionSpan
import com.davidtakac.bura.details.uvindex.compose.UvIndexProtectionSpanSkeleton
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import java.time.Instant

private val verticalSpacing = 24.dp

@Composable
fun UvIndexDetailsPage(
    listState: LazyListState,
    contentPadding: PaddingValues,
    now: Instant,
    summary: UvIndexGraphSummary,
    graph: UvIndexGraph,
    max: UvIndex,
    args: GraphArgs
) {
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            UvIndexGraphSummary(
                uvIndex = summary.representative,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            UvIndexGraph(
                now = now,
                points = graph.points,
                max = max,
                args = args,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            UvIndexProtectionSpan(
                temporal = summary.temporal,
                span = summary.sunProtectionSpan,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            DetailsCredit()
        }
    }
}

@Composable
fun UvIndexDetailsPageSkeleton(
    shimmerColor: State<Color>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        userScrollEnabled = false,
        contentPadding = contentPadding
    ) {
        item {
            DetailsHeadlineSkeleton(
                shimmerColor = shimmerColor,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            GraphSkeleton(
                shimmerColor = shimmerColor,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            UvIndexProtectionSpanSkeleton(
                shimmerColor = shimmerColor,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            DetailsCreditSkeleton(
                shimmerColor = shimmerColor,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
