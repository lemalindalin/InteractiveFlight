package com.franckmbeutcha.interactiveflight.data.repository

import com.franckmbeutcha.interactiveflight.data.local.AirportDataSource
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.repository.AirportRepository
import javax.inject.Inject

class AirportRepositoryImpl @Inject constructor() : AirportRepository {

    override fun search(query: String): List<Airport> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) return AirportDataSource.airports

        return AirportDataSource.airports.filter { airport ->
            airport.name.contains(trimmedQuery, ignoreCase = true) ||
                airport.city.contains(trimmedQuery, ignoreCase = true) ||
                airport.iataCode.contains(trimmedQuery, ignoreCase = true) ||
                airport.country.contains(trimmedQuery, ignoreCase = true)
        }
    }
}