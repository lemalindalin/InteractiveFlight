package com.franckmbeutcha.interactiveflight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.franckmbeutcha.interactiveflight.ui.explorer.RouteExplorerScreen
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InteractiveFlightTheme(darkTheme = false, dynamicColor = false) {
                RouteExplorerScreen()
            }
        }
    }
}