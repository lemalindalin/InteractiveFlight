package com.franckmbeutcha.interactiveflight.ui.explorer

import com.franckmbeutcha.interactiveflight.MainDispatcherRule
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.repository.AirportRepository
import com.franckmbeutcha.interactiveflight.domain.usecase.CalculateDistanceUseCase
import com.franckmbeutcha.interactiveflight.domain.usecase.CalculateFlightRouteUseCase
import com.franckmbeutcha.interactiveflight.domain.usecase.ValidateAirportSelectionUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RouteExplorerViewModelShowRouteTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val yyz = Airport("YYZ", "Toronto Pearson", "Toronto", "Canada", 43.6777, -79.6248)
    private val lhr = Airport("LHR", "London Heathrow", "London", "United Kingdom", 51.47, -0.4543)
    private val dxb = Airport("DXB", "Dubai International", "Dubai", "United Arab Emirates", 25.2532, 55.3657)

    private lateinit var airportRepository: AirportRepository
    private lateinit var viewModel: RouteExplorerViewModel

    @Before
    fun setUp() {
        airportRepository = mockk {
            every { search(any()) } returns listOf(yyz, lhr, dxb)
        }
        viewModel = RouteExplorerViewModel(
            airportRepository,
            ValidateAirportSelectionUseCase(),
            CalculateFlightRouteUseCase(CalculateDistanceUseCase())
        )
    }

    private fun selectDeparture(airport: Airport) {
        viewModel.onFromFieldTapped()
        viewModel.onAirportSelected(airport)
    }

    private fun selectDestination(airport: Airport) {
        viewModel.onToFieldTapped()
        viewModel.onAirportSelected(airport)
    }

    @Test
    fun `show route with two valid airports produces a flight route`() = runTest {
        selectDeparture(yyz)
        selectDestination(lhr)

        viewModel.onShowRouteClicked()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.route)
        assertEquals(yyz.iataCode, state.route?.departure?.iataCode)
        assertEquals(lhr.iataCode, state.route?.destination?.iataCode)
        assertFalse(state.isRouteLoading)
    }

    @Test
    fun `show route briefly sets loading state before resolving`() = runTest {
        selectDeparture(yyz)
        selectDestination(lhr)

        viewModel.onShowRouteClicked()
        runCurrent()

        assertTrue(viewModel.uiState.value.isRouteLoading)
        assertNull(viewModel.uiState.value.route)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isRouteLoading)
        assertNotNull(viewModel.uiState.value.route)
    }

    @Test
    fun `show route with only one airport selected is a no-op`() = runTest {
        selectDeparture(yyz)

        viewModel.onShowRouteClicked()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.route)
        assertFalse(viewModel.uiState.value.isRouteLoading)
    }

    @Test
    fun `changing destination after a route exists recalculates route distance and duration`() = runTest {
        selectDeparture(yyz)
        selectDestination(lhr)
        viewModel.onShowRouteClicked()
        advanceUntilIdle()

        val firstRoute = viewModel.uiState.value.route
        assertNotNull(firstRoute)

        selectDestination(dxb)
        advanceUntilIdle()

        val secondRoute = viewModel.uiState.value.route
        assertNotNull(secondRoute)
        assertEquals(dxb.iataCode, secondRoute?.destination?.iataCode)
        assertNotEquals(firstRoute?.distanceKm, secondRoute?.distanceKm)
        assertNotEquals(firstRoute?.estimatedDurationMinutes, secondRoute?.estimatedDurationMinutes)
    }

    @Test
    fun `changing destination clears the old route before recalculating`() = runTest {
        selectDeparture(yyz)
        selectDestination(lhr)
        viewModel.onShowRouteClicked()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.route)

        selectDestination(dxb)

        assertNull(viewModel.uiState.value.route)

        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.route)
    }
}