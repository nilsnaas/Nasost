package no.nils.nasost.ui

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.nils.nasost.data.HuntingPost
import no.nils.nasost.data.HuntingRepository
import no.nils.nasost.data.HuntingTerrain
import no.nils.nasost.data.KartverketApi
import no.nils.nasost.data.LatLon
import no.nils.nasost.data.LidarTrail
import no.nils.nasost.data.LidarTrailsLoader
import no.nils.nasost.data.PostCategory
import no.nils.nasost.data.PropertyInfo
import no.nils.nasost.data.SearchResult
import no.nils.nasost.data.TeamChatMessage
import no.nils.nasost.data.TeamLocationSync
import no.nils.nasost.data.TeamMemberLocation
import no.nils.nasost.data.TerrainPolygon
import no.nils.nasost.data.TerrainStatus
import no.nils.nasost.data.WeatherApi
import no.nils.nasost.data.WindInfo
import no.nils.nasost.map.KartverketBaseLayer
import java.io.File

data class NasOstUiState(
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
    val ownTrack: List<LatLon> = emptyList(),
    val showNilsTerrain: Boolean = true,
    val showGunnarTerrain: Boolean = true,
    val showLiveData: Boolean = true,
    val showTerrainStatusBanner: Boolean = true,
    val outOfBoundsAlertEnabled: Boolean = true,
    val chatNotificationsEnabled: Boolean = true,
    val unreadChatCount: Int = 0,
    val batterySaverOnPost: Boolean = false,
    val twilightMode: Boolean = false,
    val terrainPolygons: List<TerrainPolygon> = emptyList(),
    val lidarTrails: List<LidarTrail> = emptyList(),
    val terrainCenter: LatLon = LatLon(59.150, 9.040),
    val terrainStatus: TerrainStatus = TerrainStatus.Unknown,
    val followGps: Boolean = true,
    val currentGpsLat: Double? = null,
    val currentGpsLon: Double? = null,
    val currentProperty: PropertyInfo? = null,
    val selectedProperty: PropertyInfo? = null,
    val isLookingUpProperty: Boolean = false,
    val statusMessage: String? = null,
    val searchResults: List<SearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val huntingPosts: List<HuntingPost> = emptyList(),
    val lastKnownKommunenummer: String = "4016",
    // Measure tool
    val isMeasuring: Boolean = false,
    val measurePoints: List<LatLon> = emptyList(),
    // Weather / Wind
    val windInfo: WindInfo? = null,
    // Team location sharing
    val teamSyncEnabled: Boolean = false,
    val teamCode: String = "nasost-jakt",
    val memberName: String = "",
    val teamMembers: List<TeamMemberLocation> = emptyList(),
    val teamChatMessages: List<TeamChatMessage> = emptyList(),
)

class NasOstViewModel(application: Application) : AndroidViewModel(application) {
    private val api = KartverketApi()
    private val weatherApi = WeatherApi()
    private val teamSync = TeamLocationSync()
    private val repository = HuntingRepository(application)
    private val terrain = HuntingTerrain.loadFromAssets(application)
    private val lidarTrails = LidarTrailsLoader.loadFromAssets(application)
    private val prefs = application.getSharedPreferences("nasost_prefs", Context.MODE_PRIVATE)

    private var lastOutOfBoundsVibrationMs = 0L
    private var lastSeenChatMillis = System.currentTimeMillis()
    private var initializedChatBaseline = false
    private var lastPosPublishMs = 0L
    private var lastPublishedLat: Double? = null
    private var lastPublishedLon: Double? = null

    private val _uiState = MutableStateFlow(
        NasOstUiState(
            huntingPosts = repository.loadPosts(),
            terrainPolygons = terrain.polygons,
            lidarTrails = lidarTrails,
            terrainCenter = terrain.center,
            teamSyncEnabled = prefs.getBoolean("team_enabled", false),
            teamCode = prefs.getString("team_code", "nasost-jakt") ?: "nasost-jakt",
            memberName = prefs.getString("member_name", "") ?: "",
        ),
    )
    val uiState: StateFlow<NasOstUiState> = _uiState.asStateFlow()

    init {
        refreshWind(terrain.center.lat, terrain.center.lon)
        startTeamSyncLoop()
    }

    private fun startTeamSyncLoop() {
        viewModelScope.launch {
            while (true) {
                val s = _uiState.value
                if (s.showLiveData && s.teamSyncEnabled && s.teamCode.isNotBlank()) {
                    val lat = s.currentGpsLat
                    val lon = s.currentGpsLon
                    if (lat != null && lon != null && s.memberName.isNotBlank() && shouldPublishPosition(lat, lon)) {
                        teamSync.publishLocation(s.teamCode, s.memberName, lat, lon)
                        markPositionPublished(lat, lon)
                    }
                    teamSync.fetchTeamUpdates(s.teamCode, s.memberName)
                        .onSuccess { (members, chats) ->
                            handleIncomingChats(chats)
                            _uiState.update {
                                it.copy(teamMembers = members, teamChatMessages = chats)
                            }
                        }
                }
                delay(25_000L)
            }
        }
    }

    fun refreshWind(lat: Double, lon: Double) {
        viewModelScope.launch {
            weatherApi.fetchWind(lat, lon)
                .onSuccess { wind ->
                    _uiState.update { it.copy(windInfo = wind) }
                }
        }
    }

    fun setBaseLayer(layer: KartverketBaseLayer) {
        _uiState.update { it.copy(baseLayer = layer) }
    }

    fun setShowBoundaries(show: Boolean) {
        _uiState.update { it.copy(showBoundaries = show) }
    }

    fun setShowPropertyIds(show: Boolean) {
        _uiState.update { it.copy(showPropertyIds = show) }
    }

    fun setShowBoundaryPoints(show: Boolean) {
        _uiState.update { it.copy(showBoundaryPoints = show) }
    }

    fun setShowPlaceNamesOnFlyfoto(show: Boolean) {
        _uiState.update { it.copy(showPlaceNamesOnFlyfoto = show) }
    }

    fun setShowContoursOnFlyfoto(show: Boolean) {
        _uiState.update { it.copy(showContoursOnFlyfoto = show) }
    }

    fun setShowForestRoads(show: Boolean) {
        _uiState.update { it.copy(showForestRoads = show) }
    }

    fun setShowLidarTrails(show: Boolean) {
        _uiState.update { it.copy(showLidarTrails = show) }
    }

    fun setShowScentCone(show: Boolean) {
        _uiState.update { it.copy(showScentCone = show) }
    }

    fun setShowDistanceRings(show: Boolean) {
        _uiState.update { it.copy(showDistanceRings = show) }
    }

    fun setShowOwnTrack(show: Boolean) {
        _uiState.update { it.copy(showOwnTrack = show) }
    }

    fun clearOwnTrack() {
        _uiState.update {
            it.copy(
                ownTrack = emptyList(),
                statusMessage = "Ditt spor er tømt",
            )
        }
    }

    fun setShowPostLabels(show: Boolean) {
        _uiState.update { it.copy(showPostLabels = show) }
    }

    fun setShowNilsTerrain(show: Boolean) {
        _uiState.update { it.copy(showNilsTerrain = show) }
    }

    fun setShowGunnarTerrain(show: Boolean) {
        _uiState.update { it.copy(showGunnarTerrain = show) }
    }

    fun setShowLiveData(show: Boolean) {
        _uiState.update { it.copy(showLiveData = show) }
    }

    fun setShowTerrainStatusBanner(show: Boolean) {
        _uiState.update { it.copy(showTerrainStatusBanner = show) }
    }

    fun setOutOfBoundsAlertEnabled(enabled: Boolean) {
        _uiState.update { it.copy(outOfBoundsAlertEnabled = enabled) }
    }

    fun setChatNotificationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(chatNotificationsEnabled = enabled) }
    }

    fun markChatsRead() {
        _uiState.update { it.copy(unreadChatCount = 0) }
    }

    fun setBatterySaverOnPost(enabled: Boolean) {
        _uiState.update {
            it.copy(
                batterySaverOnPost = enabled,
                statusMessage = if (enabled) {
                    "Batterisparing på post aktivert (sjeldnere GPS)"
                } else {
                    "Normal GPS-sporing aktivert"
                },
            )
        }
    }

    fun setTwilightMode(enabled: Boolean) {
        _uiState.update { it.copy(twilightMode = enabled) }
    }

    fun setFollowGps(follow: Boolean) {
        _uiState.update { it.copy(followGps = follow) }
    }

    fun toggleMeasureMode() {
        _uiState.update {
            val next = !it.isMeasuring
            it.copy(
                isMeasuring = next,
                measurePoints = if (next) it.measurePoints else emptyList(),
            )
        }
    }

    fun addMeasurePoint(lat: Double, lon: Double) {
        _uiState.update { it.copy(measurePoints = it.measurePoints + LatLon(lat, lon)) }
    }

    fun clearMeasurePoints() {
        _uiState.update { it.copy(measurePoints = emptyList()) }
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

    private fun shouldPublishPosition(lat: Double, lon: Double): Boolean {
        val now = System.currentTimeMillis()
        val elapsed = now - lastPosPublishMs
        if (elapsed >= 180_000L) return true
        if (elapsed < 60_000L) return false
        val pLat = lastPublishedLat ?: return true
        val pLon = lastPublishedLon ?: return true
        val res = FloatArray(1)
        android.location.Location.distanceBetween(pLat, pLon, lat, lon, res)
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
                teamSync.publishLocation(s.teamCode, s.memberName, lat, lon)
            }
            teamSync.fetchTeamUpdates(s.teamCode, s.memberName)
                .onSuccess { (members, chats) ->
                    handleIncomingChats(chats)
                    _uiState.update {
                        it.copy(teamMembers = members, teamChatMessages = chats)
                    }
                }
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
                .onFailure { err ->
                    _uiState.update { it.copy(statusMessage = "Kunne ikke sende melding: ${err.message}") }
                }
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
                        it.copy(
                            teamChatMessages = emptyList(),
                            unreadChatCount = 0,
                            statusMessage = "Chatten er tømt for laget",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(statusMessage = "Kunne ikke tømme chat: ${err.message}") }
                }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun clearSelectedProperty() {
        _uiState.update { it.copy(selectedProperty = null) }
    }

    fun updateGpsLocation(lat: Double, lon: Double, lookupProperty: Boolean = false) {
        val previousStatus = _uiState.value.terrainStatus
        val newStatus = terrain.evaluatePosition(lat, lon)

        if (_uiState.value.outOfBoundsAlertEnabled && newStatus is TerrainStatus.Outside) {
            val now = System.currentTimeMillis()
            val crossedBoundary = previousStatus is TerrainStatus.Inside
            val repeatElapsed = now - lastOutOfBoundsVibrationMs > 30_000L
            if (crossedBoundary || repeatElapsed) {
                lastOutOfBoundsVibrationMs = now
                triggerWarningVibration()
            }
        }

        val lastTrackPt = _uiState.value.ownTrack.lastOrNull()
        val shouldAppendTrack = lastTrackPt == null || run {
            val res = FloatArray(1)
            android.location.Location.distanceBetween(lastTrackPt.lat, lastTrackPt.lon, lat, lon, res)
            res[0] >= 12f
        }

        _uiState.update {
            it.copy(
                currentGpsLat = lat,
                currentGpsLon = lon,
                terrainStatus = newStatus,
                ownTrack = if (shouldAppendTrack) (it.ownTrack + LatLon(lat, lon)).takeLast(1500) else it.ownTrack,
            )
        }
        if (lookupProperty && _uiState.value.showLiveData) {
            lookupCurrentGpsProperty(lat, lon)
            refreshWind(lat, lon)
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
        if (maxTime > lastSeenChatMillis) {
            lastSeenChatMillis = maxTime
        }
        if (newMessages.isNotEmpty()) {
            _uiState.update { it.copy(unreadChatCount = it.unreadChatCount + newMessages.size) }
            if (_uiState.value.chatNotificationsEnabled) {
                val latest = newMessages.last()
                showChatNotification(latest)
            }
        }
    }

    private fun showChatNotification(msg: TeamChatMessage) {
        val app = getApplication<Application>()
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "nasost_team_chat"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Jaktlag-meldinger",
                NotificationManager.IMPORTANCE_HIGH,
            )
            nm.createNotificationChannel(channel)
        }
        val launchIntent = app.packageManager.getLaunchIntentForPackage(app.packageName)
            ?.apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP }
        val pendingIntent = launchIntent?.let {
            PendingIntent.getActivity(
                app,
                1001,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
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

    private fun triggerWarningVibration() {
        val app = getApplication<Application>()
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        val pattern = longArrayOf(0, 280, 140, 280, 140, 400)
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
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
                        it.copy(
                            isLookingUpProperty = false,
                            statusMessage = "Kunne ikke hente eiendom (sjekk dekning): ${err.message}",
                        )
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
            val fullPattern = Regex("""^(\d{4})\s+(\d+)/(\d+)$""")
            val shortPattern = Regex("""^(\d+)/(\d+)$""")

            val fullMatch = fullPattern.matchEntire(trimmed)
            val shortMatch = shortPattern.matchEntire(trimmed)

            val result = when {
                fullMatch != null -> {
                    val knr = fullMatch.groupValues[1]
                    val gnr = fullMatch.groupValues[2].toInt()
                    val bnr = fullMatch.groupValues[3].toInt()
                    api.searchByGnrBnr(knr, gnr, bnr)
                }
                shortMatch != null -> {
                    val knr = _uiState.value.lastKnownKommunenummer
                    if (knr.isBlank()) {
                        Result.failure(
                            IllegalStateException("Skriv inn 4-sifret kommunenummer først, f.eks. 4016 $trimmed"),
                        )
                    } else {
                        val gnr = shortMatch.groupValues[1].toInt()
                        val bnr = shortMatch.groupValues[2].toInt()
                        api.searchByGnrBnr(knr, gnr, bnr)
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
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            searchResults = emptyList(),
                            statusMessage = err.message ?: "Søk feilet",
                        )
                    }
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
        )
        val updated = listOf(post) + _uiState.value.huntingPosts
        repository.savePosts(updated)
        _uiState.update {
            it.copy(
                huntingPosts = updated,
                statusMessage = "Lagret «${post.name}»",
            )
        }
    }

    fun deleteHuntingPost(id: String) {
        val updated = _uiState.value.huntingPosts.filterNot { it.id == id }
        repository.savePosts(updated)
        _uiState.update { it.copy(huntingPosts = updated) }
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
                        statusMessage = "Importerte ${newItems.size} nye poster",
                    )
                }
            }
            .onFailure {
                _uiState.update { it.copy(statusMessage = "Kunne ikke lese postfilen (ugyldig format)") }
            }
    }
}
