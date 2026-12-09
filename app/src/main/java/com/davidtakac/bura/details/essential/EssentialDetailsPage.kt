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

package com.davidtakac.bura.details.essential

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.common.compose.TextSkeleton
import com.davidtakac.bura.common.compose.rememberDateTimeHourMinuteFormatter
import com.davidtakac.bura.details.common.GraphArgs
import com.davidtakac.bura.details.common.compose.DetailsCredit
import com.davidtakac.bura.details.common.compose.DetailsHeadlineSkeleton
import com.davidtakac.bura.details.common.compose.DetailsSectionLabel
import com.davidtakac.bura.details.common.compose.GraphSkeleton
import com.davidtakac.bura.details.essential.pop.PopGraph
import com.davidtakac.bura.details.essential.pop.compose.PopGraph
import com.davidtakac.bura.details.essential.precipitation.PrecipitationGraph
import com.davidtakac.bura.details.essential.precipitation.PrecipitationTotal
import com.davidtakac.bura.details.essential.precipitation.compose.PrecipitationBullets
import com.davidtakac.bura.details.essential.precipitation.compose.PrecipitationGraph
import com.davidtakac.bura.details.essential.precipitation.compose.TodayPrecipitationBullets
import com.davidtakac.bura.details.essential.temperature.ScrubbedTemperatureGraphPoint
import com.davidtakac.bura.details.essential.temperature.TemperatureGraph
import com.davidtakac.bura.details.essential.temperature.TemperatureGraphSummary
import com.davidtakac.bura.details.essential.temperature.compose.TemperatureGraph
import com.davidtakac.bura.details.essential.temperature.compose.TemperatureGraphSummary
import com.davidtakac.bura.forecast.parameters.condition.image
import com.davidtakac.bura.forecast.parameters.precipitation.MixedPrecipitation
import com.davidtakac.bura.forecast.parameters.temperature.Temperature
import com.davidtakac.bura.forecast.parameters.temperature.string
import java.time.Instant
import kotlin.math.roundToInt

private val verticalSpacing = 24.dp
private val graphLabelSpacing = 8.dp

@Composable
fun EssentialDetailsPage(
    listState: LazyListState,
    contentPadding: PaddingValues,
    now: Instant,
    summary: TemperatureGraphSummary,
    temperatureGraph: TemperatureGraph,
    minTemp: Temperature,
    maxTemp: Temperature,
    temperatureArgs: GraphArgs,
    popGraph: PopGraph,
    popArgs: GraphArgs,
    precipGraph: PrecipitationGraph,
    precipArgs: GraphArgs,
    precipMax: MixedPrecipitation,
    precipitationTotal: PrecipitationTotal
) {
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column {
                // TODO: Extract this into a file
                var scrubbedPoint: ScrubbedTemperatureGraphPoint? by remember { mutableStateOf(null) }
                var tooltipSize by remember { mutableStateOf(IntSize.Zero) }
                scrubbedPoint?.let { scrubbedPoint ->
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .onSizeChanged { tooltipSize = it }
                                .offset {
                                    val xCenteredOnTooltip = scrubbedPoint.x - tooltipSize.width / 2
                                    val xCoerced = xCenteredOnTooltip//.coerceIn(tooltipSize.width.toFloat() / 8, constraints.maxWidth.toFloat() - tooltipSize.width / 2)
                                    IntOffset(xCoerced.roundToInt(), 0)
                                },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                rememberDateTimeHourMinuteFormatter().format(scrubbedPoint.point.time.value),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.height(IntrinsicSize.Min)
                            ) {
                                Image(
                                    scrubbedPoint.point.condition.image(),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxHeight().aspectRatio(1f)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    scrubbedPoint.point.temperature.string(),
                                    style = MaterialTheme.typography.displaySmall
                                )
                            }
                        }
                    }
                } ?: TemperatureGraphSummary(summary)

                Spacer(Modifier.height(verticalSpacing))
                TemperatureGraph(
                    now = now,
                    points = temperatureGraph.points,
                    min = minTemp,
                    max = maxTemp,
                    onScrub = { scrubbedPoint = it },
                    onScrubStop = { scrubbedPoint = null },
                    args = temperatureArgs,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(graphLabelSpacing)) {
                DetailsSectionLabel(stringResource(R.string.cond_screen_pop))
                PopGraph(
                    now = now,
                    points = popGraph.points,
                    args = popArgs,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(graphLabelSpacing)) {
                DetailsSectionLabel(stringResource(R.string.cond_screen_precip))
                PrecipitationGraph(
                    now = now,
                    points = precipGraph.points,
                    max = precipMax,
                    args = precipArgs,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            when (precipitationTotal) {
                is PrecipitationTotal.OtherDay -> PrecipitationBullets(
                    state = precipitationTotal.total,
                    modifier = Modifier.fillMaxWidth()
                )

                is PrecipitationTotal.Today -> TodayPrecipitationBullets(
                    state = precipitationTotal,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            DetailsCredit(Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun EssentialGraphPageLoadingIndicator(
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
            Column(verticalArrangement = Arrangement.spacedBy(graphLabelSpacing)) {
                TextSkeleton(
                    color = shimmerColor,
                    shape = MaterialTheme.shapes.small,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.width(160.dp)
                )
                GraphSkeleton(
                    shimmerColor = shimmerColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}