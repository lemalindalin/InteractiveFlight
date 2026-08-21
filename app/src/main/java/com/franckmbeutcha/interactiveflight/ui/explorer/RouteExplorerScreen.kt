package com.franckmbeutcha.interactiveflight.ui.explorer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.franckmbeutcha.interactiveflight.ui.components.AirportSearchSheet
import com.franckmbeutcha.interactiveflight.ui.components.ExplorerBottomSheet
import com.franckmbeutcha.interactiveflight.ui.components.FlightGlobe
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import kotlinx.coroutines.launch

private const val SheetHeightFraction = 0.56f
private val RouteFramingExtraMargin = 24.dp

@Composable
fun RouteExplorerScreen(
    modifier: Modifier = Modifier,
    viewModel: RouteExplorerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    var sheetHeightPx by remember { mutableIntStateOf(0) }
    val sheetHeightDp = with(density) { sheetHeightPx.toDp() }

    Box(modifier = modifier.fillMaxSize()) {
        FlightGlobe(
            route = uiState.route,
            modifier = Modifier.fillMaxSize(),
            routeBottomFramingPaddingPx = sheetHeightPx.toDouble() +
                with(density) { RouteFramingExtraMargin.toPx() }
        )

        RouteExplorerHeader(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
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
            onNonExploreItemSelected = {
                coroutineScope.launch { snackbarHostState.showSnackbar("Coming soon") }
            },
            onHeightMeasured = { sheetHeightPx = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(SheetHeightFraction)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = sheetHeightDp + 16.dp)
        ) {
            SnackbarHost(snackbarHostState)
        }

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

@Composable
private fun RouteExplorerHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = {}) {
            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Route Explorer", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Visualize your flight route",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row {
            IconButton(onClick = {}) {
                Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Profile")
            }
            IconButton(onClick = {}) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RouteExplorerHeaderPreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        RouteExplorerHeader()
    }
}
