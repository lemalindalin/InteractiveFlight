package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute
import com.franckmbeutcha.interactiveflight.domain.model.GeoCoordinate
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ContainerBackground = Color(0xFFF4F5F9)
private val ContainerBorder = Color(0xFFE2E4EC)
private val DividerColor = Color(0xFFE7E9F0)
private val DepartureAccent = Color(0xFF4D7CFF)
private val ArrivalAccent = Color(0xFFA348E0)
private val StatPurpleAccent = Color(0xFFA348E0)
private val DragHandleColor = Color(0xFFD5D8E0)
private val PrimaryTextColor = Color(0xFF1A1C23)
private val SecondaryTextColor = Color(0xFF6B7280)
private val CityTextColor = Color(0xFF3A3D4A)
private val DashedLineColor = Color(0xFFD5D8E0)
private val PlaneIndicatorColor = Color(0xFF8B93A5)

private val CardDateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.US)

@Composable
fun RouteInfoCard(
    route: FlightRoute,
    modifier: Modifier = Modifier
) {
    val departureTime = remember(route) { LocalDateTime.now() }
    val arrivalTime = remember(route) { departureTime.plusMinutes(route.estimatedDurationMinutes.toLong()) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ContainerBackground,
        border = BorderStroke(1.dp, ContainerBorder),
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(width = 42.dp, height = 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(DragHandleColor)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RouteStat(
                    icon = Icons.Default.Schedule,
                    accentColor = StatPurpleAccent,
                    label = "Duration",
                    value = formatDuration(route.estimatedDurationMinutes)
                )
                RouteStat(
                    icon = Icons.Default.Flight,
                    accentColor = StatPurpleAccent,
                    label = "Distance",
                    value = formatDistance(route.distanceKm)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerColor)
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DepartureArrivalInfo(
                    label = "Depart",
                    code = route.departure.iataCode,
                    city = route.departure.city,
                    dateTime = departureTime.format(CardDateTimeFormatter),
                    accentColor = DepartureAccent,
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                )

                RouteIndicator(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )

                DepartureArrivalInfo(
                    label = "Arrive",
                    code = route.destination.iataCode,
                    city = route.destination.city,
                    dateTime = arrivalTime.format(CardDateTimeFormatter),
                    accentColor = ArrivalAccent,
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RouteStat(icon: ImageVector, accentColor: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.18f))
                .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = accentColor)
            Text(text = value, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = PrimaryTextColor)
        }
    }
}

@Composable
private fun DepartureArrivalInfo(
    label: String,
    code: String,
    city: String,
    dateTime: String,
    accentColor: Color,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = horizontalAlignment) {
        Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = accentColor)
        Text(text = code, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, color = PrimaryTextColor)
        Text(text = city, fontSize = 14.sp, color = CityTextColor)
        Text(text = dateTime, fontSize = 14.sp, color = SecondaryTextColor)
    }
}

@Composable
private fun RouteIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "routePlaneTransition")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "routePlaneProgress"
    )

    Box(modifier = modifier.height(24.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.Center)
        ) {
            drawLine(
                color = DashedLineColor,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(progress.coerceAtLeast(0.0001f)))
            Icon(
                imageVector = Icons.Default.Flight,
                contentDescription = null,
                tint = PlaneIndicatorColor,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(90f)
            )
            Spacer(modifier = Modifier.weight((1f - progress).coerceAtLeast(0.0001f)))
        }
    }
}

private fun formatDistance(distanceKm: Double): String {
    return String.format(Locale.US, "%,d km", Math.round(distanceKm))
}

private fun formatDuration(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return "${hours}h ${minutes}m"
}

@Preview(showBackground = true)
@Composable
private fun RouteInfoCardPreview() {
    val yyz = Airport("YYZ", "Toronto Pearson International Airport", "Toronto", "Canada", 43.6777, -79.6248)
    val lhr = Airport("LHR", "London Heathrow Airport", "London", "United Kingdom", 51.4700, -0.4543)

    InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
        RouteInfoCard(
            route = FlightRoute(
                departure = yyz,
                destination = lhr,
                distanceKm = 5706.0,
                estimatedDurationMinutes = 430,
                coordinates = listOf(
                    GeoCoordinate(yyz.latitude, yyz.longitude),
                    GeoCoordinate(lhr.latitude, lhr.longitude)
                )
            )
        )
    }
}