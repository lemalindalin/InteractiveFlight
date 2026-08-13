package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme

@Composable
fun AirportField(
    label: String,
    airport: Airport?,
    onClick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = if (airport != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = airport?.let { "${it.city} (${it.iataCode})" } ?: label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (airport != null) FontWeight.Bold else FontWeight.Normal,
                color = if (airport != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            if (airport != null) {
                IconButton(onClick = onClear, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear $label airport",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AirportFieldEmptyPreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        AirportField(label = "From", airport = null, onClick = {}, onClear = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun AirportFieldFilledPreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        AirportField(
            label = "From",
            airport = Airport(
                iataCode = "SFO",
                name = "San Francisco International Airport",
                city = "San Francisco",
                country = "United States",
                latitude = 37.6213,
                longitude = -122.3790
            ),
            onClick = {},
            onClear = {}
        )
    }
}