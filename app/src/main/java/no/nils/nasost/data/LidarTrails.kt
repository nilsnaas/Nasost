package no.nils.nasost.data

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class LidarTrail(
    val points: List<LatLon>,
    val confidence: String,
    val lengthMeters: Double,
    val signature: String,
    val teiger: String,
)

object LidarTrailsLoader {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadFromAssets(context: Context): List<LidarTrail> {
        val text = runCatching {
            context.assets.open("nasost_traktorveier_lidar.geojson").bufferedReader().use { it.readText() }
        }.getOrNull() ?: return emptyList()

        val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull()
            ?: return emptyList()

        val features = root["features"]?.jsonArray.orEmpty()
        val result = mutableListOf<LidarTrail>()

        for (feature in features) {
            val obj = feature.jsonObject
            val props = obj["properties"]?.jsonObject
            val confidence = props?.get("confidence")?.jsonPrimitive?.content.orEmpty()
            val lengthMeters = props?.get("length_m")?.jsonPrimitive?.doubleOrNull ?: 0.0
            val signature = props?.get("signature")?.jsonPrimitive?.content.orEmpty()
            val teiger = props?.get("teiger")?.jsonPrimitive?.content.orEmpty()

            val geom = obj["geometry"]?.jsonObject ?: continue
            val type = geom["type"]?.jsonPrimitive?.content.orEmpty()
            val coords = geom["coordinates"]?.jsonArray ?: continue

            when (type) {
                "LineString" -> {
                    val pts = parseLine(coords)
                    if (pts.size >= 2) {
                        result.add(LidarTrail(pts, confidence, lengthMeters, signature, teiger))
                    }
                }
                "MultiLineString" -> {
                    for (lineCoords in coords) {
                        val pts = parseLine(lineCoords.jsonArray)
                        if (pts.size >= 2) {
                            result.add(LidarTrail(pts, confidence, lengthMeters, signature, teiger))
                        }
                    }
                }
            }
        }
        return result
    }

    private fun parseLine(coords: JsonArray): List<LatLon> {
        return coords.mapNotNull { pt ->
            val arr = pt.jsonArray
            val lon = arr.getOrNull(0)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            val lat = arr.getOrNull(1)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            LatLon(lat, lon)
        }
    }
}
