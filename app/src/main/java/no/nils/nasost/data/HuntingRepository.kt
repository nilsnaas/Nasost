package no.nils.nasost.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class HuntingRepository(private val context: Context) {
    private val file = File(context.filesDir, "nasost_hunting_posts.json")
    private val ownTrackFile = File(context.filesDir, "nasost_own_track.json")
    private val harvestFile = File(context.filesDir, "nasost_harvest_records.json")
    private val quotaFile = File(context.filesDir, "nasost_team_quota.json")
    private val outboxFile = File(context.filesDir, "nasost_outbox.json")
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun loadPosts(): List<HuntingPost> {
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeToStringIfEmpty(file.readText())
        }.getOrDefault(emptyList())
    }

    private fun Json.decodeToStringIfEmpty(raw: String): List<HuntingPost> {
        if (raw.isBlank()) return emptyList()
        return decodeFromString<List<HuntingPost>>(raw)
    }

    fun savePosts(posts: List<HuntingPost>) {
        runCatching {
            file.writeText(json.encodeToString(posts))
        }
    }

    fun loadOwnTrack(): List<LatLon> {
        if (!ownTrackFile.exists()) return emptyList()
        return runCatching {
            val raw = ownTrackFile.readText()
            if (raw.isBlank()) emptyList() else json.decodeFromString<List<LatLon>>(raw)
        }.getOrDefault(emptyList())
    }

    fun saveOwnTrack(track: List<LatLon>) {
        runCatching {
            ownTrackFile.writeText(json.encodeToString(track))
        }
    }

    fun loadHarvestRecords(): List<HarvestRecord> {
        if (!harvestFile.exists()) return emptyList()
        return runCatching {
            val raw = harvestFile.readText()
            if (raw.isBlank()) emptyList() else json.decodeFromString<List<HarvestRecord>>(raw)
        }.getOrDefault(emptyList())
    }

    fun saveHarvestRecords(records: List<HarvestRecord>) {
        runCatching {
            harvestFile.writeText(json.encodeToString(records))
        }
    }

    fun loadTeamQuota(): TeamQuota {
        if (!quotaFile.exists()) return TeamQuota()
        return runCatching {
            val raw = quotaFile.readText()
            if (raw.isBlank()) TeamQuota() else json.decodeFromString<TeamQuota>(raw)
        }.getOrDefault(TeamQuota())
    }

    fun saveTeamQuota(quota: TeamQuota) {
        runCatching {
            quotaFile.writeText(json.encodeToString(quota))
        }
    }

    fun loadOutbox(): List<OutboxMessage> {
        if (!outboxFile.exists()) return emptyList()
        return runCatching {
            val raw = outboxFile.readText()
            if (raw.isBlank()) emptyList() else json.decodeFromString<List<OutboxMessage>>(raw)
        }.getOrDefault(emptyList())
    }

    fun saveOutbox(messages: List<OutboxMessage>) {
        runCatching {
            outboxFile.writeText(json.encodeToString(messages))
        }
    }

    fun exportPostsToCacheFile(posts: List<HuntingPost>): File {
        val exportFile = File(context.cacheDir, "nasost_jaktposter.json")
        exportFile.writeText(json.encodeToString(posts))
        return exportFile
    }

    fun parseImportedPosts(rawJson: String): Result<List<HuntingPost>> = runCatching {
        json.decodeFromString<List<HuntingPost>>(rawJson)
    }
}
