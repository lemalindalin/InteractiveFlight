package com.franckmbeutcha.interactiveflight.domain.repository

import com.franckmbeutcha.interactiveflight.domain.model.Airport

interface AirportRepository {
    fun search(query: String): List<Airport>
}