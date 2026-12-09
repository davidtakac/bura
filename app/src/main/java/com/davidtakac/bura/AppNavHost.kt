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

package com.davidtakac.bura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.davidtakac.bura.details.essential.EssentialDetailsDestination
import com.davidtakac.bura.details.essential.EssentialDetailsDestinationDefinition
import com.davidtakac.bura.details.uvindex.UvIndexDetailsDestination
import com.davidtakac.bura.details.uvindex.UvIndexDetailsDestinationDefinition
import com.davidtakac.bura.navigation.navigateToDestination
import com.davidtakac.bura.navigation.swapDetailsDestination
import com.davidtakac.bura.places.picker.PlacePickerViewModel
import com.davidtakac.bura.places.search.compose.SearchedPlaceEditDestination
import com.davidtakac.bura.places.search.compose.SearchedPlaceEditDestinationDefinition
import com.davidtakac.bura.settings.SettingsDestination
import com.davidtakac.bura.settings.SettingsDestinationDefinition
import com.davidtakac.bura.summary.SummaryDestination
import com.davidtakac.bura.summary.SummaryDestinationDefinition
import com.davidtakac.bura.theme.NavBarProtectionColor
import com.davidtakac.bura.theme.Theme
import com.davidtakac.bura.unexpectederror.UnexpectedErrorDestination
import com.davidtakac.bura.unexpectederror.UnexpectedErrorDestinationDefinition
import com.davidtakac.bura.unexpectederror.UnexpectedErrorScreen
import com.davidtakac.bura.unexpectederror.UnexpectedErrorUiState
import com.davidtakac.bura.unexpectederror.UnexpectedErrorViewModel
import java.time.LocalDate

@Composable
fun AppNavHost(
    theme: Theme,
    onThemeClick: (Theme) -> Unit,
    onBackgroundColorChange: (NavBarProtectionColor) -> Unit,
) {
    val controller = rememberNavController()
    val unexpectedErrorVM = viewModel<UnexpectedErrorViewModel>(factory = UnexpectedErrorViewModel.Factory)
    val unexpectedErrorState = unexpectedErrorVM.state.collectAsStateWithLifecycle().value
    LaunchedEffect(unexpectedErrorState) {
        if (unexpectedErrorState is UnexpectedErrorUiState.Ongoing) {
            controller.navigateToDestination(UnexpectedErrorDestination()) {
                popUpTo(controller.graph.startDestinationId) {
                    inclusive = true
                }
            }
        }
    }

    DisposableEffect(controller) {
        val listener = NavController.OnDestinationChangedListener { _, _, _ ->
            onBackgroundColorChange(NavBarProtectionColor.Default)
        }
        controller.addOnDestinationChangedListener(listener)
        onDispose { controller.removeOnDestinationChangedListener(listener) }
    }

    NavHost(navController = controller, startDestination = SummaryDestinationDefinition.id) {
        composable(SummaryDestinationDefinition.routeDef) {
            SummaryDestination(
                onHourlySectionClick = {
                    controller.navigateToDestination(EssentialDetailsDestination())
                },
                onDayClick = {
                    controller.navigateToDestination(EssentialDetailsDestination(initialPage = it))
                },
                onSettingsButtonClick = {
                    controller.navigateToDestination(SettingsDestination())
                },
                onPrecipitationClick = {
                    controller.navigateToDestination(EssentialDetailsDestination())
                },
                onUvIndexClick = {
                    controller.navigateToDestination(UvIndexDetailsDestination())
                },
                onSearchedPlaceEditRequest = {
                    controller.navigateToDestination(SearchedPlaceEditDestination())
                },
                onBackgroundColorChange = onBackgroundColorChange,
            )
        }
        composable(SearchedPlaceEditDestinationDefinition.routeDef) { backStackEntry ->
            val viewModel = viewModel<PlacePickerViewModel>(
                viewModelStoreOwner = remember(backStackEntry) {
                    controller.getBackStackEntry(SummaryDestinationDefinition.id)
                },
                factory = PlacePickerViewModel.Factory,
            )
            SearchedPlaceEditDestination(
                viewModel = viewModel,
                onSearchedPlaceToEditNull = controller::navigateUp
            )
        }
        composable(
            route = EssentialDetailsDestinationDefinition.routeDef,
            arguments = EssentialDetailsDestinationDefinition.argDef
        ) { backStackEntry ->
            EssentialDetailsDestination(
                initialPage = EssentialDetailsDestinationDefinition.parseInitialPage(backStackEntry),
                onDetailsDestinationClick = controller::swapDetailsDestination,
                onSelectPlaceClick = controller::navigateUp,
                onBackClick = controller::navigateUp
            )
        }
        composable(
            route = UvIndexDetailsDestinationDefinition.routeDef,
            arguments = UvIndexDetailsDestinationDefinition.argDef
        ) { backStackEntry ->
            UvIndexDetailsDestination(
                initialPage = UvIndexDetailsDestinationDefinition.parseInitialPage(backStackEntry),
                onDetailsDestinationClick = controller::swapDetailsDestination,
                onSelectPlaceClick = controller::navigateUp,
                onBackClick = controller::navigateUp
            )
        }
        composable(SettingsDestinationDefinition.routeDef) {
            SettingsDestination(
                theme = theme,
                onThemeClick = onThemeClick,
                onBackClick = controller::navigateUp
            )
        }
        composable(UnexpectedErrorDestinationDefinition.routeDef) {
            UnexpectedErrorScreen(
                cause = (unexpectedErrorState as UnexpectedErrorUiState.Ongoing).cause,
                onGoHomeClick = {
                    unexpectedErrorVM.consumeError()
                    controller.navigateToDestination(SummaryDestination()) {
                        popUpTo(controller.graph.id) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}

interface Destination {
    val routeId: String
    val routeDef: String
    val argDef: List<NamedNavArgument>
    val route: String
}

abstract class NoArgDestination : Destination {
    override val routeDef: String = routeId
    override val argDef: List<NamedNavArgument> = listOf()
    override val route: String = routeId
}

fun NavController.navigate(destination: Destination) =
    navigate(destination.route)

sealed interface AppDestinations {
    data object Summary : NoArgDestination() {
        override val routeId: String = "summary"
    }

    data class EssentialDetails(val initialDay: LocalDate?) : Destination {
        private val argName: String = "initialDay"
        override val routeId: String = "essential-details"
        override val routeDef: String = "$routeId?$argName={$argName}"
        override val argDef: List<NamedNavArgument> = listOf(
            navArgument(argName) {
                nullable = true
                defaultValue = null
                type = NavType.StringType
            }
        )
        override val route: String = "$routeId?$argName=${initialDay}"
    }
}
