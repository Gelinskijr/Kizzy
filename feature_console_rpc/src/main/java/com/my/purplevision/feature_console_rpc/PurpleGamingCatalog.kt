package com.my.purplevision.feature_console_rpc

import com.my.purplevision.domain.model.Game

internal object PurpleGamingCatalog {

    private fun game(
        title: String,
        platform: String,
        steamId: String = ""
    ): Game {
        return Game(
            platform = platform,
            game_title = title,
            small_image = "",
            large_image = if (steamId.isNotBlank())
                "https://cdn.cloudflare.steamstatic.com/steam/apps/$steamId/library_600x900.jpg"
            else null
        )
    }

    val games = listOf(
        game("Grand Theft Auto V", "Xbox", "271590"),
        game("Grand Theft Auto V", "PlayStation 5", "271590"),
        game("Grand Theft Auto V Enhanced", "PC", "3240220"),
        game("Red Dead Redemption 2", "Xbox", "1174180"),
        game("Red Dead Redemption 2", "PlayStation 4", "1174180"),
        game("Red Dead Redemption 2", "PC", "1174180"),
        game("Forza Horizon 5", "Xbox", "1551360"),
        game("Forza Horizon 5", "PC", "1551360"),
        game("Forza Horizon 5", "PlayStation 5", "1551360"),
        game("EA Sports FC 26", "Xbox"),
        game("EA Sports FC 26", "PlayStation 5"),
        game("EA Sports FC 26", "PC"),
        game("NBA 2K26", "Xbox"),
        game("NBA 2K26", "PlayStation 5"),
        game("NBA 2K26", "PC"),
        game("Minecraft", "Xbox"),
        game("Minecraft", "PlayStation 5"),
        game("Minecraft", "PC"),
        game("Minecraft", "Nintendo Switch"),
        game("Fortnite", "Xbox"),
        game("Fortnite", "PlayStation 5"),
        game("Fortnite", "PC"),
        game("Fortnite", "Nintendo Switch"),
        game("Counter-Strike 2", "PC", "730"),
        game("Valorant", "PC"),
        game("Valorant", "Xbox"),
        game("Valorant", "PlayStation 5"),
        game("Roblox", "PC"),
        game("Roblox", "Xbox"),
        game("Roblox", "PlayStation 4"),
        game("Cyberpunk 2077", "PC", "1091500"),
        game("Cyberpunk 2077", "Xbox", "1091500"),
        game("Cyberpunk 2077", "PlayStation 5", "1091500"),
        game("Elden Ring", "PC", "1245620"),
        game("Elden Ring", "Xbox", "1245620"),
        game("Elden Ring", "PlayStation 5", "1245620"),
        game("Euro Truck Simulator 2", "PC", "227300"),
        game("American Truck Simulator", "PC", "270880"),
        game("Rocket League", "PC"),
        game("Rocket League", "Xbox"),
        game("Rocket League", "PlayStation 4"),
        game("GTA San Andreas Multiplayer", "PC"),
        game("Multi Theft Auto", "PC"),
        game("FiveM", "PC"),
        game("Marvel Rivals", "PC", "2767030"),
        game("Marvel Rivals", "Xbox", "2767030"),
        game("Marvel Rivals", "PlayStation 5", "2767030"),
        game("Mario Kart World", "Nintendo Switch 2"),
        game("Super Mario Odyssey", "Nintendo Switch"),
        game("The Legend of Zelda: Tears of the Kingdom", "Nintendo Switch")
    )

    fun merge(remote: List<Game>): List<Game> {
        return (remote + games)
            .distinctBy {
                it.game_title.trim().lowercase() +
                    "|" + it.platform.trim().lowercase()
            }
            .sortedBy { it.game_title.lowercase() }
    }
}
