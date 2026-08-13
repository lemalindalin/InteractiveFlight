package com.franckmbeutcha.interactiveflight.ui.explorer

import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute

enum class AirportSelectionField {
    DEPARTURE,
    DESTINATION
}

data class RouteExplorerUiState(
    val departure: Airport? = null,
    val destination: Airport? = null,
    val route: FlightRoute? = null,
    val isRouteLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val searchResults: List<Airport> = emptyList(),
    val activeField: AirportSelectionField? = null
) {
    val isSearchSheetVisible: Boolean
        get() = activeField != null

    val canShowRoute: Boolean
        get() = departure != null && destination != null && errorMessage == null
}