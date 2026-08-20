package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import com.mapbox.android.gestures.MoveGestureDetector
import com.mapbox.geojson.Point
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.MapboxMapComposable
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotationState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotationState
import com.mapbox.maps.extension.compose.annotation.generated.PolylineAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PolylineAnnotationState
import com.mapbox.maps.extension.compose.style.projection.generated.Projection
import com.mapbox.maps.extension.compose.style.standard.LightPresetValue
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardSatelliteStyle
import com.mapbox.maps.extension.compose.style.standard.rememberStandardSatelliteStyleState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.gestures.OnMoveListener
import com.mapbox.maps.plugin.gestures.gestures
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private const val InitialCenterLongitude = 0.0
private const val InitialCenterLatitude = 20.0
private const val InitialZoom = 0.5
private const val AutoRotationTickMillis = 50L
private const val AutoRotationDegreesPerSecond = 360.0 / 90.0

private const val RouteCameraFlyToDurationMillis = 1400L
private const val RouteCameraFramingPaddingPx = 120.0
private const val RouteCameraMaxZoom = 6.0

private val DepartureMarkerColor = Color(0xFF4D7CFF)
private val DestinationMarkerColor = Color(0xFFA348E0)
private const val MarkerCircleRadius = 8.0
private const val MarkerCircleStrokeWidth = 2.0
private const val MarkerLabelTextSize = 13.0
private const val MarkerLabelHaloWidth = 1.5
private val MarkerLabelOffset = listOf(0.0, -1.8)

private val RouteLineColor = Color(0xFFB8C4FF)
private const val RouteLineWidth = 3.5
private const val RouteLineOpacity = 0.9
private const val RouteLineDrawDurationMillis = 1600
private const val RouteLineMinimumPoints = 2

@OptIn(MapboxExperimental::class)
@Composable
fun FlightGlobe(
    route: FlightRoute?,
    modifier: Modifier = Modifier
) {
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(InitialCenterLongitude, InitialCenterLatitude))
            zoom(InitialZoom)
            pitch(0.0)
        }
    }

    var isAutoRotating by remember { mutableStateOf(true) }

    MapboxMap(
        modifier = modifier.fillMaxSize(),
        mapViewportState = mapViewportState,
        style = {
            MapboxStandardSatelliteStyle(
                standardSatelliteStyleState = rememberStandardSatelliteStyleState {
                    projection = Projection.GLOBE
                    configurationsState.lightPreset = LightPresetValue.NIGHT
                }
            )
        }
    ) {
        MapEffect(Unit) { mapView ->
            val moveListener = object : OnMoveListener {
                override fun onMoveBegin(detector: MoveGestureDetector) {
                    isAutoRotating = false
                }

                override fun onMove(detector: MoveGestureDetector): Boolean = false

                override fun onMoveEnd(detector: MoveGestureDetector) = Unit
            }
            mapView.gestures.addOnMoveListener(moveListener)
            try {
                awaitCancellation()
            } finally {
                mapView.gestures.removeOnMoveListener(moveListener)
            }
        }

        if (route != null) {
            RoutePolyline(route = route)
            AirportMarker(airport = route.departure, accentColor = DepartureMarkerColor)
            AirportMarker(airport = route.destination, accentColor = DestinationMarkerColor)
        }
    }

    LaunchedEffect(Unit) {
        var longitude = InitialCenterLongitude
        while (isActive && isAutoRotating) {
            delay(AutoRotationTickMillis)
            if (!isAutoRotating) break
            longitude = (longitude + AutoRotationDegreesPerSecond * AutoRotationTickMillis / 1000.0 + 180.0)
                .mod(360.0) - 180.0
            mapViewportState.setCameraOptions {
                center(Point.fromLngLat(longitude, InitialCenterLatitude))
            }
        }
    }

    LaunchedEffect(route) {
        if (route == null) return@LaunchedEffect
        isAutoRotating = false

        val coordinates = listOf(
            Point.fromLngLat(route.departure.longitude, route.departure.latitude),
            Point.fromLngLat(route.destination.longitude, route.destination.latitude)
        )
        val cameraOptions = mapViewportState.cameraForCoordinates(
            coordinates = coordinates,
            coordinatesPadding = EdgeInsets(
                RouteCameraFramingPaddingPx,
                RouteCameraFramingPaddingPx,
                RouteCameraFramingPaddingPx,
                RouteCameraFramingPaddingPx
            ),
            maxZoom = RouteCameraMaxZoom
        )
        mapViewportState.flyTo(
            cameraOptions = cameraOptions,
            animationOptions = MapAnimationOptions.Builder()
                .duration(RouteCameraFlyToDurationMillis)
                .build()
        )
    }
}

@Composable
@MapboxMapComposable
private fun RoutePolyline(route: FlightRoute) {
    val progress = remember(route) { Animatable(0f) }

    LaunchedEffect(route) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = RouteLineDrawDurationMillis, easing = LinearEasing)
        )
    }

    val visiblePointCount = (route.coordinates.size * progress.value)
        .toInt()
        .coerceIn(RouteLineMinimumPoints, route.coordinates.size)

    if (visiblePointCount >= RouteLineMinimumPoints) {
        val points = remember(route, visiblePointCount) {
            route.coordinates.take(visiblePointCount).map { Point.fromLngLat(it.longitude, it.latitude) }
        }
        val lineState = remember(route) { PolylineAnnotationState() }
        lineState.lineColor = RouteLineColor
        lineState.lineWidth = RouteLineWidth
        lineState.lineOpacity = RouteLineOpacity
        PolylineAnnotation(points = points, polylineAnnotationState = lineState)
    }
}

@Composable
@MapboxMapComposable
private fun AirportMarker(airport: Airport, accentColor: Color) {
    val point = remember(airport) { Point.fromLngLat(airport.longitude, airport.latitude) }

    val circleState = remember { CircleAnnotationState() }
    circleState.circleColor = accentColor
    circleState.circleRadius = MarkerCircleRadius
    circleState.circleStrokeColor = Color.White
    circleState.circleStrokeWidth = MarkerCircleStrokeWidth
    CircleAnnotation(point = point, circleAnnotationState = circleState)

    val labelState = remember { PointAnnotationState() }
    labelState.textField = airport.iataCode
    labelState.textColor = Color.White
    labelState.textHaloColor = Color.Black
    labelState.textHaloWidth = MarkerLabelHaloWidth
    labelState.textSize = MarkerLabelTextSize
    labelState.textOffset = MarkerLabelOffset
    PointAnnotation(point = point, pointAnnotationState = labelState)
}

@Preview(showBackground = true)
@Composable
private fun FlightGlobePreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        FlightGlobe(route = null)
    }
}
