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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.common.compose.rememberDateTimeDomMonthYearFormatter
import com.davidtakac.bura.common.compose.rememberDateTimeHourMinuteFormatter
import com.davidtakac.bura.details.uvindex.UvIndexDayTemporal
import com.davidtakac.bura.summary.uvindex.SunProtectionSpan

@Composable
fun UvIndexProtectionSpan(
    temporal: UvIndexDayTemporal,
    span: SunProtectionSpan,
    modifier: Modifier = Modifier
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        Text(
            when (temporal) {
                is UvIndexDayTemporal.Today -> stringResource(
                    R.string.uvindex_value_now_with_time,
                    rememberDateTimeHourMinuteFormatter().format(temporal.dateTime.toLocalTime())
                )
                is UvIndexDayTemporal.OtherDay -> rememberDateTimeDomMonthYearFormatter()
                    .format(temporal.dateTime.toLocalDate())
            },
            style = MaterialTheme.typography.titleSmall
        )
        val timeFormatter = rememberDateTimeHourMinuteFormatter()
        Text(
            when (span) {
                is SunProtectionSpan.FromUntil -> stringResource(
                    if (temporal is UvIndexDayTemporal.Today) {
                        R.string.uv_index_protection_value_long_today_from_until
                    } else {
                        R.string.uv_index_protection_value_long_from_until
                    },
                    timeFormatter.format(span.startInclusive),
                    timeFormatter.format(span.endExclusive)
                )
                is SunProtectionSpan.FromUntilEndOfPeriod -> stringResource(
                    if (temporal is UvIndexDayTemporal.Today) {
                        R.string.uv_index_protection_value_long_today_from
                    } else {
                        R.string.uv_index_protection_value_long_from
                    },
                    timeFormatter.format(span.startInclusive)
                )
                is SunProtectionSpan.Until -> stringResource(
                    R.string.uv_index_protection_value_long_until,
                    timeFormatter.format(span.endExclusive)
                )
                SunProtectionSpan.UntilEndOfPeriod -> stringResource(
                    R.string.uv_index_protection_value_long_until_end_of_day
                )
                SunProtectionSpan.None -> stringResource(
                    if (temporal is UvIndexDayTemporal.Today) {
                        R.string.uv_index_protection_value_today_none
                    } else {
                        R.string.uv_index_protection_value_long_none
                    }
                )
            }
        )
    }
}
