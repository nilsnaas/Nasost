package no.nils.nasost.data

import kotlinx.serialization.Serializable
import org.osmdroid.util.GeoPoint
import java.util.UUID

@Serializable
data class PropertyInfo(
    val kommunenummer: String = "",
    val kommunenavn: String = "",
    val gaardsnummer: Int = 0,
    val bruksnummer: Int = 0,
    val festenummer: Int = 0,
    val seksjonsnummer: Int = 0,
    val matrikkelnummertekst: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val polygonPoints: List<LatLon> = emptyList(),
) {
    val shortLabel: String
        get() = buildString {
            append("$gaardsnummer/$bruksnummer")
            if (festenummer > 0) append("/$festenummer")
            if (seksjonsnummer > 0) append("/$seksjonsnummer")
        }

    val fullLabel: String
        get() = buildString {
            if (kommunenavn.isNotBlank()) append("$kommunenavn ")
            append("gnr $gaardsnummer / bnr $bruksnummer")
            if (festenummer > 0) append(" / fnr $festenummer")
            if (seksjonsnummer > 0) append(" / snr $seksjonsnummer")
        }
}

@Serializable
data class LatLon(
    val lat: Double,
    val lon: Double,
) {
    fun toGeoPoint(): GeoPoint = GeoPoint(lat, lon)
}

data class SearchResult(
    val title: String,
    val subtitle: String,
    val lat: Double,
    val lon: Double,
    val propertyInfo: PropertyInfo? = null,
)

@Serializable
enum class PostCategory(val label: String) {
    POST("Jaktpost"),
    SKUDDPLASS("Skuddplass"),
    VILT_OBSERERT("Observert vilt"),
    VILT_SKUTT("Skutt vilt"),
    ROVDYR("Rovdyr / ulv"),
    SIKKERHETSSONE("Sikkerhetssone"),
    GRENSE("Grensepunkt"),
    OBSERVASJON("Observasjon"),
    PARKERING("Parkering / leir"),
}

@Serializable
data class HuntingPost(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val note: String = "",
    val category: PostCategory = PostCategory.POST,
    val lat: Double,
    val lon: Double,
    val propertyLabel: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val flightBearingDeg: Float? = null,
    val safeSectorCenterDeg: Float? = null,
    val safeSectorWidthDeg: Float = 90f,
    val safetyRadiusMeters: Int = 150,
)

data class HourlyForecast(
    val timeIso: String,
    val temperatureC: Double,
    val windSpeedMs: Double,
    val windFromDeg: Double,
    val precipitationMm: Double,
    val symbolCode: String,
)

data class WindInfo(
    val speedMs: Double,
    val fromDirectionDeg: Double,
    val temperatureC: Double,
    val symbolCode: String = "",
    val hourly: List<HourlyForecast> = emptyList(),
) {
    val cardinalFrom: String
        get() {
            val dirs = listOf("N", "NØ", "Ø", "SØ", "S", "SV", "V", "NV")
            val idx = (((fromDirectionDeg + 22.5) % 360.0) / 45.0).toInt().coerceIn(0, 7)
            return dirs[idx]
        }

    val blowingToDeg: Float
        get() = ((fromDirectionDeg + 180.0) % 360.0).toFloat()
}

@Serializable
data class TeamMemberLocation(
    val name: String,
    val lat: Double,
    val lon: Double,
    val updatedAtMillis: Long,
)

@Serializable
data class TeamChatMessage(
    val sender: String,
    val text: String,
    val sentAtMillis: Long,
    val imageBase64: String? = null,
)
