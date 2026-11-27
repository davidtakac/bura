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

import com.davidtakac.bura.details.common.previews.GraphPreviewDstSwitch
import com.davidtakac.bura.details.common.previews.GraphPreviewNowPosition
import com.davidtakac.bura.details.common.previews.GraphPreviewValues
import com.davidtakac.bura.details.common.previews.GraphsPreviewParameterProvider
import com.davidtakac.bura.details.uvindex.UvIndexGraphs
import com.davidtakac.bura.details.uvindex.getUvIndexGraphs
import com.davidtakac.bura.forecast.parameters.condition.Condition
import com.davidtakac.bura.forecast.parameters.condition.ConditionMoment
import com.davidtakac.bura.forecast.parameters.condition.ConditionPeriod
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndexMoment
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndexPeriod
import java.time.ZonedDateTime
import kotlin.random.Random

class UvIndexGraphsPreviewParameterProvider : GraphsPreviewParameterProvider<UvIndexGraphs>(
    graphPreviewValues = listOf(GraphPreviewValues.Random(from = 0.0, until = 16.0))
) {
    override fun generateGraphs(
        times: List<ZonedDateTime>,
        nowPosition: GraphPreviewNowPosition,
        dstSwitch: GraphPreviewDstSwitch,
        values: GraphPreviewValues
    ): UvIndexGraphs {
        val uvIndexPeriod = UvIndexPeriod(
            times.map {
                UvIndexMoment(
                    timeZdt = it,
                    uvIndex = UvIndex(
                        preciseValue = when (values) {
                            is GraphPreviewValues.Flat -> values.value
                            is GraphPreviewValues.Random -> Random.nextDouble(values.from, values.until)
                        },
                    )
                )
            }
        )
        val condPeriod = ConditionPeriod(
            times.map {
                ConditionMoment(
                    timeZdt = it,
                    condition = Condition(
                        wmoCode = 0,
                        isDay = it.toLocalTime().hour >= 7
                    )
                )
            }
        )
        return getUvIndexGraphs(
            now = getNow(times, nowPosition),
            uvIndexPeriod = uvIndexPeriod,
            condPeriod = condPeriod
        )!!
    }
}
