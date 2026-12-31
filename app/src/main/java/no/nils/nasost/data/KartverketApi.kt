package no.nils.nasost.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

class KartverketApi {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Looks up the property (matrikkelenhet) at the given WGS84 coordinates using
     * Kartverket's open Eiendom API (https://api.kartverket.no/eiendom/v1/punkt).
     */
    suspend fun lookupPropertyAtPoint(lat: Double, lon: Double): Result<PropertyInfo?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = String.format(
                    Locale.US,
                    "https://api.kartverket.no/eiendom/v1/punkt?nord=%.6f&ost=%.6f&koordsys=4326",
                    lat,
                    lon,
                )
                val body = httpGet(url)
                val parsed = json.parseToJsonElement(body)
                val firstObj = extractFirstPropertyObject(parsed) ?: return@runCatching null
                val info = parsePropertyObject(firstObj, lat, lon)
                if (info.gaardsnummer == 0 && info.bruksnummer == 0 && info.matrikkelnummertekst.isBlank()) {
                    return@runCatching null
                }

                // Also try to fetch the parcel polygon for visual highlighting on the map
                val polygon = fetchPolygonAtPoint(lat, lon)
                info.copy(polygonPoints = polygon)
            }
        }

    private fun fetchPolygonAtPoint(lat: Double, lon: Double): List<LatLon> {
        return runCatching {
            val url = String.format(
                Locale.US,
                "https://api.kartverket.no/eiendom/v1/punkt/omrader?nord=%.6f&ost=%.6f&koordsys=4326",
                lat,
                lon,
            )
            val body = httpGet(url)
            val root = json.parseToJsonElement(body)
            extractFirstPolygonCoordinates(root)
        }.getOrDefault(emptyList())
    }

    /**
     * Searches for a property by kommunenummer, gnr, and bnr.
     */
    suspend fun searchByGnrBnr(
        kommunenummer: String,
        gnr: Int,
        bnr: Int,
    ): Result<List<SearchResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val knr = URLEncoder.encode(kommunenummer.trim(), "UTF-8")
            val url = "https://api.kartverket.no/eiendom/v1/geokoding" +
                "?kommunenummer=$knr&gardsnummer=$gnr&bruksnummer=$bnr&omrade=true"
            val body = httpGet(url)
            val root = json.parseToJsonElement(body)
            val features = root.jsonObject["features"]?.jsonArray ?: return@runCatching emptyList()

            features.mapNotNull { feature ->
                val obj = feature.jsonObject
                val props = obj["properties"]?.jsonObject ?: obj
                val geom = obj["geometry"]?.jsonObject
                val centroid = extractCentroid(geom) ?: return@mapNotNull null
                val polygon = extractPolygonFromGeometry(geom)
                val info = parsePropertyObject(props, centroid.lat, centroid.lon)
                    .copy(polygonPoints = polygon)

                SearchResult(
                    title = info.fullLabel,
                    subtitle = info.matrikkelnummertekst.ifBlank { "Kommune ${info.kommunenummer}" },
                    lat = centroid.lat,
                    lon = centroid.lon,
                    propertyInfo = info,
                )
            }
        }
    }

    /**
     * Searches Norwegian place names and addresses via Kartverket / Geonorge open APIs.
     */
    suspend fun searchPlacesAndAddresses(query: String): Result<List<SearchResult>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = query.trim()
                if (trimmed.isBlank()) return@runCatching emptyList()
                val encoded = URLEncoder.encode(trimmed, "UTF-8")

                val results = mutableListOf<SearchResult>()

                // 1. Stedsnavn API (great for fjell, vann, skog, hytter, gårder)
                runCatching {
                    val stedsnavnUrl =
                        "https://ws.geonorge.no/stedsnavn/v1/navn?sok=$encoded&treffPerSide=8&utkoordsys=4326"
                    val body = httpGet(stedsnavnUrl)
                    val root = json.parseToJsonElement(body).jsonObject
                    val navnList = root["navn"]?.jsonArray.orEmpty()
                    for (item in navnList) {
                        val obj = item.jsonObject
                        val point = obj["representasjonspunkt"]?.jsonObject ?: continue
                        val lat = point["nord"]?.jsonPrimitive?.doubleOrNull ?: continue
                        val lon = point["øst"]?.jsonPrimitive?.doubleOrNull
                            ?: point["ost"]?.jsonPrimitive?.doubleOrNull
                            ?: continue
                        val skrivemate = obj["stedsnavn"]?.jsonArray?.firstOrNull()
                            ?.jsonObject?.get("skrivemåte")?.jsonPrimitive?.content
                            ?: obj["navneobjekttype"]?.jsonPrimitive?.content
                            ?: trimmed
                        val type = obj["navneobjekttype"]?.jsonPrimitive?.content.orEmpty()
                        val kommune = obj["kommuner"]?.jsonArray?.firstOrNull()
                            ?.jsonObject?.get("kommunenavn")?.jsonPrimitive?.content.orEmpty()
                        val subtitle = listOf(type, kommune).filter { it.isNotBlank() }.joinToString(" • ")

                        results.add(
                            SearchResult(
                                title = skrivemate,
                                subtitle = subtitle.ifBlank { "Stedsnavn" },
                                lat = lat,
                                lon = lon,
                            ),
                        )
                    }
                }

                // 2. Adresse API
                runCatching {
                    val adrUrl =
                        "https://ws.geonorge.no/adresser/v1/sok?sok=$encoded&treffPerSide=6&utkoordsys=4326"
                    val body = httpGet(adrUrl)
                    val root = json.parseToJsonElement(body).jsonObject
                    val adresser = root["adresser"]?.jsonArray.orEmpty()
                    for (item in adresser) {
                        val obj = item.jsonObject
                        val point = obj["representasjonspunkt"]?.jsonObject ?: continue
                        val lat = point["lat"]?.jsonPrimitive?.doubleOrNull ?: continue
                        val lon = point["lon"]?.jsonPrimitive?.doubleOrNull ?: continue
                        val tekst = obj["adressetekst"]?.jsonPrimitive?.content ?: continue
                        val kommune = obj["kommunenavn"]?.jsonPrimitive?.content.orEmpty()
                        val gnr = obj["gardsnummer"]?.jsonPrimitive?.intOrNull
                        val bnr = obj["bruksnummer"]?.jsonPrimitive?.intOrNull
                        val gnrBnr = if (gnr != null && bnr != null) "gnr $gnr/$bnr" else ""
                        val subtitle = listOf(kommune, gnrBnr).filter { it.isNotBlank() }.joinToString(" • ")

                        results.add(
                            SearchResult(
                                title = tekst,
                                subtitle = subtitle.ifBlank { "Adresse" },
                                lat = lat,
                                lon = lon,
                            ),
                        )
                    }
                }

                results.distinctBy { "${it.title}_${it.lat}_${it.lon}" }
            }
        }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "NasOst-Android/1.0 (Jaktlag-Eiendomskart)")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code fra Kartverket: $text")
            }
            return text
        } finally {
            conn.disconnect()
        }
    }

    private fun extractFirstPropertyObject(element: JsonElement): JsonObject? {
        return when (element) {
            is JsonArray -> element.firstOrNull()?.let { extractFirstPropertyObject(it) }
            is JsonObject -> {
                val eiendomArr = element["eiendom"] as? JsonArray
                if (eiendomArr != null) {
                    return eiendomArr.firstOrNull()?.jsonObject
                }
                val features = element["features"] as? JsonArray
                if (features != null) {
                    val first = features.firstOrNull()?.jsonObject ?: return null
                    first["properties"]?.jsonObject ?: first
                } else {
                    element
                }
            }
            else -> null
        }
    }

    private fun parsePropertyObject(obj: JsonObject, lat: Double, lon: Double): PropertyInfo {
        fun str(vararg keys: String): String {
            for (k in keys) {
                val v = obj[k]?.jsonPrimitive?.content
                if (!v.isNullOrBlank() && v != "null") return v
            }
            return ""
        }

        fun intVal(vararg keys: String): Int {
            for (k in keys) {
                val v = obj[k]?.jsonPrimitive?.intOrNull
                if (v != null) return v
            }
            return 0
        }

        return PropertyInfo(
            kommunenummer = str("kommunenummer"),
            kommunenavn = str("kommunenavn"),
            gaardsnummer = intVal("gaardsnummer", "gardsnummer"),
            bruksnummer = intVal("bruksnummer"),
            festenummer = intVal("festenummer"),
            seksjonsnummer = intVal("seksjonsnummer"),
            matrikkelnummertekst = str("matrikkelnummertekst", "matrikkelnummer"),
            latitude = lat,
            longitude = lon,
        )
    }

    private fun extractFirstPolygonCoordinates(root: JsonElement): List<LatLon> {
        val obj = root as? JsonObject ?: return emptyList()
        val features = obj["features"] as? JsonArray
        if (features != null) {
            val geom = features.firstOrNull()?.jsonObject?.get("geometry")?.jsonObject
            return extractPolygonFromGeometry(geom)
        }
        val geom = obj["geometry"]?.jsonObject ?: obj
        return extractPolygonFromGeometry(geom)
    }

    private fun extractPolygonFromGeometry(geom: JsonObject?): List<LatLon> {
        if (geom == null) return emptyList()
        val type = geom["type"]?.jsonPrimitive?.content.orEmpty()
        val coords = geom["coordinates"]?.jsonArray ?: return emptyList()

        val ring: JsonArray? = when (type) {
            "Polygon" -> coords.firstOrNull()?.jsonArray
            "MultiPolygon" -> coords.firstOrNull()?.jsonArray?.firstOrNull()?.jsonArray
            else -> null
        }

        return ring?.mapNotNull { pt ->
            val arr = pt.jsonArray
            val lon = arr.getOrNull(0)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            val lat = arr.getOrNull(1)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
            LatLon(lat = lat, lon = lon)
        }.orEmpty()
    }

    private fun extractCentroid(geom: JsonObject?): LatLon? {
        if (geom == null) return null
        val type = geom["type"]?.jsonPrimitive?.content.orEmpty()
        val coords = geom["coordinates"]?.jsonArray ?: return null
        if (type == "Point") {
            val lon = coords.getOrNull(0)?.jsonPrimitive?.doubleOrNull ?: return null
            val lat = coords.getOrNull(1)?.jsonPrimitive?.doubleOrNull ?: return null
            return LatLon(lat, lon)
        }
        val poly = extractPolygonFromGeometry(geom)
        if (poly.isEmpty()) return null
        return LatLon(
            lat = poly.map { it.lat }.average(),
            lon = poly.map { it.lon }.average(),
        )
    }

    suspend fun fetchElevationProfile(points: List<LatLon>): Result<ElevationProfile> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (points.size < 2) error("Trenger minst 2 punkt")
                val sampled = mutableListOf<LatLon>()
                for (i in 0 until points.lastIndex) {
                    val a = points[i]
                    val b = points[i + 1]
                    val steps = if (points.size == 2) 14 else 4
                    for (s in 0 until steps) {
                        val t = s.toDouble() / steps
                        sampled.add(
                            LatLon(
                                lat = a.lat + (b.lat - a.lat) * t,
                                lon = a.lon + (b.lon - a.lon) * t,
                            ),
                        )
                    }
                }
                sampled.add(points.last())

                val coordsJson = sampled.joinToString(prefix = "[", postfix = "]") { pt ->
                    String.format(Locale.US, "[%.6f,%.6f]", pt.lon, pt.lat)
                }
                val url = "https://ws.geonorge.no/hoydedata/v1/punkt?punkter=" +
                    URLEncoder.encode(coordsJson, "UTF-8") +
                    "&koordsys=4326"
                val body = httpGet(url)
                val root = json.parseToJsonElement(body).jsonObject
                val punkter = root["punkter"]?.jsonArray ?: emptyList()
                val heights = punkter.mapNotNull { it.jsonObject["z"]?.jsonPrimitive?.doubleOrNull }
                if (heights.size < 2) error("Ingen høydedata funnet")

                var gain = 0.0
                var loss = 0.0
                for (i in 1 until heights.size) {
                    val diff = heights[i] - heights[i - 1]
                    if (diff > 0) gain += diff else loss += -diff
                }
                val startM = heights.first().toInt()
                val endM = heights.last().toInt()
                ElevationProfile(
                    startMeters = startM,
                    endMeters = endM,
                    minMeters = heights.min().toInt(),
                    maxMeters = heights.max().toInt(),
                    netDiffMeters = endM - startM,
                    totalGainMeters = gain.toInt(),
                    totalLossMeters = loss.toInt(),
                )
            }
        }
}
