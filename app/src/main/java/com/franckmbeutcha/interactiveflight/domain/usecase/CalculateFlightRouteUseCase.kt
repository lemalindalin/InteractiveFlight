package com.franckmbeutcha.interactiveflight.domain.usecase

import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute
import com.franckmbeutcha.interactiveflight.domain.model.GeoCoordinate
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class CalculateFlightRouteUseCase @Inject constructor(
    private val calculateDistance: CalculateDistanceUseCase
) {

    operator fun invoke(departure: Airport, destination: Airport): FlightRoute {
        val distanceKm = calculateDistance(departure, destination)

        return FlightRoute(
            departure = departure,
            destination = destination,
            distanceKm = distanceKm,
            estimatedDurationMinutes = estimateDurationMinutes(distanceKm),
            coordinates = interpolateGreatCircle(departure, destination)
        )
    }

    private fun interpolateGreatCircle(from: Airport, to: Airport): List<GeoCoordinate> {
        val lat1 = Math.toRadians(from.latitude)
        val lon1 = Math.toRadians(from.longitude)
        val lat2 = Math.toRadians(to.latitude)
        val lon2 = Math.toRadians(to.longitude)

        val angularDistance = centralAngle(lat1, lon1, lat2, lon2)

        if (angularDistance < MIN_ANGULAR_DISTANCE) {
            return List(POINT_COUNT) { GeoCoordinate(from.latitude, from.longitude) }
        }

        return (0 until POINT_COUNT).map { index ->
            val fraction = index / (POINT_COUNT - 1).toDouble()
            intermediatePoint(lat1, lon1, lat2, lon2, angularDistance, fraction)
        }
    }

    private fun centralAngle(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val deltaLat = lat2 - lat1
        val deltaLon = lon2 - lon1
        val a = sin(deltaLat / 2).let { it * it } +
            cos(lat1) * cos(lat2) * sin(deltaLon / 2).let { it * it }
        return 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    private fun intermediatePoint(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
        angularDistance: Double,
        fraction: Double
    ): GeoCoordinate {
        val a = sin((1 - fraction) * angularDistance) / sin(angularDistance)
        val b = sin(fraction * angularDistance) / sin(angularDistance)

        val x = a * cos(lat1) * cos(lon1) + b * cos(lat2) * cos(lon2)
        val y = a * cos(lat1) * sin(lon1) + b * cos(lat2) * sin(lon2)
        val z = a * sin(lat1) + b * sin(lat2)

        val lat = atan2(z, sqrt(x * x + y * y))
        val lon = atan2(y, x)

        return GeoCoordinate(Math.toDegrees(lat), Math.toDegrees(lon))
    }

    private fun estimateDurationMinutes(distanceKm: Double): Int {
        val cruiseMinutes = (distanceKm / AVERAGE_SPEED_KMH) * 60.0
        return (cruiseMinutes + TAKEOFF_AND_LANDING_BUFFER_MINUTES).toInt()
    }

    private companion object {
        const val POINT_COUNT = 100
        const val MIN_ANGULAR_DISTANCE = 1e-9
        const val AVERAGE_SPEED_KMH = 875.0
        const val TAKEOFF_AND_LANDING_BUFFER_MINUTES = 30
    }
}