/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * About.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.purplevision.feature_about.about

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ContactSupport
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.my.purplevision.resources.R
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.preference.PreferencesHint
import com.my.purplevision.ui.components.SettingItem
import com.my.purplevision.feature_about.BuildConfig



const val github_Repository = "https://github.com/dead8309/Kizzy"
const val github_Release = "$github_Repository/releases"
const val github_Issues = "$github_Repository/issues/new"
const val github_privacy_policy = "$github_Repository/blob//master/TERMS_OF_SERVICE.md"


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun About(
    onBackPressed: () -> Unit,
    navigateToCredits: () -> Unit
) {
    val uri = LocalUriHandler.current
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }

    val purple = Color(0xFFC49AFF)
    val muted = Color(0xFFB4A8C3)
    val dark = Color(0xFF100C19)

    fun message(title: String, content: String) {
        dialogTitle = title
        dialogMessage = content
    }

    Scaffold(
        containerColor = dark,
        topBar = {
            TopAppBar(
                title = { Text("Sobre o PurpleVision") },
                navigationIcon = {
                    BackButton { onBackPressed() }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = dark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(
                            com.my.purplevision.feature_about.R.drawable.purplevision_logo
                        ),
                        contentDescription = "PurpleVision",
                        modifier = Modifier.size(100.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "PURPLEVISION",
                        color = purple,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Beyond Your Presence",
                        color = muted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        color = Color(0xFF302044),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text(
                            text = "Versao " + BuildConfig.VERSION_NAME + " - Beta",
                            color = purple,
                            modifier = Modifier.padding(
                                horizontal = 18.dp,
                                vertical = 8.dp
                            )
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF33204D),
                                    Color(0xFF21182F)
                                )
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(18.dp)
                ) {
                    Text(
                        text = "DESENVOLVEDOR",
                        color = muted,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Code,
                            contentDescription = null,
                            tint = purple,
                            modifier = Modifier.size(32.dp)
                        )

                        Spacer(Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "AguaMolhada",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Desenvolvedor e mantenedor do PurpleVision",
                                color = muted,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "INFORMAÇÕES",
                    color = muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            item {
                PurpleAboutCard(
                    "Atualizações",
                    "Informações sobre novas versões",
                    Icons.Outlined.Refresh
                ) {
                    message(
                        "Atualizações",
                        "O PurpleVision está atualmente em fase Beta. Novas versões serão anunciadas oficialmente em nossa comunidade."
                    )
                }
            }

            item {
                PurpleAboutCard(
                    "Registro de alterações",
                    "Novidades do PurpleVision",
                    Icons.Outlined.History
                ) {
                    message(
                        "Versão 1.0 - Beta",
                        "• Nova identidade visual.\n\n• Interface personalizada.\n\n• Tela de inicialização animada.\n\n• Novo menu de navegação.\n\n• Melhorias na apresentação do perfil."
                    )
                }
            }

            item {
                PurpleAboutCard(
                    "Comunidade",
                    "Suporte e sugestões",
                    Icons.Outlined.Forum
                ) {
                    uri.openUri("https://discord.gg/malditosshelby")
                }
            }

            item {
                PurpleAboutCard(
                    "TikTok",
                    "@aguamolhadarp",
                    Icons.Outlined.MusicNote
                ) {
                    uri.openUri("https://www.tiktok.com/@aguamolhadarp")
                }
            }

            item {
                PurpleAboutCard(
                    "Política de privacidade",
                    "Informações sobre seus dados",
                    Icons.Outlined.PrivacyTip
                ) {
                    message(
                        "Política de privacidade",
                        "O PurpleVision oferece funcionalidades de integração com o Discord. Algumas funções podem utilizar informações da conta e da atividade do dispositivo, conforme as permissões concedidas.\n\nVocê pode gerenciar as permissões nas configurações do Android.\n\nPara dúvidas sobre privacidade, entre em contato com nossa comunidade."
                    )
                }
            }

            item {
                PurpleAboutCard(
                    "Licenças",
                    "Informações legais",
                    Icons.Outlined.Description
                ) {
                    navigateToCredits()
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "PurpleVision © 2026",
                        color = purple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Text(
                        "By AguaMolhada",
                        color = muted,
                        fontSize = 12.sp
                    )

                    Text(
                        "Based on Kizzy",
                        color = muted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }

    if (dialogTitle.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { dialogTitle = "" },
            containerColor = Color(0xFF251A34),
            title = {
                Text(dialogTitle, color = purple)
            },
            text = {
                Text(dialogMessage, color = Color.White)
            },
            confirmButton = {
                TextButton(
                    onClick = { dialogTitle = "" }
                ) {
                    Text("Fechar", color = purple)
                }
            }
        )
    }
}

@Composable
private fun PurpleAboutCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF21182F)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFC49AFF),
                modifier = Modifier.size(26.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    description,
                    color = Color(0xFFB4A8C3),
                    fontSize = 13.sp
                )
            }

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF9985B3)
            )
        }
    }
}
