package com.my.purplevision.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.ripple

fun Modifier.purpleMotionClick(
    onClick: () -> Unit
): Modifier = composed {

    if (!PurpleExperience.motion ||
        PurpleExperience.performanceMode
    ) {
        this.clickable(onClick = onClick)
    } else {

        val interaction = remember {
            MutableInteractionSource()
        }

        val pressed by interaction.collectIsPressedAsState()

        val scale = animateFloatAsState(
            targetValue = if (pressed) 0.97f else 1f,
            animationSpec = tween(
                durationMillis = 120
            ),
            label = "PurpleMotion"
        )

        this.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }.clickable(
            interactionSource = interaction,
            indication = ripple(),
            onClick = onClick
        )
    }
}
