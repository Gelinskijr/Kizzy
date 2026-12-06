/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * UserScreen.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.purplevision.feature_profile.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.my.purplevision.feature_profile.ui.component.PurpleProfileCard
import com.my.purplevision.feature_profile.ui.component.ProfileNetworkError
import com.my.purplevision.preference.Prefs
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.shimmer.AnimatedShimmer
import com.my.purplevision.ui.components.shimmer.ShimmerProfileCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    state: UserState,
    onBackPressed: () -> Unit,
    onLoggedOut: () -> Unit = {}
) {
    var showLogout by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Purple Profile") },
                navigationIcon = {
                    BackButton { onBackPressed() }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (state) {
                UserState.Loading -> {
                    AnimatedShimmer {
                        ShimmerProfileCard(brush = it)
                    }
                }

                is UserState.Error -> {
                    ProfileNetworkError(
                        modifier = Modifier.fillMaxWidth(),
                        error = state.error
                    )
                    PurpleProfileCard(state.user)
                }

                is UserState.LoadingCompleted -> {
                    PurpleProfileCard(state.user)

                    OutlinedButton(
                        onClick = { showLogout = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Desconectar conta")
                    }
                }
            }

            Text(
                "PURPLEVISION • By AguaMolhada",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text("Desconectar conta?") },
            text = {
                Text("Você precisará conectar sua conta novamente para utilizar os recursos vinculados ao Discord.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogout = false
                        Prefs.remove(Prefs.TOKEN)
                        Prefs.remove(Prefs.USER_DATA)
                        Prefs.remove(Prefs.USER_ID)
                        Prefs.remove(Prefs.USER_BIO)
                        Prefs.remove(Prefs.USER_NITRO)
                        onLoggedOut()
                    }
                ) {
                    Text(
                        "Desconectar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogout = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
