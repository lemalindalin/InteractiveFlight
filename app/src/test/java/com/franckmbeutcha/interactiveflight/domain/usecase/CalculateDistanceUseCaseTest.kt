package com.franckmbeutcha.interactiveflight.domain.usecase

import com.franckmbeutcha.interactiveflight.data.local.AirportDataSource
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CalculateDistanceUseCaseTest {

    private lateinit var calculateDistance: CalculateDistanceUseCase

    private val yyz = AirportDataSource.airports.first { it.iataCode == "YYZ" }
    private val lhr = AirportDataSource.airports.first { it.iataCode == "LHR" }

    @Before
    fun setUp() {
        calculateDistance = CalculateDistanceUseCase()
    }

    @Test
    fun `distance between YYZ and LHR is approximately 5700 km`() {
        val distance = calculateDistance(yyz, lhr)
        assertEquals(5700.0, distance, 100.0)
    }

    @Test
    fun `distance from an airport to itself is zero`() {
        val distance = calculateDistance(yyz, yyz)
        assertEquals(0.0, distance, 0.0001)
    }

    @Test
    fun `distance is symmetric`() {
        val forward = calculateDistance(yyz, lhr)
        val backward = calculateDistance(lhr, yyz)
        assertEquals(forward, backward, 0.0001)
    }

    @Test
    fun `distance scales with a known short-haul pair`() {
        val yul = AirportDataSource.airports.first { it.iataCode == "YUL" }
        val shortHaul = calculateDistance(yyz, yul)
        val longHaul = calculateDistance(yyz, lhr)
        assert(shortHaul < longHaul)
    }

    @Test
    fun `handles antipodal-like far apart coordinates without error`() {
        val north = Airport("A", "North", "North City", "Nowhere", 89.0, 0.0)
        val south = Airport("B", "South", "South City", "Nowhere", -89.0, 180.0)
        val distance = calculateDistance(north, south)
        assertEquals(20000.0, distance, 500.0)
    }
}