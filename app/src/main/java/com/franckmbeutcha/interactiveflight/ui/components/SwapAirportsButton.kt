package com.franckmbeutcha.interactiveflight.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import com.franckmbeutcha.interactiveflight.ui.theme.InteractiveFlightTheme

@Composable
fun SwapAirportsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var rotationTarget by remember { mutableFloatStateOf(0f) }
    val rotation by animateFloatAsState(
        targetValue = rotationTarget,
        animationSpec = tween(durationMillis = 300),
        label = "swapButtonRotation"
    )

    FilledIconButton(
        onClick = {
            rotationTarget += 180f
            onClick()
        },
        modifier = modifier,
        shape = CircleShape
    ) {
        Icon(
            imageVector = Icons.Default.SwapHoriz,
            contentDescription = "Swap departure and destination",
            modifier = Modifier.rotate(rotation)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SwapAirportsButtonPreview() {
    InteractiveFlightTheme(darkTheme = true, dynamicColor = false) {
        SwapAirportsButton(onClick = {})
    }
}