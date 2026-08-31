package com.swordfish.touchinput.radial.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import com.swordfish.touchinput.radial.LocalCignuroidPadTheme
import gg.padkit.ui.DefaultCrossForeground

@Composable
fun CignuroidCrossForeground(
    allowDiagonals: Boolean,
    directionState: State<Offset>,
) {
    DefaultCrossForeground(
        modifier = Modifier.fillMaxSize(),
        directionState = directionState,
        allowDiagonals = allowDiagonals,
        leftDial = {
            CignuroidCrossButton(it, Icons.AutoMirrored.Filled.KeyboardArrowLeft)
        },
        rightDial = {
            CignuroidCrossButton(it, Icons.AutoMirrored.Filled.KeyboardArrowRight)
        },
        topDial = {
            CignuroidCrossButton(it, Icons.Default.KeyboardArrowUp)
        },
        bottomDial = {
            CignuroidCrossButton(it, Icons.Default.KeyboardArrowDown)
        },
        foregroundComposite = {
            CignuroidCompositeForeground(it)
        },
    )
}

@Composable
private fun CignuroidCrossButton(
    pressedState: State<Boolean>,
    imageVector: ImageVector,
) {
    CignuroidButtonForeground(
        pressed = pressedState,
        label = { },
        icon = {
            Icon(
                modifier = Modifier.size(maxWidth * 0.5f, maxHeight * 0.5f),
                imageVector = imageVector,
                contentDescription = "",
                tint = LocalCignuroidPadTheme.current.icons(pressedState.value),
            )
        },
    )
}
