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

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.common.compose.FailedToDownloadErrorScreen
import com.davidtakac.bura.common.compose.NoSelectedPlaceErrorScreen
import com.davidtakac.bura.common.compose.OutdatedErrorScreen
import com.davidtakac.bura.details.common.DetailsState
import com.davidtakac.bura.details.essential.EssentialDetailsDestination
import com.davidtakac.bura.details.uvindex.UvIndexDetailsDestination
import com.davidtakac.bura.navigation.DetailsDestination
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScaffold(
    initialPage: Int,
    destinationId: String,
    state: DetailsState,
    onDetailsDestinationClick: (DetailsDestination) -> Unit,
    onTryAgainClick: () -> Unit,
    onSelectPlaceClick: () -> Unit,
    onBackClick: () -> Unit,
    title: @Composable () -> Unit,
    pageLoadingIndicator: @Composable (PaddingValues) -> Unit,
    pageContent: @Composable (PaddingValues, LazyListState, Int) -> Unit,
) {
    var initialPageOfClickedDetailsDestination by remember { mutableIntStateOf(initialPage) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    DetailsTitle(
                        initialPageOfClickedDestination = initialPageOfClickedDetailsDestination,
                        currentDestinationId = destinationId,
                        onDetailsDestinationClick = onDetailsDestinationClick,
                        title = title,
                    )
                },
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
                    initialPage = initialPage,
                    days = it.days,
                    modifier = Modifier.fillMaxSize(),
                    onPageChange = {
                        initialPageOfClickedDetailsDestination = it
                    },
                    pageContent = { listState, idx ->
                        pageContent(contentPadding, listState, idx)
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
    initialPage: Int,
    days: List<LocalDate>,
    pageContent: @Composable (LazyListState, Int) -> Unit,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val pagerState = rememberPagerState(initialPage = initialPage) { days.size }
        val currentIdx by remember { derivedStateOf { pagerState.currentPage } }
        LaunchedEffect(currentIdx) { onPageChange(currentIdx) }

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
            pageContent(listState, idx)
        }
    }
}

@Composable
private fun DetailsTitle(
    initialPageOfClickedDestination: Int,
    currentDestinationId: String,
    onDetailsDestinationClick: (DetailsDestination) -> Unit,
    title: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val rotationDegrees by animateFloatAsState(targetValue = if (expanded) 180f else 0f)
    Row(
        modifier = Modifier.clip(MaterialTheme.shapes.small).clickable { expanded = !expanded },
        verticalAlignment = Alignment.CenterVertically
    ) {
        title()
        Icon(
            painterResource(R.drawable.arrow_drop_down),
            contentDescription = null,
            modifier = Modifier.rotate(rotationDegrees)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            rememberDropdownMenuItems(currentDestinationId, initialPageOfClickedDestination).forEach {
                DropdownMenuItem(
                    leadingIcon = {
                        if (it.isCurrentDestination) Icon(
                            painterResource(R.drawable.check),
                            contentDescription = null
                        )
                    },
                    text = { Text(stringResource(it.title)) },
                    onClick = {
                        if (it.destination.definition.id != currentDestinationId) {
                            onDetailsDestinationClick(it.destination)
                        }
                        expanded = !expanded
                    }
                )
            }
        }
    }
}

private data class DropdownMenuItemState(
    val destination: DetailsDestination,
    val isCurrentDestination: Boolean,
    @StringRes val title: Int
) {
    constructor(destination: DetailsDestination, currentDestinationId: String, title: Int) :
            this(
                destination = destination,
                isCurrentDestination = destination.definition.id == currentDestinationId,
                title = title
            )
}

@Composable
private fun rememberDropdownMenuItems(
    currentDestinationId: String,
    initialPageOfClickedDestination: Int
) =
    remember(currentDestinationId, initialPageOfClickedDestination) {
        listOf(
            DropdownMenuItemState(
                destination = EssentialDetailsDestination(initialPageOfClickedDestination),
                currentDestinationId = currentDestinationId,
                title = R.string.cond_screen_title
            ),
            DropdownMenuItemState(
                destination = UvIndexDetailsDestination(initialPageOfClickedDestination),
                currentDestinationId = currentDestinationId,
                title = R.string.uvindex_screen_title
            )
        )
    }
