package com.franckmbeutcha.interactiveflight.ui.explorer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.franckmbeutcha.interactiveflight.ui.components.AirportRouteSelector
import com.franckmbeutcha.interactiveflight.ui.components.AirportSearchSheet
import com.franckmbeutcha.interactiveflight.ui.components.BottomNavigationBar
import com.franckmbeutcha.interactiveflight.ui.components.FlightGlobe
import com.franckmbeutcha.interactiveflight.ui.components.RouteInfoCard
import com.franckmbeutcha.interactiveflight.ui.components.RouteLoadingIndicator
import com.franckmbeutcha.interactiveflight.ui.components.SwapAirportsButton
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import kotlinx.coroutines.launch

@Composable
fun RouteExplorerScreen(
    modifier: Modifier = Modifier,
    viewModel: RouteExplorerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { RouteExplorerHeader() },
        bottomBar = {
            BottomNavigationBar(
                onNonExploreItemSelected = {
                    coroutineScope.launch { snackbarHostState.showSnackbar("Coming soon") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AirportRouteSelector(
                    departure = uiState.departure,
                    destination = uiState.destination,
                    onDepartureClick = viewModel::onFromFieldTapped,
                    onDestinationClick = viewModel::onToFieldTapped,
                    onClearDeparture = viewModel::onDepartureCleared,
                    onClearDestination = viewModel::onDestinationCleared,
                    modifier = Modifier.weight(1f)
                )
                SwapAirportsButton(onClick = viewModel::onSwapAirports)
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = viewModel::onShowRouteClicked,
                    enabled = uiState.canShowRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Show Route")
                }

                AnimatedVisibility(
                    visible = uiState.departure != null || uiState.destination != null,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    FilledTonalIconButton(onClick = viewModel::onClearRoute) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear route")
                    }
                }
            }

            val route = uiState.route
            if (uiState.isRouteLoading) {
                RouteLoadingIndicator()
            } else if (route == null) {
                Text(
                    text = "Select two airports to explore a route",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            AnimatedVisibility(
                visible = route != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                route?.let {
                    RouteInfoCard(route = it, modifier = Modifier.padding(16.dp))
                }
            }

            FlightGlobe(
                route = route,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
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