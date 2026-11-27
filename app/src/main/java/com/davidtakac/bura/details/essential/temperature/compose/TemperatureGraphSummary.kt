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

package com.davidtakac.bura.details.essential.temperature.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.common.compose.HighLowText
import com.davidtakac.bura.details.common.compose.DetailsHeadline
import com.davidtakac.bura.details.essential.temperature.TemperatureGraphSummary
import com.davidtakac.bura.forecast.parameters.condition.Condition
import com.davidtakac.bura.forecast.parameters.condition.image
import com.davidtakac.bura.forecast.parameters.temperature.Temperature
import com.davidtakac.bura.forecast.parameters.temperature.string
import com.davidtakac.bura.theme.AppTheme
import java.time.LocalDate

@Composable
fun TemperatureGraphSummary(state: TemperatureGraphSummary, modifier: Modifier = Modifier) {
    DetailsHeadline(
        title = {
           Row {
               when (state.nowTemp) {
                   null -> {
                       Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                           Text(state.maxTemp.string())
                           Text(
                               text = state.minTemp.string(),
                               color = MaterialTheme.colorScheme.onSurfaceVariant
                           )
                       }
                   }
                   else -> Text(text = state.nowTemp.string())
               }
               Image(
                   painter = state.condition.image(),
                   contentDescription = null,
                   modifier = Modifier.fillMaxHeight().aspectRatio(1f)
               )
           }
        },
        subtitle = {
            when (state.nowTemp) {
                null -> when {
                    state.minTemp.unit == Temperature.Unit.DegreesCelsius -> Text(stringResource(R.string.cond_screen_temp_unit_celsius))
                    else -> Text(stringResource(R.string.cond_screen_temp_unit_fahrenheit))
                }

                else -> HighLowText(
                    high = state.maxTemp.string(),
                    low = state.minTemp.string()
                )
            }
        },
        modifier = modifier,
    )
}

@Preview
@Composable
private fun TemperatureGraphSummaryTodayPreview() {
    AppTheme {
        Surface {
            TemperatureGraphSummary(
                state = TemperatureGraphSummary(
                    day = LocalDate.parse("1970-01-03"),
                    minTemp = Temperature(10.0, Temperature.Unit.DegreesCelsius),
                    maxTemp = Temperature(30.0, Temperature.Unit.DegreesCelsius),
                    condition = Condition(wmoCode = 53, isDay = true),
                    nowTemp = Temperature(15.0, Temperature.Unit.DegreesCelsius),
                ),
                modifier = Modifier
                    .width(400.dp)
                    .padding(16.dp)
            )
        }
    }
}

@Preview
@Composable
private fun TemperatureGraphSummaryDayPreview() {
    AppTheme {
        Surface {
            TemperatureGraphSummary(
                state = TemperatureGraphSummary(
                    day = LocalDate.parse("1970-01-03"),
                    minTemp = Temperature(10.0, Temperature.Unit.DegreesCelsius),
                    maxTemp = Temperature(30.0, Temperature.Unit.DegreesCelsius),
                    condition = Condition(wmoCode = 53, isDay = true),
                    nowTemp = null,
                ),
                modifier = Modifier
                    .width(400.dp)
                    .padding(16.dp)
            )
        }
    }
}