package com.my.purplevision.feature_custom_rpc

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalUriHandler
import coil.compose.AsyncImage
import com.my.purplevision.domain.model.rpc.RpcConfig
import kotlinx.coroutines.delay
import java.util.Locale

private val purple = Color(0xFFC59AFF)
private val secondary = Color(0xFFB4A7C5)

private fun imageUrl(value: String): String {
    val path = value.trim().removePrefix("mp:")
    return when {
        path.startsWith("attachments/") ||
        path.startsWith("external/") ->
            "https://media.discordapp.net/$path"
        else -> path
    }
}

private fun formatDuration(ms: Long): String {
    val seconds = ms.coerceAtLeast(0L) / 1000
    return String.format(
        Locale.US,
        "%02d:%02d:%02d",
        seconds / 3600,
        (seconds / 60) % 60,
        seconds % 60
    )
}

@Composable
fun PurpleLivePreview(
    rpc: RpcConfig,
    previewTitle: String = "PURPLE LIVE"
) {

    var now by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    val start = rpc.timestampsStart.toLongOrNull()
    val end = rpc.timestampsStop.toLongOrNull()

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
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                previewTitle,
                color = purple,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                "Prévia em tempo real",
                color = secondary,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                activity,
                color = purple,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(84.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF392650)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "PV",
                            color = purple,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (rpc.largeImg.isNotBlank()) {
                            AsyncImage(
                                model = imageUrl(rpc.largeImg),
                                contentDescription = rpc.largeText,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    if (rpc.smallImg.isNotBlank()) {
                        AsyncImage(
                            model = imageUrl(rpc.smallImg),
                            contentDescription = rpc.smallText,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF392650))
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        rpc.name.ifBlank { "Sua atividade" },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    if (rpc.details.isNotBlank()) {
                        Text(rpc.details, color = Color.White)
                    }

                    if (rpc.state.isNotBlank()) {
                        Text(rpc.state, color = secondary)
                    }

                    if (rpc.partyCurrentSize.isNotBlank()) {
                        val party = if (
                            rpc.partyMaxSize.isNotBlank()
                        ) {
                            "${rpc.partyCurrentSize}/${rpc.partyMaxSize}"
                        } else {
                            rpc.partyCurrentSize
                        }

                        Text(
                            "Jogadores: $party",
                            color = secondary,
                            fontSize = 12.sp
                        )
                    }

                    if (start != null && start > 0) {
                        Text(
                            "${formatDuration(now - start)} decorridos",
                            color = Color(0xFF75DBA0),
                            fontSize = 12.sp
                        )
                    }

                    if (end != null && end > 0) {
                        Text(
                            "${formatDuration(end - now)} restantes",
                            color = Color(0xFF75DBA0),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (
                start != null && end != null &&
                start > 0 && end > start
            ) {
                val progress = (
                    (now - start).toDouble() /
                    (end - start).toDouble()
                ).coerceIn(0.0, 1.0).toFloat()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF49365F))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(5.dp)
                            .background(purple)
                    )
                }
            }

            if (rpc.largeText.isNotBlank()) {
                Text(
                    "Imagem grande: ${rpc.largeText}",
                    color = secondary,
                    fontSize = 11.sp
                )
            }

            if (rpc.smallText.isNotBlank()) {
                Text(
                    "Imagem pequena: ${rpc.smallText}",
                    color = secondary,
                    fontSize = 11.sp
                )
            }

            if (rpc.platform.isNotBlank()) {
                Text(
                    "Plataforma: ${rpc.platform}",
                    color = secondary,
                    fontSize = 12.sp
                )
            }

            if (rpc.status.isNotBlank()) {
                Text(
                    "Status: ${rpc.status}",
                    color = secondary,
                    fontSize = 12.sp
                )
            }

            if (rpc.type == "1" && rpc.url.isNotBlank()) {
                Text(
                    "Transmissão: ${rpc.url}",
                    color = purple,
                    fontSize = 11.sp
                )
            }

            PurplePreviewButton(
                rpc.button1,
                rpc.button1link
            )

            PurplePreviewButton(
                rpc.button2,
                rpc.button2link
            )

            Spacer(Modifier.height(4.dp))

            Text(
                "Visualização local da sua atividade",
                color = secondary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun PurplePreviewButton(
    label: String,
    link: String
) {
    val uriHandler = LocalUriHandler.current

    if (label.isNotBlank()) {
        Button(
            onClick = {
                runCatching {
                    uriHandler.openUri(link)
                }
            },
            enabled = link.startsWith("https://") ||
                link.startsWith("http://"),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF392650),
                contentColor = Color.White
            )
        ) {
            Text(label)
        }
    }
}
