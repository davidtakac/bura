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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.davidtakac.bura.App
import com.davidtakac.bura.common.util.launchCatching
import com.davidtakac.bura.details.common.DetailsState
import com.davidtakac.bura.forecast.ForecastRepository
import com.davidtakac.bura.forecast.units.SelectedUnitsRepository
import com.davidtakac.bura.places.selected.SelectedPlaceRepository
import com.davidtakac.bura.unexpectederror.UnexpectedErrorSetter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant

class UvIndexDetailsViewModel(
    private val placeRepo: SelectedPlaceRepository,
    private val unitsRepo: SelectedUnitsRepository,
    private val forecastRepo: ForecastRepository,
    private val unexpectedErrorSetter: UnexpectedErrorSetter
) : ViewModel() {
    private val _state = MutableStateFlow<UvIndexDetailsState>(UvIndexDetailsState.Initial)
    val state = _state.asStateFlow()

    fun getGraphs() {
        viewModelScope.launchCatching(unexpectedErrorSetter) {
            if (_state.value == UvIndexDetailsState.Loading) {
                return@launchCatching
            }
            if (_state.value !is UvIndexDetailsState.Success) {
                _state.value = UvIndexDetailsState.Loading
            }
            _state.value = getState()
        }
    }

    private suspend fun getState(): UvIndexDetailsState {
        val location = placeRepo.getSelectedPlace()?.location ?: return UvIndexDetailsState.NoSelectedPlace
        val units = unitsRepo.getSelectedUnits()
        val now = Instant.now().atZone(location.timeZone)
        val forecast = forecastRepo.get(location, units) ?: return UvIndexDetailsState.FailedToDownload

        val uvIndexGraphSummaries = getUvIndexGraphSummaries(
            now = now,
            uvIndexPeriod = forecast.uvIndex
        ) ?: return UvIndexDetailsState.Outdated

        val uvIndexGraphs = getUvIndexGraphs(
            now = now,
            uvIndexPeriod = forecast.uvIndex,
            condPeriod = forecast.condition
        ) ?: return UvIndexDetailsState.Outdated

        return UvIndexDetailsState.Success(
            uvIndexGraphSummaries = uvIndexGraphSummaries,
            uvIndexGraphs = uvIndexGraphs
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val container = (checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as App).container
                return UvIndexDetailsViewModel(
                    container.selectedPlaceRepo,
                    container.selectedUnitsRepo,
                    container.forecastRepo,
                    container.unexpectedErrorSetter
                ) as T
            }
        }
    }
}

sealed interface UvIndexDetailsState {
    val detailsState: DetailsState

    data class Success(
        val uvIndexGraphSummaries: List<UvIndexGraphSummary>,
        val uvIndexGraphs: UvIndexGraphs,
    ) : UvIndexDetailsState {
        override val detailsState = DetailsState.Success(
            days = uvIndexGraphSummaries.map { it.temporal.dateTime.toLocalDate() }
        )
    }

    data object Initial : UvIndexDetailsState {
        override val detailsState = DetailsState.Initial
    }
    data object Loading : UvIndexDetailsState {
        override val detailsState = DetailsState.Loading
    }
    data object FailedToDownload : UvIndexDetailsState {
        override val detailsState = DetailsState.FailedToDownload
    }
    data object Outdated : UvIndexDetailsState {
        override val detailsState = DetailsState.Outdated
    }
    data object NoSelectedPlace : UvIndexDetailsState {
        override val detailsState = DetailsState.NoSelectedPlace
    }
}
