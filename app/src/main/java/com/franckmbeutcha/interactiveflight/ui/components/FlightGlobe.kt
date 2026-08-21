package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute
import com.franckmbeutcha.interactiveflight.domain.model.GeoCoordinate
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import com.mapbox.android.gestures.MoveGestureDetector
import com.mapbox.geojson.Point
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.MapLoadingErrorType
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.MapboxMapComposable
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotationState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotationState
import com.mapbox.maps.extension.compose.annotation.generated.PolylineAnnotation
import com.mapbox.maps.extension.compose.annotation.generated.PolylineAnnotationState
import com.mapbox.maps.extension.compose.style.projection.generated.Projection
import com.mapbox.maps.extension.compose.style.standard.LightPresetValue
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardStyle
import com.mapbox.maps.extension.compose.style.standard.rememberStandardStyleState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.gestures.OnMoveListener
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private const val InitialCenterLongitude = 0.0
private const val InitialCenterLatitude = 20.0
private const val InitialZoom = 1.2
private const val InitialPitch = 0.0
private const val AutoRotationTickMillis = 50L
private const val AutoRotationDegreesPerSecond = 360.0 / 90.0

private const val RouteCameraFlyToDurationMillis = 1400L
private const val RouteCameraFramingPaddingPx = 120.0
private const val RouteCameraMaxZoom = 6.0

private val ContrastDarkColor = Color(0xFF1A1C23)

private val DepartureMarkerColor = Color(0xFF4D7CFF)
private val DestinationMarkerColor = Color(0xFFA348E0)
private const val MarkerCircleRadius = 8.0
private const val MarkerCircleStrokeWidth = 2.0
private const val MarkerLabelTextSize = 13.0
private const val MarkerLabelHaloWidth = 1.8
private val MarkerLabelOffset = listOf(0.0, -1.8)

private val RouteLineColor = Color(0xFF3D5AFE)
private const val RouteLineWidth = 3.5
private const val RouteLineOpacity = 0.95
private const val RouteLineDrawDurationMillis = 1600
private const val RouteLineMinimumPoints = 2

private val PlaneIconColor = ContrastDarkColor
private val PlaneIconSize = 34.dp
private const val PlaneFlightDurationMillis = 4000
private const val PlaneStartDelayMillis = 1600L
private const val PlaneIconBaseHeadingDegrees = 0.0

@Composable
fun FlightGlobe(
    route: FlightRoute?,
    modifier: Modifier = Modifier,
    routeBottomFramingPaddingPx: Double = RouteCameraFramingPaddingPx
) {
    var mapLoadFailed by remember { mutableStateOf(false) }
    var retryToken by remember { mutableStateOf(0) }

    if (mapLoadFailed) {
        GlobeLoadErrorContent(
            modifier = modifier.fillMaxSize(),
            onRetry = {
                mapLoadFailed = false
                retryToken++
            }
        )
    } else {
        key(retryToken) {
            MapboxGlobe(
                route = route,
                modifier = modifier,
                routeBottomFramingPaddingPx = routeBottomFramingPaddingPx,
                onMapLoadFailed = { mapLoadFailed = true }
            )
        }
    }
}

@OptIn(MapboxExperimental::class)
@Composable
private fun MapboxGlobe(
    route: FlightRoute?,
    modifier: Modifier,
    routeBottomFramingPaddingPx: Double,
    onMapLoadFailed: () -> Unit
) {
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(InitialCenterLongitude, InitialCenterLatitude))
            zoom(InitialZoom)
            pitch(InitialPitch)
        }
    }

    var isAutoRotating by remember { mutableStateOf(true) }

    MapboxMap(
        modifier = modifier.fillMaxSize(),
        mapViewportState = mapViewportState,
        style = {
            MapboxStandardStyle(
                standardStyleState = rememberStandardStyleState {
                    projection = Projection.GLOBE
                    configurationsState.lightPreset = LightPresetValue.DAY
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
            val errorSubscription = mapView.mapboxMap.subscribeMapLoadingError { error ->
                if (error.type == MapLoadingErrorType.STYLE) {
                    onMapLoadFailed()
                }
            }
            try {
                awaitCancellation()
            } finally {
                mapView.gestures.removeOnMoveListener(moveListener)
                errorSubscription.cancel()
            }
        }

        if (route != null) {
            RoutePolyline(route = route)
            AirportMarker(airport = route.departure, accentColor = DepartureMarkerColor)
            AirportMarker(airport = route.destination, accentColor = DestinationMarkerColor)
            RoutePlane(route = route)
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
                routeBottomFramingPaddingPx,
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
private fun GlobeLoadErrorContent(
    modifier: Modifier = Modifier,
    onRetry: () -> Unit
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "Unable to load the globe. Please try again.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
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
private fun RoutePlane(route: FlightRoute) {
    if (route.coordinates.size < 2) return

    val progress = remember(route) { Animatable(0f) }

    LaunchedEffect(route) {
        progress.snapTo(0f)
        delay(PlaneStartDelayMillis)
        while (true) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = PlaneFlightDurationMillis, easing = LinearEasing)
            )
        }
    }

    val lastIndex = route.coordinates.size - 1
    val segmentPosition = (progress.value * lastIndex).coerceIn(0f, lastIndex.toFloat())
    val segmentIndex = segmentPosition.toInt().coerceIn(0, lastIndex - 1)
    val segmentFraction = segmentPosition - segmentIndex
    val from = route.coordinates[segmentIndex]
    val to = route.coordinates[segmentIndex + 1]

    val currentPoint = GeoCoordinate(
        latitude = from.latitude + (to.latitude - from.latitude) * segmentFraction,
        longitude = from.longitude + (to.longitude - from.longitude) * segmentFraction
    )
    val headingDegrees = bearingDegrees(from, to)

    ViewAnnotation(
        options = viewAnnotationOptions {
            geometry(Point.fromLngLat(currentPoint.longitude, currentPoint.latitude))
        }
    ) {
        Icon(
            imageVector = Icons.Filled.Flight,
            contentDescription = null,
            tint = PlaneIconColor,
            modifier = Modifier
                .size(PlaneIconSize)
                .rotate((headingDegrees - PlaneIconBaseHeadingDegrees).toFloat())
        )
    }
}

private fun bearingDegrees(from: GeoCoordinate, to: GeoCoordinate): Double {
    val lat1 = Math.toRadians(from.latitude)
    val lat2 = Math.toRadians(to.latitude)
    val deltaLon = Math.toRadians(to.longitude - from.longitude)

    val y = sin(deltaLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLon)

    return (Math.toDegrees(atan2(y, x)) + 360.0).mod(360.0)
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
    labelState.textColor = ContrastDarkColor
    labelState.textHaloColor = Color.White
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
