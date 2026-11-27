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

package com.davidtakac.bura.summary.uvindex.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.common.compose.rememberDateTimeHourMinuteFormatter
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import com.davidtakac.bura.forecast.parameters.uvindex.riskString
import com.davidtakac.bura.forecast.parameters.uvindex.valueString
import com.davidtakac.bura.summary.common.compose.SummaryTile
import com.davidtakac.bura.summary.uvindex.SunProtectionSpan
import com.davidtakac.bura.summary.uvindex.UvIndexSummary
import com.davidtakac.bura.theme.AppTheme
import java.time.LocalTime

@Composable
fun UvIndexSummary(
    state: UvIndexSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = rememberDateTimeHourMinuteFormatter()
    SummaryTile(
        label = { Text(text = stringResource(R.string.uv_index)) },
        value = { Text(text = state.now.valueString()) },
        supportingValue = { Text(text = state.now.riskString()) },
        bottom = {
            Column {
                AppleUvIndexScale(
                    now = state.now,
                    max = state.max,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (state.sunProtectionSpan) {
                        is SunProtectionSpan.FromUntil -> {
                            val from = formatter.format(state.sunProtectionSpan.startInclusive)
                            val until = formatter.format(state.sunProtectionSpan.endExclusive)
                            stringResource(R.string.uv_index_protection_value_from_until, from, until)
                        }

                        is SunProtectionSpan.FromUntilEndOfPeriod -> {
                            val from = formatter.format(state.sunProtectionSpan.startInclusive)
                            stringResource(R.string.uv_index_protection_value_from, from)
                        }

                        is SunProtectionSpan.Until -> {
                            val until = formatter.format(state.sunProtectionSpan.endExclusive)
                            stringResource(R.string.uv_index_protection_value_until, until)
                        }

                        SunProtectionSpan.UntilEndOfPeriod ->
                            stringResource(R.string.uv_index_protection_value_until_end_of_day)

                        SunProtectionSpan.None ->
                            stringResource(R.string.uv_index_protection_value_none)
                    }
                )
            }
        },
        onClick = onClick,
        modifier = modifier
    )
}

@Preview
@Composable
private fun UvIndexSummaryPreview() {
    AppTheme {
        Surface {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp)
                    .size(200.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                UvIndexSummary(
                    state = UvIndexSummary(
                        now = UvIndex(0.0),
                        max = UvIndex(11.0),
                        sunProtectionSpan = SunProtectionSpan.FromUntil(
                            startInclusive = LocalTime.parse("08:00"),
                            endExclusive = LocalTime.parse("20:00")
                        )
                    ),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                UvIndexSummary(
                    state = UvIndexSummary(
                        now = UvIndex(12.0),
                        max = UvIndex(16.0),
                        sunProtectionSpan = SunProtectionSpan.Until(
                            endExclusive = LocalTime.parse("20:00")
                        )
                    ),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                UvIndexSummary(
                    state = UvIndexSummary(
                        now = UvIndex(9.0),
                        max = UvIndex(11.0),
                        sunProtectionSpan = SunProtectionSpan.UntilEndOfPeriod
                    ),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}