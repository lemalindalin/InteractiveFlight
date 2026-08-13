package com.franckmbeutcha.interactiveflight.domain.model

data class FlightRoute(
    val departure: Airport,
    val destination: Airport,
    val distanceKm: Double,
    val estimatedDurationMinutes: Int,
    val coordinates: List<GeoCoordinate>
)