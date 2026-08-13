package com.franckmbeutcha.interactiveflight.domain.usecase

import com.franckmbeutcha.interactiveflight.data.local.AirportDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

class CalculateFlightRouteUseCaseTest {

    private lateinit var calculateFlightRoute: CalculateFlightRouteUseCase

    private val yyz = AirportDataSource.airports.first { it.iataCode == "YYZ" }
    private val yul = AirportDataSource.airports.first { it.iataCode == "YUL" }
    private val lhr = AirportDataSource.airports.first { it.iataCode == "LHR" }

    @Before
    fun setUp() {
        calculateFlightRoute = CalculateFlightRouteUseCase(CalculateDistanceUseCase())
    }

    @Test
    fun `route contains between 50 and 150 interpolated points`() {
        val route = calculateFlightRoute(yyz, lhr)
        assertTrue(route.coordinates.size in 50..150)
    }

    @Test
    fun `first point matches departure coordinates`() {
        val route = calculateFlightRoute(yyz, lhr)
        val first = route.coordinates.first()
        assertEquals(yyz.latitude, first.latitude, 0.001)
        assertEquals(yyz.longitude, first.longitude, 0.001)
    }

    @Test
    fun `last point matches destination coordinates`() {
        val route = calculateFlightRoute(yyz, lhr)
        val last = route.coordinates.last()
        assertEquals(lhr.latitude, last.latitude, 0.001)
        assertEquals(lhr.longitude, last.longitude, 0.001)
    }

    @Test
    fun `route is not a straight lat-lon line for a long transatlantic route`() {
        val route = calculateFlightRoute(yyz, lhr)
        val midpoint = route.coordinates[route.coordinates.size / 2]

        val linearLat = (yyz.latitude + lhr.latitude) / 2
        val linearLon = (yyz.longitude + lhr.longitude) / 2

        val deviation = abs(midpoint.latitude - linearLat) + abs(midpoint.longitude - linearLon)
        assertTrue("Great-circle midpoint should deviate from the straight lat/lon line", deviation > 0.5)
    }

    @Test
    fun `estimated duration scales with distance`() {
        val shortRoute = calculateFlightRoute(yyz, yul)
        val longRoute = calculateFlightRoute(yyz, lhr)
        assertTrue(shortRoute.estimatedDurationMinutes < longRoute.estimatedDurationMinutes)
    }

    @Test
    fun `route distance matches the Haversine distance between the airports`() {
        val route = calculateFlightRoute(yyz, lhr)
        val expectedDistance = CalculateDistanceUseCase()(yyz, lhr)
        assertEquals(expectedDistance, route.distanceKm, 0.001)
    }
}