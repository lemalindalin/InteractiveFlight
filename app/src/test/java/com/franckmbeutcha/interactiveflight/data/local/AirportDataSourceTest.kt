package com.franckmbeutcha.interactiveflight.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AirportDataSourceTest {

    @Test
    fun `dataset has at least 20 airports`() {
        assertTrue(AirportDataSource.airports.size >= 20)
    }

    @Test
    fun `all IATA codes are unique`() {
        val codes = AirportDataSource.airports.map { it.iataCode }
        assertEquals(codes.size, codes.toSet().size)
    }

    @Test
    fun `all IATA codes are three uppercase letters`() {
        AirportDataSource.airports.forEach { airport ->
            assertTrue(
                "Unexpected IATA code format: ${airport.iataCode}",
                airport.iataCode.matches(Regex("^[A-Z]{3}$"))
            )
        }
    }

    @Test
    fun `all coordinates are within valid ranges`() {
        AirportDataSource.airports.forEach { airport ->
            assertTrue(
                "Latitude out of range for ${airport.iataCode}",
                airport.latitude in -90.0..90.0
            )
            assertTrue(
                "Longitude out of range for ${airport.iataCode}",
                airport.longitude in -180.0..180.0
            )
        }
    }

    @Test
    fun `no airport has blank name, city or country`() {
        AirportDataSource.airports.forEach { airport ->
            assertTrue(airport.name.isNotBlank())
            assertTrue(airport.city.isNotBlank())
            assertTrue(airport.country.isNotBlank())
        }
    }
}