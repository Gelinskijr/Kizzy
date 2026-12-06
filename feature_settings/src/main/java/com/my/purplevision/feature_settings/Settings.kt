package com.my.purplevision.feature_settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.my.purplevision.domain.model.user.User
import com.my.purplevision.resources.R
import com.my.purplevision.ui.components.Subtitle
import com.my.purplevision.ui.components.chips

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDrawer(
    user: User?,
    showPurpleVisionQuickieRequestItem: Boolean,
    onRequestAddTile: () -> Unit,
    navigateToProfile: () -> Unit,
    navigateToStyleAndAppearance: () -> Unit,
    navigateToLanguages: () -> Unit,
    navigateToAbout: () -> Unit,
    navigateToRpcSettings: () -> Unit,
    navigateToLogsScreen: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    val showExperience = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(false)
    }

    if (showExperience.value) {
        ExperienceDialog {
            showExperience.value = false
        }
    }


    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp),
        color = Color(0xFF120E1C)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.pv_drawer_logo),
                    contentDescription = "PurpleVision",
                    modifier = Modifier.size(42.dp)
                )

                Column(
                    modifier = Modifier.padding(start = 10.dp)
                ) {
                    Text(
                        text = "PURPLEVISION",
                        color = Color(0xFFD1ACFF),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Beyond Your Presence",
                        color = Color(0xFFADA1BD),
                        fontSize = 12.sp
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    if (user != null) {
                        ProfileCardSmall(user = user) {
                            navigateToProfile()
                        }
                    } else {
                        ElevatedCard(
                            onClick = { com.my.purplevision.ui.components.PurpleAudio.click(); navigateToProfile() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color(0xFF281B3C)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = Color(0xFFC59AFF),
                                    modifier = Modifier.size(32.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 10.dp)
                                ) {
                                    Text(
                                        text = "Minha conta",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Conectar ao Discord",
                                        color = Color(0xFFB5A6C7),
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFFC59AFF)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "PRINCIPAL",
                        color = Color(0xFF9F8DB7),
                        fontSize = 12.sp
                    )
                }

                item {
                    SettingsItemCard(
                        title = "Personalização",
                        icon = Icons.Outlined.Palette
                    ) {
                        navigateToStyleAndAppearance()
                    }
                }

                item {
                    HorizontalDivider(
                        color = Color(0xFF392A4C)
                    )
                }

                item {
                    Text(
                        text = "PREFERÊNCIAS",
                        color = Color(0xFF9F8DB7),
                        fontSize = 12.sp
                    )
                }

                item {
                    SettingsItemCard(
                        title = "Configurações",
                        icon = Icons.Outlined.Settings
                    ) {
                        navigateToRpcSettings()
                    }
                }

                item {
                    SettingsItemCard(
                        title = "Idioma",
                        icon = Icons.Outlined.Language
                    ) {
                        navigateToLanguages()
                    }
                }

                item {
                    HorizontalDivider(
                        color = Color(0xFF392A4C)
                    )
                }

                item {
                    Text(
                        text = "SUPORTE",
                        color = Color(0xFF9F8DB7),
                        fontSize = 12.sp
                    )
                }

                item {
                    SettingsItemCard(
                        title = "Comunidade Discord",
                        icon = ImageVector.vectorResource(
                            id = R.drawable.ic_discord
                        )
                    ) {
                        uriHandler.openUri(chips.first().url)
                    }
                }


                item {
                    SettingsItemCard(
                        title = "Purple Experience",
                        icon = Icons.Outlined.Info
                    ) {
                        showExperience.value = true
                    }
                }

                item {
                    SettingsItemCard(
                        title = "Sobre o PurpleVision",
                        icon = Icons.Outlined.Info
                    ) {
                        navigateToAbout()
                    }
                }

                item {
                    RequestQsTile(
                        visible = showPurpleVisionQuickieRequestItem,
                        onRequestAddTile = onRequestAddTile
                    )
                }
            }

            HorizontalDivider(
                color = Color(0xFF392A4C)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PURPLEVISION v" + BuildConfig.VERSION_NAME,
                    color = Color(0xFFC59AFF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "By AguaMolhada",
                    color = Color(0xFF9F8DB7),
                    fontSize = 11.sp
                )
                Text(
                    text = "Based on Kizzy",
                    color = Color(0xFF9F8DB7),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun RequestQsTile(
    visible: Boolean = true,
    onRequestAddTile: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(800))
    ) {
        SettingsItemCard(
            title = stringResource(R.string.qs_tile_label),
            icon = Icons.Outlined.Star,
            selected = true,
        ) {
            onRequestAddTile()
        }
    }
}


@Composable
fun SettingsItemCard(
    title: String,
    icon: ImageVector,
    selected: Boolean = false,
    onClick: () -> Unit = {},
) {
    NavigationDrawerItem(
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(
                text = title,
                maxLines = 1,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp)
                    .copy(fontWeight = FontWeight.SemiBold),
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier
                    .padding(end = 5.dp)
                    .size(23.dp)
            )
        },
        selected = selected,
        onClick = { com.my.purplevision.ui.components.PurpleAudio.click(); onClick() }
    )
}

@Composable
fun ProfileCardSmall(
    user: User?,
    navigateToProfile: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        onClick = { com.my.purplevision.ui.components.PurpleAudio.click(); navigateToProfile() }
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row {
                AsyncImage(
                    model = user?.getAvatarImage(),
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(50.dp)
                        .clip(CircleShape),
                    contentDescription = user?.username,
                    error = painterResource(R.drawable.error_avatar),
                    placeholder = painterResource(R.drawable.error_avatar),
                )
                Text(
                    buildAnnotatedString {
                        withStyle(
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Left
                            ).toSpanStyle()
                        ) {
                            append((user?.globalName ?: user?.username) + "\r\n")
                        }
                        withStyle(
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                textAlign = TextAlign.Left
                            ).toSpanStyle()
                        ) {
                            append(user?.username)
                            if (user?.discriminator != "0")
                                append("#${user?.discriminator}")
                        }
                    }
                )
            }
        }
    }
}

@Preview
@Composable
fun SettingsDrawerPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray)
    ) {
        SettingsDrawer(
            showPurpleVisionQuickieRequestItem = false,
            onRequestAddTile = {},
            user = null,
            navigateToProfile = {},
            navigateToStyleAndAppearance = {},
            navigateToLanguages = {},
            navigateToAbout = {},
            navigateToRpcSettings = {},
            navigateToLogsScreen = {}
        )
    }
}
