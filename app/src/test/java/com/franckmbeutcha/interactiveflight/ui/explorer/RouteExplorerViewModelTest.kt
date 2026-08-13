package com.franckmbeutcha.interactiveflight.ui.explorer

import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.repository.AirportRepository
import com.franckmbeutcha.interactiveflight.domain.usecase.CalculateDistanceUseCase
import com.franckmbeutcha.interactiveflight.domain.usecase.CalculateFlightRouteUseCase
import com.franckmbeutcha.interactiveflight.domain.usecase.ValidateAirportSelectionUseCase
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RouteExplorerViewModelTest {

    private val yyz = Airport("YYZ", "Toronto Pearson", "Toronto", "Canada", 43.6777, -79.6248)
    private val lhr = Airport("LHR", "London Heathrow", "London", "United Kingdom", 51.47, -0.4543)
    private val allAirports = listOf(yyz, lhr)

    private lateinit var airportRepository: AirportRepository
    private lateinit var viewModel: RouteExplorerViewModel

    @Before
    fun setUp() {
        airportRepository = mockk {
            every { search(any()) } returns allAirports
        }
        viewModel = RouteExplorerViewModel(
            airportRepository,
            ValidateAirportSelectionUseCase(),
            CalculateFlightRouteUseCase(CalculateDistanceUseCase())
        )
    }

    @Test
    fun `tapping from field opens search sheet for departure with full results`() {
        viewModel.onFromFieldTapped()

        val state = viewModel.uiState.value
        assertEquals(AirportSelectionField.DEPARTURE, state.activeField)
        assertEquals(allAirports, state.searchResults)
    }

    @Test
    fun `selecting an airport for the active field updates departure`() {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(yyz)

        val state = viewModel.uiState.value
        assertEquals(yyz, state.departure)
        assertNull(state.destination)
        assertNull(state.activeField)
    }

    @Test
    fun `selecting an airport for destination updates destination`() {
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(lhr)

        val state = viewModel.uiState.value
        assertEquals(lhr, state.destination)
        assertNull(state.departure)
    }

    @Test
    fun `selecting the same airport for both fields surfaces an error`() {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(yyz)
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(yyz)

        val state = viewModel.uiState.value
        assertEquals("Departure and destination must be different.", state.errorMessage)
    }

    @Test
    fun `swap exchanges departure and destination`() {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(yyz)
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(lhr)

        viewModel.onSwapAirports()

        val state = viewModel.uiState.value
        assertEquals(lhr, state.departure)
        assertEquals(yyz, state.destination)
    }

    @Test
    fun `clear resets state to default`() {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(yyz)
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(lhr)

        viewModel.onClearRoute()

        assertEquals(RouteExplorerUiState(), viewModel.uiState.value)
    }

    @Test
    fun `search query updates state and results from repository`() {
        viewModel.onFromFieldTapped()
        viewModel.onSearchQueryChanged("toronto")

        val state = viewModel.uiState.value
        assertEquals("toronto", state.searchQuery)
        assertTrue(state.searchResults.isNotEmpty())
    }

    @Test
    fun `clearing departure removes only departure`() {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(yyz)
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(lhr)

        viewModel.onDepartureCleared()

        val state = viewModel.uiState.value
        assertNull(state.departure)
        assertEquals(lhr, state.destination)
    }

    @Test
    fun `clearing destination removes only destination`() {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(yyz)
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(lhr)

        viewModel.onDestinationCleared()

        val state = viewModel.uiState.value
        assertEquals(yyz, state.departure)
        assertNull(state.destination)
    }

    @Test
    fun `clearing a field also clears the error message and any route`() {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(yyz)
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(yyz)
        assertEquals("Departure and destination must be different.", viewModel.uiState.value.errorMessage)

        viewModel.onDestinationCleared()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
        assertNull(state.route)
    }
}