package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.projection.generated.Projection
import com.mapbox.maps.extension.compose.style.standard.LightPresetValue
import com.mapbox.maps.extension.compose.style.standard.MapboxStandardSatelliteStyle
import com.mapbox.maps.extension.compose.style.standard.rememberStandardSatelliteStyleState

private const val InitialCenterLongitude = 0.0
private const val InitialCenterLatitude = 20.0
private const val InitialZoom = 0.5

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
    )
}

@Preview(showBackground = true)
@Composable
private fun FlightGlobePreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        FlightGlobe()
    }
}
