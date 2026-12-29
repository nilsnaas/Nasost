package no.nils.nasost.data

import android.content.Context
import android.location.Location
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min

data class TerrainPolygon(
    val matrikkelnummer: String,
    val outerRing: List<LatLon>,
    val holes: List<List<LatLon>> = emptyList(),
)

sealed interface TerrainStatus {
    data object Unknown : TerrainStatus
    data class Inside(
        val matrikkelnummer: String,
        val distanceToBoundaryMeters: Int,
    ) : TerrainStatus

    data class Outside(
        val distanceToTerrainMeters: Int,
    ) : TerrainStatus
}

class HuntingTerrain(
    val polygons: List<TerrainPolygon>,
) {
    val center: LatLon
        get() {
            val allPts = polygons.flatMap { it.outerRing }
            if (allPts.isEmpty()) return LatLon(59.150, 9.040)
            return LatLon(
                lat = allPts.map { it.lat }.average(),
                lon = allPts.map { it.lon }.average(),
            )
        }

    fun evaluatePosition(lat: Double, lon: Double): TerrainStatus {
        if (polygons.isEmpty()) return TerrainStatus.Unknown

        var insideParcel: String? = null
        var minDistanceMeters = Double.MAX_VALUE

        for (poly in polygons) {
            if (insideParcel == null && isInsidePolygon(lat, lon, poly)) {
                insideParcel = poly.matrikkelnummer
            }
            val dist = distanceToRingMeters(lat, lon, poly.outerRing)
            if (dist < minDistanceMeters) minDistanceMeters = dist
            for (hole in poly.holes) {
                val holeDist = distanceToRingMeters(lat, lon, hole)
                if (holeDist < minDistanceMeters) minDistanceMeters = holeDist
            }
        }

        val roundedMeters = minDistanceMeters.toInt().coerceAtLeast(0)
        return if (insideParcel != null) {
            TerrainStatus.Inside(
                matrikkelnummer = insideParcel,
                distanceToBoundaryMeters = roundedMeters,
            )
        } else {
            TerrainStatus.Outside(distanceToTerrainMeters = roundedMeters)
        }
    }

    private fun isInsidePolygon(lat: Double, lon: Double, poly: TerrainPolygon): Boolean {
        if (!isPointInRing(lat, lon, poly.outerRing)) return false
        for (hole in poly.holes) {
            if (isPointInRing(lat, lon, hole)) return false
        }
        return true
    }

    private fun isPointInRing(lat: Double, lon: Double, ring: List<LatLon>): Boolean {
        if (ring.size < 3) return false
        var inside = false
        var j = ring.lastIndex
        for (i in ring.indices) {
            val yi = ring[i].lat
            val xi = ring[i].lon
            val yj = ring[j].lat
            val xj = ring[j].lon

            val intersects = ((yi > lat) != (yj > lat)) &&
                (lon < (xj - xi) * (lat - yi) / ((yj - yi).takeIf { it != 0.0 } ?: 1e-12) + xi)
            if (intersects) inside = !inside
            j = i
        }
        return inside
    }

    private fun distanceToRingMeters(lat: Double, lon: Double, ring: List<LatLon>): Double {
        if (ring.size < 2) return Double.MAX_VALUE
        val metersPerLat = 111_320.0
        val metersPerLon = 111_320.0 * cos(Math.toRadians(lat))

        var minDist = Double.MAX_VALUE
        for (i in 0 until ring.lastIndex) {
            val a = ring[i]
            val b = ring[i + 1]
            val ax = (a.lon - lon) * metersPerLon
            val ay = (a.lat - lat) * metersPerLat
            val bx = (b.lon - lon) * metersPerLon
            val by = (b.lat - lat) * metersPerLat

            val dx = bx - ax
            val dy = by - ay
            val lenSq = dx * dx + dy * dy
            val t = if (lenSq > 0.0) ((-ax * dx - ay * dy) / lenSq).coerceIn(0.0, 1.0) else 0.0
            val projX = ax + t * dx
            val projY = ay + t * dy
            minDist = min(minDist, hypot(projX, projY))
        }
        return minDist
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun loadFromAssets(context: Context): HuntingTerrain {
            val text = runCatching {
                context.assets.open("nasost_jaktterreng.json").bufferedReader().use { it.readText() }
            }.getOrNull() ?: return HuntingTerrain(emptyList())

            val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull()
                ?: return HuntingTerrain(emptyList())

            val features = root["features"]?.jsonArray.orEmpty()
            val result = mutableListOf<TerrainPolygon>()

            for (feature in features) {
                val obj = feature.jsonObject
                val props = obj["properties"]?.jsonObject
                val matNr = props?.get("matrikkelnummertekst")?.jsonPrimitive?.content.orEmpty()
                val geom = obj["geometry"]?.jsonObject ?: continue
                val type = geom["type"]?.jsonPrimitive?.content.orEmpty()
                val coords = geom["coordinates"]?.jsonArray ?: continue

                when (type) {
                    "Polygon" -> parsePolygonRings(matNr, coords)?.let { result.add(it) }
                    "MultiPolygon" -> {
                        for (polyCoords in coords) {
                            parsePolygonRings(matNr, polyCoords.jsonArray)?.let { result.add(it) }
                        }
                    }
                }
            }
            return HuntingTerrain(result)
        }

        private fun parsePolygonRings(matNr: String, rings: JsonArray): TerrainPolygon? {
            if (rings.isEmpty()) return null
            val parsedRings = rings.map { ringElem ->
                ringElem.jsonArray.mapNotNull { pt ->
                    val arr = pt.jsonArray
                    val lon = arr.getOrNull(0)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                    val lat = arr.getOrNull(1)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                    LatLon(lat, lon)
                }
            }
            val outer = parsedRings.firstOrNull()?.takeIf { it.size >= 3 } ?: return null
            val holes = parsedRings.drop(1).filter { it.size >= 3 }
            return TerrainPolygon(matrikkelnummer = matNr, outerRing = outer, holes = holes)
        }
    }
}
