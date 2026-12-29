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
     * Fetches current wind speed, wind direction, and air temperature from
     * Meteorologisk institutt (Yr) open Locationforecast 2.0 API.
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
                setRequestProperty("User-Agent", "NasOst-Android/1.0 github.com/nasost-jaktlag")
                setRequestProperty("Accept", "application/json")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("MET API HTTP $code")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val root = json.parseToJsonElement(body).jsonObject
                val details = root["properties"]?.jsonObject
                    ?.get("timeseries")?.jsonArray?.firstOrNull()?.jsonObject
                    ?.get("data")?.jsonObject
                    ?.get("instant")?.jsonObject
                    ?.get("details")?.jsonObject
                    ?: throw IllegalStateException("Mangler værdata")

                val speed = details["wind_speed"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                val dir = details["wind_from_direction"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                val temp = details["air_temperature"]?.jsonPrimitive?.doubleOrNull ?: 0.0

                WindInfo(
                    speedMs = speed,
                    fromDirectionDeg = dir,
                    temperatureC = temp,
                )
            } finally {
                conn.disconnect()
            }
        }
    }
}
