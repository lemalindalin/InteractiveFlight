package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

private enum class BottomNavItem(val label: String, val icon: ImageVector) {
    EXPLORE("Explore", Icons.Default.Explore),
    MY_FLIGHTS("My Flights", Icons.Default.Flight),
    AIRPORTS("Airports", Icons.Default.Place),
    ALERTS("Alerts", Icons.Default.Notifications),
    MORE("More", Icons.Default.MoreHoriz)
}

@Composable
fun BottomNavigationBar(
    modifier: Modifier = Modifier,
    onNonExploreItemSelected: () -> Unit = {}
) {
    NavigationBar(modifier = modifier) {
        BottomNavItem.entries.forEach { item ->
            val selected = item == BottomNavItem.EXPLORE
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onNonExploreItemSelected() },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}