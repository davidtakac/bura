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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.davidtakac.bura.R
import com.davidtakac.bura.common.compose.animateShimmerColorAsState
import com.davidtakac.bura.details.common.GraphArgs
import com.davidtakac.bura.details.common.compose.DetailsPageIndicatorSkeleton
import com.davidtakac.bura.details.common.compose.DetailsScaffold
import com.davidtakac.bura.navigation.DetailsDestination

@Composable
fun UvIndexDetailsScreen(
    initialPage: Int,
    state: UvIndexDetailsState,
    onDetailsDestinationClick: (DetailsDestination) -> Unit,
    onTryAgainClick: () -> Unit,
    onSelectPlaceClick: () -> Unit,
    onBackClick: () -> Unit
) {
    DetailsScaffold(
        initialPage = initialPage,
        destinationId = UvIndexDetailsDestinationDefinition.id,
        state = state.detailsState,
        onDetailsDestinationClick = onDetailsDestinationClick,
        onTryAgainClick = onTryAgainClick,
        onSelectPlaceClick = onSelectPlaceClick,
        onBackClick = onBackClick,
        title = { Text(stringResource(R.string.uvindex_screen_title)) },
        pageLoadingIndicator = {
            UvIndexDetailsScreenSkeleton(
                pageContentPadding = it,
                modifier = Modifier.fillMaxSize(),
            )
        },
        pageContent = { contentPadding, listState, page ->
            UvIndexDetailsPage(
                listState = listState,
                contentPadding = contentPadding,
                now = (state as UvIndexDetailsState.Success).uvIndexGraphs.now,
                summary = state.uvIndexGraphSummaries[page],
                graph = state.uvIndexGraphs.graphs[page],
                max = state.uvIndexGraphs.max,
                args = GraphArgs.rememberDefaultArgs()
            )
        }
    )
}

@Composable
private fun UvIndexDetailsScreenSkeleton(
    pageContentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val shimmerColor = animateShimmerColorAsState()
        DetailsPageIndicatorSkeleton(
            color = shimmerColor,
            modifier = Modifier.fillMaxWidth()
        )
        HorizontalDivider()
        UvIndexDetailsPageSkeleton(
            shimmerColor = shimmerColor,
            contentPadding = pageContentPadding,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}
