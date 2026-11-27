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
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.davidtakac.bura.R
import com.davidtakac.bura.details.common.compose.DetailsHeadline
import com.davidtakac.bura.forecast.parameters.uvindex.UvIndex
import com.davidtakac.bura.forecast.parameters.uvindex.riskString
import com.davidtakac.bura.forecast.parameters.uvindex.valueString
import com.davidtakac.bura.theme.AppTheme

@Composable
fun UvIndexGraphSummary(uvIndex: UvIndex, modifier: Modifier = Modifier) {
    DetailsHeadline(
        title = {
            Row(
                modifier,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    uvIndex.valueString(),
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    uvIndex.riskString(),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.alignByBaseline()
                )
            }
        },
        subtitle = {
            Text(stringResource(R.string.uvindex_screen_headline_subtitle))
        },
        modifier = modifier,
    )
}

@Preview
@Composable
private fun UvIndexGraphSummaryPreview() {
    AppTheme {
        UvIndexGraphSummary(UvIndex(preciseValue = 10.0))
    }
}
