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

package com.davidtakac.bura.summary.uvindex

import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndexPeriod
import java.time.LocalTime
import java.time.ZonedDateTime

fun getUvIndexSummary(
    now: ZonedDateTime,
    uvIndexPeriod: UvIndexPeriod
): UvIndexSummary? {
    val nowInstant = now.toInstant()
    val nowUvIndex = uvIndexPeriod[nowInstant]?.uvIndex ?: return null
    val protectionSpan = uvIndexPeriod
        .dayPeriodOn(now.toLocalDate())
        ?.getSunProtectionSpan(nowInstant)
        ?: return null
    return UvIndexSummary(
        now = nowUvIndex,
        max = UvIndex(
            preciseValue = uvIndexPeriod
                .maximum.value
                .coerceAtLeast(minimumValue = UvIndex.Risk.Extreme.bound)
                .toDouble()
        ),
        sunProtectionSpan = protectionSpan
    )
}

data class UvIndexSummary(
    val now: UvIndex,
    val max: UvIndex,
    val sunProtectionSpan: SunProtectionSpan
)

sealed interface SunProtectionSpan {
    data class FromUntil(
        val startInclusive: LocalTime,
        val endExclusive: LocalTime
    ) : SunProtectionSpan

    data class Until(val endExclusive: LocalTime) : SunProtectionSpan

    data object UntilEndOfPeriod : SunProtectionSpan

    data class FromUntilEndOfPeriod(val startInclusive: LocalTime) : SunProtectionSpan

    data object None : SunProtectionSpan
}