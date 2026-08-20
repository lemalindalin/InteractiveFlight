package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute
import com.franckmbeutcha.interactiveflight.domain.model.GeoCoordinate
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme

private val PanelHeight = 260.dp

@Composable
fun RouteTopPanel(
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
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 2 })

    LaunchedEffect(route) {
        val targetPage = if (route != null) 1 else 0
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress &&
            pagerState.currentPage == 1 &&
            route == null &&
            !isRouteLoading
        ) {
            onShowRouteClicked()
        }
    }

    HorizontalPager(
        state = pagerState,
        userScrollEnabled = canShowRoute || route != null,
        modifier = modifier
            .fillMaxWidth()
            .height(PanelHeight)
    ) { page ->
        when (page) {
            0 -> Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AirportRouteSelector(
                        departure = departure,
                        destination = destination,
                        onDepartureClick = onDepartureClick,
                        onDestinationClick = onDestinationClick,
                        onClearDeparture = onClearDeparture,
                        onClearDestination = onClearDestination,
                        modifier = Modifier.weight(1f)
                    )
                    SwapAirportsButton(onClick = onSwapAirports)
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onShowRouteClicked,
                        enabled = canShowRoute,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Show Route")
                    }

                    AnimatedVisibility(
                        visible = departure != null || destination != null,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        FilledTonalIconButton(onClick = onClearRoute) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear route")
                        }
                    }
                }
            }

            else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    isRouteLoading -> RouteLoadingIndicator()
                    route != null -> RouteInfoCard(route = route, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RouteTopPanelFieldsPreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        RouteTopPanel(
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
            onClearRoute = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RouteTopPanelRouteInfoPreview() {
    val yyz = Airport("YYZ", "Toronto Pearson International Airport", "Toronto", "Canada", 43.6777, -79.6248)
    val lhr = Airport("LHR", "London Heathrow Airport", "London", "United Kingdom", 51.4700, -0.4543)

    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        RouteTopPanel(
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
            onClearRoute = {}
        )
    }
}
