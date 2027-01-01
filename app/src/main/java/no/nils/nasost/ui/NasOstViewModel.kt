package no.nils.nasost.ui

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import no.nils.nasost.data.CustomPlaceName
import no.nils.nasost.data.DogLocation
import no.nils.nasost.data.ElevationProfile
import no.nils.nasost.data.GpxTrack
import no.nils.nasost.data.HarvestRecord
import no.nils.nasost.data.HunterStatus
import no.nils.nasost.data.HuntingPost
import no.nils.nasost.data.HuntingRepository
import no.nils.nasost.data.HuntingTerrain
import no.nils.nasost.data.KartverketApi
import no.nils.nasost.data.LatLon
import no.nils.nasost.data.LidarTrail
import no.nils.nasost.data.LidarTrailsLoader
import no.nils.nasost.data.OutboxMessage
import no.nils.nasost.data.PostCategory
import no.nils.nasost.data.PropertyInfo
import no.nils.nasost.data.SearchResult
import no.nils.nasost.data.SunInfo
import no.nils.nasost.data.TeamChatMessage
import no.nils.nasost.data.TeamLocationSync
import no.nils.nasost.data.TeamMemberLocation
import no.nils.nasost.data.TeamQuota
import no.nils.nasost.data.TerrainPolygon
import no.nils.nasost.data.TerrainStatus
import no.nils.nasost.data.TraccarDogApi
import no.nils.nasost.data.WeatherApi
import no.nils.nasost.data.WindInfo
import no.nils.nasost.map.KartverketBaseLayer
import java.io.File
import java.util.Locale
import kotlin.math.abs

enum class HudLayout(val key: String, val label: String, val description: String) {
    HUD_FULLSCREEN("hud", "Mørkegrønn HUD (Fullskjerm)", "Fullskjerm kart med svevende topp- og bunnlinje"),
    COCKPIT_TELEMETRY("cockpit", "Aktiv Jaktmodus (Telemetri)", "Delt skjerm med kart øverst og kompass/grensemåler nederst"),
    ;

    companion object {
        fun fromKey(key: String?): HudLayout =
            entries.firstOrNull { it.key == key } ?: HUD_FULLSCREEN
    }
}

data class NasOstUiState(
    val hudLayout: HudLayout = HudLayout.HUD_FULLSCREEN,
    val baseLayer: KartverketBaseLayer = KartverketBaseLayer.TOPO,
    val showBoundaries: Boolean = true,
    val showPropertyIds: Boolean = true,
    val showBoundaryPoints: Boolean = false,
    val showPlaceNamesOnFlyfoto: Boolean = true,
    val showContoursOnFlyfoto: Boolean = true,
    val showForestRoads: Boolean = true,
    val showLidarTrails: Boolean = true,
    val showScentCone: Boolean = true,
    val showDistanceRings: Boolean = false,
    val showOwnTrack: Boolean = true,
    val showPostLabels: Boolean = true,
    val showCustomPlaceNames: Boolean = true,
    val customPlaceNames: List<CustomPlaceName> = emptyList(),
    val movingPlaceId: String? = null,
    val isSyncingPlaces: Boolean = false,
    val placesSyncStatus: String? = null,
    val ownTrack: List<LatLon> = emptyList(),
    val ownTrackDistanceMeters: Int = 0,
    val showNilsTerrain: Boolean = true,
    val showGunnarTerrain: Boolean = true,
    val showLiveData: Boolean = true,
    val showCurrentPropertyLine: Boolean = true,
    val showTerrainStatusBanner: Boolean = true,
    val outOfBoundsAlertEnabled: Boolean = true,
    val chatNotificationsEnabled: Boolean = true,
    val unreadChatCount: Int = 0,
    val batterySaverOnPost: Boolean = false,
    val twilightMode: Boolean = false,
    val compassRotationEnabled: Boolean = false,
    val terrainPolygons: List<TerrainPolygon> = emptyList(),
    val lidarTrails: List<LidarTrail> = emptyList(),
    val terrainCenter: LatLon = LatLon(59.150, 9.040),
    val terrainStatus: TerrainStatus = TerrainStatus.Unknown,
    val followGps: Boolean = true,
    val currentGpsLat: Double? = null,
    val currentGpsLon: Double? = null,
    val currentAltitudeMeters: Int? = null,
    val currentProperty: PropertyInfo? = null,
    val selectedProperty: PropertyInfo? = null,
    val isLookingUpProperty: Boolean = false,
    val statusMessage: String? = null,
    val searchResults: List<SearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val huntingPosts: List<HuntingPost> = emptyList(),
    val gpxTracks: List<GpxTrack> = emptyList(),
    val lastKnownKommunenummer: String = "4016",
    // Measure tool
    val isMeasuring: Boolean = false,
    val measurePoints: List<LatLon> = emptyList(),
    val measureLabel: String? = null,
    val elevationProfile: ElevationProfile? = null,
    val isFetchingElevation: Boolean = false,
    // Weather / Wind / Sun
    val windInfo: WindInfo? = null,
    val sunInfo: SunInfo? = null,
    // Team location sharing & chat
    val teamSyncEnabled: Boolean = false,
    val teamCode: String = "nasost-jakt",
    val memberName: String = "",
    val hunterStatus: HunterStatus = HunterStatus.PA_POST,
    val teamMembers: List<TeamMemberLocation> = emptyList(),
    val teamChatMessages: List<TeamChatMessage> = emptyList(),
    // Traccar Dog tracking
    val dogTraccarEnabled: Boolean = false,
    val dogTraccarUrl: String = "",
    val dogTraccarEmail: String = "",
    val dogTraccarPassword: String = "",
    val dogs: List<DogLocation> = emptyList(),
    val dogTrack: List<LatLon> = emptyList(),
    // Safety, multi-dog, harvest, outbox & field UX
    val crossfireAlert: String? = null,
    val windShiftWarning: String? = null,
    val legalShootingWindow: String? = null,
    val dogTracks: Map<String, List<LatLon>> = emptyMap(),
    val harvestRecords: List<HarvestRecord> = emptyList(),
    val teamQuota: TeamQuota = TeamQuota(),
    val pendingOutboxCount: Int = 0,
    val gloveMode: Boolean = false,
    val screenLocked: Boolean = false,
    val showScreenLockButton: Boolean = true,
)

class NasOstViewModel(application: Application) : AndroidViewModel(application) {
    private val api = KartverketApi()
    private val weatherApi = WeatherApi()
    private val teamSync = TeamLocationSync()
    private val dogApi = TraccarDogApi()
    private val repository = HuntingRepository(application)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }
    @Volatile
    private var terrain = HuntingTerrain(emptyList())
    private val outboxQueue = mutableListOf<OutboxMessage>()
    private val prefs = application.getSharedPreferences("nasost_prefs", Context.MODE_PRIVATE)

    private var lastOutOfBoundsVibrationMs = 0L
    private var lastSeenChatMillis = System.currentTimeMillis()
    private var initializedChatBaseline = false
    private var lastPosPublishMs = 0L
    private var lastPublishedLat: Double? = null
    private var lastPublishedLon: Double? = null

    private val _uiState = MutableStateFlow(
        NasOstUiState(
            teamSyncEnabled = prefs.getBoolean("team_enabled", false),
            teamCode = prefs.getString("team_code", "nasost-jakt") ?: "nasost-jakt",
            memberName = prefs.getString("member_name", "") ?: "",
            hudLayout = HudLayout.fromKey(prefs.getString("hud_layout", null)),
            baseLayer = KartverketBaseLayer.entries.firstOrNull {
                it.name == prefs.getString("base_layer", null)
            } ?: KartverketBaseLayer.TOPO,
            showBoundaries = prefs.getBoolean("show_boundaries", true),
            showPropertyIds = prefs.getBoolean("show_prop_ids", true),
            showBoundaryPoints = prefs.getBoolean("show_bound_pts", false),
            showPlaceNamesOnFlyfoto = prefs.getBoolean("show_place_names", true),
            showContoursOnFlyfoto = prefs.getBoolean("show_contours", true),
            showForestRoads = prefs.getBoolean("show_forest_roads", true),
            showLidarTrails = prefs.getBoolean("show_lidar_trails", true),
            showScentCone = prefs.getBoolean("show_scent_cone", true),
            showDistanceRings = prefs.getBoolean("show_dist_rings", false),
            showOwnTrack = prefs.getBoolean("show_own_track", true),
            showPostLabels = prefs.getBoolean("show_post_labels", true),
            showCustomPlaceNames = prefs.getBoolean("show_custom_places", true),
            showNilsTerrain = prefs.getBoolean("show_nils_terrain", true),
            showGunnarTerrain = prefs.getBoolean("show_gunnar_terrain", true),
            showLiveData = prefs.getBoolean("show_live_data", true),
            showCurrentPropertyLine = prefs.getBoolean("show_prop_line", true),
            showTerrainStatusBanner = prefs.getBoolean("show_terr_banner", true),
            outOfBoundsAlertEnabled = prefs.getBoolean("oob_alert", true),
            chatNotificationsEnabled = prefs.getBoolean("chat_notif", true),
            batterySaverOnPost = prefs.getBoolean("battery_saver", false),
            twilightMode = prefs.getBoolean("twilight_mode", false),
            compassRotationEnabled = prefs.getBoolean("compass_rot", false),
            gloveMode = prefs.getBoolean("glove_mode", false),
            showScreenLockButton = prefs.getBoolean("show_screen_lock_button", true),
            hunterStatus = HunterStatus.entries.firstOrNull {
                it.name == prefs.getString("hunter_status", null)
            } ?: HunterStatus.PA_POST,
            dogTraccarEnabled = prefs.getBoolean("dog_enabled", false),
            dogTraccarUrl = prefs.getString("dog_url", "") ?: "",
            dogTraccarEmail = prefs.getString("dog_email", "") ?: "",
            dogTraccarPassword = prefs.getString("dog_pass", "") ?: "",
        ),
    )
    val uiState: StateFlow<NasOstUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                val loadedTerrain = HuntingTerrain.loadFromAssets(app)
                val loadedTrails = LidarTrailsLoader.loadFromAssets(app)
                val loadedPosts = repository.loadPosts()
                val loadedPlaces = readCustomPlaceNamesFromDisk()
                val loadedTrack = repository.loadOwnTrack()
                val loadedHarvests = repository.loadHarvestRecords()
                val loadedQuota = repository.loadTeamQuota()
                val loadedOutbox = repository.loadOutbox()
                InitialLoadResult(
                    terrain = loadedTerrain,
                    trails = loadedTrails,
                    posts = loadedPosts,
                    places = loadedPlaces,
                    ownTrack = loadedTrack,
                    ownTrackDistance = computeTrackDistanceMeters(loadedTrack),
                    harvests = loadedHarvests,
                    quota = loadedQuota,
                    outbox = loadedOutbox,
                )
            }
            terrain = loaded.terrain
            synchronized(outboxQueue) {
                outboxQueue.clear()
                outboxQueue.addAll(loaded.outbox)
            }
            _uiState.update { st ->
                st.copy(
                    huntingPosts = loaded.posts,
                    terrainPolygons = loaded.terrain.polygons,
                    lidarTrails = loaded.trails,
                    terrainCenter = loaded.terrain.center,
                    customPlaceNames = loaded.places,
                    ownTrack = loaded.ownTrack,
                    ownTrackDistanceMeters = loaded.ownTrackDistance,
                    harvestRecords = loaded.harvests,
                    teamQuota = loaded.quota,
                    pendingOutboxCount = loaded.outbox.size,
                    crossfireAlert = computeCrossfireAlert(loaded.posts, st.teamMembers, st.memberName),
                )
            }
            refreshWind(loaded.terrain.center.lat, loaded.terrain.center.lon)
        }
        startTeamSyncLoop()
    }

    private data class InitialLoadResult(
        val terrain: HuntingTerrain,
        val trails: List<LidarTrail>,
        val posts: List<HuntingPost>,
        val places: List<CustomPlaceName>,
        val ownTrack: List<LatLon>,
        val ownTrackDistance: Int,
        val harvests: List<HarvestRecord>,
        val quota: TeamQuota,
        val outbox: List<OutboxMessage>,
    )

    private fun placeNamesFile(): File = File(getApplication<Application>().filesDir, "custom_place_names.json")

    private fun readCustomPlaceNamesFromDisk(): List<CustomPlaceName> = runCatching {
        val file = placeNamesFile()
        val raw = if (file.exists()) {
            file.readText()
        } else {
            getApplication<Application>().assets.open("nasost_stedsnavn.json")
                .bufferedReader().use { it.readText() }
        }
        json.decodeFromString<List<CustomPlaceName>>(raw)
    }.getOrDefault(emptyList())

    private fun loadCustomPlaceNames() {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { readCustomPlaceNamesFromDisk() }
            _uiState.update { it.copy(customPlaceNames = loaded) }
        }
    }

    private fun saveCustomPlaceNames(list: List<CustomPlaceName>) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                placeNamesFile().writeText(json.encodeToString(list))
            }
        }
    }

    fun setShowCustomPlaceNames(show: Boolean) {
        prefs.edit().putBoolean("show_custom_places", show).apply()
        _uiState.update { it.copy(showCustomPlaceNames = show) }
    }

    fun startMovingPlace(id: String) {
        val p = _uiState.value.customPlaceNames.firstOrNull { it.id == id } ?: return
        _uiState.update {
            it.copy(
                movingPlaceId = id,
                statusMessage = "Trykk på kartet der «${p.name}» skal ligge",
            )
        }
    }

    fun cancelMovingPlace() = _uiState.update { it.copy(movingPlaceId = null) }

    fun movePlaceTo(id: String, lat: Double, lon: Double) {
        val current = _uiState.value.customPlaceNames
        val target = current.firstOrNull { it.id == id } ?: return
        val updated = current.map {
            if (it.id == id) it.copy(lat = lat, lon = lon) else it
        }
        saveCustomPlaceNames(updated)
        _uiState.update {
            it.copy(
                customPlaceNames = updated,
                movingPlaceId = null,
                statusMessage = "Flyttet «${target.name}»",
            )
        }
    }

    fun renamePlace(id: String, newName: String) {
        val clean = newName.trim()
        if (clean.isBlank()) return
        val updated = _uiState.value.customPlaceNames.map {
            if (it.id == id) it.copy(name = clean) else it
        }
        saveCustomPlaceNames(updated)
        _uiState.update { it.copy(customPlaceNames = updated, statusMessage = "Oppdaterte navn til «$clean»") }
    }

    fun addCustomPlace(name: String, lat: Double, lon: Double) {
        val clean = name.trim()
        if (clean.isBlank()) return
        val item = CustomPlaceName(
            id = "usr_${System.currentTimeMillis()}",
            name = clean,
            lat = lat,
            lon = lon,
            source = "egendefinert",
        )
        val updated = listOf(item) + _uiState.value.customPlaceNames
        saveCustomPlaceNames(updated)
        _uiState.update { it.copy(customPlaceNames = updated, statusMessage = "La til stedsnavn «$clean»") }
    }

    fun deleteCustomPlace(id: String) {
        val updated = _uiState.value.customPlaceNames.filterNot { it.id == id }
        saveCustomPlaceNames(updated)
        _uiState.update { it.copy(customPlaceNames = updated, statusMessage = "Stedsnavn slettet") }
    }

    fun syncPlacesToCloud() {
        val s = _uiState.value
        if (s.teamCode.isBlank()) {
            _uiState.update {
                it.copy(
                    statusMessage = "Sett en lagkode under Jaktlag først",
                    placesSyncStatus = "Sett en lagkode under Jaktlag først",
                )
            }
            return
        }
        _uiState.update { it.copy(isSyncingPlaces = true, placesSyncStatus = "Sender ${s.customPlaceNames.size} stedsnavn til laget…") }
        viewModelScope.launch {
            teamSync.publishSharedPlaces(s.teamCode, s.customPlaceNames)
                .onSuccess {
                    val timeStr = java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date())
                    val msg = "Sendt ${s.customPlaceNames.size} stedsnavn til «${s.teamCode}» kl. $timeStr"
                    _uiState.update { it.copy(isSyncingPlaces = false, placesSyncStatus = msg, statusMessage = msg) }
                }
                .onFailure { err ->
                    val msg = "Kunne ikke sende stedsnavn: ${err.message}"
                    _uiState.update { it.copy(isSyncingPlaces = false, placesSyncStatus = msg, statusMessage = msg) }
                }
        }
    }

    fun fetchPlacesFromCloud() {
        val s = _uiState.value
        if (s.teamCode.isBlank()) {
            _uiState.update {
                it.copy(
                    statusMessage = "Sett en lagkode under Jaktlag først",
                    placesSyncStatus = "Sett en lagkode under Jaktlag først",
                )
            }
            return
        }
        _uiState.update { it.copy(isSyncingPlaces = true, placesSyncStatus = "Henter stedsnavn fra «${s.teamCode}»…") }
        viewModelScope.launch {
            teamSync.fetchSharedPlaces(s.teamCode)
                .onSuccess { cloudPlaces ->
                    if (cloudPlaces.isEmpty()) {
                        val msg = "Ingen delte stedsnavn funnet for «${s.teamCode}»"
                        _uiState.update { it.copy(isSyncingPlaces = false, placesSyncStatus = msg, statusMessage = msg) }
                    } else {
                        mergeImportedPlaces(cloudPlaces, "Mottatt fra laget")
                    }
                }
                .onFailure { err ->
                    val msg = "Feil ved henting: ${err.message}"
                    _uiState.update { it.copy(isSyncingPlaces = false, placesSyncStatus = msg, statusMessage = msg) }
                }
        }
    }

    fun refreshPlacesAndMap() {
        loadCustomPlaceNames()
        refreshTeamNow()
        val lat = _uiState.value.currentGpsLat ?: terrain.center.lat
        val lon = _uiState.value.currentGpsLon ?: terrain.center.lon
        refreshWind(lat, lon)
        val timeStr = java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date())
        val msg = "Kart og ${_uiState.value.customPlaceNames.size} stedsnavn oppdatert kl. $timeStr"
        _uiState.update { it.copy(placesSyncStatus = msg, statusMessage = msg) }
    }

    fun exportPlacesFile(): File {
        val outFile = File(getApplication<Application>().cacheDir, "nasost_stedsnavn.json")
        outFile.writeText(json.encodeToString(_uiState.value.customPlaceNames))
        return outFile
    }

    fun importPlacesFromText(rawText: String) {
        val trimmed = rawText.trim()
        val parsed: List<CustomPlaceName> = if (trimmed.startsWith("<")) {
            // Parse GPX <wpt lat="..." lon="..."><name>...</name></wpt>
            val wptRegex = Regex("""<wpt\s+[^>]*lat="([0-9.-]+)"[^>]*lon="([0-9.-]+)"[^>]*>.*?<name>(.*?)</name>""", RegexOption.DOT_MATCHES_ALL)
            wptRegex.findAll(trimmed).mapIndexed { idx, m ->
                val lat = m.groupValues[1].toDoubleOrNull()
                val lon = m.groupValues[2].toDoubleOrNull()
                val name = m.groupValues[3].trim()
                if (lat != null && lon != null && name.isNotBlank()) {
                    CustomPlaceName(id = "imp_${System.currentTimeMillis()}_$idx", name = name, lat = lat, lon = lon, source = "importert")
                } else {
                    null
                }
            }.filterNotNull().toList()
        } else {
            runCatching {
                json.decodeFromString<List<CustomPlaceName>>(trimmed)
            }.getOrDefault(emptyList())
        }

        if (parsed.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "Fant ingen gyldige stedsnavn i filen") }
            return
        }
        mergeImportedPlaces(parsed, "Importerte fra fil")
    }

    private fun mergeImportedPlaces(incoming: List<CustomPlaceName>, prefix: String) {
        val currentByKey = _uiState.value.customPlaceNames.associateBy { it.name.trim().lowercase() }.toMutableMap()
        var addedOrUpdated = 0
        for (item in incoming) {
            val key = item.name.trim().lowercase()
            if (key.isBlank()) continue
            val existing = currentByKey[key]
            if (existing == null || existing.lat != item.lat || existing.lon != item.lon) {
                currentByKey[key] = item
                addedOrUpdated++
            }
        }
        val merged = currentByKey.values.toList()
        saveCustomPlaceNames(merged)
        val timeStr = java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date())
        val msg = "$prefix: $addedOrUpdated nye/oppdaterte (${merged.size} totalt) kl. $timeStr"
        _uiState.update {
            it.copy(
                customPlaceNames = merged,
                isSyncingPlaces = false,
                placesSyncStatus = msg,
                statusMessage = msg,
            )
        }
    }

    private fun startTeamSyncLoop() {
        viewModelScope.launch {
            while (true) {
                val s = _uiState.value
                if (s.showLiveData && s.teamSyncEnabled && s.teamCode.isNotBlank()) {
                    val lat = s.currentGpsLat
                    val lon = s.currentGpsLon
                    if (lat != null && lon != null && s.memberName.isNotBlank() && shouldPublishPosition(lat, lon)) {
                        teamSync.publishLocation(s.teamCode, s.memberName, lat, lon, s.hunterStatus.label)
                        markPositionPublished(lat, lon)
                    }
                    flushOutboxInternal()
                    teamSync.fetchTeamUpdates(s.teamCode, s.memberName)
                        .onSuccess { (members, chats) ->
                            handleIncomingChats(chats)
                            _uiState.update {
                                it.copy(
                                    teamMembers = members,
                                    teamChatMessages = chats,
                                    crossfireAlert = computeCrossfireAlert(it.huntingPosts, members, it.memberName),
                                )
                            }
                        }
                }
                if (s.showLiveData && s.dogTraccarEnabled && s.dogTraccarUrl.isNotBlank()) {
                    dogApi.fetchDogs(s.dogTraccarUrl, s.dogTraccarEmail, s.dogTraccarPassword)
                        .onSuccess { dogList ->
                            val first = dogList.firstOrNull()
                            _uiState.update { st ->
                                val updatedDogTracks = st.dogTracks.toMutableMap()
                                for (dog in dogList) {
                                    val existing = updatedDogTracks[dog.name].orEmpty()
                                    val last = existing.lastOrNull()
                                    val nextList = if (last == null || last.lat != dog.lat || last.lon != dog.lon) {
                                        (existing + LatLon(dog.lat, dog.lon)).takeLast(600)
                                    } else {
                                        existing
                                    }
                                    updatedDogTracks[dog.name] = nextList
                                }
                                val newTrack = if (first != null) {
                                    (st.dogTrack + LatLon(first.lat, first.lon)).takeLast(600)
                                } else {
                                    st.dogTrack
                                }
                                st.copy(dogs = dogList, dogTracks = updatedDogTracks, dogTrack = newTrack)
                            }
                        }
                }
                delay(25_000L)
            }
        }
    }

    private fun shouldPublishPosition(lat: Double, lon: Double): Boolean {
        val now = System.currentTimeMillis()
        val elapsed = now - lastPosPublishMs
        if (elapsed >= 180_000L) return true
        if (elapsed < 60_000L) return false
        val pLat = lastPublishedLat ?: return true
        val pLon = lastPublishedLon ?: return true
        val res = FloatArray(1)
        Location.distanceBetween(pLat, pLon, lat, lon, res)
        return res[0] >= 15f
    }

    private fun markPositionPublished(lat: Double, lon: Double) {
        lastPosPublishMs = System.currentTimeMillis()
        lastPublishedLat = lat
        lastPublishedLon = lon
    }

    fun refreshTeamNow() {
        val s = _uiState.value
        if (!s.showLiveData || !s.teamSyncEnabled || s.teamCode.isBlank()) return
        viewModelScope.launch {
            val lat = s.currentGpsLat
            val lon = s.currentGpsLon
            if (lat != null && lon != null && s.memberName.isNotBlank()) {
                teamSync.publishLocation(s.teamCode, s.memberName, lat, lon, s.hunterStatus.label)
                markPositionPublished(lat, lon)
            }
            teamSync.fetchTeamUpdates(s.teamCode, s.memberName)
                .onSuccess { (members, chats) ->
                    handleIncomingChats(chats)
                    _uiState.update {
                        it.copy(
                            teamMembers = members,
                            teamChatMessages = chats,
                            crossfireAlert = computeCrossfireAlert(it.huntingPosts, members, it.memberName),
                        )
                    }
                }
        }
    }

    fun refreshWind(lat: Double, lon: Double) {
        viewModelScope.launch {
            weatherApi.fetchWind(lat, lon)
                .onSuccess { wind ->
                    _uiState.update {
                        it.copy(
                            windInfo = wind,
                            windShiftWarning = computeWindShiftWarning(wind),
                        )
                    }
                }
            weatherApi.fetchSunrise(lat, lon)
                .onSuccess { sun ->
                    _uiState.update {
                        it.copy(
                            sunInfo = sun,
                            legalShootingWindow = computeLegalShootingWindow(sun),
                        )
                    }
                }
        }
    }

    fun setHudLayout(layout: HudLayout) {
        prefs.edit().putString("hud_layout", layout.key).apply()
        _uiState.update { it.copy(hudLayout = layout, statusMessage = "Layout lagret: ${layout.label}") }
    }

    fun resetLayoutDefaults() {
        prefs.edit()
            .remove("hud_layout")
            .remove("base_layer")
            .remove("show_boundaries")
            .remove("show_prop_ids")
            .remove("show_bound_pts")
            .remove("show_place_names")
            .remove("show_contours")
            .remove("show_forest_roads")
            .remove("show_lidar_trails")
            .remove("show_scent_cone")
            .remove("show_dist_rings")
            .remove("show_own_track")
            .remove("show_post_labels")
            .remove("show_nils_terrain")
            .remove("show_gunnar_terrain")
            .remove("show_live_data")
            .remove("show_prop_line")
            .remove("show_terr_banner")
            .remove("oob_alert")
            .remove("chat_notif")
            .remove("battery_saver")
            .remove("twilight_mode")
            .remove("compass_rot")
            .apply()
        _uiState.update {
            it.copy(
                hudLayout = HudLayout.HUD_FULLSCREEN,
                baseLayer = KartverketBaseLayer.TOPO,
                showBoundaries = true,
                showPropertyIds = true,
                showBoundaryPoints = false,
                showPlaceNamesOnFlyfoto = true,
                showContoursOnFlyfoto = true,
                showForestRoads = true,
                showLidarTrails = true,
                showScentCone = true,
                showDistanceRings = false,
                showOwnTrack = true,
                showPostLabels = true,
                showNilsTerrain = true,
                showGunnarTerrain = true,
                showLiveData = true,
                showCurrentPropertyLine = true,
                showTerrainStatusBanner = true,
                outOfBoundsAlertEnabled = true,
                chatNotificationsEnabled = true,
                batterySaverOnPost = false,
                twilightMode = false,
                compassRotationEnabled = false,
                statusMessage = "Tilbakestilt til standard oppsett",
            )
        }
    }

    fun setBaseLayer(layer: KartverketBaseLayer) {
        prefs.edit().putString("base_layer", layer.name).apply()
        _uiState.update { it.copy(baseLayer = layer) }
    }

    fun setShowBoundaries(show: Boolean) {
        prefs.edit().putBoolean("show_boundaries", show).apply()
        _uiState.update { it.copy(showBoundaries = show) }
    }

    fun setShowPropertyIds(show: Boolean) {
        prefs.edit().putBoolean("show_prop_ids", show).apply()
        _uiState.update { it.copy(showPropertyIds = show) }
    }

    fun setShowBoundaryPoints(show: Boolean) {
        prefs.edit().putBoolean("show_bound_pts", show).apply()
        _uiState.update { it.copy(showBoundaryPoints = show) }
    }

    fun setShowPlaceNamesOnFlyfoto(show: Boolean) {
        prefs.edit().putBoolean("show_place_names", show).apply()
        _uiState.update { it.copy(showPlaceNamesOnFlyfoto = show) }
    }

    fun setShowContoursOnFlyfoto(show: Boolean) {
        prefs.edit().putBoolean("show_contours", show).apply()
        _uiState.update { it.copy(showContoursOnFlyfoto = show) }
    }

    fun setShowForestRoads(show: Boolean) {
        prefs.edit().putBoolean("show_forest_roads", show).apply()
        _uiState.update { it.copy(showForestRoads = show) }
    }

    fun setShowLidarTrails(show: Boolean) {
        prefs.edit().putBoolean("show_lidar_trails", show).apply()
        _uiState.update { it.copy(showLidarTrails = show) }
    }

    fun setShowScentCone(show: Boolean) {
        prefs.edit().putBoolean("show_scent_cone", show).apply()
        _uiState.update { it.copy(showScentCone = show) }
    }

    fun setShowDistanceRings(show: Boolean) {
        prefs.edit().putBoolean("show_dist_rings", show).apply()
        _uiState.update { it.copy(showDistanceRings = show) }
    }

    fun setShowOwnTrack(show: Boolean) {
        prefs.edit().putBoolean("show_own_track", show).apply()
        _uiState.update { it.copy(showOwnTrack = show) }
    }

    fun setShowPostLabels(show: Boolean) {
        prefs.edit().putBoolean("show_post_labels", show).apply()
        _uiState.update { it.copy(showPostLabels = show) }
    }

    fun setShowNilsTerrain(show: Boolean) {
        prefs.edit().putBoolean("show_nils_terrain", show).apply()
        _uiState.update { it.copy(showNilsTerrain = show) }
    }

    fun setShowGunnarTerrain(show: Boolean) {
        prefs.edit().putBoolean("show_gunnar_terrain", show).apply()
        _uiState.update { it.copy(showGunnarTerrain = show) }
    }

    fun setShowLiveData(show: Boolean) {
        prefs.edit().putBoolean("show_live_data", show).apply()
        _uiState.update { it.copy(showLiveData = show) }
    }

    fun setOutOfBoundsAlertEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("oob_alert", enabled).apply()
        _uiState.update { it.copy(outOfBoundsAlertEnabled = enabled) }
    }

    fun setChatNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("chat_notif", enabled).apply()
        _uiState.update { it.copy(chatNotificationsEnabled = enabled) }
    }

    fun setTwilightMode(enabled: Boolean) {
        prefs.edit().putBoolean("twilight_mode", enabled).apply()
        _uiState.update { it.copy(twilightMode = enabled) }
    }

    fun setCompassRotationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("compass_rot", enabled).apply()
        _uiState.update { it.copy(compassRotationEnabled = enabled) }
    }

    fun setFollowGps(follow: Boolean) = _uiState.update { it.copy(followGps = follow) }
    fun markChatsRead() = _uiState.update { it.copy(unreadChatCount = 0) }
    fun clearStatusMessage() = _uiState.update { it.copy(statusMessage = null) }
    fun clearSelectedProperty() = _uiState.update { it.copy(selectedProperty = null) }

    fun setShowCurrentPropertyLine(show: Boolean) {
        prefs.edit().putBoolean("show_prop_line", show).apply()
        _uiState.update { it.copy(showCurrentPropertyLine = show) }
    }

    fun setShowTerrainStatusBanner(show: Boolean) {
        prefs.edit().putBoolean("show_terr_banner", show).apply()
        _uiState.update { it.copy(showTerrainStatusBanner = show) }
    }

    fun setBatterySaverOnPost(enabled: Boolean) {
        prefs.edit().putBoolean("battery_saver", enabled).apply()
        _uiState.update {
            it.copy(
                batterySaverOnPost = enabled,
                statusMessage = if (enabled) "Batterisparing på post aktivert" else "Normal GPS-sporing aktivert",
            )
        }
    }

    fun setHunterStatus(status: HunterStatus) {
        prefs.edit().putString("hunter_status", status.name).apply()
        _uiState.update { it.copy(hunterStatus = status) }
        lastPosPublishMs = 0L
        refreshTeamNow()
    }

    fun clearOwnTrack() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveOwnTrack(emptyList())
        }
        _uiState.update { it.copy(ownTrack = emptyList(), ownTrackDistanceMeters = 0, statusMessage = "Ditt spor er tømt") }
    }

    fun setGloveMode(enabled: Boolean) {
        prefs.edit().putBoolean("glove_mode", enabled).apply()
        _uiState.update { it.copy(gloveMode = enabled) }
    }

    fun setScreenLocked(locked: Boolean) {
        _uiState.update { it.copy(screenLocked = locked) }
    }

    fun setShowScreenLockButton(show: Boolean) {
        prefs.edit().putBoolean("show_screen_lock_button", show).apply()
        _uiState.update {
            it.copy(
                showScreenLockButton = show,
                screenLocked = if (show) it.screenLocked else false,
            )
        }
    }

    fun addHarvestRecord(record: HarvestRecord) {
        val updated = listOf(record) + _uiState.value.harvestRecords
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveHarvestRecords(updated)
        }
        _uiState.update {
            it.copy(
                harvestRecords = updated,
                statusMessage = "Registrert fellingslogg: ${record.species} (${record.category})",
            )
        }
    }

    fun deleteHarvestRecord(id: String) {
        val updated = _uiState.value.harvestRecords.filterNot { it.id == id }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveHarvestRecords(updated)
        }
        _uiState.update { it.copy(harvestRecords = updated, statusMessage = "Fellingslogg slettet") }
    }

    fun updateTeamQuota(quota: TeamQuota) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTeamQuota(quota)
        }
        _uiState.update { it.copy(teamQuota = quota) }
    }

    fun getTerrainBoundsPair(): Pair<LatLon, LatLon> {
        val pts = _uiState.value.terrainPolygons.flatMap { it.outerRing }
        if (pts.isEmpty()) {
            val c = _uiState.value.terrainCenter
            return LatLon(c.lat - 0.01, c.lon - 0.01) to LatLon(c.lat + 0.01, c.lon + 0.01)
        }
        val minLat = pts.minOf { it.lat }
        val minLon = pts.minOf { it.lon }
        val maxLat = pts.maxOf { it.lat }
        val maxLon = pts.maxOf { it.lon }
        return LatLon(minLat, minLon) to LatLon(maxLat, maxLon)
    }

    fun toggleMeasureMode() {
        _uiState.update {
            val next = !it.isMeasuring
            it.copy(
                isMeasuring = next,
                measurePoints = if (next) it.measurePoints else emptyList(),
                measureLabel = if (next) it.measureLabel else null,
                elevationProfile = if (next) it.elevationProfile else null,
                isFetchingElevation = false,
            )
        }
    }

    fun addMeasurePoint(lat: Double, lon: Double) {
        val nextPts = _uiState.value.measurePoints + LatLon(lat, lon)
        _uiState.update { it.copy(measurePoints = nextPts, measureLabel = null) }
        refreshMeasureElevation(nextPts)
    }

    fun clearMeasurePoints() = _uiState.update {
        it.copy(measurePoints = emptyList(), measureLabel = null, elevationProfile = null, isFetchingElevation = false)
    }

    fun measureBetweenPoints(label: String, from: LatLon, to: LatLon) {
        val pts = listOf(from, to)
        _uiState.update {
            it.copy(
                isMeasuring = true,
                followGps = false,
                measurePoints = pts,
                measureLabel = label,
                elevationProfile = null,
            )
        }
        refreshMeasureElevation(pts)
    }

    private fun refreshMeasureElevation(pts: List<LatLon>) {
        if (pts.size < 2) {
            _uiState.update { it.copy(elevationProfile = null, isFetchingElevation = false) }
            return
        }
        _uiState.update { it.copy(isFetchingElevation = true) }
        viewModelScope.launch {
            api.fetchElevationProfile(pts)
                .onSuccess { prof ->
                    _uiState.update { it.copy(elevationProfile = prof, isFetchingElevation = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(isFetchingElevation = false) }
                }
        }
    }

    fun configureTeamSync(enabled: Boolean, teamCode: String, memberName: String) {
        val cleanCode = teamCode.trim()
        val cleanName = memberName.trim()
        prefs.edit()
            .putBoolean("team_enabled", enabled)
            .putString("team_code", cleanCode)
            .putString("member_name", cleanName)
            .apply()

        _uiState.update {
            it.copy(
                teamSyncEnabled = enabled,
                teamCode = cleanCode,
                memberName = cleanName,
                teamMembers = if (enabled) it.teamMembers else emptyList(),
            )
        }
        if (enabled && cleanCode.isNotBlank()) {
            refreshTeamNow()
        }
    }

    fun configureDogTraccar(enabled: Boolean, url: String, email: String, pass: String) {
        val cleanUrl = url.trim()
        val insecureWarning = if (enabled && cleanUrl.isNotBlank() && !TraccarDogApi.isSecureOrLocalUrl(cleanUrl)) {
            "Advarsel: Traccar-URL må bruke https:// for eksterne servere"
        } else {
            null
        }
        prefs.edit()
            .putBoolean("dog_enabled", enabled)
            .putString("dog_url", cleanUrl)
            .putString("dog_email", email.trim())
            .putString("dog_pass", pass)
            .apply()
        _uiState.update {
            it.copy(
                dogTraccarEnabled = enabled,
                dogTraccarUrl = cleanUrl,
                dogTraccarEmail = email.trim(),
                dogTraccarPassword = pass,
                dogs = if (enabled) it.dogs else emptyList(),
                statusMessage = insecureWarning ?: it.statusMessage,
            )
        }
    }

    fun syncPostsToCloud() {
        val s = _uiState.value
        if (s.teamCode.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Sett en lagkode under Jaktlag først") }
            return
        }
        viewModelScope.launch {
            teamSync.publishSharedPosts(s.teamCode, s.huntingPosts)
                .onSuccess { _uiState.update { it.copy(statusMessage = "Lastet opp ${s.huntingPosts.size} poster til laget") } }
                .onFailure { err -> _uiState.update { it.copy(statusMessage = "Kunne ikke synke poster: ${err.message}") } }
        }
    }

    fun fetchPostsFromCloud() {
        val s = _uiState.value
        if (s.teamCode.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Sett en lagkode under Jaktlag først") }
            return
        }
        viewModelScope.launch {
            teamSync.fetchSharedPosts(s.teamCode)
                .onSuccess { cloudPosts ->
                    if (cloudPosts.isEmpty()) {
                        _uiState.update { it.copy(statusMessage = "Ingen delte poster funnet for «${s.teamCode}»") }
                    } else {
                        val existingIds = _uiState.value.huntingPosts.map { it.id }.toSet()
                        val newOnes = cloudPosts.filterNot { it.id in existingIds }
                        val merged = newOnes + _uiState.value.huntingPosts
                        repository.savePosts(merged)
                        _uiState.update {
                            it.copy(
                                huntingPosts = merged,
                                crossfireAlert = computeCrossfireAlert(merged, it.teamMembers, it.memberName),
                                statusMessage = "Hentet ${newOnes.size} nye poster fra laget",
                            )
                        }
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(statusMessage = "Feil ved henting: ${err.message}") } }
        }
    }

    fun sendQuickAlert(kind: String) {
        val s = _uiState.value
        val lat = s.currentGpsLat ?: s.terrainCenter.lat
        val lon = s.currentGpsLon ?: s.terrainCenter.lon
        val prop = s.currentProperty?.shortLabel
            ?: (s.terrainStatus as? TerrainStatus.Inside)?.matrikkelnummer
            ?: ""
        val coords = String.format(Locale.US, "%.5f, %.5f", lat, lon)
        val msg = "$kind! ${if (prop.isNotBlank()) "Eiendom $prop • " else ""}Posisjon: $coords"

        addHuntingPost(
            name = kind,
            note = "Rask melding fra ${s.memberName.ifBlank { "jeger" }}",
            category = if (kind.contains("Skutt", ignoreCase = true)) PostCategory.VILT_SKUTT else PostCategory.SKUDDPLASS,
            lat = lat,
            lon = lon,
            propertyLabel = prop,
        )
        if (s.teamSyncEnabled && s.teamCode.isNotBlank()) {
            sendTeamChatMessage(msg, null)
        } else {
            _uiState.update { it.copy(statusMessage = msg) }
        }
    }

    fun addGpxTrack(track: GpxTrack) {
        if (track.points.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "GPX-filen inneholdt ingen spor") }
            return
        }
        _uiState.update {
            it.copy(
                gpxTracks = it.gpxTracks + track,
                statusMessage = "Importerte GPX-spor «${track.name}» (${track.points.size} punkt)",
            )
        }
    }

    fun sendTeamChatMessage(text: String, imageBase64: String? = null) {
        val trimmed = text.trim()
        val s = _uiState.value
        if ((trimmed.isBlank() && imageBase64.isNullOrBlank()) || s.teamCode.isBlank()) return
        val sender = s.memberName.ifBlank { "Jeger" }
        val displayText = trimmed.ifBlank { "Bilde" }
        viewModelScope.launch {
            teamSync.publishChatMessage(s.teamCode, sender, displayText, imageBase64)
                .onSuccess {
                    val localMsg = TeamChatMessage(sender, displayText, System.currentTimeMillis(), imageBase64)
                    _uiState.update {
                        it.copy(teamChatMessages = (it.teamChatMessages + localMsg).takeLast(30))
                    }
                }
                .onFailure {
                    val queued = OutboxMessage(
                        teamCode = s.teamCode,
                        sender = sender,
                        text = displayText,
                        imageBase64 = imageBase64,
                    )
                    val count = synchronized(outboxQueue) {
                        outboxQueue.add(queued)
                        outboxQueue.size
                    }
                    withContext(Dispatchers.IO) {
                        repository.saveOutbox(synchronized(outboxQueue) { outboxQueue.toList() })
                    }
                    _uiState.update {
                        it.copy(
                            pendingOutboxCount = count,
                            statusMessage = "Offline – melding lagt i utboks ($count)",
                        )
                    }
                }
        }
    }

    fun flushOutbox() {
        viewModelScope.launch {
            flushOutboxInternal()
        }
    }

    private suspend fun flushOutboxInternal() {
        val snapshot = synchronized(outboxQueue) { outboxQueue.toList() }
        if (snapshot.isEmpty()) return
        val sentIds = mutableSetOf<String>()
        val deliveredForCurrentTeam = mutableListOf<TeamChatMessage>()
        val currentTeam = _uiState.value.teamCode

        for (item in snapshot) {
            val res = teamSync.publishChatMessage(item.teamCode, item.sender, item.text, item.imageBase64)
            if (res.isSuccess) {
                sentIds.add(item.id)
                if (item.teamCode == currentTeam) {
                    deliveredForCurrentTeam.add(
                        TeamChatMessage(item.sender, item.text, item.createdAtMillis, item.imageBase64),
                    )
                }
            }
        }

        if (sentIds.isEmpty()) return
        val remaining = synchronized(outboxQueue) {
            outboxQueue.removeAll { it.id in sentIds }
            outboxQueue.toList()
        }
        withContext(Dispatchers.IO) {
            repository.saveOutbox(remaining)
        }
        _uiState.update { st ->
            st.copy(
                pendingOutboxCount = remaining.size,
                teamChatMessages = if (deliveredForCurrentTeam.isNotEmpty()) {
                    (st.teamChatMessages + deliveredForCurrentTeam).takeLast(30)
                } else {
                    st.teamChatMessages
                },
            )
        }
    }

    fun clearTeamChat() {
        val code = _uiState.value.teamCode
        if (code.isBlank()) return
        viewModelScope.launch {
            teamSync.publishClearChat(code)
                .onSuccess {
                    lastSeenChatMillis = System.currentTimeMillis()
                    _uiState.update {
                        it.copy(teamChatMessages = emptyList(), unreadChatCount = 0, statusMessage = "Chatten er tømt for laget")
                    }
                }
                .onFailure { err -> _uiState.update { it.copy(statusMessage = "Kunne ikke tømme chat: ${err.message}") } }
        }
    }

    private fun handleIncomingChats(chats: List<TeamChatMessage>) {
        if (chats.isEmpty()) return
        val maxTime = chats.maxOf { it.sentAtMillis }
        if (!initializedChatBaseline) {
            initializedChatBaseline = true
            lastSeenChatMillis = maxTime
            return
        }
        val ownName = _uiState.value.memberName.trim()
        val newMessages = chats.filter { msg ->
            msg.sentAtMillis > lastSeenChatMillis &&
                (ownName.isBlank() || !msg.sender.equals(ownName, ignoreCase = true))
        }
        if (maxTime > lastSeenChatMillis) lastSeenChatMillis = maxTime
        if (newMessages.isNotEmpty()) {
            _uiState.update { it.copy(unreadChatCount = it.unreadChatCount + newMessages.size) }
            if (_uiState.value.chatNotificationsEnabled) {
                showChatNotification(newMessages.last())
            }
        }
    }

    private fun showChatNotification(msg: TeamChatMessage) {
        val app = getApplication<Application>()
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "nasost_team_chat"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(NotificationChannel(channelId, "Jaktlag-meldinger", NotificationManager.IMPORTANCE_HIGH))
        }
        val launchIntent = app.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = launchIntent?.let {
            PendingIntent.getActivity(app, 1001, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(app, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(app)
        }
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("NåsØst – ${msg.sender}")
            .setContentText(msg.text)
            .setAutoCancel(true)
            .apply { if (pendingIntent != null) setContentIntent(pendingIntent) }
            .build()
        nm.notify(1002, notification)
    }

    fun updateGpsLocation(
        lat: Double,
        lon: Double,
        altitudeMeters: Int? = null,
        lookupProperty: Boolean = false,
    ) {
        val previousStatus = _uiState.value.terrainStatus
        val newStatus = terrain.evaluatePosition(lat, lon)

        if (_uiState.value.outOfBoundsAlertEnabled && newStatus is TerrainStatus.Outside) {
            val now = System.currentTimeMillis()
            if (previousStatus is TerrainStatus.Inside || now - lastOutOfBoundsVibrationMs > 30_000L) {
                lastOutOfBoundsVibrationMs = now
                triggerWarningVibration()
            }
        }

        val lastTrackPt = _uiState.value.ownTrack.lastOrNull()
        var addedDist = 0
        val shouldAppendTrack = lastTrackPt == null || run {
            val res = FloatArray(1)
            Location.distanceBetween(lastTrackPt.lat, lastTrackPt.lon, lat, lon, res)
            addedDist = res[0].toInt()
            res[0] >= 12f
        }

        val updatedTrack = if (shouldAppendTrack) {
            (_uiState.value.ownTrack + LatLon(lat, lon)).takeLast(1500)
        } else {
            _uiState.value.ownTrack
        }

        _uiState.update {
            it.copy(
                currentGpsLat = lat,
                currentGpsLon = lon,
                currentAltitudeMeters = altitudeMeters ?: it.currentAltitudeMeters,
                terrainStatus = newStatus,
                ownTrack = updatedTrack,
                ownTrackDistanceMeters = it.ownTrackDistanceMeters + if (shouldAppendTrack && lastTrackPt != null) addedDist else 0,
            )
        }
        if (shouldAppendTrack) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.saveOwnTrack(updatedTrack)
            }
        }
        if (lookupProperty && _uiState.value.showLiveData) {
            lookupCurrentGpsProperty(lat, lon)
            refreshWind(lat, lon)
        }
    }

    private fun triggerWarningVibration() {
        val app = getApplication<Application>()
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 280, 140, 280, 140, 400), -1))
    }

    fun lookupCurrentGpsProperty(lat: Double, lon: Double) {
        viewModelScope.launch {
            api.lookupPropertyAtPoint(lat, lon)
                .onSuccess { info ->
                    if (info != null) {
                        _uiState.update {
                            it.copy(
                                currentProperty = info,
                                lastKnownKommunenummer = info.kommunenummer.ifBlank { it.lastKnownKommunenummer },
                            )
                        }
                    }
                }
        }
    }

    fun lookupPropertyAtTap(lat: Double, lon: Double) {
        _uiState.update { it.copy(isLookingUpProperty = true) }
        viewModelScope.launch {
            api.lookupPropertyAtPoint(lat, lon)
                .onSuccess { info ->
                    _uiState.update {
                        it.copy(
                            isLookingUpProperty = false,
                            selectedProperty = info,
                            lastKnownKommunenummer = info?.kommunenummer?.ifBlank { it.lastKnownKommunenummer }
                                ?: it.lastKnownKommunenummer,
                            statusMessage = if (info == null) "Fant ingen eiendom på dette punktet" else null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLookingUpProperty = false, statusMessage = "Kunne ikke hente eiendom: ${err.message}")
                    }
                }
        }
    }

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList()) }
            return
        }
        _uiState.update { it.copy(isSearching = true) }
        viewModelScope.launch {
            val fullMatch = Regex("""^(\d{4})\s+(\d+)/(\d+)$""").matchEntire(trimmed)
            val shortMatch = Regex("""^(\d+)/(\d+)$""").matchEntire(trimmed)
            val result = when {
                fullMatch != null -> api.searchByGnrBnr(
                    fullMatch.groupValues[1],
                    fullMatch.groupValues[2].toInt(),
                    fullMatch.groupValues[3].toInt(),
                )
                shortMatch != null -> {
                    val knr = _uiState.value.lastKnownKommunenummer
                    if (knr.isBlank()) {
                        Result.failure(IllegalStateException("Skriv inn 4-sifret kommunenummer først, f.eks. 4016 $trimmed"))
                    } else {
                        api.searchByGnrBnr(knr, shortMatch.groupValues[1].toInt(), shortMatch.groupValues[2].toInt())
                    }
                }
                else -> api.searchPlacesAndAddresses(trimmed)
            }
            result
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            searchResults = list,
                            statusMessage = if (list.isEmpty()) "Ingen treff for «$trimmed»" else null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSearching = false, searchResults = emptyList(), statusMessage = err.message ?: "Søk feilet") }
                }
        }
    }

    fun selectSearchResult(result: SearchResult) {
        _uiState.update {
            it.copy(
                selectedProperty = result.propertyInfo ?: it.selectedProperty,
                followGps = false,
                searchResults = emptyList(),
            )
        }
    }

    fun addHuntingPost(
        name: String,
        note: String,
        category: PostCategory,
        lat: Double,
        lon: Double,
        propertyLabel: String,
        flightBearingDeg: Float? = null,
        safeSectorCenterDeg: Float? = null,
        safetyRadiusMeters: Int = 150,
        imageBase64: String? = null,
    ) {
        val post = HuntingPost(
            name = name.trim().ifBlank { category.label },
            note = note.trim(),
            category = category,
            lat = lat,
            lon = lon,
            propertyLabel = propertyLabel,
            flightBearingDeg = flightBearingDeg,
            safeSectorCenterDeg = safeSectorCenterDeg,
            safetyRadiusMeters = safetyRadiusMeters,
            imageBase64 = imageBase64,
        )
        val updated = listOf(post) + _uiState.value.huntingPosts
        repository.savePosts(updated)
        _uiState.update {
            it.copy(
                huntingPosts = updated,
                crossfireAlert = computeCrossfireAlert(updated, it.teamMembers, it.memberName),
                statusMessage = "Lagret «${post.name}»",
            )
        }
    }

    fun deleteHuntingPost(id: String) {
        val updated = _uiState.value.huntingPosts.filterNot { it.id == id }
        repository.savePosts(updated)
        _uiState.update {
            it.copy(
                huntingPosts = updated,
                crossfireAlert = computeCrossfireAlert(updated, it.teamMembers, it.memberName),
                statusMessage = "Punkt slettet",
            )
        }
    }

    fun clearAlertPosts() {
        val current = _uiState.value.huntingPosts
        val updated = current.filterNot { isAlertPost(it) }
        val removed = current.size - updated.size
        repository.savePosts(updated)
        _uiState.update {
            it.copy(
                huntingPosts = updated,
                crossfireAlert = computeCrossfireAlert(updated, it.teamMembers, it.memberName),
                statusMessage = if (removed > 0) "Fjernet $removed SOS/varsel-punkt" else "Ingen SOS/varsel-punkt å fjerne",
            )
        }
    }

    companion object {
        fun isAlertPost(post: HuntingPost): Boolean =
            post.name.contains("SKUTT / HJELP", ignoreCase = true) ||
                post.name.contains("ETTERSØK", ignoreCase = true) ||
                post.name.contains("SOS", ignoreCase = true)
    }

    fun exportPostsFile(): File = repository.exportPostsToCacheFile(_uiState.value.huntingPosts)

    fun importPostsFromJson(rawJson: String) {
        repository.parseImportedPosts(rawJson)
            .onSuccess { imported ->
                val existingIds = _uiState.value.huntingPosts.map { it.id }.toSet()
                val newItems = imported.filterNot { it.id in existingIds }
                val merged = newItems + _uiState.value.huntingPosts
                repository.savePosts(merged)
                _uiState.update {
                    it.copy(
                        huntingPosts = merged,
                        crossfireAlert = computeCrossfireAlert(merged, it.teamMembers, it.memberName),
                        statusMessage = "Importerte ${newItems.size} nye poster",
                    )
                }
            }
            .onFailure {
                _uiState.update { it.copy(statusMessage = "Kunne ikke lese postfilen (ugyldig format)") }
            }
    }

    private fun computeCrossfireAlert(
        posts: List<HuntingPost>,
        members: List<TeamMemberLocation>,
        ownName: String,
    ): String? {
        if (posts.isEmpty() || members.isEmpty()) return null
        val res = FloatArray(2)
        for (member in members) {
            if (ownName.isNotBlank() && member.name.equals(ownName, ignoreCase = true)) continue
            for (post in posts) {
                if (post.category != PostCategory.POST && post.safeSectorCenterDeg == null) continue
                Location.distanceBetween(post.lat, post.lon, member.lat, member.lon, res)
                val dist = res[0]
                val bearingDeg = (res[1] + 360f) % 360f
                if (dist <= post.safetyRadiusMeters) {
                    return "Kryssildfare: ${member.name} er ${dist.toInt()} m fra «${post.name}»"
                }
                val center = post.safeSectorCenterDeg
                if (center != null && dist <= 500f) {
                    val diff = abs(((bearingDeg - center + 540f) % 360f) - 180f)
                    if (diff <= post.safeSectorWidthDeg / 2f) {
                        return "Kryssildfare: ${member.name} er i skuddsektoren til «${post.name}» (${dist.toInt()} m)"
                    }
                }
            }
        }
        return null
    }

    private fun computeWindShiftWarning(wind: WindInfo): String? {
        val baseDir = wind.fromDirectionDeg
        val next3h = wind.hourly.drop(1).take(3)
        for (forecast in next3h) {
            val diff = abs(((forecast.windFromDeg - baseDir + 540.0) % 360.0) - 180.0)
            if (diff > 45.0) {
                return "Vindskiftvarsel: Vinden dreier ${diff.toInt()}° de neste 3 timene"
            }
        }
        return null
    }

    private fun computeLegalShootingWindow(sun: SunInfo): String? {
        if (sun.sunriseTime.isBlank() || sun.sunsetTime.isBlank() ||
            sun.sunriseTime == "--:--" || sun.sunsetTime == "--:--"
        ) {
            return null
        }
        return "${sun.sunriseTime} – ${sun.sunsetTime}"
    }

    private fun computeTrackDistanceMeters(track: List<LatLon>): Int {
        if (track.size < 2) return 0
        var total = 0
        val res = FloatArray(1)
        for (i in 1 until track.size) {
            val a = track[i - 1]
            val b = track[i]
            Location.distanceBetween(a.lat, a.lon, b.lat, b.lon, res)
            total += res[0].toInt()
        }
        return total
    }
}
