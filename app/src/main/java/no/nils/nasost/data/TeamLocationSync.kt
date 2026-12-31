package no.nils.nasost.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Lightweight, zero-config live team location and chat sharing via ntfy.sh topic relay.
 */
class TeamLocationSync {
    private val json = Json { ignoreUnknownKeys = true }

    private fun topicName(teamCode: String): String {
        val clean = teamCode.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "")
        return "nasost_jakt_${clean}"
    }

    suspend fun publishLocation(
        teamCode: String,
        memberName: String,
        lat: Double,
        lon: Double,
        status: String = "På post",
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (teamCode.isBlank() || memberName.isBlank()) return@runCatching
            val payload = json.encodeToString(
                TeamMemberLocation(
                    name = memberName.trim(),
                    lat = lat,
                    lon = lon,
                    updatedAtMillis = System.currentTimeMillis(),
                    status = status,
                ),
            )
            postToTopic(teamCode, title = "NasOstPos", payload = payload)
        }
    }

    suspend fun publishSharedPosts(teamCode: String, posts: List<HuntingPost>): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (teamCode.isBlank()) return@runCatching
                val payload = json.encodeToString(posts)
                postToTopic("${teamCode}_sharedposts", title = "NasOstChat", payload = payload)
            }
        }

    suspend fun fetchSharedPosts(teamCode: String): Result<List<HuntingPost>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (teamCode.isBlank()) return@runCatching emptyList()
                val topic = URLEncoder.encode(topicName("${teamCode}_sharedposts"), "UTF-8")
                val conn = (URL("https://nasost-relay.nilsnaas.workers.dev/$topic/json?poll=1").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                    setRequestProperty("User-Agent", "NasOst-Android/1.0")
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching emptyList()
                    val lines = conn.inputStream.bufferedReader().readLines()
                    var latestPosts: List<HuntingPost> = emptyList()
                    for (line in lines) {
                        if (line.isBlank()) continue
                        runCatching {
                            val ev = json.parseToJsonElement(line).jsonObject
                            val msg = ev["message"]?.jsonPrimitive?.content ?: return@runCatching
                            latestPosts = json.decodeFromString<List<HuntingPost>>(msg)
                        }
                    }
                    latestPosts
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun publishSharedPlaces(teamCode: String, places: List<CustomPlaceName>): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (teamCode.isBlank()) return@runCatching
                val payload = json.encodeToString(places)
                postToTopic("${teamCode}_places", title = "NasOstChat", payload = payload)
            }
        }

    suspend fun fetchSharedPlaces(teamCode: String): Result<List<CustomPlaceName>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (teamCode.isBlank()) return@runCatching emptyList()
                val topic = URLEncoder.encode(topicName("${teamCode}_places"), "UTF-8")
                val conn = (URL("https://nasost-relay.nilsnaas.workers.dev/$topic/json?poll=1").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                    setRequestProperty("User-Agent", "NasOst-Android/1.0")
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching emptyList()
                    val lines = conn.inputStream.bufferedReader().readLines()
                    var latestPlaces: List<CustomPlaceName> = emptyList()
                    for (line in lines) {
                        if (line.isBlank()) continue
                        runCatching {
                            val ev = json.parseToJsonElement(line).jsonObject
                            val msg = ev["message"]?.jsonPrimitive?.content ?: return@runCatching
                            latestPlaces = json.decodeFromString<List<CustomPlaceName>>(msg)
                        }
                    }
                    latestPlaces
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun publishChatMessage(
        teamCode: String,
        senderName: String,
        text: String,
        imageBase64: String? = null,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (teamCode.isBlank() || senderName.isBlank() || (text.isBlank() && imageBase64.isNullOrBlank())) {
                return@runCatching
            }
            val payload = json.encodeToString(
                TeamChatMessage(
                    sender = senderName.trim(),
                    text = text.trim(),
                    sentAtMillis = System.currentTimeMillis(),
                    imageBase64 = imageBase64,
                ),
            )
            postToTopic(teamCode, title = "NasOstChat", payload = payload)
        }
    }

    suspend fun publishClearChat(teamCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (teamCode.isBlank()) return@runCatching
            postToTopic(teamCode, title = "NasOstChatClear", payload = System.currentTimeMillis().toString())
        }
    }

    private fun postToTopic(teamCode: String, title: String, payload: String) {
        val topic = URLEncoder.encode(topicName(teamCode), "UTF-8")
        val conn = (URL("https://nasost-relay.nilsnaas.workers.dev/$topic").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 6000
            readTimeout = 6000
            setRequestProperty("User-Agent", "NasOst-Android/1.0")
            setRequestProperty("Title", title)
        }
        try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Team-synk feilet (HTTP $code)")
            }
        } finally {
            conn.disconnect()
        }
    }

    suspend fun fetchTeamUpdates(
        teamCode: String,
        ownName: String,
    ): Result<Pair<List<TeamMemberLocation>, List<TeamChatMessage>>> = withContext(Dispatchers.IO) {
        runCatching {
            if (teamCode.isBlank()) return@runCatching emptyList<TeamMemberLocation>() to emptyList()
            val topic = URLEncoder.encode(topicName(teamCode), "UTF-8")
            val conn = (URL("https://nasost-relay.nilsnaas.workers.dev/$topic/json?poll=1&since=6h").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "NasOst-Android/1.0")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@runCatching emptyList<TeamMemberLocation>() to emptyList()
                }
                val lines = conn.inputStream.bufferedReader().readLines()
                val latestByMember = linkedMapOf<String, TeamMemberLocation>()
                val chatMessages = mutableListOf<TeamChatMessage>()
                var latestClearMillis = 0L
                val thirtyMinsAgo = System.currentTimeMillis() - 30 * 60_000L

                for (line in lines) {
                    if (line.isBlank()) continue
                    runCatching {
                        val event = json.parseToJsonElement(line).jsonObject
                        val title = event["title"]?.jsonPrimitive?.content.orEmpty()
                        val msg = event["message"]?.jsonPrimitive?.content ?: return@runCatching
                        when (title) {
                            "NasOstChatClear" -> {
                                val ts = msg.trim().toLongOrNull() ?: 0L
                                if (ts > latestClearMillis) latestClearMillis = ts
                            }
                            "NasOstChat" -> {
                                chatMessages.add(json.decodeFromString<TeamChatMessage>(msg))
                            }
                            else -> {
                                val member = json.decodeFromString<TeamMemberLocation>(msg)
                                if (member.updatedAtMillis >= thirtyMinsAgo &&
                                    !member.name.equals(ownName.trim(), ignoreCase = true)
                                ) {
                                    val existing = latestByMember[member.name]
                                    if (existing == null || member.updatedAtMillis > existing.updatedAtMillis) {
                                        latestByMember[member.name] = member
                                    }
                                }
                            }
                        }
                    }
                }
                val visibleChats = chatMessages.filter { it.sentAtMillis > latestClearMillis }.takeLast(30)
                latestByMember.values.toList() to visibleChats
            } finally {
                conn.disconnect()
            }
        }
    }
}
