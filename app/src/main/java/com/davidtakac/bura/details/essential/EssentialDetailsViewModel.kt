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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.davidtakac.bura.App
import com.davidtakac.bura.common.util.launchCatching
import com.davidtakac.bura.details.common.DetailsState
import com.davidtakac.bura.details.essential.pop.PopGraphs
import com.davidtakac.bura.details.essential.pop.getPopGraphs
import com.davidtakac.bura.details.essential.precipitation.PrecipitationGraphs
import com.davidtakac.bura.details.essential.precipitation.PrecipitationTotal
import com.davidtakac.bura.details.essential.precipitation.getPrecipitationGraphs
import com.davidtakac.bura.details.essential.precipitation.getPrecipitationTotals
import com.davidtakac.bura.details.essential.temperature.TemperatureGraphSummary
import com.davidtakac.bura.details.essential.temperature.TemperatureGraphs
import com.davidtakac.bura.details.essential.temperature.getTemperatureGraphSummaries
import com.davidtakac.bura.details.essential.temperature.getTemperatureGraphs
import com.davidtakac.bura.forecast.ForecastRepository
import com.davidtakac.bura.forecast.units.SelectedUnitsRepository
import com.davidtakac.bura.places.selected.SelectedPlaceRepository
import com.davidtakac.bura.unexpectederror.UnexpectedErrorSetter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant

class EssentialDetailsViewModel(
    private val placeRepo: SelectedPlaceRepository,
    private val unitsRepo: SelectedUnitsRepository,
    private val forecastRepo: ForecastRepository,
    private val unexpectedErrorSetter: UnexpectedErrorSetter
) : ViewModel() {
    private val _state = MutableStateFlow<EssentialDetailsState>(EssentialDetailsState.Initial)
    val state = _state.asStateFlow()

    fun getGraphs() {
        viewModelScope.launchCatching(unexpectedErrorSetter) {
            if (_state.value == EssentialDetailsState.Loading) {
                return@launchCatching
            }
            if (_state.value !is EssentialDetailsState.Success) {
                _state.value = EssentialDetailsState.Loading
            }
            _state.value = getState()
        }
    }

    private suspend fun getState(): EssentialDetailsState {
        val location = placeRepo.getSelectedPlace()?.location ?: return EssentialDetailsState.NoSelectedPlace
        val units = unitsRepo.getSelectedUnits()
        val now = Instant.now().atZone(location.timeZone)
        val forecast = forecastRepo.get(location, units) ?: return EssentialDetailsState.FailedToDownload

        val tempGraphSummaries = getTemperatureGraphSummaries(
            now = now,
            tempPeriod = forecast.temperature,
            condPeriod = forecast.condition
        ) ?: return EssentialDetailsState.Outdated

        val tempGraphs = getTemperatureGraphs(
            now = now,
            tempPeriod = forecast.temperature,
            condPeriod = forecast.condition
        ) ?: return EssentialDetailsState.Outdated

        val popGraphs = getPopGraphs(
            now = now,
            popPeriod = forecast.pop,
            conditionPeriod = forecast.condition
        ) ?: return EssentialDetailsState.Outdated

        val precipGraphs = getPrecipitationGraphs(
            now = now,
            precipPeriod = forecast.precipitation,
            condPeriod = forecast.condition
        ) ?: return EssentialDetailsState.Outdated

        val precipTotals = getPrecipitationTotals(
            now = now,
            precipPeriod = forecast.precipitation
        ) ?: return EssentialDetailsState.Outdated

        return EssentialDetailsState.Success(
            tempGraphSummaries = tempGraphSummaries,
            tempGraphs = tempGraphs,
            popGraphs = popGraphs,
            precipGraphs = precipGraphs,
            precipTotals = precipTotals
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val container = (checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as App).container
                return EssentialDetailsViewModel(
                    container.selectedPlaceRepo,
                    container.selectedUnitsRepo,
                    container.forecastRepo,
                    container.unexpectedErrorSetter
                ) as T
            }
        }
    }
}

sealed interface EssentialDetailsState {
    val detailsState: DetailsState

    data class Success(
        val tempGraphSummaries: List<TemperatureGraphSummary>,
        val tempGraphs: TemperatureGraphs,
        val popGraphs: PopGraphs,
        val precipGraphs: PrecipitationGraphs,
        val precipTotals: List<PrecipitationTotal>,
    ) : EssentialDetailsState {
        override val detailsState = DetailsState.Success(days = tempGraphSummaries.map { it.day })
    }

    data object Initial : EssentialDetailsState {
        override val detailsState = DetailsState.Initial
    }
    data object Loading : EssentialDetailsState {
        override val detailsState = DetailsState.Loading
    }
    data object FailedToDownload : EssentialDetailsState {
        override val detailsState = DetailsState.FailedToDownload
    }
    data object Outdated : EssentialDetailsState {
        override val detailsState = DetailsState.Outdated
    }
    data object NoSelectedPlace : EssentialDetailsState {
        override val detailsState = DetailsState.NoSelectedPlace
    }
}
