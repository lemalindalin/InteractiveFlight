package com.franckmbeutcha.interactiveflight.domain.usecase

import com.franckmbeutcha.interactiveflight.data.local.AirportDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class ValidateAirportSelectionUseCaseTest {

    private lateinit var validateAirportSelection: ValidateAirportSelectionUseCase

    private val yyz = AirportDataSource.airports.first { it.iataCode == "YYZ" }
    private val lhr = AirportDataSource.airports.first { it.iataCode == "LHR" }

    @Before
    fun setUp() {
        validateAirportSelection = ValidateAirportSelectionUseCase()
    }

    @Test
    fun `same airport instance for departure and destination is rejected`() {
        val error = validateAirportSelection(yyz, yyz)
        assertEquals("Departure and destination must be different.", error)
    }

    @Test
    fun `same IATA code from a different airport instance is still rejected`() {
        val duplicateYyz = yyz.copy(name = "Different Name")
        val error = validateAirportSelection(yyz, duplicateYyz)
        assertEquals("Departure and destination must be different.", error)
    }

    @Test
    fun `different airports pass validation`() {
        val error = validateAirportSelection(yyz, lhr)
        assertNull(error)
    }

    @Test
    fun `only departure selected passes validation`() {
        val error = validateAirportSelection(yyz, null)
        assertNull(error)
    }

    @Test
    fun `only destination selected passes validation`() {
        val error = validateAirportSelection(null, lhr)
        assertNull(error)
    }

    @Test
    fun `neither airport selected passes validation`() {
        val error = validateAirportSelection(null, null)
        assertNull(error)
    }
}