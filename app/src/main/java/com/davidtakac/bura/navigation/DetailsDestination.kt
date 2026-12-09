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

package com.davidtakac.bura.navigation

import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.davidtakac.bura.summary.SummaryDestinationDefinition

interface DetailsDestinationDefinition : DestinationDefinition {
    val initialPageArgName: String get() = "initialPage"
    override val routeDef: String get() = "$id/{$initialPageArgName}"
    override val argDef: List<NamedNavArgument> get() = listOf(
        navArgument(initialPageArgName) {
            type = NavType.IntType
        }
    )
    fun parseInitialPage(backStackEntry: NavBackStackEntry): Int =
        backStackEntry.arguments?.getInt(initialPageArgName)!!
}

abstract class DetailsDestination(
    override val definition: DetailsDestinationDefinition,
    initialPage: Int
) : Destination {
    override val navRoute: String = "${definition.id}/$initialPage"
}

fun NavController.swapDetailsDestination(with: DetailsDestination) =
    navigateToDestination(destination = with) {
        popUpTo(SummaryDestinationDefinition.id)
    }
