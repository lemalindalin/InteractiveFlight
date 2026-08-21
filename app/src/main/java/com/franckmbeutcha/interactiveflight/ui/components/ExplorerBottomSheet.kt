package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.franckmbeutcha.interactiveflight.domain.model.Airport
import com.franckmbeutcha.interactiveflight.domain.model.FlightRoute
import com.franckmbeutcha.interactiveflight.domain.model.GeoCoordinate
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val SheetCornerRadius = 36.dp
private val SheetBackground = Color.White
private val DragHandleColor = Color(0xFFD5D8E0)
private val SheetTitleColor = Color(0xFF1A1C23)
private val SheetTitleIconColor = Color(0xFF6B7280)
private const val SheetTitle = "Route Explorer"
private const val CollapseFlingVelocityThresholdPxPerSec = 800f
private const val SnapAnimationDurationMillis = 250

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
    var containerHeightPx by remember { mutableIntStateOf(0) }
    var titleBarHeightPx by remember { mutableIntStateOf(0) }
    val maxCollapseOffsetPx = (containerHeightPx - titleBarHeightPx).coerceAtLeast(0).toFloat()

    var isExpanded by remember { mutableStateOf(true) }
    val offsetY = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(route) {
        if (route != null && !isExpanded) {
            isExpanded = true
            offsetY.animateTo(0f, animationSpec = tween(SnapAnimationDurationMillis))
        }
    }

    InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .onGloballyPositioned {
                    containerHeightPx = it.size.height
                    onHeightMeasured(it.size.height)
                }
                .offset { IntOffset(0, offsetY.value.roundToInt()) },
            shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
            color = SheetBackground,
            shadowElevation = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SheetTitleBar(
                    isExpanded = isExpanded,
                    onToggle = {
                        val target = if (isExpanded) maxCollapseOffsetPx else 0f
                        isExpanded = !isExpanded
                        coroutineScope.launch {
                            offsetY.animateTo(target, animationSpec = tween(SnapAnimationDurationMillis))
                        }
                    },
                    modifier = Modifier
                        .onGloballyPositioned { titleBarHeightPx = it.size.height }
                        .draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { delta ->
                                coroutineScope.launch {
                                    val newValue = (offsetY.value + delta).coerceIn(0f, maxCollapseOffsetPx)
                                    offsetY.snapTo(newValue)
                                }
                            },
                            onDragStopped = { velocity ->
                                val target = when {
                                    velocity > CollapseFlingVelocityThresholdPxPerSec -> maxCollapseOffsetPx
                                    velocity < -CollapseFlingVelocityThresholdPxPerSec -> 0f
                                    offsetY.value > maxCollapseOffsetPx / 2f -> maxCollapseOffsetPx
                                    else -> 0f
                                }
                                isExpanded = target == 0f
                                offsetY.animateTo(target, animationSpec = tween(SnapAnimationDurationMillis))
                            }
                        )
                )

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
private fun SheetTitleBar(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 42.dp, height = 5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(DragHandleColor)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = SheetTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = SheetTitleColor
            )
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = if (isExpanded) "Collapse route panel" else "Expand route panel",
                    tint = SheetTitleIconColor
                )
            }
        }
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
