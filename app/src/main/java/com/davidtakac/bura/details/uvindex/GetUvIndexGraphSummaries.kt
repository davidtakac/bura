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

import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndexPeriod
import com.davidtakac.bura.summary.uvindex.SunProtectionSpan
import java.time.LocalDate
import java.time.ZonedDateTime

fun getUvIndexGraphSummaries(
    now: ZonedDateTime,
    uvIndexPeriod: UvIndexPeriod
): List<UvIndexGraphSummary>? {
    val uvIndexDays = uvIndexPeriod.dayPeriodsFrom(now.toLocalDate()) ?: return null
    return uvIndexDays.map { uvIndexDay ->
        val date = uvIndexDay.first().timeZdt.toLocalDate()
        var isToday = false
        val nowInstant = now.toInstant()
        val representative = uvIndexDay[nowInstant]?.uvIndex?.also { isToday = true } ?: uvIndexDay.maximum
        val protectionSpan = uvIndexDay.getSunProtectionSpan(if (isToday) nowInstant else uvIndexDay.first().timeInstant)!!
        UvIndexGraphSummary(date, representative, protectionSpan)
    }
}

data class UvIndexGraphSummary(
    val day: LocalDate,
    val representative: UvIndex,
    val sunProtectionSpan: SunProtectionSpan,
)
