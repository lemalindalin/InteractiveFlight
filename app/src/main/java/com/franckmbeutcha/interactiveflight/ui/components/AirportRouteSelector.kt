package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme

private val ContainerBackground = Color(0xFFF4F5F9)
private val ContainerBorder = Color(0xFFE2E4EC)
private val DividerColor = Color(0xFFE7E9F0)
private val DepartureAccent = Color(0xFF4D7CFF)
private val DestinationAccent = Color(0xFF10B981)
private val PrimaryTextColor = Color(0xFF1A1C23)
private val SecondaryTextColor = Color(0xFF6B7280)
private val ClearButtonBackground = Color(0xFFE7E9F0)
private val ClearButtonIconColor = Color(0xFF6B7280)

@Composable
fun AirportRouteSelector(
    departure: Airport?,
    destination: Airport?,
    onDepartureClick: () -> Unit,
    onDestinationClick: () -> Unit,
    onClearDeparture: () -> Unit,
    onClearDestination: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(136.dp),
        shape = RoundedCornerShape(22.dp),
        color = ContainerBackground,
        border = BorderStroke(1.dp, ContainerBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AirportSelectionField(
                icon = Icons.Default.TripOrigin,
                accentColor = DepartureAccent,
                label = "From",
                airport = departure,
                onClick = onDepartureClick,
                onClear = onClearDeparture,
                modifier = Modifier.weight(1f)
            )
            HorizontalDivider(color = DividerColor, thickness = 1.dp)
            AirportSelectionField(
                icon = Icons.Default.LocationOn,
                accentColor = DestinationAccent,
                label = "To",
                airport = destination,
                onClick = onDestinationClick,
                onClear = onClearDestination,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AirportSelectionField(
    icon: ImageVector,
    accentColor: Color,
    label: String,
    airport: Airport?,
    onClick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 20.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(24.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor
            )
            if (airport != null) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = PrimaryTextColor)) {
                            append(airport.city)
                        }
                        withStyle(SpanStyle(color = SecondaryTextColor)) {
                            append(" (${airport.iataCode})")
                        }
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Text(
                    text = "Select airport",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = SecondaryTextColor
                )
            }
        }

        if (airport != null) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(ClearButtonBackground)
                    .clickable(onClick = onClear),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear $label airport",
                    tint = ClearButtonIconColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.size(20.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AirportRouteSelectorEmptyPreview() {
    InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
        AirportRouteSelector(
            departure = null,
            destination = null,
            onDepartureClick = {},
            onDestinationClick = {},
            onClearDeparture = {},
            onClearDestination = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AirportRouteSelectorFilledPreview() {
    InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
        AirportRouteSelector(
            departure = Airport(
                iataCode = "SFO",
                name = "San Francisco International Airport",
                city = "San Francisco",
                country = "United States",
                latitude = 37.6213,
                longitude = -122.3790
            ),
            destination = Airport(
                iataCode = "LHR",
                name = "London Heathrow Airport",
                city = "London",
                country = "United Kingdom",
                latitude = 51.4700,
                longitude = -0.4543
            ),
            onDepartureClick = {},
            onDestinationClick = {},
            onClearDeparture = {},
            onClearDestination = {}
        )
    }
}