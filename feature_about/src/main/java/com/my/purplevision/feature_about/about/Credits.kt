/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * Credits.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.purplevision.feature_about.about

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LocalAbsoluteTonalElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.my.purplevision.domain.model.Contributor
import com.my.purplevision.resources.R
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.CreditItem
import com.my.purplevision.ui.components.Subtitle
import kotlin.math.floor

data class Credit(val title: String = "", val license: String = "", val url: String = "")

const val GPL_V3 = "GNU General Public License v3.0"
const val APACHE_V2 = "Apache License, Version 2.0"
const val MIT = "MIT License"

const val readYou = "https://github.com/Ashinch/ReadYou"
const val seal = "https://github.com/JunkFood02/Seal"
const val materialColor = "https://github.com/material-foundation/material-color-utilities"
const val nintendoRepo = "https://github.com/ninstar/Rich-Presence-U"
const val XboxRpc = "https://github.com/MrCoolAndroid/Xbox-Rich-Presence-Discord"
const val monet = "https://github.com/Kyant0/Monet"

val creditsList = listOf(
    Credit("Read You", GPL_V3, readYou),
    Credit("Seal", GPL_V3, seal),
    Credit("material-color-utilities", APACHE_V2, materialColor),
    Credit("Rich-Presence-U", GPL_V3, nintendoRepo),
    Credit("Xbox-Rich-Presence-Discord", MIT, XboxRpc),
    Credit("Monet", APACHE_V2, monet)
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Credits(
    state: CreditScreenState,
    onBackPressed: () -> Unit
) {
    val uri = LocalUriHandler.current

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color(0xFF100C19),
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    Text("Licenças")
                },
                navigationIcon = {
                    BackButton { onBackPressed() }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFF100C19),
                    titleContentColor = androidx.compose.ui.graphics.Color.White,
                    navigationIconContentColor = androidx.compose.ui.graphics.Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "PURPLEVISION",
                    color = androidx.compose.ui.graphics.Color(0xFFC49AFF),
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "Desenvolvido e mantido por AguaMolhada",
                    color = androidx.compose.ui.graphics.Color(0xFFB4A8C3),
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            item {
                CreditItem(
                    title = "Based on Kizzy",
                    description = GPL_V3
                ) {
                    uri.openUri("https://github.com/dead8309/Kizzy")
                }
            }

            item {
                Subtitle(text = "Licenças de terceiros")
            }

            items(creditsList) { item ->
                CreditItem(
                    title = item.title,
                    description = item.license
                ) {
                    uri.openUri(item.url)
                }
            }
        }
    }
}
