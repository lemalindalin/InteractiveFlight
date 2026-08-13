package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.franckmbeutcha.interactiveflight.domain.model.Airport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AirportSearchSheet(
    searchQuery: String,
    searchResults: List<Airport>,
    onQueryChanged: (String) -> Unit,
    onAirportSelected: (Airport) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search airport, city or code") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                items(searchResults, key = { it.iataCode }) { airport ->
                    AirportResultRow(
                        airport = airport,
                        onClick = { onAirportSelected(airport) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AirportResultRow(airport: Airport, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null)
        },
        headlineContent = {
            Text(text = airport.iataCode, fontWeight = FontWeight.Bold)
        },
        supportingContent = {
            Text(text = "${airport.name}\n${airport.city}, ${airport.country}")
        }
    )
}