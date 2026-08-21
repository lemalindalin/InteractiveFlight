package com.franckmbeutcha.interactiveflight.ui.explorer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.franckmbeutcha.interactiveflight.ui.components.AirportSearchSheet
import com.franckmbeutcha.interactiveflight.ui.components.ExplorerBottomSheet
import com.franckmbeutcha.interactiveflight.ui.components.FlightGlobe

private const val SheetHeightFraction = 0.56f
private val RouteFramingExtraMargin = 24.dp

@Composable
fun RouteExplorerScreen(
    modifier: Modifier = Modifier,
    viewModel: RouteExplorerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val density = LocalDensity.current

    var sheetHeightPx by remember { mutableIntStateOf(0) }

    Box(modifier = modifier.fillMaxSize()) {
        FlightGlobe(
            route = uiState.route,
            modifier = Modifier.fillMaxSize(),
            routeBottomFramingPaddingPx = sheetHeightPx.toDouble() +
                with(density) { RouteFramingExtraMargin.toPx() }
        )

        ExplorerBottomSheet(
            departure = uiState.departure,
            destination = uiState.destination,
            route = uiState.route,
            isRouteLoading = uiState.isRouteLoading,
            canShowRoute = uiState.canShowRoute,
            errorMessage = uiState.errorMessage,
            onDepartureClick = viewModel::onFromFieldTapped,
            onDestinationClick = viewModel::onToFieldTapped,
            onClearDeparture = viewModel::onDepartureCleared,
            onClearDestination = viewModel::onDestinationCleared,
            onSwapAirports = viewModel::onSwapAirports,
            onShowRouteClicked = viewModel::onShowRouteClicked,
            onClearRoute = viewModel::onClearRoute,
            onHeightMeasured = { sheetHeightPx = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(SheetHeightFraction)
        )

        if (uiState.isSearchSheetVisible) {
            AirportSearchSheet(
                searchQuery = uiState.searchQuery,
                searchResults = uiState.searchResults,
                onQueryChanged = viewModel::onSearchQueryChanged,
                onAirportSelected = viewModel::onAirportSelected,
                onDismiss = viewModel::onSearchDismissed
            )
        }
    }
}
