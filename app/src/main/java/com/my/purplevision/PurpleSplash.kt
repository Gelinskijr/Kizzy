package com.my.purplevision

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PurpleSplash(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.65f) }
    val opacity = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }
    val exit = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(1f, tween(900))
        }
        launch {
            opacity.animateTo(1f, tween(900))
        }
        progress.animateTo(1f, tween(8500))
        delay(1000)
        exit.animateTo(0f, tween(500))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exit.value
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF382052),
                        Color(0xFF100C19)
                    ),
                    radius = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = opacity.value
            }
        ) {
            Image(
                painter = painterResource(
                    id = R.drawable.purplevision_logo
                ),
                contentDescription = "PurpleVision",
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    }
            )

            Spacer(Modifier.height(20.dp))

            Row {
                Text(
                    text = "PURPLE",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Text(
                    text = "VISION",
                    color = Color(0xFFB58AFF),
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "BEYOND YOUR PRESENCE",
                color = Color(0xFFC2A8DF),
                fontSize = 10.sp,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "By AguaMolhada",
                color = Color(0xFFB58AFF),
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF30203F))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFB58AFF))
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Inicializando PurpleVision...",
                color = Color(0xFFB39BCB),
                fontSize = 11.sp
            )
        }
    }
}
