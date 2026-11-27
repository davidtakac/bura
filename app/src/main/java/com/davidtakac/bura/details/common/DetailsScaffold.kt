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

package com.davidtakac.bura.details.common

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.common.compose.FailedToDownloadErrorScreen
import com.davidtakac.bura.common.compose.NoSelectedPlaceErrorScreen
import com.davidtakac.bura.common.compose.OutdatedErrorScreen
import com.davidtakac.bura.details.common.compose.DetailsPageIndicator
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScaffold(
    initialDay: LocalDate?,
    state: DetailsState,
    onTryAgainClick: () -> Unit,
    onSelectPlaceClick: () -> Unit,
    onBackClick: () -> Unit,
    title: @Composable () -> Unit,
    pageLoadingIndicator: @Composable (PaddingValues) -> Unit,
    page: @Composable (PaddingValues, LazyListState, Int) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = title,
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { contentPadding ->
        Crossfade(
            targetState = state,
            modifier = Modifier
                .padding(
                    start = contentPadding.calculateStartPadding(LocalLayoutDirection.current),
                    end = contentPadding.calculateEndPadding(LocalLayoutDirection.current),
                    top = contentPadding.calculateTopPadding(),
                ),
            label = "State crossfade"
        ) {
            val bottomContentPadding = contentPadding.calculateBottomPadding()
            val contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = bottomContentPadding + 16.dp,
            )
            when (it) {
                is DetailsState.Success -> DetailsPager(
                    initialDay = initialDay,
                    days = it.days,
                    modifier = Modifier.fillMaxSize(),
                    page = { listState, idx ->
                        page(contentPadding, listState, idx)
                    }
                )

                DetailsState.Initial,
                DetailsState.Loading -> pageLoadingIndicator(contentPadding)

                DetailsState.FailedToDownload -> FailedToDownloadErrorScreen(
                    modifier = Modifier.padding(bottom = bottomContentPadding).fillMaxSize(),
                    onTryAgainClick = onTryAgainClick
                )

                DetailsState.Outdated -> OutdatedErrorScreen(
                    modifier = Modifier.padding(bottom = bottomContentPadding).fillMaxSize(),
                    onTryAgainClick = onTryAgainClick
                )

                DetailsState.NoSelectedPlace -> NoSelectedPlaceErrorScreen(
                    modifier = Modifier.padding(bottom = bottomContentPadding).fillMaxSize(),
                    onSelectPlaceClick = onSelectPlaceClick
                )
            }
        }
    }
}

@Composable
private fun DetailsPager(
    initialDay: LocalDate?,
    days: List<LocalDate>,
    page: @Composable (LazyListState, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val pagerState = rememberPagerState(initialPage = initialDay?.let { days.indexOf(it) } ?: 0) { days.size }
        val currentIdx by remember { derivedStateOf { pagerState.currentPage } }
        val scope = rememberCoroutineScope()
        DetailsPageIndicator(
            state = days,
            selected = currentIdx,
            onClick = {
                scope.launch {
                    pagerState.animateScrollToPage(days.indexOf(it))
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        var itemIndex by remember { mutableIntStateOf(0) }
        var itemScrollOffset by remember { mutableIntStateOf(0) }
        HorizontalPager(state = pagerState) { idx ->
            val listState = rememberLazyListState()
            LaunchedEffect(itemIndex, itemScrollOffset, idx, currentIdx) {
                if (idx != currentIdx) {
                    listState.scrollToItem(itemIndex, itemScrollOffset)
                }
            }
            LaunchedEffect(listState) {
                snapshotFlow { listState.firstVisibleItemIndex }
                    .distinctUntilChanged()
                    .collect {
                        if (idx == currentIdx) {
                            itemIndex = it
                        }
                    }
            }
            LaunchedEffect(listState) {
                snapshotFlow { listState.firstVisibleItemScrollOffset }
                    .distinctUntilChanged()
                    .collect {
                        if (idx == currentIdx) {
                            itemScrollOffset = it
                        }
                    }
            }
            page(listState, idx)
        }
    }
}
