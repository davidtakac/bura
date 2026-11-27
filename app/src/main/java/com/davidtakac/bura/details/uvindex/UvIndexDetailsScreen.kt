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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.davidtakac.bura.R
import com.davidtakac.bura.details.common.DetailsScaffold
import com.davidtakac.bura.details.common.GraphArgs
import java.time.LocalDate

@Composable
fun UvIndexDetailsScreen(
    initialDay: LocalDate?,
    state: UvIndexDetailsState,
    onTryAgainClick: () -> Unit,
    onSelectPlaceClick: () -> Unit,
    onBackClick: () -> Unit
) {
    DetailsScaffold(
        initialDay = initialDay,
        state = state.detailsState,
        onTryAgainClick = onTryAgainClick,
        onSelectPlaceClick = onSelectPlaceClick,
        onBackClick = onBackClick,
        title = { Text(stringResource(R.string.uvindex_screen_title)) },
        pageLoadingIndicator = {
            // TODO: Actual loading indicator for UVI
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        },
        page = { contentPadding, listState, page ->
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