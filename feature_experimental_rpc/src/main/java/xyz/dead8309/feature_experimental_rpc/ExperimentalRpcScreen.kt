/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * ExperimentalRpcScreen.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package xyz.dead8309.feature_experimental_rpc


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AppsOutage
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AppSettingsAlt
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.my.purplevision.data.rpc.TemplateKeys
import com.my.purplevision.feature_rpc_base.AppUtils
import com.my.purplevision.feature_rpc_base.services.AppDetectionService
import com.my.purplevision.feature_rpc_base.services.CustomRpcService
import com.my.purplevision.feature_rpc_base.services.ExperimentalRpc
import com.my.purplevision.feature_rpc_base.services.MediaRpcService
import com.my.purplevision.resources.R
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.RpcFieldWithCompletions
import com.my.purplevision.ui.components.SettingItem
import com.my.purplevision.ui.components.Subtitle
import com.my.purplevision.ui.components.SwitchBar
import com.my.purplevision.ui.components.preference.PreferenceSwitch
import com.my.purplevision.ui.components.preference.PreferencesHint

private val completions = listOf(
    TemplateKeys.MEDIA_TITLE to R.string.completion_media_title,
    TemplateKeys.MEDIA_ARTIST to R.string.completion_media_artist,
    TemplateKeys.MEDIA_AUTHOR to R.string.completion_media_author,
    TemplateKeys.APP_NAME to R.string.completion_app_name,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperimentalRpcScreen(
    onBackPressed: () -> Unit,
    state: UiState,
    hasUsageAccess: Boolean,
    hasNotificationAccess: Boolean,
    navigateToAppSelection: () -> Unit,
    onEvent: (UiEvent) -> Unit,
) {
    val context = LocalContext.current
    var experimentalRpcRunning by remember { mutableStateOf(AppUtils.experimentalRpcRunning()) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState(),
        canScroll = { true }
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Purple Labs",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                },
                navigationIcon = { BackButton { onBackPressed() } },
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->

        Column(modifier = Modifier.padding(paddingValues)) {
            AnimatedVisibility(
                visible = !hasUsageAccess
            ) {
                PreferencesHint(
                    title = stringResource(id = R.string.usage_access),
                    description = stringResource(id = R.string.usage_access_desc),
                    icon = Icons.Default.AppsOutage,
                ) {
                    when (hasUsageAccess) {
                        false -> context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        else -> Unit
                    }
                }
            }
            AnimatedVisibility(
                visible = !hasNotificationAccess
            ) {
                PreferencesHint(
                    title = stringResource(id = R.string.permission_required),
                    description = stringResource(id = R.string.request_for_notification_access),
                    icon = Icons.Default.Warning,
                ) {
                    if (!hasNotificationAccess) {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }
                }
            }

            PurpleLabsHeader(
                running = experimentalRpcRunning,
                enabled = hasUsageAccess && hasNotificationAccess,
            ) {
                experimentalRpcRunning = !experimentalRpcRunning
                when (experimentalRpcRunning) {
                    true -> {
                        context.stopService(Intent(context, AppDetectionService::class.java))
                        context.stopService(Intent(context, CustomRpcService::class.java))
                        context.stopService(Intent(context, MediaRpcService::class.java))
                        context.startService(Intent(context, ExperimentalRpc::class.java))
                    }

                    false -> context.stopService(Intent(context, ExperimentalRpc::class.java))
                }
            }
            LazyColumn(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Subtitle(text = "SMART PRESENCE")
                }
                item {
                    PurpleLabsOption {
                    PreferenceSwitch(
                        title = "Detectar aplicativos",
                        description = "Identifique jogos e aplicativos em execução.",
                        isChecked = state.isAppsRpcPartEnabled,
                        onClick = {
                            onEvent(UiEvent.ToggleAppsRpcPart(!state.isAppsRpcPartEnabled))
                        },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_apps),
                                modifier = Modifier
                                    .padding(start = 8.dp, end = 16.dp)
                                    .size(24.dp),
                                contentDescription = null
                            )
                        },
                    )
                    }
                }
                item {
                    PurpleLabsOption {
                    PreferenceSwitch(
                        title = "Detectar mídias",
                        description = "Identifique músicas e vídeos automaticamente.",
                        isChecked = state.isMediaRpcPartEnabled,
                        onClick = {
                            onEvent(UiEvent.ToggleMediaRpcPart(!state.isMediaRpcPartEnabled))
                        },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_media_rpc),
                                modifier = Modifier
                                    .padding(start = 8.dp, end = 16.dp)
                                    .size(24.dp),
                                contentDescription = null
                            )
                        },
                    )
                    }
                }
                item {
                    SettingItem(
                        title = "Aplicativos autorizados",
                        description = "Gerencie os aplicativos que podem exibir atividades.",
                        icon = Icons.Outlined.AppSettingsAlt
                    ) {
                        navigateToAppSelection()
                    }
                }
                item {
                    Subtitle(
                        text = "PERSONALIZAÇÃO DE MÍDIA"
                    )
                }

                // Media Display Options
                item {
                    PurpleLabsOption {
                    PreferenceSwitch(
                        title = "Capa do álbum",
                        description = "Exibir a capa como imagem principal.",
                        isChecked = state.showCoverArt,
                        onClick = {
                            onEvent(UiEvent.ToggleShowCoverArt(!state.showCoverArt))
                        },
                        icon = Icons.Outlined.Image,
                    )
                    }
                }
                item {
                    PurpleLabsOption {
                    PreferenceSwitch(
                        title = "Ícone do aplicativo",
                        isChecked = state.showAppIcon,
                        onClick = {
                            onEvent(UiEvent.ToggleShowAppIcon(!state.showAppIcon))
                        },
                        icon = Icons.Outlined.Apps,
                    )
                    }
                }
                item {
                    PurpleLabsOption {
                    PreferenceSwitch(
                        title = "Estado da reprodução",
                        isChecked = state.showPlaybackState,
                        onClick = {
                            onEvent(UiEvent.ToggleShowPlaybackState(!state.showPlaybackState))
                        },
                        icon = Icons.Default.PlayCircle
                    )
                    }
                }
                item {
                    PurpleLabsOption {
                    PreferenceSwitch(
                        title = "Tempo de atividade",
                        isChecked = state.enableTimestamps,
                        onClick = {
                            onEvent(UiEvent.ToggleEnableTimestamps(!state.enableTimestamps))
                        },
                        icon = Icons.Default.Timer
                    )
                    }
                }
                item {
                    PurpleLabsOption {
                    PreferenceSwitch(
                        title = "Ocultar ao pausar",
                        isChecked = state.hideOnPause,
                        onClick = {
                            onEvent(UiEvent.ToggleHideOnPause(!state.hideOnPause))
                        },
                        icon = Icons.Default.PauseCircle
                    )
                    }
                }
                item {
                    Subtitle(text = "CONFIGURAÇÕES AVANÇADAS")
                }
                item {
                    RpcFieldWithCompletions(
                        value = state.templateName,
                        label = R.string.activity_name,
                        onValueChange = { onEvent(UiEvent.SetTemplateName(it)) },
                        completionList = completions
                    )
                }
                item {
                    RpcFieldWithCompletions(
                        value = state.templateDetails,
                        label = R.string.activity_details,
                        onValueChange = { onEvent(UiEvent.SetTemplateDetails(it)) },
                        completionList = completions
                    )
                }
                item {
                    RpcFieldWithCompletions(
                        value = state.templateState,
                        label = R.string.activity_state,
                        onValueChange = { onEvent(UiEvent.SetTemplateState(it)) },
                        completionList = completions
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                        )
                        Text(
                            text = stringResource(R.string.rpc_templates_note),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Light,
                        )
                    }
                }
            }
        }
    }
}




@Composable
private fun PurpleLabsOption(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF21172F))
    ) {
        content()
    }
}

@Composable
private fun PurpleLabsHeader(
    running: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val purple = Color(0xFFC59AFF)
    val secondary = Color(0xFFB4A7C5)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF392353),
                        Color(0xFF21172F)
                    )
                )
            )
            .padding(18.dp)
    ) {
        Text(
            "PURPLE LABS",
            color = purple,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "O futuro da sua presença começa aqui.",
            color = secondary,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (running) Color(0xFF66D9A0)
                        else Color(0xFF998BAA)
                    )
            )

            Spacer(Modifier.width(8.dp))

            Text(
                if (running) "SERVIÇO ATIVADO"
                else "SERVIÇO DESATIVADO",
                color = if (running)
                    Color(0xFF66D9A0)
                else secondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "Ativar Purple Labs",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Detecção inteligente de atividades",
                    color = secondary,
                    fontSize = 11.sp
                )
            }

            Switch(
                checked = running,
                enabled = enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF9952DF),
                    uncheckedThumbColor = secondary,
                    uncheckedTrackColor = Color(0xFF49365E)
                )
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "EXPERIMENTAL TECHNOLOGY",
            color = purple.copy(alpha = 0.65f),
            fontSize = 9.sp,
            letterSpacing = 2.sp
        )
    }
}
