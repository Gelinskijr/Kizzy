/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * Features.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.purplevision.feature_home.feature

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.my.purplevision.ui.components.KSwitch
import com.my.purplevision.ui.components.PurpleAudio
import com.my.purplevision.ui.components.purpleMotionClick
import com.my.purplevision.feature_home.R

@Composable
fun Features(
    homeItems: List<HomeFeature> = emptyList(),
    onValueUpdate: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        homeItems.chunked(2).forEachIndexed { rowIndex, items ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items.forEachIndexed { index, feature ->
                    PurpleFeatureCard(
                        feature = feature,
                        modifier = Modifier.weight(1f),
                        onToggle = {
                            PurpleAudio.click()
                            feature.onCheckedChange(!feature.isChecked)
                            onValueUpdate(rowIndex * 2 + index)
                        }
                    )
                }

                if (items.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PurpleFeatureCard(
    feature: HomeFeature,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)

    val accent = when (feature.title) {
        "Purple Music" -> Color(0xFFE99ACB)
        "Purple Labs" -> Color(0xFFE7BE80)
        else -> colors.primary
    }

    val description = when (feature.title) {
        "Purple Detect" -> "Detecção automática"
        "Purple Music" -> "Integração musical"
        "Purple Live" -> "Crie sua presença"
        "Purple Studio" -> "Suas criações"
        "Purple Labs" -> "Recursos experimentais"
        else -> "Futuras novidades"
    }

    Column(
        modifier = modifier
            .height(166.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        if (feature.isChecked)
                            colors.primaryContainer
                        else
                            colors.surfaceVariant,
                        colors.surface
                    )
                )
            )
            .border(
                width = 1.dp,
                color = accent.copy(
                    alpha = if (feature.isChecked) 0.8f else 0.25f
                ),
                shape = shape
            )
            .then(
                if (feature.route != null) {
                    Modifier.purpleMotionClick {
                        feature.route?.let {
                            PurpleAudio.click()
                            feature.onClick(it)
                        }
                    }
                } else Modifier
            )
            .padding(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        accent.copy(alpha = 0.14f),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(feature.icon),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            if (feature.route != null) {
                Icon(
                    painter = painterResource(
                        R.drawable.ic_purple_arrow
                    ),
                    contentDescription = "Abrir",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = feature.title,
            color = colors.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = description,
            color = colors.onSurfaceVariant,
            fontSize = 11.sp,
            maxLines = 2
        )

        Spacer(Modifier.weight(1f))

        if (feature.showSwitch) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(
                            if (feature.isChecked)
                                Color(0xFF70DB9C)
                            else
                                colors.onSurfaceVariant.copy(alpha = 0.5f),
                            RoundedCornerShape(50)
                        )
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    text = if (feature.isChecked)
                        "Ativo"
                    else
                        "Inativo",
                    fontSize = 11.sp,
                    color = if (feature.isChecked)
                        Color(0xFF70DB9C)
                    else
                        colors.onSurfaceVariant
                )

                Spacer(Modifier.weight(1f))

                KSwitch(
                    checked = feature.isChecked,
                    modifier = Modifier,
                    onClick = onToggle
                )
            }
        } else {
            Text(
                text = if (feature.route != null)
                    "Explorar"
                else
                    "Em desenvolvimento",
                fontSize = 10.sp,
                color = accent
            )
        }
    }
}
