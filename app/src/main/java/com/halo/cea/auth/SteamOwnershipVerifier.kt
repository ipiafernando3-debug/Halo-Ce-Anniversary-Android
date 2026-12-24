package com.halo.cea.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object SteamOwnershipVerifier {
    private const val MCC_APP_ID = 976730
    private const val HALO_CEA_DLC_ID = 1064220

    suspend fun ownsHaloCEA(steamId64: String, apiKey: String): Boolean =
        withContext(Dispatchers.IO) {
            val endpoint =
                "https://api.steampowered.com/IPlayerService/GetOwnedGames/v1/" +
                    "?key=$apiKey&steamid=$steamId64&include_played_free_games=false"

            val conn = URL(endpoint).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 8000
            conn.readTimeout = 8000

            try {
                if (conn.responseCode != 200) return@withContext false
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                val games = JSONObject(response)
                    .optJSONObject("response")
                    ?.optJSONArray("games") ?: return@withContext false

                for (i in 0 until games.length()) {
                    val appId = games.getJSONObject(i).optInt("appid")
                    if (appId == MCC_APP_ID || appId == HALO_CEA_DLC_ID) return@withContext true
                }
                false
            } finally {
                conn.disconnect()
            }
        }
}
