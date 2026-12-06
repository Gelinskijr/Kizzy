package com.my.purplevision.feature_console_rpc

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import java.net.HttpURLConnection
import java.util.Locale

internal object PurpleCoverEngine {

    private fun normalize(text: String): String {
        return text.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]"), "")
    }

    suspend fun findCover(
        context: Context,
        title: String
    ): String? = withContext(Dispatchers.IO) {

        val cache = context.getSharedPreferences(
            "purple_cover_cache", 0
        )

        val key = normalize(title)

        cache.getString(key, null)?.let {
            return@withContext it
        }

        var connection: HttpURLConnection? = null

        try {
            val query = URLEncoder.encode(
                title, "UTF-8"
            )

            connection = URL(
                "https://store.steampowered.com/api/storesearch/?term=$query&l=english&cc=us"
            ).openConnection() as HttpURLConnection

            connection.connectTimeout = 6000
            connection.readTimeout = 6000

            if (connection.responseCode != 200)
                return@withContext null

            val response = connection.inputStream
                .bufferedReader().use { it.readText() }

            val items = JSONObject(response)
                .optJSONArray("items")
                ?: return@withContext null

            for (i in 0 until items.length()) {

                val item = items.getJSONObject(i)
                val name = item.optString("name")

                if (normalize(name) == key) {

                    val id = item.optLong("id")

                    if (id <= 0) continue

                    val cover = item.optString(
                        "tiny_image"
                    ).ifBlank {
                        "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/header.jpg"
                    }

                    cache.edit()
                        .putString(key, cover)
                        .apply()

                    return@withContext cover
                }
            }

            null

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
