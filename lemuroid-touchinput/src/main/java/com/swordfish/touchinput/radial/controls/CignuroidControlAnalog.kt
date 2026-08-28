package com.swordfish.touchinput.radial.controls

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.swordfish.touchinput.radial.LocalCignuroidPadTheme
import com.swordfish.touchinput.radial.ui.CignuroidButtonForeground
import com.swordfish.touchinput.radial.ui.CignuroidControlBackground
import gg.padkit.PadKitScope
import gg.padkit.controls.ControlAnalog
import gg.padkit.ids.Id

context(PadKitScope)
@Composable
fun CignuroidControlAnalog(
    modifier: Modifier = Modifier,
    analogPressId: Id.Key? = null,
    id: Id.ContinuousDirection,
) {
    val theme = LocalCignuroidPadTheme.current
    Box(
        modifier = modifier.padding(theme.padding),
        contentAlignment = Alignment.Center,
    ) {
        ControlAnalog(
            id = id,
            analogPressId = analogPressId,
            background = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { CignuroidControlBackground(Modifier.fillMaxSize(0.8f)) }
            },
            foreground = { CignuroidButtonForeground(pressed = it) },
        )
    }
}
