package com.franckmbeutcha.interactiveflight.ui.explorer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.repository.AirportRepository
import com.franckmbeutcha.interactiveflight.domain.usecase.CalculateFlightRouteUseCase
import com.franckmbeutcha.interactiveflight.domain.usecase.ValidateAirportSelectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RouteExplorerViewModel @Inject constructor(
    private val airportRepository: AirportRepository,
    private val validateAirportSelection: ValidateAirportSelectionUseCase,
    private val calculateFlightRoute: CalculateFlightRouteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RouteExplorerUiState())
    val uiState: StateFlow<RouteExplorerUiState> = _uiState.asStateFlow()

    fun onFromFieldTapped() {
        openSearchSheet(AirportSelectionField.DEPARTURE)
    }

    fun onToFieldTapped() {
        openSearchSheet(AirportSelectionField.DESTINATION)
    }

    fun onSearchDismissed() {
        _uiState.update { it.copy(activeField = null, searchQuery = "", searchResults = emptyList()) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(searchQuery = query, searchResults = airportRepository.search(query))
        }
    }

    fun onAirportSelected(airport: Airport) {
        val hadRoute = _uiState.value.route != null

        _uiState.update { current ->
            val newDeparture =
                if (current.activeField == AirportSelectionField.DEPARTURE) airport else current.departure
            val newDestination =
                if (current.activeField == AirportSelectionField.DESTINATION) airport else current.destination

            current.copy(
                departure = newDeparture,
                destination = newDestination,
                activeField = null,
                searchQuery = "",
                searchResults = emptyList(),
                errorMessage = validateAirportSelection(newDeparture, newDestination),
                route = if (hadRoute) null else current.route
            )
        }

        if (hadRoute) recalculateRouteIfPossible()
    }

    fun onSwapAirports() {
        val hadRoute = _uiState.value.route != null

        _uiState.update { current ->
            current.copy(
                departure = current.destination,
                destination = current.departure,
                errorMessage = validateAirportSelection(current.destination, current.departure),
                route = if (hadRoute) null else current.route
            )
        }

        if (hadRoute) recalculateRouteIfPossible()
    }

    fun onShowRouteClicked() {
        recalculateRouteIfPossible()
    }

    fun onDepartureCleared() {
        clearAirport(AirportSelectionField.DEPARTURE)
    }

    fun onDestinationCleared() {
        clearAirport(AirportSelectionField.DESTINATION)
    }

    fun onClearRoute() {
        _uiState.value = RouteExplorerUiState()
    }

    private fun clearAirport(field: AirportSelectionField) {
        _uiState.update { current ->
            val newDeparture = if (field == AirportSelectionField.DEPARTURE) null else current.departure
            val newDestination = if (field == AirportSelectionField.DESTINATION) null else current.destination

            current.copy(
                departure = newDeparture,
                destination = newDestination,
                errorMessage = validateAirportSelection(newDeparture, newDestination),
                route = null,
                isRouteLoading = false
            )
        }
    }

    private fun recalculateRouteIfPossible() {
        val current = _uiState.value
        val departure = current.departure
        val destination = current.destination
        if (departure == null || destination == null || current.errorMessage != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isRouteLoading = true, route = null) }
            delay(SHOW_ROUTE_LOADING_DELAY_MS)
            val route = calculateFlightRoute(departure, destination)
            _uiState.update { it.copy(isRouteLoading = false, route = route) }
        }
    }

    private fun openSearchSheet(field: AirportSelectionField) {
        _uiState.update {
            it.copy(
                activeField = field,
                searchQuery = "",
                searchResults = airportRepository.search("")
            )
        }
    }

    private companion object {
        const val SHOW_ROUTE_LOADING_DELAY_MS = 400L
    }
}