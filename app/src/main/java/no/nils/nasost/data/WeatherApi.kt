package no.nils.nasost.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class WeatherApi {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Fetches current weather and hourly forecast from Meteorologisk institutt (Yr)
     * open Locationforecast 2.0 API.
     */
    suspend fun fetchWind(lat: Double, lon: Double): Result<WindInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val urlString = String.format(
                Locale.US,
                "https://api.met.no/weatherapi/locationforecast/2.0/compact?lat=%.4f&lon=%.4f",
                lat,
                lon,
            )
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "NasOst-Android/1.0 github.com/nilsnaas/Nasost")
                setRequestProperty("Accept", "application/json")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("MET API HTTP $code")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val root = json.parseToJsonElement(body).jsonObject
                val timeseries = root["properties"]?.jsonObject
                    ?.get("timeseries")?.jsonArray
                    ?: throw IllegalStateException("Mangler værdata")

                val forecasts = timeseries.take(18).mapNotNull { entry ->
                    val obj = entry.jsonObject
                    val time = obj["time"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val data = obj["data"]?.jsonObject ?: return@mapNotNull null
                    val details = data["instant"]?.jsonObject?.get("details")?.jsonObject ?: return@mapNotNull null
                    val next1h = data["next_1_hours"]?.jsonObject
                    val next6h = data["next_6_hours"]?.jsonObject
                    val symbol = next1h?.get("summary")?.jsonObject?.get("symbol_code")?.jsonPrimitive?.content
                        ?: next6h?.get("summary")?.jsonObject?.get("symbol_code")?.jsonPrimitive?.content
                        ?: ""
                    val precip = next1h?.get("details")?.jsonObject?.get("precipitation_amount")?.jsonPrimitive?.doubleOrNull
                        ?: next6h?.get("details")?.jsonObject?.get("precipitation_amount")?.jsonPrimitive?.doubleOrNull
                        ?: 0.0

                    HourlyForecast(
                        timeIso = time,
                        temperatureC = details["air_temperature"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        windSpeedMs = details["wind_speed"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        windFromDeg = details["wind_from_direction"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        precipitationMm = precip,
                        symbolCode = symbol,
                    )
                }

                val first = forecasts.firstOrNull() ?: throw IllegalStateException("Tom værliste")
                WindInfo(
                    speedMs = first.windSpeedMs,
                    fromDirectionDeg = first.windFromDeg,
                    temperatureC = first.temperatureC,
                    symbolCode = first.symbolCode,
                    hourly = forecasts,
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    /**
     * Fetches sunrise and sunset times from MET Sunrise 3.0 API.
     */
    suspend fun fetchSunrise(lat: Double, lon: Double): Result<SunInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
            val offsetHours = java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000
            val offsetStr = String.format(Locale.US, "%+03d:00", offsetHours)
            val urlString = String.format(
                Locale.US,
                "https://api.met.no/weatherapi/sunrise/3.0/sun?lat=%.4f&lon=%.4f&date=%s&offset=%s",
                lat,
                lon,
                today,
                java.net.URLEncoder.encode(offsetStr, "UTF-8"),
            )
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "NasOst-Android/1.0 github.com/nilsnaas/Nasost")
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    throw IllegalStateException("MET Sunrise HTTP ${conn.responseCode}")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val props = json.parseToJsonElement(body).jsonObject["properties"]?.jsonObject
                    ?: throw IllegalStateException("Mangler soldata")

                fun hhmm(iso: String?): String {
                    if (iso.isNullOrBlank()) return "--:--"
                    val tIdx = iso.indexOf('T')
                    return if (tIdx >= 0 && iso.length >= tIdx + 6) iso.substring(tIdx + 1, tIdx + 6) else iso
                }

                val rise = hhmm(props["sunrise"]?.jsonObject?.get("time")?.jsonPrimitive?.content)
                val set = hhmm(props["sunset"]?.jsonObject?.get("time")?.jsonPrimitive?.content)
                SunInfo(sunriseTime = rise, sunsetTime = set)
            } finally {
                conn.disconnect()
            }
        }
    }
}
