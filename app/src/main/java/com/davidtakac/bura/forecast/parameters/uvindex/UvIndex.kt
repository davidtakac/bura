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

package com.davidtakac.bura.forecast.parameters.uvindex

import java.util.Locale
import java.util.Objects
import kotlin.math.roundToInt

class UvIndex(val preciseValue: Double) : Comparable<UvIndex> {
    val value: Int = preciseValue.roundToInt()

    val risk: Risk = Risk.entries.last { value >= it.min }

    enum class Risk(val min: Int, val max: Int?) {
        Low(min = 0, max = 2),
        Moderate(min = 3, max = 5),
        High(min = 6, max = 7),
        VeryHigh(min = 8, max = 10),
        Extreme(min = 11, max = null)
    }

    override fun compareTo(other: UvIndex): Int = value.compareTo(other.value)

    override fun equals(other: Any?): Boolean =
        other is UvIndex && other.value == value

    override fun hashCode(): Int = Objects.hash(value)

    override fun toString(): String = "${String.format(Locale.ROOT, "%.2f", preciseValue)} ($risk)"
}