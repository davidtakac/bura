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

import com.davidtakac.bura.details.common.GraphTime
import com.davidtakac.bura.forecast.parameters.condition.Condition
import com.davidtakac.bura.forecast.parameters.condition.ConditionMoment
import com.davidtakac.bura.forecast.parameters.condition.ConditionPeriod
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndexMoment
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndexPeriod
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime

fun getUvIndexGraphs(
    now: ZonedDateTime,
    uvIndexPeriod: UvIndexPeriod,
    condPeriod: ConditionPeriod
): UvIndexGraphs? {
    val uvIndexDays = uvIndexPeriod.dayPeriodsFrom(now.toLocalDate()) ?: return null
    val conditionDays = condPeriod.dayPeriodsFrom(now.toLocalDate()) ?: return null
    return UvIndexGraphs(
        now = now.toInstant(),
        max = uvIndexPeriod.maximum,
        graphs = getGraphs(
            now = now,
            uvIndexDays = uvIndexDays,
            conditionDays = conditionDays
        )
    )
}

private fun getGraphs(
    now: ZonedDateTime,
    uvIndexDays: List<UvIndexPeriod>,
    conditionDays: List<ConditionPeriod>
): List<UvIndexGraph> = buildList {
    for (i in uvIndexDays.indices) {
        add(
            getGraph(
                now = now,
                uvIndexDay = uvIndexDays[i],
                conditionDay = conditionDays[i],
            )
        )
    }
}

private fun getGraph(
    now: ZonedDateTime,
    uvIndexDay: UvIndexPeriod,
    conditionDay: ConditionPeriod
): UvIndexGraph = UvIndexGraph(
    day = uvIndexDay.first().timeZdt.toLocalDate(),
    points = buildList {
        for (i in uvIndexDay.indices) {
            add(
                getPoint(
                    now = now,
                    uvIndexMoment = uvIndexDay[i],
                    conditionMoment = conditionDay[i]
                )
            )
        }
    }
)

private fun getPoint(
    now: ZonedDateTime,
    uvIndexMoment: UvIndexMoment,
    conditionMoment: ConditionMoment
): UvIndexGraphPoint = UvIndexGraphPoint(
    time = GraphTime(uvIndexMoment.timeZdt, now.toInstant()),
    uvIndex = uvIndexMoment.uvIndex,
    condition = conditionMoment.condition,
)

data class UvIndexGraphs(
    val now: Instant,
    val max: UvIndex,
    val graphs: List<UvIndexGraph>
)

data class UvIndexGraph(
    val day: LocalDate,
    val points: List<UvIndexGraphPoint>
)

data class UvIndexGraphPoint(
    val time: GraphTime,
    val uvIndex: UvIndex,
    val condition: Condition
)
