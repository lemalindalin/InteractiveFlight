package com.franckmbeutcha.interactiveflight.data.repository

import com.franckmbeutcha.interactiveflight.data.local.AirportDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AirportRepositoryImplTest {

    private lateinit var repository: AirportRepositoryImpl

    @Before
    fun setUp() {
        repository = AirportRepositoryImpl()
    }

    @Test
    fun `search by city name returns matching airport`() {
        val results = repository.search("toronto")
        assertTrue(results.any { it.iataCode == "YYZ" })
    }

    @Test
    fun `search by IATA code returns matching airport`() {
        val results = repository.search("YYZ")
        assertEquals(1, results.size)
        assertEquals("YYZ", results.first().iataCode)
    }

    @Test
    fun `search by city name is case sensitive to input but matches regardless of case`() {
        val results = repository.search("London")
        assertTrue(results.any { it.iataCode == "LHR" })
    }

    @Test
    fun `search by lowercase IATA code returns matching airport`() {
        val results = repository.search("lhr")
        assertTrue(results.any { it.iataCode == "LHR" })
    }

    @Test
    fun `search by country returns matching airports`() {
        val results = repository.search("Canada")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.country == "Canada" })
    }

    @Test
    fun `blank query returns full dataset`() {
        val results = repository.search("")
        assertEquals(AirportDataSource.airports.size, results.size)
    }

    @Test
    fun `query with no matches returns empty list`() {
        val results = repository.search("zzzznotanairport")
        assertTrue(results.isEmpty())
    }
}