package com.franckmbeutcha.interactiveflight.ui.explorer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteExplorerUiStateTest {

    @Test
    fun `default state has empty selections and no route`() {
        val state = RouteExplorerUiState()

        assertNull(state.departure)
        assertNull(state.destination)
        assertNull(state.route)
        assertFalse(state.isRouteLoading)
        assertNull(state.errorMessage)
        assertEquals("", state.searchQuery)
        assertTrue(state.searchResults.isEmpty())
        assertNull(state.activeField)
    }

    @Test
    fun `search sheet is hidden by default and visible once a field is active`() {
        val defaultState = RouteExplorerUiState()
        assertFalse(defaultState.isSearchSheetVisible)

        val withActiveField = defaultState.copy(activeField = AirportSelectionField.DEPARTURE)
        assertTrue(withActiveField.isSearchSheetVisible)
    }

    @Test
    fun `show route is disabled until both airports are selected with no error`() {
        val defaultState = RouteExplorerUiState()
        assertFalse(defaultState.canShowRoute)
    }
}