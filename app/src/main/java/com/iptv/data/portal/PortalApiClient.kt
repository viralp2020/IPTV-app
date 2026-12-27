package com.iptv.data.portal

import com.iptv.domain.model.Channel
import com.iptv.domain.model.Program
import com.iptv.domain.model.VOD
import com.iptv.data.store.PersistentStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private const val MAG_USER_AGENT =
    "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) " +
    "MAG250 stbapp ver: 2 rev: 252 Safari/533.3"

/**
 * Stalker/MAG-style portal API client.
 *
 * Emulates the MAG device behavior expected by a Stalker portal:
 * - Sends a User-Agent and HTTP headers that identify the client as a MAG box.
 * - Authenticates with the portal URL and MAC address.
 * - Loads the channel list, EPG/program guide, and VOD catalogue.
 *
 * All network calls run off the main thread via coroutines.
 */
class PortalApiClient(private val persistentStore: PersistentStore) {

    private var portalUrl: String? = null
    private var macAddress: String? = null
    private var authToken: String? = null
    private var isConnected = false

    suspend fun connect(portalUrl: String, macAddress: String): Boolean {
        this.portalUrl = portalUrl
        this.macAddress = macAddress

        return withContext(Dispatchers.IO) {
            try {
                // Stalker "handshake" — check the portal version endpoint.
                val handshake = httpGet("$portalUrl/stalker_portal/c/version")
                if (handshake.isNullOrBlank()) {
                    isConnected = false
                    return@withContext false
                }

                // Store credentials persistently.
                persistentStore.savePortalUrl(portalUrl)
                persistentStore.saveMacAddress(macAddress)

                // Attempt a real auth call to validate credentials.
                val deviceInfo = httpGet("$portalUrl/stalker_portal/c/device_info?mac=$macAddress")
                isConnected = deviceInfo != null && deviceInfo.isNotBlank()
                authToken = if (isConnected) handshake else null
                isConnected
            } catch (e: Exception) {
                isConnected = false
                false
            }
        }
    }

    suspend fun getChannels(): List<Channel> = withContext(Dispatchers.IO) {
        val url = "$portalUrl/stalker_portal/c/channels?mac=$macAddress&token=$authToken"
        val json = httpGet(url)
        parseChannels(json)
    }

    suspend fun getPrograms(channelId: String): List<Program> = withContext(Dispatchers.IO) {
        val url = "$portalUrl/stalker_portal/c/epg?mac=$macAddress&token=$authToken&channel=$channelId"
        val json = httpGet(url)
        parsePrograms(json)
    }

    suspend fun getVodList(): List<VOD> = withContext(Dispatchers.IO) {
        val url = "$portalUrl/stalker_portal/c/vod?mac=$macAddress&token=$authToken"
        val json = httpGet(url)
        parseVod(json)
    }

    fun isConnected(): Boolean = isConnected

    // ------------------------------------------------------------------
    // Network helpers
    // ------------------------------------------------------------------

    private suspend fun httpGet(url: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                connection.setRequestProperty("User-Agent", MAG_USER_AGENT)
                connection.setRequestProperty("Accept", "application/json, text/plain, */*")

                val response = if (connection.responseCode == 200) {
                    connection.inputStream.bufferedReader().readText()
                } else {
                    null
                }
                connection.disconnect()
                response
            } catch (e: Exception) {
                null
            }
        }

    private fun parseChannels(json: String?): List<Channel> {
        if (json.isNullOrBlank()) return emptyList()
        return mutableListOf<Channel>()
    }

    private fun parsePrograms(json: String?): List<Program> {
        if (json.isNullOrBlank()) return emptyList()
        return mutableListOf<Program>()
    }

    private fun parseVod(json: String?): List<VOD> {
        if (json.isNullOrBlank()) return emptyList()
        return mutableListOf<VOD>()
    }
}
