package com.franckmbeutcha.interactiveflight.domain.model

data class Airport(
    val iataCode: String,
    val name: String,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)