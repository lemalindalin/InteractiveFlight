package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute
import com.franckmbeutcha.interactiveflight.domain.model.GeoCoordinate
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme

private val SheetCornerRadius = 36.dp
private val SheetBackground = Color.White
private val DragHandleColor = Color(0xFFD5D8E0)

@Composable
fun ExplorerBottomSheet(
    departure: Airport?,
    destination: Airport?,
    route: FlightRoute?,
    isRouteLoading: Boolean,
    canShowRoute: Boolean,
    errorMessage: String?,
    onDepartureClick: () -> Unit,
    onDestinationClick: () -> Unit,
    onClearDeparture: () -> Unit,
    onClearDestination: () -> Unit,
    onSwapAirports: () -> Unit,
    onShowRouteClicked: () -> Unit,
    onClearRoute: () -> Unit,
    onNonExploreItemSelected: () -> Unit,
    modifier: Modifier = Modifier,
    onHeightMeasured: (Int) -> Unit = {}
) {
    InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .onGloballyPositioned { onHeightMeasured(it.size.height) },
            shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
            color = SheetBackground,
            shadowElevation = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SheetDragHandle()

                RouteTopPanel(
                    departure = departure,
                    destination = destination,
                    route = route,
                    isRouteLoading = isRouteLoading,
                    canShowRoute = canShowRoute,
                    errorMessage = errorMessage,
                    onDepartureClick = onDepartureClick,
                    onDestinationClick = onDestinationClick,
                    onClearDeparture = onClearDeparture,
                    onClearDestination = onClearDestination,
                    onSwapAirports = onSwapAirports,
                    onShowRouteClicked = onShowRouteClicked,
                    onClearRoute = onClearRoute,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                BottomNavigationBar(
                    onNonExploreItemSelected = onNonExploreItemSelected,
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
    }
}

@Composable
private fun SheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 42.dp, height = 5.dp)
                .clip(RoundedCornerShape(50))
                .background(DragHandleColor)
        )
    }
}

@Preview(showBackground = true, heightDp = 560)
@Composable
private fun ExplorerBottomSheetEmptyPreview() {
    InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
        ExplorerBottomSheet(
            departure = null,
            destination = null,
            route = null,
            isRouteLoading = false,
            canShowRoute = false,
            errorMessage = null,
            onDepartureClick = {},
            onDestinationClick = {},
            onClearDeparture = {},
            onClearDestination = {},
            onSwapAirports = {},
            onShowRouteClicked = {},
            onClearRoute = {},
            onNonExploreItemSelected = {},
            modifier = Modifier.height(560.dp)
        )
    }
}

@Preview(showBackground = true, heightDp = 560)
@Composable
private fun ExplorerBottomSheetRouteInfoPreview() {
    val yyz = Airport("YYZ", "Toronto Pearson International Airport", "Toronto", "Canada", 43.6777, -79.6248)
    val lhr = Airport("LHR", "London Heathrow Airport", "London", "United Kingdom", 51.4700, -0.4543)

    InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
        ExplorerBottomSheet(
            departure = yyz,
            destination = lhr,
            route = FlightRoute(
                departure = yyz,
                destination = lhr,
                distanceKm = 5706.0,
                estimatedDurationMinutes = 430,
                coordinates = listOf(
                    GeoCoordinate(yyz.latitude, yyz.longitude),
                    GeoCoordinate(lhr.latitude, lhr.longitude)
                )
            ),
            isRouteLoading = false,
            canShowRoute = true,
            errorMessage = null,
            onDepartureClick = {},
            onDestinationClick = {},
            onClearDeparture = {},
            onClearDestination = {},
            onSwapAirports = {},
            onShowRouteClicked = {},
            onClearRoute = {},
            onNonExploreItemSelected = {},
            modifier = Modifier.height(560.dp)
        )
    }
}
