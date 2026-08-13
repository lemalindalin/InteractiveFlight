package com.franckmbeutcha.interactiveflight.domain.usecase

import com.franckmbeutcha.interactiveflight.domain.model.Airport
import javax.inject.Inject

class ValidateAirportSelectionUseCase @Inject constructor() {

    operator fun invoke(departure: Airport?, destination: Airport?): String? {
        if (departure != null && destination != null && departure.iataCode == destination.iataCode) {
            return "Departure and destination must be different."
        }
        return null
    }
}