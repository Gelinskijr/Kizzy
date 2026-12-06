/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * GamesScreen.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.purplevision.feature_console_rpc

import android.content.Intent
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.SportsEsports

import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.my.purplevision.domain.model.Game
import com.my.purplevision.domain.model.rpc.RpcConfig
import com.my.purplevision.feature_rpc_base.services.AppDetectionService
import com.my.purplevision.feature_rpc_base.services.CustomRpcService
import com.my.purplevision.feature_rpc_base.services.ExperimentalRpc
import com.my.purplevision.feature_rpc_base.services.MediaRpcService
import com.my.purplevision.preference.Prefs
import com.my.purplevision.resources.R
import com.my.purplevision.ui.components.BackButton
import com.my.purplevision.ui.components.SearchBar
import com.my.purplevision.ui.components.SwitchBar
import com.my.purplevision.ui.components.shimmer.AnimatedShimmer
import com.my.purplevision.ui.components.shimmer.ShimmerGamesScreen
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    onBackPressed: () -> Unit,
    onEvent: (UiEvent) -> Unit,
    state: GamesState,
    serviceEnabled: Boolean,
    isSearchBarVisible: Boolean,
) {
    var selected by remember {
        mutableStateOf("")
    }

    val context = LocalContext.current
    var isConsoleRpcRunning by remember {
        mutableStateOf(serviceEnabled)
    }
    var searchText by remember { mutableStateOf("") }

    val storage = remember {
        context.getSharedPreferences(
            "purple_gaming", 0
        )
    }

    var platformFilter by remember {
        mutableStateOf("Todos")
    }

    var favorites by remember {
        mutableStateOf(
            storage.getStringSet(
                "favorites", emptySet()
            )?.toSet() ?: emptySet<String>()
        )
    }

    var selectedGame by remember {
        mutableStateOf<Game?>(null)
    }

    var onlyFavorites by remember {
        mutableStateOf(false)
    }

    fun gameKey(game: Game): String {
        return game.platform + "|" + game.game_title
    }

    fun toggleFavorite(game: Game) {
        val key = gameKey(game)
        favorites = if (key in favorites)
            favorites - key
        else favorites + key

        storage.edit()
            .putStringSet("favorites", favorites)
            .apply()
    }


    val intent = Intent(context, CustomRpcService::class.java)
    Scaffold(
        Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchBarVisible) {
                        SearchBar(
                            onTextChanged = {
                                searchText = it
                                onEvent(UiEvent.Search(it))
                            },
                            text = searchText,
                            placeholder = stringResource(id = R.string.search_placeholder),
                            onClose = {
                                onEvent(UiEvent.CloseSearchBar)
                            }
                        )
                    } else {
                        Text(
                            text = "Purple Gaming",
                            style = MaterialTheme.typography.headlineLarge,
                        )
                    }
                },
                actions = {
                    if (!isSearchBarVisible) {
                        IconButton(onClick = { onEvent(UiEvent.OpenSearchBar) }) {
                            Icon(Icons.Default.Search, stringResource(id = R.string.search))
                        }
                    }
                },
                navigationIcon = { BackButton { onBackPressed() } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (state) {
                is GamesState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                        Button(onClick = { onEvent(UiEvent.TryAgain) }) {
                            Text(text = stringResource(id = R.string.try_again))
                        }
                    }
                }

                GamesState.Loading -> {
                    Column(
                        Modifier
                            .padding(padding)
                            .fillMaxSize()
                    ) {
                        AnimatedShimmer {
                            ShimmerGamesScreen(brush = it)
                        }
                    }
                }

                is GamesState.Success -> {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {

                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF382052),
                                            Color(0xFF171020)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Icon(
                                Icons.Filled.SportsEsports,
                                contentDescription = null,
                                tint = Color(0xFFC69AFF),
                                modifier = Modifier.size(38.dp)
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                "PURPLE GAMING",
                                color = Color(0xFFE1CAFF),
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Text(
                                "Seu jogo, sua presença.",
                                color = Color(0xFFB9A6CD)
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                if (isConsoleRpcRunning)
                                    "PRESENÇA ATIVA"
                                else "PRESENÇA DESATIVADA",
                                color = if (isConsoleRpcRunning)
                                    Color(0xFF81D9A1)
                                else Color(0xFFB9A6CD),
                                fontSize = 12.sp
                            )

                            selectedGame?.let { game ->
                                Spacer(Modifier.height(12.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF392650)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.SportsEsports,
                                        contentDescription = null,
                                        tint = Color(0xFFC69AFF),
                                        modifier = Modifier.size(48.dp)
                                    )

                                    AsyncImage(
                                        model = purpleGameCover(game),
                    onError = {
                        brokenGameCovers[game.game_title] = true
                    },
                                        contentDescription = game.game_title,
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(
                                    game.game_title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    game.platform,
                                    color = Color(0xFFC69AFF)
                                )
                            }
                        }

                        SwitchBar(
                            title = "Ativar presença",
                            isChecked = isConsoleRpcRunning
                        ) {

                            if (isConsoleRpcRunning ||
                                intent.hasExtra("RPC")) {
                            isConsoleRpcRunning = !isConsoleRpcRunning
                            when (isConsoleRpcRunning) {
                                true -> {
                                    if (intent.hasExtra("RPC")) {
                                        Prefs[Prefs.LAST_RUN_CONSOLE_RPC] =
                                            intent.getStringExtra("RPC")
                                        context.stopService(
                                            Intent(
                                                context,
                                                AppDetectionService::class.java
                                            )
                                        )
                                        context.stopService(
                                            Intent(
                                                context,
                                                MediaRpcService::class.java
                                            )
                                        )
                                        context.stopService(
                                            Intent(
                                                context,
                                                ExperimentalRpc::class.java
                                            )
                                        )
                                        context.startService(intent)
                                    }
                                }

                                false -> context.stopService(
                                    Intent(
                                        context,
                                        CustomRpcService::class.java
                                    )
                                )
                            }
                        }

                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(
                                    rememberScrollState()
                                )
                                .padding(horizontal = 16.dp),
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Todos",
                                "Xbox",
                                "PlayStation",
                                "PC",
                                "Nintendo"
                            ).forEach { platform ->
                                FilterChip(
                                    selected = platformFilter == platform,
                                    onClick = {
                                        platformFilter = platform
                                    },
                                    label = { Text(platform) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Text(
                                if (onlyFavorites)
                                    "Meus favoritos"
                                else "Biblioteca de jogos",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.weight(1f))

                            IconButton(
                                onClick = {
                                    onlyFavorites = !onlyFavorites
                                }
                            ) {
                                Icon(
                                    if (onlyFavorites)
                                        Icons.Filled.Favorite
                                    else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favoritos",
                                    tint = Color(0xFFB985F4)
                                )
                            }
                        }

                        val filteredGames = state.games.filter { game ->
                            val matchesPlatform =
                                platformFilter == "Todos" ||
                                game.platform.contains(
                                    platformFilter,
                                    ignoreCase = true
                                ) ||
                                (platformFilter == "Nintendo" &&
                                    game.platform.contains(
                                        "Wii",
                                        ignoreCase = true
                                    ))

                            matchesPlatform &&
                                (!onlyFavorites ||
                                    gameKey(game) in favorites)
                        }

                        LazyColumn {
                            items(filteredGames) { game ->
                                val resolvedCover = purpleGameCover(game)
                                SingleChoiceGameItem(
                                    game = game,

                                    selected = gameKey(game) == selected,
                                    favorite = gameKey(game) in favorites,
                                    onFavorite = {
                                        toggleFavorite(game)
                                    }
                                ) { info ->
                                    selected = gameKey(info)
                                    selectedGame = info
                                    val string = Json.encodeToString(
                                        RpcConfig(
                                            name = info.platform,
                                            details = info.game_title,
                                            timestampsStart = System.currentTimeMillis().toString(),
                                            status = "dnd",
                                            largeImg = resolvedCover ?: info.large_image ?: "",
                                            smallImg = info.small_image,
                                            type = "0",
                                        )
                                    )
                                    intent.apply {
                                        removeExtra("RPC")
                                        putExtra("RPC", string)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleChoiceGameItem(
    game: Game,
    selected: Boolean,
    favorite: Boolean = false,
    onFavorite: () -> Unit = {},
    onClick: (game: Game) -> Unit,
) {
    ElevatedCard(
        onClick = { onClick(game) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = if (selected)
                    Color(0xFFB985F4)
                else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(15.dp))
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF392650)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.SportsEsports,
                        contentDescription = null,
                        tint = Color(0xFFC69AFF),
                        modifier = Modifier.size(30.dp)
                    )
                }

                AsyncImage(
                    model = purpleGameCover(game),
                    onError = {
                        brokenGameCovers[game.game_title] = true
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(15.dp)),
                    contentDescription = game.game_title,
                )
                androidx.compose.animation.AnimatedVisibility(
                    visible = selected,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    enter = fadeIn() + expandIn(expandFrom = Alignment.Center),
                    exit = shrinkOut(shrinkTowards = Alignment.Center) + fadeOut()
                ) {
                    Icon(
                        Icons.Outlined.Check,
                        null,
                        modifier = Modifier
                            .size(40.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(9f)
                    .padding(5.dp)
            ) {
                Text(
                    text = game.game_title,
                    maxLines = 2,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,

                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    game.platform,
                    color = Color(0xFFB985F4),
                    fontSize = 12.sp
                )
            }

            IconButton(onClick = onFavorite) {
                Icon(
                    if (favorite)
                        Icons.Filled.Favorite
                    else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favoritar jogo",
                    tint = Color(0xFFB985F4)
                )
            }

        }
    }
}

// <-------------- Previews --------------->
private val fakeGames = buildList {
    repeat(10) {
        this.add(
            Game(
                platform = "nintendo",
                small_image = "",
                large_image = "",
                game_title = "Assassin's creed:"
            )
        )
    }
}

@Preview
@Composable
fun GamesScreenPreview() {
    GamesScreen(
        onEvent = {},
        onBackPressed = {},
        state = GamesState.Loading,
        isSearchBarVisible = false,
        serviceEnabled = false
    )
}
@Preview
@Composable
fun GamesScreenPreview2() {
    GamesScreen(
        onEvent = {},
        onBackPressed = {},
        state = GamesState.Error(stringResource(id = R.string.no_internet_connection)),
        isSearchBarVisible = false,
        serviceEnabled = false
    )
}
@Preview
@Composable
fun GamesScreenPreview3() {
    GamesScreen(
        onEvent = {},
        onBackPressed = {},
        state = GamesState.Success(
            games = fakeGames
        ),
        isSearchBarVisible = false,
        serviceEnabled = false
    )
}
@Preview
@Composable
fun GamesScreenPreview4() {
    GamesScreen(
        onEvent = {},
        onBackPressed = {},
        state = GamesState.Loading,
        isSearchBarVisible = true,
        serviceEnabled = true
    )
}
@Preview
@Composable
fun GamesScreenPreview5() {
    GamesScreen(
        onEvent = {},
        onBackPressed = {},
        state = GamesState.Error(stringResource(id = R.string.no_internet_connection)),
        isSearchBarVisible = true,
        serviceEnabled = true
    )
}
@Preview
@Composable
fun GamesScreenPreview6() {
    GamesScreen(
        onEvent = {},
        onBackPressed = {},
        state = GamesState.Success(games = fakeGames),
        isSearchBarVisible = true,
        serviceEnabled = true
    )
}

private val brokenGameCovers =
    androidx.compose.runtime.mutableStateMapOf<String, Boolean>()

@Composable
private fun purpleGameCover(game: Game): String? {

    val context = LocalContext.current

    var cover by remember(
        game.game_title,
        game.large_image
    ) {
        mutableStateOf(
            game.large_image?.takeIf {
                it.isNotBlank()
            }
        )
    }

    val broken = brokenGameCovers[game.game_title] == true

    LaunchedEffect(
        game.game_title,
        game.large_image,
        broken
    ) {
        if (cover.isNullOrBlank() || broken) {
            cover = PurpleCoverEngine.findCover(
                context,
                game.game_title
            )
        }
    }

    return cover
}
