/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * AppsRpc.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

@file:Suppress("DEPRECATION")

package com.my.purplevision.feature_apps_rpc

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import android.annotation.SuppressLint
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AppsOutage
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.my.purplevision.feature_rpc_base.AppUtils
import com.my.purplevision.feature_rpc_base.services.AppDetectionService
import com.my.purplevision.feature_rpc_base.services.CustomRpcService
import com.my.purplevision.feature_rpc_base.services.ExperimentalRpc
import com.my.purplevision.feature_rpc_base.services.MediaRpcService
import com.my.purplevision.resources.R
import com.my.purplevision.ui.components.AppsItem
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.SearchBar
import com.my.purplevision.ui.components.SwitchBar
import com.my.purplevision.ui.components.preference.PreferencesHint

@SuppressLint("MutableCollectionMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppsRPC(
    state: AppsState,
    updateAppEnabled: (String) -> Unit,
    onBackPressed: () -> Unit,
    hasUsageAccess: Boolean,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState(),
        canScroll = { true })
    val ctx = LocalContext.current
    var serviceEnabled by remember { mutableStateOf(AppUtils.appDetectionRunning()) }
    var searchText by remember { mutableStateOf("") }
    var isSearchBarVisible by remember { mutableStateOf(false) }

    var appFilter by remember { mutableStateOf(0) }

    val enabledCount = state.apps.count {
        state.enabledApps[it.pkg] == true
    }

    val filteredApps = state.apps.filter { app ->
        val matchesSearch =
            app.name.contains(searchText, ignoreCase = true) ||
            app.pkg.contains(searchText, ignoreCase = true)

        val enabled = state.enabledApps[app.pkg] == true

        matchesSearch && when (appFilter) {
            1 -> enabled
            2 -> !enabled
            else -> true
        }
    }.sortedBy { it.name.lowercase() }


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Purple Detect",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                navigationIcon = { BackButton { onBackPressed() } },
                actions = {
                    if (isSearchBarVisible) {
                        Column(
                            modifier = Modifier.padding(10.dp)
                        ) {
                            SearchBar(
                                text = searchText,
                                onTextChanged = { searchText = it },
                                onClose = { isSearchBarVisible = false },
                                placeholder = stringResource(id = R.string.search_placeholder)
                            )
                        }
                    } else {
                        IconButton(onClick = { isSearchBarVisible = !isSearchBarVisible }) {
                            Icon(imageVector = Icons.Outlined.Search, contentDescription = "Search")
                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn {
                    item {
                        AnimatedVisibility(
                            visible = !hasUsageAccess
                        ) {
                            PreferencesHint(
                                title = stringResource(id = R.string.usage_access),
                                description = stringResource(id = R.string.usage_access_desc),
                                icon = Icons.Default.AppsOutage,
                            ) {
                                when (hasUsageAccess) {
                                    false -> ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                    else -> Unit
                                }
                            }
                        }
                    }
                    item {
                        PurpleDetectHeader(
                            running = serviceEnabled,
                            permission = hasUsageAccess,
                            total = state.apps.size,
                            enabledCount = enabledCount
                        ) {
                            serviceEnabled = !serviceEnabled
                            when (serviceEnabled) {
                                true -> {
                                    ctx.stopService(Intent(ctx, MediaRpcService::class.java))
                                    ctx.stopService(Intent(ctx, CustomRpcService::class.java))
                                    ctx.stopService(Intent(ctx, ExperimentalRpc::class.java))
                                    ctx.startService(Intent(ctx, AppDetectionService::class.java))
                                }

                                false -> ctx.stopService(
                                    Intent(
                                        ctx,
                                        AppDetectionService::class.java
                                    )
                                )
                            }
                        }
                    }
                    item {
                        PurpleDetectFilters(
                            selected = appFilter,
                            onSelected = { appFilter = it },
                            search = searchText,
                            onSearch = { searchText = it }
                        )
                    }

                    if (filteredApps.isEmpty()) {
                        item {
                            Text(
                                "Nenhum aplicativo encontrado",
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }

                    items(
                        filteredApps.size,
                        key = { filteredApps[it].pkg }
                    ) { i ->
                        val app = filteredApps[i]

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            AppsItem(
                                name = app.name,
                                pkg = app.pkg,
                                isChecked = state.enabledApps[app.pkg] ?: false,
                                onClick = { updateAppEnabled(app.pkg) }
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun PurpleDetectHeader(
    running: Boolean,
    permission: Boolean,
    total: Int,
    enabledCount: Int,
    onToggle: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        colors.primaryContainer,
                        colors.surface
                    )
                )
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            Icons.Default.AppsOutage,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(36.dp)
        )

        Text(
            "PURPLE DETECT",
            fontSize = 26.sp,
            color = colors.primary
        )

        Text(
            "Sua atividade em tempo real.",
            color = colors.onSurface
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Deteccao automatica")

                Text(
                    if (running)
                        "Servico ativo"
                    else
                        "Servico desativado",
                    color = colors.primary,
                    fontSize = 12.sp
                )
            }

            Switch(
                checked = running,
                enabled = permission,
                onCheckedChange = { onToggle() }
            )
        }

        Divider()

        Row {
            Column(Modifier.weight(1f)) {
                Text(
                    total.toString(),
                    fontSize = 30.sp,
                    color = colors.primary
                )
                Text("Apps encontrados", fontSize = 12.sp)
            }

            Column(Modifier.weight(1f)) {
                Text(
                    enabledCount.toString(),
                    fontSize = 30.sp,
                    color = colors.primary
                )
                Text("Apps habilitados", fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PurpleDetectFilters(
    selected: Int,
    onSelected: (Int) -> Unit,
    search: String,
    onSearch: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            placeholder = {
                Text("Pesquisar aplicativos...")
            },
            leadingIcon = {
                Icon(Icons.Outlined.Search, null)
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "Todos",
                "Ativos",
                "Inativos"
            ).forEachIndexed { index, label ->
                FilterChip(
                    selected = selected == index,
                    onClick = { onSelected(index) },
                    label = { Text(label) }
                )
            }
        }

        Text(
            "Aplicativos instalados",
            style = MaterialTheme.typography.titleMedium
        )
    }
}
