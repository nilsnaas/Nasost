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
 * Lightweight, zero-config live team location sharing via ntfy.sh topic relay.
 * Each hunting team picks a shared team code (e.g. "nasost-elg2026") and members
 * publish/poll their latest coordinates.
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
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (teamCode.isBlank() || memberName.isBlank()) return@runCatching
            val topic = URLEncoder.encode(topicName(teamCode), "UTF-8")
            val payload = json.encodeToString(
                TeamMemberLocation(
                    name = memberName.trim(),
                    lat = lat,
                    lon = lon,
                    updatedAtMillis = System.currentTimeMillis(),
                ),
            )
            val conn = (URL("https://ntfy.sh/$topic").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "NasOst-Android/1.0")
                setRequestProperty("Title", "NasOstPos")
            }
            try {
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("Posisjonsdeling feilet (HTTP $code)")
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun fetchTeamLocations(
        teamCode: String,
        ownName: String,
    ): Result<List<TeamMemberLocation>> = withContext(Dispatchers.IO) {
        runCatching {
            if (teamCode.isBlank()) return@runCatching emptyList()
            val topic = URLEncoder.encode(topicName(teamCode), "UTF-8")
            val conn = (URL("https://ntfy.sh/$topic/json?poll=1&since=30m").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "NasOst-Android/1.0")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) return@runCatching emptyList()
                val lines = conn.inputStream.bufferedReader().readLines()
                val latestByMember = linkedMapOf<String, TeamMemberLocation>()

                for (line in lines) {
                    if (line.isBlank()) continue
                    runCatching {
                        val event = json.parseToJsonElement(line).jsonObject
                        val msg = event["message"]?.jsonPrimitive?.content ?: return@runCatching
                        val member = json.decodeFromString<TeamMemberLocation>(msg)
                        if (!member.name.equals(ownName.trim(), ignoreCase = true)) {
                            val existing = latestByMember[member.name]
                            if (existing == null || member.updatedAtMillis > existing.updatedAtMillis) {
                                latestByMember[member.name] = member
                            }
                        }
                    }
                }
                latestByMember.values.toList()
            } finally {
                conn.disconnect()
            }
        }
    }
}
