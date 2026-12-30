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
                // Log the exception for debugging
                android.util.Log.e("PortalApiClient", "Connection failed", e)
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

    // ------------------------------------------------------------------
    // Stalker/MAG JSON parsers
    // ------------------------------------------------------------------

    private fun parseChannels(json: String?): List<Channel> {
        val data = Json.parse(json) ?: return emptyList()
        val js = (data as? Map<*, *>?)?.get("js") as? List<*> ?: return emptyList()
        return js.mapNotNull { item ->
            if (item is Map<*, *>) {
                val id = item["id"]?.toString() ?: item["num"]?.toString() ?: ""
                val name = item["name"]?.toString() ?: ""
                val number = item["number"]?.toString()?.toIntOrNull()
                    ?: item["num"]?.toString()?.toIntOrNull() ?: 0
                val logo = item["logo"]?.toString() ?: item["logo_url"]?.toString()
                val category = item["category"]?.toString() ?: "Live TV"
                Channel(
                    id = id,
                    name = name,
                    number = number,
                    logoUrl = logo,
                    category = category
                )
            } else null
        }
    }

    private fun parsePrograms(json: String?): List<Program> {
        val data = Json.parse(json) ?: return emptyList()
        val js = (data as? Map<*, *>?)?.get("js") as? List<*> ?: return emptyList()
        return js.mapNotNull { item ->
            if (item is Map<*, *>) {
                val id = item["id"]?.toString() ?: ""
                val title = item["title"]?.toString() ?: item["name"]?.toString() ?: ""
                val description = item["description"]?.toString() ?: item["desc"]?.toString()
                val start = item["start"]?.toString()?.toLongOrNull() ?: 0L
                val end = item["end"]?.toString()?.toLongOrNull() ?: 0L
                val channelId = item["channel_id"]?.toString() ?: item["channelid"]?.toString() ?: ""
                val poster = item["poster"]?.toString() ?: item["poster_url"]?.toString()
                Program(
                    id = id,
                    title = title,
                    description = description,
                    startTime = start,
                    endTime = end,
                    channelId = channelId,
                    posterUrl = poster,
                    isLive = item["is_live"]?.toString()?.let { it == "true" } == true
                )
            } else null
        }
    }

    private fun parseVod(json: String?): List<VOD> {
        val data = Json.parse(json) ?: return emptyList()
        val js = (data as? Map<*, *>?)?.get("js") as? List<*> ?: return emptyList()
        return js.mapNotNull { item ->
            if (item is Map<*, *>) {
                val id = item["id"]?.toString() ?: ""
                val title = item["title"]?.toString() ?: item["name"]?.toString() ?: ""
                val description = item["description"]?.toString() ?: item["desc"]?.toString()
                val poster = item["poster"]?.toString() ?: item["poster_url"]?.toString()
                val duration = item["duration"]?.toString()?.toLongOrNull() ?: 0L
                val category = item["category"]?.toString() ?: "VOD"
                val streamUrl = item["link"]?.toString() ?: item["stream_url"]?.toString() ?: item["url"]?.toString()
                VOD(
                    id = id,
                    title = title,
                    description = description,
                    posterUrl = poster,
                    durationMs = duration,
                    category = category,
                    streamUrl = streamUrl
                )
            } else null
        }
    }

    // ------------------------------------------------------------------
    // Minimal JSON parser (no external dependency)
    // ------------------------------------------------------------------

    private object Json {
        private var text: String = ""
        private var pos: Int = 0

        fun parse(text: String?): Any? {
            if (text.isNullOrBlank()) return null
            this.text = text
            this.pos = 0
            skipWhitespace()
            return if (pos < this.text.length) parseValue() else null
        }

        private fun skipWhitespace() {
            while (pos < text.length && text[pos].isWhitespace()) pos++
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            return when {
                pos >= text.length -> null
                text[pos] == '{' -> parseObject()
                text[pos] == '[' -> parseArray()
                text[pos] == '"' -> parseString()
                text[pos] == 't' -> { pos += 4; true }
                text[pos] == 'f' -> { pos += 5; false }
                text[pos] == 'n' -> { pos += 4; null }
                else -> parseNumber()
            }
        }

        private fun parseObject(): Map<String, Any?> {
            val map = mutableMapOf<String, Any?>()
            pos++ // skip {
            skipWhitespace()
            if (pos < text.length && text[pos] == '}') { pos++; return map }
            while (true) {
                skipWhitespace()
                val key = parseString() ?: break
                skipWhitespace()
                if (pos < text.length && text[pos] == ':') pos++
                skipWhitespace()
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (pos < text.length && text[pos] == ',') { pos++; continue }
                if (pos < text.length && text[pos] == '}') { pos++; break }
                break
            }
            return map
        }

        private fun parseArray(): List<Any?> {
            val list = mutableListOf<Any?>()
            pos++ // skip [
            skipWhitespace()
            if (pos < text.length && text[pos] == ']') { pos++; return list }
            while (true) {
                val value = parseValue()
                list.add(value)
                skipWhitespace()
                if (pos < text.length && text[pos] == ',') { pos++; continue }
                if (pos < text.length && text[pos] == ']') { pos++; break }
                break
            }
            return list
        }

        private fun parseString(): String? {
            if (pos >= text.length || text[pos] != '"') return null
            pos++
            val sb = StringBuilder()
            while (pos < text.length) {
                val c = text[pos]
                when {
                    c == '"' -> { pos++; return sb.toString() }
                    c == '\\' -> {
                        pos++
                        if (pos >= text.length) return null
                        val esc = text[pos]
                        sb.append(when (esc) {
                            '"' -> '"'
                            '\\' -> '\\'
                            '/' -> '/'
                            'b' -> '\u0008'
                            'f' -> '\u000C'
                            'n' -> '\u000A'
                            'r' -> '\u000D'
                            't' -> '\u0009'
                            else -> esc
                        })
                        pos++
                    }
                    else -> { sb.append(c); pos++ }
                }
            }
            return null
        }

        private fun parseNumber(): Any? {
            val start = pos
            if (pos < text.length && text[pos] == '-') pos++
            while (pos < text.length && text[pos].isDigit()) pos++
            if (pos < text.length && text[pos] == '.') {
                pos++
                while (pos < text.length && text[pos].isDigit()) pos++
                return text.substring(start, pos).toDoubleOrNull()
            }
            return text.substring(start, pos).toIntOrNull()
        }
    }
}
