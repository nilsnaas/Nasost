package no.nils.nasost.data

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Fetches live dog collar positions from a Traccar server REST API (/api/devices & /api/positions).
 */
class TraccarDogApi {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchDogs(
        serverUrl: String,
        email: String,
        password: String,
    ): Result<List<DogLocation>> = withContext(Dispatchers.IO) {
        runCatching {
            val base = serverUrl.trim().trimEnd('/')
            if (base.isBlank() || email.isBlank() || password.isBlank()) {
                return@runCatching emptyList()
            }
            validateServerUrl(base)
            val auth = Base64.encodeToString("$email:$password".toByteArray(), Base64.NO_WRAP)

            val devicesBody = httpGet("$base/api/devices", auth)
            val deviceNames = mutableMapOf<Int, String>()
            for (elem in json.parseToJsonElement(devicesBody).jsonArray) {
                val obj = elem.jsonObject
                val id = obj["id"]?.jsonPrimitive?.intOrNull ?: continue
                val name = obj["name"]?.jsonPrimitive?.content ?: "Hund $id"
                deviceNames[id] = name
            }

            val positionsBody = httpGet("$base/api/positions", auth)
            val dogs = mutableListOf<DogLocation>()
            for (elem in json.parseToJsonElement(positionsBody).jsonArray) {
                val obj = elem.jsonObject
                val devId = obj["deviceId"]?.jsonPrimitive?.intOrNull ?: continue
                val lat = obj["latitude"]?.jsonPrimitive?.doubleOrNull ?: continue
                val lon = obj["longitude"]?.jsonPrimitive?.doubleOrNull ?: continue
                // Traccar speed is in knots -> 1 knot = 1.852 km/h
                val knots = obj["speed"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                val kmh = knots * 1.852
                dogs.add(
                    DogLocation(
                        name = deviceNames[devId] ?: "Hund $devId",
                        lat = lat,
                        lon = lon,
                        speedKmh = kmh,
                        updatedAtMillis = System.currentTimeMillis(),
                    ),
                )
            }
            dogs
        }
    }

    private fun httpGet(urlString: String, basicAuth: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("Authorization", "Basic $basicAuth")
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("Traccar HTTP ${conn.responseCode}")
            }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val TAG = "TraccarDogApi"

        fun isSecureOrLocalUrl(urlString: String): Boolean {
            val parsed = runCatching { URL(urlString.trim()) }.getOrNull() ?: return false
            val scheme = parsed.protocol.lowercase(Locale.US)
            if (scheme == "https") return true
            if (scheme != "http") return false
            return isLocalHostOrIp(parsed.host)
        }

        private fun validateServerUrl(base: String) {
            if (!isSecureOrLocalUrl(base)) {
                Log.w(TAG, "Rejected insecure non-HTTPS Traccar URL: $base")
                throw IllegalArgumentException(
                    "Usikker Traccar-URL: bruk https:// for eksterne servere (http:// er kun tillatt for localhost/lokal IP)",
                )
            }
        }

        private fun isLocalHostOrIp(host: String): Boolean {
            val h = host.lowercase(Locale.US).trim('[', ']')
            if (h.isBlank()) return false
            if (h == "localhost" || h == "::1" || h.endsWith(".local")) return true
            val parts = h.split('.')
            if (parts.size == 4) {
                val octets = parts.map { it.toIntOrNull() }
                if (octets.all { it != null && it in 0..255 }) {
                    val o0 = octets[0]!!
                    val o1 = octets[1]!!
                    if (o0 == 127 || o0 == 10) return true
                    if (o0 == 192 && o1 == 168) return true
                    if (o0 == 169 && o1 == 254) return true
                    if (o0 == 172 && o1 in 16..31) return true
                }
            }
            return false
        }
    }
}
