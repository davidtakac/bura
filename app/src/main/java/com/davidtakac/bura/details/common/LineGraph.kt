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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.davidtakac.bura.details.common.drawing.MeasuredPlotPoint
import com.davidtakac.bura.details.common.drawing.closePlotFillPath
import com.davidtakac.bura.details.common.drawing.drawGutterIcon
import com.davidtakac.bura.details.common.drawing.drawLabeledPoint
import com.davidtakac.bura.details.common.drawing.drawMeasuredTickLabel
import com.davidtakac.bura.details.common.drawing.drawPastOverlayWithPoint
import com.davidtakac.bura.details.common.drawing.drawPlot
import com.davidtakac.bura.details.common.drawing.drawPlotLinePath
import com.davidtakac.bura.details.common.drawing.drawTimeAxis
import com.davidtakac.bura.details.common.drawing.drawTimeMarkers
import com.davidtakac.bura.details.common.drawing.drawVerticalAxis
import com.davidtakac.bura.details.common.drawing.measurePlotPoints
import java.time.Instant
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.abs

@Composable
fun LineGraph(
    plotPoints: List<PlotPoint>,
    plotBrush: Brush,
    gutterIcons: List<ImageBitmap>,
    valueTicks: List<ValueTick>,
    valueFormatter: (Double) -> String,
    // TODO: Relocate this under the Modifier if it will really remain optional, although I doubt it
    onScrub: (x: Float, idx: Int) -> Unit = { _, _ -> },
    onScrubStop: () -> Unit = {},
    now: Instant,
    args: GraphArgs,
    modifier: Modifier = Modifier,
    drawMin: Boolean = true,
    drawMax: Boolean = true,
    plotUnderfillBrush: Brush? = null,
) {
    val haptics = LocalHapticFeedback.current
    var scrubbedPoint: MeasuredPlotPoint? by remember { mutableStateOf(null) }
    LaunchedEffect(scrubbedPoint) {
        val scrubbedPoint = scrubbedPoint
        if (scrubbedPoint != null) {
            onScrub(scrubbedPoint.x, scrubbedPoint.idx)
        } else {
            onScrubStop()
        }
    }

    BoxWithConstraints(modifier) {
        val size = Size(width = constraints.maxWidth.toFloat(), height = constraints.maxHeight.toFloat())
        val layoutDirection = LocalLayoutDirection.current
        val measuredPlot = remember(now, plotPoints, size, layoutDirection, args) {
            measurePlotPoints(
                now = now,
                points = plotPoints,
                absMin = valueTicks.minOf { it.value },
                absMax = valueTicks.maxOf { it.value },
                size = size,
                layoutDirection = layoutDirection,
                args = args
            )
        }
        fun Float.toScrubbedPoint(): MeasuredPlotPoint {
            val scrubbedX = coerceIn(0f, size.width - args.endGutter)
            var minDeltaX = Float.MAX_VALUE
            var closestPointIdx = 0

            measuredPlot.points.forEachIndexed { idx, point ->
                val deltaX = scrubbedX - point.x
                if (abs(deltaX) < minDeltaX) {
                    minDeltaX = deltaX
                    closestPointIdx = idx
                }
            }

            return if (minDeltaX == 0f) {
                // Case where the user hits a point exactly
                measuredPlot.points[closestPointIdx].copy(x = scrubbedX)
            } else {
                // TODO: Fix this for RTL
                // Case where the user hits a spot between points
                val p1 = measuredPlot.points[closestPointIdx]
                val p2 = if (minDeltaX < 0f) {
                    measuredPlot.points[closestPointIdx - 1]
                } else {
                    measuredPlot.points[closestPointIdx + 1]
                }
                val scrubbedY = p1.y + (scrubbedX - p1.x) * (p2.y - p1.y) / (p2.x - p1.x)
                p1.copy(x = scrubbedX, y = scrubbedY)
            }
        }
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            scrubbedPoint = it.x.toScrubbedPoint()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDragEnd = {
                            scrubbedPoint = null
                        },
                        onDrag = { change, _ ->
                            scrubbedPoint = change.position.x.toScrubbedPoint()
                        }
                    )
                }
        ) {
            val verticalAxisDrawLater = drawVerticalAxis(
                valueTicks = valueTicks,
                args = args,
                valueFormatter = valueFormatter
            )

            drawPlot(
                measuredPlot = measuredPlot,
                args = args,
                plotBrush = plotBrush,
                plotUnderfillBrush = plotUnderfillBrush,
            )

            drawTimeMarkers(
                timeMarkers = measuredPlot.timeMarkers,
                args = args
            )

            // Draw gutter icons
            measuredPlot.points.forEachIndexed { idx, pt ->
                drawGutterIcon(idx, pt.x, gutterIcons[idx], args)
            }

            // Draw min and max
            measuredPlot.min?.takeIf { drawMin }?.let {
                drawLabeledPoint(
                    label = valueFormatter(it.point.value),
                    center = Offset(it.x, it.y),
                    args = args,
                )
            }

            measuredPlot.max?.takeIf { drawMax }?.let {
                drawLabeledPoint(
                    label = valueFormatter(it.point.value),
                    center = Offset(it.x, it.y),
                    args = args,
                )
            }

            verticalAxisDrawLater.measuredTickLabels.forEach {
                drawMeasuredTickLabel(args, it)
            }

            measuredPlot.now?.let {
                drawPastOverlayWithPoint(nowCenter = Offset(it.x, it.y), args)
            }
        }
        scrubbedPoint?.let { Offset(it.x, it.y).round() }?.let {
            // TODO: Generalize centering the scrub line and dot indicator
            Box(
                Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .offset { IntOffset(it.x - ((0.5).dp.roundToPx()), 0) }
                    .background(Color.Red)
            )
            Box(
                Modifier
                    .size(16.dp)
                    .offset { IntOffset(it.x - 8.dp.roundToPx(), it.y - 8.dp.roundToPx()) }
                    .border(width = 1.dp, color = Color.Blue, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.fillMaxHeight().width(1.dp).background(Color.Blue))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color.Blue))
            }
        }
    }
}

private fun DrawScope.drawHorizontalAxisAndPlot(
    plotPoints: List<PlotPoint>,
    plotBrush: Brush,
    plotUnderfillBrush: Brush?,
    gutterIcons: List<ImageBitmap>,
    valueFormatter: (Double) -> String,
    min: Double,
    drawMin: Boolean,
    max: Double,
    drawMax: Boolean,
    now: Instant,
    args: GraphArgs
): HorizontalAxisDrawLater {
    val range = max - min
    val plotPath = Path()
    val plotFillPath = Path()
    fun movePlot(x: Float, y: Float) {
        with(plotPath) { if (isEmpty) moveTo(x, y) else lineTo(x, y) }
        with(plotFillPath) { if (isEmpty) moveTo(x, y) else lineTo(x, y) }
    }

    var minCenter: Pair<Offset, Double>? = null
    var maxCenter: Pair<Offset, Double>? = null
    var nowCenter: Offset? = null
    var lastX = 0f

    drawTimeAxis(
        times = plotPoints.map { it.time },
        args = args
    ) { i, x, calcY ->
        // Temperature line
        val point = plotPoints.getOrNull(i) ?: return@drawTimeAxis
        val y = calcY((point.value - min) / range).top
        movePlot(x, y)
        lastX = x

        // Min, max and now indicators are drawn after the plot so they're on top of it
        if (point.value < (minCenter?.second ?: Double.MAX_VALUE)) minCenter = Offset(x, y) to point.value
        if (point.value > (maxCenter?.second ?: Double.MIN_VALUE)) maxCenter = Offset(x, y) to point.value
        if (point.time.toInstant() == now.truncatedTo(ChronoUnit.HOURS)) nowCenter = Offset(x, y)

        // Condition icons
        drawGutterIcon(i, x, gutterIcons[i], args)
    }

    drawPlotLinePath(lastX, args) {
        drawPath(
            plotPath,
            brush = plotBrush,
            style = Stroke(
                width = args.plotWidth,
                join = StrokeJoin.Round,
                cap = StrokeCap.Square
            )
        )
    }

    plotUnderfillBrush?.let {
        closePlotFillPath(plotFillPath, lastX, args)
        drawPath(
            plotFillPath,
            brush = it
        )
    }

    minCenter?.takeIf { drawMin }?.let { (offset, value) ->
        drawLabeledPoint(
            label = valueFormatter(value),
            center = offset,
            args = args,
        )
    }
    maxCenter?.takeIf { drawMax }?.let { (offset, value) ->
        drawLabeledPoint(
            label = valueFormatter(value),
            center = offset,
            args = args,
        )
    }

    return HorizontalAxisDrawLater(nowCenter)
}

data class PlotPoint(
    val value: Double,
    val time: ZonedDateTime,
)

data class ValueTick(
    val value: Double,
    val label: String? = null,
)