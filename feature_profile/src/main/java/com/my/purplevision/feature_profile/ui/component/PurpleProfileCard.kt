package com.my.purplevision.feature_profile.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.my.purplevision.domain.model.user.User
import com.my.purplevision.resources.R

@Composable
fun PurpleProfileCard(user: User?) {
    val colors = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current

    if (user == null) {
        Text("Perfil indisponível")
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = colors.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        colors.primaryContainer,
                                        colors.primary,
                                        colors.surface
                                    )
                                )
                            )
                    )

                    user.getBannerImage()?.let { banner ->
                        AsyncImage(
                            model = banner,
                            contentDescription = "Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                    }

                    AsyncImage(
                        model = user.getAvatarImage(),
                        contentDescription = "Avatar",
                        placeholder = painterResource(R.drawable.error_avatar),
                        error = painterResource(R.drawable.error_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 20.dp)
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(4.dp, colors.primary, CircleShape)
                    )
                }

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        "DISCORD PROFILE",
                        color = colors.primary,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        user.globalName ?: user.username ?: "Usuário",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "@${user.username.orEmpty()}",
                        color = colors.onSurfaceVariant,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = colors.primaryContainer
                    ) {
                        Text(
                            "Conta vinculada",
                            modifier = Modifier.padding(12.dp, 7.dp),
                            color = colors.onPrimaryContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (user.nitro == true || !user.badges.isNullOrEmpty()) {
                        Spacer(Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (user.nitro == true) {
                                AsyncImage(
                                    model = NITRO_ICON,
                                    contentDescription = "Nitro",
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            user.badges?.take(8)?.forEach { badge ->
                                AsyncImage(
                                    model = badge.icon,
                                    contentDescription = badge.name,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        PurpleProfileSection("SOBRE MIM") {
            Text(
                user.bio?.takeIf { it.isNotBlank() }
                    ?: "Nenhuma biografia definida.",
                color = colors.onSurfaceVariant,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }

        PurpleProfileSection("INFORMAÇÕES DA CONTA") {
            Text(
                "Identificador do Discord",
                fontSize = 12.sp,
                color = colors.onSurfaceVariant
            )

            Spacer(Modifier.height(6.dp))

            Text(
                user.id ?: "Indisponível",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )

            if (!user.id.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        clipboard.setText(
                            AnnotatedString(user.id.orEmpty())
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Copiar ID")
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                if (user.verified)
                    "Conta verificada"
                else
                    "Verificação não confirmada",
                color = colors.onSurfaceVariant,
                fontSize = 12.sp
            )
        }

        PurpleProfileSection("PURPLEVISION") {
            Text(
                "Sua identidade, sua presença.",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                "Personalize sua experiência através do Purple Live, Purple Music e Purple Studio.",
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun PurpleProfileSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                title,
                color = colors.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Spacer(Modifier.height(12.dp))

            content()
        }
    }
}
