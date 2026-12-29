package no.nils.nasost.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class HuntingRepository(private val context: Context) {
    private val file = File(context.filesDir, "nasost_hunting_posts.json")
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

    fun exportPostsToCacheFile(posts: List<HuntingPost>): File {
        val exportFile = File(context.cacheDir, "nasost_jaktposter.json")
        exportFile.writeText(json.encodeToString(posts))
        return exportFile
    }

    fun parseImportedPosts(rawJson: String): Result<List<HuntingPost>> = runCatching {
        json.decodeFromString<List<HuntingPost>>(rawJson)
    }
}
