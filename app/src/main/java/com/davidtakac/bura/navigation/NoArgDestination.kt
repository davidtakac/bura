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

interface NoArgDestinationDefinition : DestinationDefinition {
    override val routeDef: String get() = id
    override val argDef: List<NamedNavArgument> get() = emptyList()
}

abstract class NoArgDestination(override val definition: NoArgDestinationDefinition) : Destination {
    override val navRoute: String = definition.id
}
