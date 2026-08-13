package com.franckmbeutcha.interactiveflight.ui.explorer

import androidx.lifecycle.ViewModel
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.repository.AirportRepository
import com.franckmbeutcha.interactiveflight.domain.usecase.ValidateAirportSelectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class RouteExplorerViewModel @Inject constructor(
    private val airportRepository: AirportRepository,
    private val validateAirportSelection: ValidateAirportSelectionUseCase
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
                errorMessage = validateAirportSelection(newDeparture, newDestination)
            )
        }
    }

    fun onSwapAirports() {
        _uiState.update { current ->
            current.copy(
                departure = current.destination,
                destination = current.departure,
                errorMessage = validateAirportSelection(current.destination, current.departure)
            )
        }
    }

    fun onClearRoute() {
        _uiState.value = RouteExplorerUiState()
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
}