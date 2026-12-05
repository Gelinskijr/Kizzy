package com.my.kizzy.feature_custom_rpc

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.my.kizzy.domain.model.rpc.RpcConfig

@Composable
internal fun PurpleLivePreview(rpc: RpcConfig) {

    val purple = Color(0xFFC59AFF)

    val activity = when (rpc.type.toIntOrNull()) {
        1 -> "TRANSMITINDO"
        2 -> "OUVINDO"
        3 -> "ASSISTINDO"
        4 -> "STATUS PERSONALIZADO"
        5 -> "COMPETINDO"
        else -> "JOGANDO"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF21172F)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                "PURPLE LIVE",
                color = purple,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                "Previa em tempo real",
                color = Color(0xFFB4A7C5),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(18.dp))

            Text(
                activity,
                color = purple,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF392650)),
                    contentAlignment = Alignment.Center
                ) {
                    if (
                        rpc.largeImg.startsWith("https://") ||
                        rpc.largeImg.startsWith("http://")
                    ) {
                        AsyncImage(
                            model = rpc.largeImg,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            "PV",
                            color = purple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        rpc.name.ifBlank { "Sua atividade" },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        rpc.details.ifBlank { "Detalhes da atividade" },
                        color = Color(0xFFDDD0EE),
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        rpc.state.ifBlank { "Seu status personalizado" },
                        color = Color(0xFFB4A7C5),
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (rpc.button1.isNotBlank()) {
                PurplePreviewButton(rpc.button1)
            }

            if (rpc.button2.isNotBlank()) {
                PurplePreviewButton(rpc.button2)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Visualizacao local da sua atividade",
                color = Color(0xFFB4A7C5),
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun PurplePreviewButton(label: String) {
    Box(
        modifier = Modifier
            .padding(top = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF392650))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = Color.White,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
