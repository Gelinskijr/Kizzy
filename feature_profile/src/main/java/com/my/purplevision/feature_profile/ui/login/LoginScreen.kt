/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * LoginScreen.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.purplevision.feature_profile.ui.login

import android.annotation.SuppressLint

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.scale
import com.my.purplevision.feature_profile.R

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.my.purplevision.feature_profile.getUserInfo
import com.my.purplevision.feature_profile.ui.component.DiscordLoginButton
import com.my.purplevision.feature_profile.ui.component.DiscordLoginWebView
import com.my.purplevision.preference.Prefs
import com.my.purplevision.preference.Prefs.TOKEN
import com.my.purplevision.ui.components.BackButton
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginScreen(
    onCompleted: () -> Unit,
    onBackPressed: () -> Unit
) {
    var buttonEnabledState by remember { mutableStateOf(true) }
    var uiState: LoginUiState by remember { mutableStateOf(LoginUiState.InitialState) }
    val scope = rememberCoroutineScope()
    val modalBottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Purple Connect") },
                navigationIcon = { BackButton { onBackPressed() } })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                LoginUiState.InitialState -> {}
                LoginUiState.OnLoginClicked -> {
                    ModalBottomSheet(
                        onDismissRequest = {
                            uiState = LoginUiState.InitialState
                        },
                        sheetState = modalBottomSheetState,
                        dragHandle = {
                            BottomSheetDefaults.DragHandle()
                        },
                    ) {
                        DiscordLoginWebView {
                            Prefs[TOKEN] = it
                            scope.launch {
                                modalBottomSheetState.hide()
                                uiState = LoginUiState.OnLoginCompleted
                                getUserInfo(it, onInfoSaved = {
                                    onCompleted()
                                })
                            }
                        }
                    }
                }
                LoginUiState.OnLoginCompleted -> {
                    buttonEnabledState = false
                    CircularProgressIndicator()
                }
            }
            if (buttonEnabledState) {
                PurpleConnectContent(
                    onLogin = {
                        uiState = LoginUiState.OnLoginClicked
                    }
                )
            }
        }
    }
}

@Preview
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        onCompleted = {},
        onBackPressed = {}
    )
}
@Composable
private fun PurpleConnectContent(
    onLogin: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val transition = rememberInfiniteTransition()

    val logoScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.surface,
                        colors.primaryContainer.copy(alpha = 0.35f),
                        colors.background
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(30.dp))

        Image(
            painter = painterResource(
                R.drawable.purple_connect_logo
            ),
            contentDescription = "PurpleVision",
            modifier = Modifier
                .size(112.dp)
                .scale(logoScale)
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "PURPLEVISION",
            color = colors.primary,
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp
        )

        Text(
            text = "BEYOND YOUR PRESENCE",
            color = colors.onSurfaceVariant,
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Conecte seu universo.",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Transforme suas atividades em uma presença única no Discord.",
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(26.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surfaceVariant.copy(
                    alpha = 0.65f
                )
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                ConnectFeature(
                    "01",
                    "Presença personalizada",
                    "Mostre suas atividades do seu jeito."
                )

                ConnectFeature(
                    "02",
                    "Integração multimídia",
                    "Compartilhe músicas, jogos e aplicativos."
                )

                ConnectFeature(
                    "03",
                    "Sua própria identidade",
                    "Personalize cada detalhe da experiência."
                )
            }
        }

        Spacer(Modifier.height(26.dp))

        DiscordLoginButton(
            onClick = onLogin,
            enabled = true
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Conecte sua conta para começar.",
            color = colors.onSurfaceVariant,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(30.dp))

        Text(
            text = "By AguaMolhada",
            color = colors.primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "PURPLEVISION • CONNECT EXPERIENCE",
            color = colors.onSurfaceVariant,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ConnectFeature(
    number: String,
    title: String,
    description: String
) {
    val colors = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    colors.primary.copy(alpha = 0.14f),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = colors.primary,
                fontWeight = FontWeight.Bold
            )
        }

        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = description,
                color = colors.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
    }
}
