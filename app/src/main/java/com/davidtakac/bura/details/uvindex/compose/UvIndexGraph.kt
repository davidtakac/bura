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

package com.davidtakac.bura.details.uvindex.compose

import android.content.res.Resources
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.details.common.GraphArgs
import com.davidtakac.bura.details.common.LineGraph
import com.davidtakac.bura.details.common.PlotPoint
import com.davidtakac.bura.details.common.ValueTick
import com.davidtakac.bura.details.common.compose.GraphContainer
import com.davidtakac.bura.details.uvindex.UvIndexGraphPoint
import com.davidtakac.bura.details.uvindex.UvIndexGraphs
import com.davidtakac.bura.forecast.parameters.condition.imageBitmap
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import com.davidtakac.bura.forecast.parameters.uvindex.valueString
import com.davidtakac.bura.theme.AppTheme
import java.time.Instant
import kotlin.math.roundToInt

@Composable
fun UvIndexGraph(
    now: Instant,
    points: List<UvIndexGraphPoint>,
    max: UvIndex,
    args: GraphArgs,
    modifier: Modifier = Modifier,
) {
    val resources = LocalResources.current
    val ticks = remember(max, resources) { getValueTicks(max, resources) }
    val plotColors = AppTheme.colors.uvIndexColors(to = max)
    GraphContainer(modifier) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val gradientStart = with(density) { maxHeight.toPx() } - args.bottomGutter
            val gradientEnd = args.topGutter

            val context = LocalContext.current
            LineGraph(
                plotPoints = points.map {
                    PlotPoint(
                        value = it.uvIndex.value.toDouble(),
                        time = it.time.value
                    )
                },
                plotBrush = Brush.verticalGradient(
                    colors = plotColors,
                    startY = gradientStart,
                    endY = gradientEnd
                ),
                plotUnderfillBrush = Brush.verticalGradient(
                    colors = plotColors.map { it.copy(alpha = args.plotFillAlpha) },
                    startY = gradientStart,
                    endY = gradientEnd
                ),
                gutterIcons = points.map {
                    it.condition.imageBitmap(context, args.icons, args.gutterIconSize)
                },
                valueTicks = ticks,
                valueFormatter = {
                    UvIndex(it).valueString(args.numberFormat)
                },
                drawMin = false,
                now = now,
                args = args,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun getValueTicks(
    max: UvIndex,
    resources: Resources
): List<ValueTick> {
    val ticks = (0..UvIndex.Risk.Extreme.bound)
        .map { tick ->
            ValueTick(
                tick.toDouble(),
                label = when (tick) {
                    UvIndex.Risk.Low.bound -> resources.getString(R.string.uv_index_risk_low)
                    UvIndex.Risk.Moderate.bound -> resources.getString(R.string.uv_index_risk_moderate)
                    UvIndex.Risk.High.bound -> resources.getString(R.string.uv_index_risk_high)
                    UvIndex.Risk.VeryHigh.bound -> resources.getString(R.string.uv_index_risk_very_high)
                    UvIndex.Risk.Extreme.bound -> resources.getString(R.string.uv_index_risk_extreme)
                    else -> null
                }
            )
        }
        .toMutableList()

    val requiredTicksUntilTop = 2
    val lastTick = ticks.last().value.roundToInt()
    val ticksUntilTop = lastTick - max.value
    if (ticksUntilTop <= 0) {
        repeat(requiredTicksUntilTop - ticksUntilTop) {
            ticks.add(ValueTick(lastTick.toDouble() + it + 1))
        }
    }

    return ticks
}

@Preview
@Composable
private fun UvIndexGraphPreview(
    @PreviewParameter(UvIndexGraphsPreviewParameterProvider ::class) providedState: Pair<String, UvIndexGraphs>
) {
    val state = providedState.second
    AppTheme {
        Surface {
            Column {
                Text(providedState.first)
                UvIndexGraph(
                    now = state.now,
                    points = state.graphs.first().points,
                    args = GraphArgs.rememberDefaultArgs(),
                    max = state.max,
                    modifier = Modifier.width(400.dp).height(300.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun UvIndexGraphPreviewRtl(
    @PreviewParameter(UvIndexGraphsPreviewParameterProvider::class) providedState: Pair<String, UvIndexGraphs>
) {
    val state = providedState.second
    AppTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface {
                Column {
                    Text(providedState.first)
                    UvIndexGraph(
                        now = state.now,
                        points = state.graphs.first().points,
                        args = GraphArgs.rememberDefaultArgs(),
                        max = state.max,
                        modifier = Modifier.width(400.dp).height(300.dp)
                    )
                }
            }
        }
    }
}
