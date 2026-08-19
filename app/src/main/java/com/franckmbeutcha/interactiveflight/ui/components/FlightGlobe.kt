package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import com.mapbox.android.gestures.MoveGestureDetector
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.projection.generated.Projection
import com.mapbox.maps.extension.compose.style.standard.LightPresetValue
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardSatelliteStyle
import com.mapbox.maps.extension.compose.style.standard.rememberStandardSatelliteStyleState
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

@OptIn(MapboxExperimental::class)
@Composable
fun FlightGlobe(modifier: Modifier = Modifier) {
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
}

@Preview(showBackground = true)
@Composable
private fun FlightGlobePreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        FlightGlobe()
    }
}
