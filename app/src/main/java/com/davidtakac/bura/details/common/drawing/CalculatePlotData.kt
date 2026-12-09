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

package com.davidtakac.bura.details.common.drawing

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.LayoutDirection
import com.davidtakac.bura.details.common.GraphArgs
import com.davidtakac.bura.details.common.PlotPoint
import java.time.Instant
import java.time.LocalTime
import java.time.temporal.ChronoUnit

fun measurePlotPoints(
    now: Instant,
    points: List<PlotPoint>,
    absMin: Double,
    absMax: Double,
    size: Size,
    layoutDirection: LayoutDirection,
    args: GraphArgs,
): MeasuredPlot {
    val measuredPoints = mutableListOf<MeasuredPlotPoint>()
    val measuredTimeMarkers = mutableListOf<MeasuredTimeMarker>()
    var minPoint: MeasuredPlotPoint? = null
    var maxPoint: MeasuredPlotPoint? = null
    var nowPoint: MeasuredPlotPoint? = null

    val times = points.map { it.time }
    val firstInstant = times.first().toInstant()
    val lastInstant = times.last().toInstant()

    val plotWidth = size.width - args.endGutter - args.startGutter
    val plotHeight = size.height - args.topGutter - args.bottomGutter
    val xOffset = if (layoutDirection == LayoutDirection.Ltr) args.startGutter else args.endGutter - args.startGutter
    val yOffset = args.topGutter
    val totalSeconds = ChronoUnit.SECONDS.between(firstInstant, lastInstant)

    // Times in the dataset can be assumed to be multiples of 5 minutes, hence the step
    // This should save resources compared to iterating over each second
    for (secondsAbsolute in firstInstant.epochSecond..lastInstant.epochSecond step 300) {
        // For each step, see if there's an eligible point to be measured
        points
            .indexOfFirst { it.time.toInstant() == Instant.ofEpochSecond(secondsAbsolute) }
            .takeUnless { it < 0 }
            ?.let { idx ->
                val point = points[idx]
                val percent = (point.value - absMin) / (absMax - absMin)
                // Flip is necessary because Canvas coordinate system is top to bottom, while real
                // world graphs are bottom to top
                val percentFromBottom = 1 - percent
                val y = ((percentFromBottom * plotHeight) + yOffset).toFloat()

                val pointSeconds = secondsAbsolute - firstInstant.epochSecond
                val percentOfTotal = if (layoutDirection == LayoutDirection.Ltr) pointSeconds / totalSeconds.toFloat() else 1 - (pointSeconds / totalSeconds.toFloat())
                val x = percentOfTotal * plotWidth + xOffset

                val measuredPlotPoint = MeasuredPlotPoint(idx, x, y, point)
                measuredPoints.add(measuredPlotPoint)

                if (point.value < (minPoint?.point?.value ?: Double.MAX_VALUE)) minPoint = measuredPlotPoint
                if (point.value > (maxPoint?.point?.value ?: Double.MIN_VALUE)) maxPoint = measuredPlotPoint
                if (point.time.toInstant() == now.truncatedTo(ChronoUnit.HOURS)) nowPoint = measuredPlotPoint

                val seconds = secondsAbsolute - times.first().toInstant().epochSecond
                val time = Instant.ofEpochSecond(secondsAbsolute).atZone(times.first().zone).toLocalTime()
                val measuredTimeMarker = if (seconds == 0L) {
                    MeasuredTimeMarker(solid = true, time = time, x = x)
                } else if (seconds == totalSeconds) {
                    MeasuredTimeMarker(solid = true, time = null, x = x)
                } else if (time.run { minute == 0 && hour in listOf(6, 12, 18) }) {
                    MeasuredTimeMarker(solid = false, time = time, x = x)
                } else {
                    null
                }
                measuredTimeMarker?.let(measuredTimeMarkers::add)
            }
    }

    return MeasuredPlot(
        points = measuredPoints,
        timeMarkers = measuredTimeMarkers,
        min = minPoint,
        max = maxPoint,
        now = nowPoint
    )
}

data class MeasuredPlot(
    val points: List<MeasuredPlotPoint>,
    val timeMarkers: List<MeasuredTimeMarker>,
    val min: MeasuredPlotPoint?,
    val max: MeasuredPlotPoint?,
    val now: MeasuredPlotPoint?,
)

data class MeasuredPlotPoint(
    val idx: Int,
    val x: Float,
    val y: Float,
    val point: PlotPoint,
)

data class MeasuredTimeMarker(
    val solid: Boolean,
    val time: LocalTime?,
    val x: Float,
)
