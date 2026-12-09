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

package com.davidtakac.bura.details.essential

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davidtakac.bura.navigation.DetailsDestination
import com.davidtakac.bura.navigation.DetailsDestinationDefinition
import java.time.LocalDate

object EssentialDetailsDestinationDefinition : DetailsDestinationDefinition {
    override val id: String = "essential-details"
}

class EssentialDetailsDestination(initialDay: LocalDate? = null) :
    DetailsDestination(EssentialDetailsDestinationDefinition, initialDay)

@Composable
fun EssentialDetailsDestination(
    initialDay: LocalDate?,
    onSelectPlaceClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val viewModel =
        viewModel<EssentialDetailsViewModel>(factory = EssentialDetailsViewModel.Factory)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.getGraphs()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    EssentialDetailsScreen(
        initialDay = initialDay,
        state = viewModel.state.collectAsState().value,
        onTryAgainClick = viewModel::getGraphs,
        onSelectPlaceClick = onSelectPlaceClick,
        onBackClick = onBackClick
    )
}