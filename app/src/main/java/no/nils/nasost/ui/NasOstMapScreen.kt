package no.nils.nasost.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.Base64
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.withTimeoutOrNull
import no.nils.nasost.data.CustomPlaceName
import no.nils.nasost.data.ElevationProfile
import no.nils.nasost.data.GpxParser
import no.nils.nasost.data.HarvestRecord
import no.nils.nasost.data.HunterStatus
import no.nils.nasost.data.HuntingPost
import no.nils.nasost.data.LatLon
import no.nils.nasost.data.PostCategory
import no.nils.nasost.data.PropertyInfo
import no.nils.nasost.data.SunInfo
import no.nils.nasost.data.TeamQuota
import no.nils.nasost.data.TerrainStatus
import no.nils.nasost.data.WindInfo
import no.nils.nasost.map.KartverketBaseLayer
import no.nils.nasost.map.KartverketTileSources
import no.nils.nasost.map.MarkerIconFactory
import no.nils.nasost.service.TrackingForegroundService
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.cachemanager.CacheManager
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.ScaleBarOverlay
import org.osmdroid.views.overlay.TilesOverlay
import org.osmdroid.views.overlay.compass.CompassOverlay
import org.osmdroid.views.overlay.compass.IOrientationConsumer
import org.osmdroid.views.overlay.compass.IOrientationProvider
import org.osmdroid.views.overlay.compass.InternalCompassOrientationProvider
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasOstMapScreen(viewModel: NasOstViewModel) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    val importPostsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { text ->
                viewModel.importPostsFromJson(text)
            }
        }
    }

    val importGpxLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    GpxParser.parseTrack(stream)
                }
            }.getOrNull()?.let { track ->
                viewModel.addGpxTrack(track)
            }
        }
    }

    val importPlacesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { text ->
                viewModel.importPlacesFromText(text)
            }
        }
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = "NasOst-Android/1.0"
        }
        val permsToRequest = buildList {
            if (!hasLocationPermission) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (permsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permsToRequest.toTypedArray())
        }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Track GPS location updates (respects batterySaverOnPost)
    DisposableEffect(hasLocationPermission, state.batterySaverOnPost) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var lastLookupTime = 0L
        val minTimeMs = if (state.batterySaverOnPost) 25_000L else 4_000L
        val minDistM = if (state.batterySaverOnPost) 25f else 10f

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val now = System.currentTimeMillis()
                val shouldLookup = now - lastLookupTime > 15_000L
                if (shouldLookup) lastLookupTime = now
                viewModel.updateGpsLocation(
                    lat = location.latitude,
                    lon = location.longitude,
                    altitudeMeters = if (location.hasAltitude()) location.altitude.toInt() else null,
                    lookupProperty = shouldLookup,
                )
            }
        }
        if (hasLocationPermission) {
            runCatching {
                val bestLast = listOfNotNull(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        runCatching { lm.getLastKnownLocation(LocationManager.FUSED_PROVIDER) }.getOrNull()
                    } else null,
                    lm.getLastKnownLocation(LocationManager.GPS_PROVIDER),
                    lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER),
                ).maxByOrNull { it.time }
                bestLast?.let { loc ->
                    viewModel.updateGpsLocation(
                        lat = loc.latitude,
                        lon = loc.longitude,
                        altitudeMeters = if (loc.hasAltitude()) loc.altitude.toInt() else null,
                        lookupProperty = true,
                    )
                }
            }
            val bestProvider = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    lm.allProviders.contains(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
                else -> LocationManager.GPS_PROVIDER
            }
            runCatching {
                lm.requestLocationUpdates(bestProvider, minTimeMs, minDistM, listener)
            }
        }
        onDispose {
            runCatching { lm.removeUpdates(listener) }
        }
    }

    LaunchedEffect(hasLocationPermission, state.followGps, state.teamSyncEnabled) {
        val intent = Intent(context, TrackingForegroundService::class.java)
        if (hasLocationPermission && (state.followGps || state.teamSyncEnabled)) {
            runCatching { ContextCompat.startForegroundService(context, intent) }
        } else {
            runCatching { context.stopService(intent) }
        }
    }

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var myLocationOverlayRef by remember { mutableStateOf<MyLocationNewOverlay?>(null) }
    var wmsOverlayRef by remember { mutableStateOf<TilesOverlay?>(null) }
    var stedsnavnOverlayRef by remember { mutableStateOf<TilesOverlay?>(null) }
    var contoursOverlayRef by remember { mutableStateOf<TilesOverlay?>(null) }
    var forestRoadsOverlayRef by remember { mutableStateOf<TilesOverlay?>(null) }
    var terrainPolygonsRef by remember { mutableStateOf<List<Polygon>>(emptyList()) }
    var lidarTrailsRef by remember { mutableStateOf<List<Polyline>>(emptyList()) }
    var selectedPolygonRef by remember { mutableStateOf<Polygon?>(null) }
    var postOverlaysRef by remember { mutableStateOf<List<Overlay>>(emptyList()) }
    var teamMarkersRef by remember { mutableStateOf<List<Marker>>(emptyList()) }
    var measureOverlaysRef by remember { mutableStateOf<List<Overlay>>(emptyList()) }
    var scentAndRingsRef by remember { mutableStateOf<List<Overlay>>(emptyList()) }
    var ownTrackRef by remember { mutableStateOf<Polyline?>(null) }
    var gpxTracksRef by remember { mutableStateOf<List<Polyline>>(emptyList()) }
    var dogOverlaysRef by remember { mutableStateOf<List<Overlay>>(emptyList()) }
    var placeMarkersRef by remember { mutableStateOf<List<Marker>>(emptyList()) }

    var showLayersSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showPostsSheet by remember { mutableStateOf(false) }
    var showTeamSheet by remember { mutableStateOf(false) }
    var showWeatherSheet by remember { mutableStateOf(false) }
    var showQuickActionSheet by remember { mutableStateOf(false) }
    var show3dDialog by remember { mutableStateOf(false) }
    var showPlaceMeasureDialog by remember { mutableStateOf(false) }
    var selectedPostForAction by remember { mutableStateOf<HuntingPost?>(null) }
    var selectedPlaceForAction by remember { mutableStateOf<CustomPlaceName?>(null) }
    var pendingNewPlacePoint by remember { mutableStateOf<GeoPoint?>(null) }
    var pendingPostLocation by remember { mutableStateOf<Pair<GeoPoint, String>?>(null) }
    var wildlifeObsDraft by remember { mutableStateOf<WildlifeObsDraft?>(null) }
    var isMovingObsPoint by remember { mutableStateOf(false) }
    var showOfflineDialog by remember { mutableStateOf(false) }
    var showQuotaSheet by remember { mutableStateOf(false) }
    var showShotHelpConfirmDialog by remember { mutableStateOf(false) }
    var compassHeadingDeg by remember { mutableFloatStateOf(0f) }
    var mapZoomLevel by remember { mutableStateOf(14.0) }
    var mapCenterLat by remember { mutableStateOf(state.terrainCenter.lat) }

    // Update base tile source when layer changes
    LaunchedEffect(state.baseLayer, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        map.setTileSource(KartverketTileSources.createBaseTileSource(state.baseLayer))
        map.invalidate()
    }

    // Apply dark red/dim night-vision filter to MapView tiles in twilightMode
    LaunchedEffect(state.twilightMode, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        if (state.twilightMode) {
            val nightMatrix = ColorMatrix(
                floatArrayOf(
                    0.42f, 0.15f, 0.08f, 0f, -20f,
                    0.02f, 0.10f, 0.02f, 0f, -15f,
                    0.02f, 0.02f, 0.10f, 0f, -15f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            map.overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(nightMatrix))
        } else {
            map.overlayManager.tilesOverlay.setColorFilter(null)
        }
        map.invalidate()
    }

    // Update transparent Kartverket Matrikkel WMS overlay
    LaunchedEffect(
        state.showBoundaries,
        state.showPropertyIds,
        state.showBoundaryPoints,
        mapViewRef,
    ) {
        val map = mapViewRef ?: return@LaunchedEffect
        wmsOverlayRef?.let { map.overlays.remove(it) }
        wmsOverlayRef = null

        if (state.showBoundaries || state.showPropertyIds || state.showBoundaryPoints) {
            val wmsSource = KartverketTileSources.createMatrikkelWmsTileSource(
                showBoundaries = state.showBoundaries,
                showPropertyIds = state.showPropertyIds,
                showBoundaryPoints = state.showBoundaryPoints,
            )
            val tileProvider = MapTileProviderBasic(context, wmsSource)
            val overlay = TilesOverlay(tileProvider, context).apply {
                loadingBackgroundColor = AndroidColor.TRANSPARENT
                loadingLineColor = AndroidColor.TRANSPARENT
            }
            map.overlays.add(0, overlay)
            wmsOverlayRef = overlay
        }
        map.invalidate()
    }

    // Show Norwegian place names overlay on Flyfoto
    LaunchedEffect(state.baseLayer, state.showPlaceNamesOnFlyfoto, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        stedsnavnOverlayRef?.let { map.overlays.remove(it) }
        stedsnavnOverlayRef = null

        if (state.baseLayer == KartverketBaseLayer.FLYFOTO && state.showPlaceNamesOnFlyfoto) {
            val stedsnavnSource = KartverketTileSources.createStedsnavnWmsTileSource()
            val tileProvider = MapTileProviderBasic(context, stedsnavnSource)
            val overlay = TilesOverlay(tileProvider, context).apply {
                loadingBackgroundColor = AndroidColor.TRANSPARENT
                loadingLineColor = AndroidColor.TRANSPARENT
            }
            val insertIndex = if (wmsOverlayRef != null) 1 else 0
            map.overlays.add(insertIndex.coerceAtMost(map.overlays.size), overlay)
            stedsnavnOverlayRef = overlay
        }
        map.invalidate()
    }

    // Show contour lines (høydekoter) overlay on Flyfoto
    LaunchedEffect(state.baseLayer, state.showContoursOnFlyfoto, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        contoursOverlayRef?.let { map.overlays.remove(it) }
        contoursOverlayRef = null

        if (state.baseLayer == KartverketBaseLayer.FLYFOTO && state.showContoursOnFlyfoto) {
            val contourSource = KartverketTileSources.createHoydekurverWmsTileSource()
            val tileProvider = MapTileProviderBasic(context, contourSource)
            val overlay = TilesOverlay(tileProvider, context).apply {
                loadingBackgroundColor = AndroidColor.TRANSPARENT
                loadingLineColor = AndroidColor.TRANSPARENT
            }
            map.overlays.add(0, overlay)
            contoursOverlayRef = overlay
        }
        map.invalidate()
    }

    // Show forest roads and tractor trails (skogsbilveg, traktorveg_sti)
    LaunchedEffect(state.showForestRoads, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        forestRoadsOverlayRef?.let { map.overlays.remove(it) }
        forestRoadsOverlayRef = null

        if (state.showForestRoads) {
            val roadSource = KartverketTileSources.createForestRoadsWmsTileSource()
            val tileProvider = MapTileProviderBasic(context, roadSource)
            val overlay = TilesOverlay(tileProvider, context).apply {
                loadingBackgroundColor = AndroidColor.TRANSPARENT
                loadingLineColor = AndroidColor.TRANSPARENT
            }
            val insertIndex = if (wmsOverlayRef != null) 1 else 0
            map.overlays.add(insertIndex.coerceAtMost(map.overlays.size), overlay)
            forestRoadsOverlayRef = overlay
        }
        map.invalidate()
    }

    // Highlight NåsØst hunting terrain (Drangedal 4016: 7/5++ Nils and 7/6 Gunnar)
    LaunchedEffect(
        state.terrainPolygons,
        state.showNilsTerrain,
        state.showGunnarTerrain,
        mapViewRef,
    ) {
        val map = mapViewRef ?: return@LaunchedEffect
        terrainPolygonsRef.forEach { map.overlays.remove(it) }
        terrainPolygonsRef = emptyList()

        val activePolys = state.terrainPolygons.filter { poly ->
            val isGunnar = poly.matrikkelnummer == "7/6"
            if (isGunnar) state.showGunnarTerrain else state.showNilsTerrain
        }

        if (activePolys.isNotEmpty()) {
            val polys = activePolys.map { terrainPoly ->
                val isGunnar = terrainPoly.matrikkelnummer == "7/6"
                Polygon(map).apply {
                    points = terrainPoly.outerRing.map { it.toGeoPoint() }
                    if (terrainPoly.holes.isNotEmpty()) {
                        holes = terrainPoly.holes.map { hole -> hole.map { it.toGeoPoint() } }
                    }
                    val owner = if (isGunnar) "Gunnar" else "Nils"
                    title = "NåsØst ($owner • ${terrainPoly.matrikkelnummer})"
                    if (isGunnar) {
                        fillPaint.color = AndroidColor.argb(60, 20, 184, 166)
                        outlinePaint.color = AndroidColor.rgb(15, 118, 110)
                    } else {
                        fillPaint.color = AndroidColor.argb(60, 34, 197, 94)
                        outlinePaint.color = AndroidColor.rgb(21, 128, 61)
                    }
                    outlinePaint.strokeWidth = 6f
                }
            }
            val insertIndex = if (wmsOverlayRef != null) 1 else 0
            polys.forEachIndexed { idx, p ->
                map.overlays.add((insertIndex + idx).coerceAtMost(map.overlays.size), p)
            }
            terrainPolygonsRef = polys
        }
        map.invalidate()
    }

    // Render offline LiDAR-detected tractor trails (nasost_traktorveier_lidar.geojson)
    LaunchedEffect(state.lidarTrails, state.showLidarTrails, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        lidarTrailsRef.forEach { map.overlays.remove(it) }
        lidarTrailsRef = emptyList()

        if (state.showLidarTrails && state.lidarTrails.isNotEmpty()) {
            val lines = state.lidarTrails.map { trail ->
                val isHigh = trail.confidence.equals("høy", ignoreCase = true)
                Polyline(map).apply {
                    setPoints(trail.points.map { it.toGeoPoint() })
                    outlinePaint.color = if (isHigh) {
                        AndroidColor.rgb(250, 204, 21)
                    } else {
                        AndroidColor.argb(190, 245, 158, 11)
                    }
                    outlinePaint.strokeWidth = if (isHigh) 5.5f else 4f
                    title = "LiDAR-traktorvei (${trail.confidence}) • ${trail.lengthMeters.toInt()} m"
                    snippet = listOf(trail.signature, trail.teiger)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                }
            }
            lines.forEach { map.overlays.add(it) }
            lidarTrailsRef = lines
        }
        map.invalidate()
    }

    // Highlight selected property polygon
    LaunchedEffect(state.selectedProperty, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        selectedPolygonRef?.let { map.overlays.remove(it) }
        selectedPolygonRef = null

        val polyPoints = state.selectedProperty?.polygonPoints.orEmpty()
        if (polyPoints.isNotEmpty()) {
            val polygon = Polygon(map).apply {
                points = polyPoints.map { it.toGeoPoint() }
                fillPaint.color = AndroidColor.argb(45, 217, 119, 36)
                outlinePaint.color = AndroidColor.rgb(217, 119, 36)
                outlinePaint.strokeWidth = 6f
            }
            map.overlays.add(polygon)
            selectedPolygonRef = polygon
        }
        map.invalidate()
    }

    // Render hunting posts, safety circles, shooting sectors, and Skuddplass flight arrows
    LaunchedEffect(state.huntingPosts, state.showPostLabels, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        postOverlaysRef.forEach { map.overlays.remove(it) }
        val newOverlays = mutableListOf<Overlay>()

        for (post in state.huntingPosts) {
            val center = GeoPoint(post.lat, post.lon)

            // Safety zone 150m circle
            if (post.category == PostCategory.SIKKERHETSSONE) {
                val circle = Polygon(map).apply {
                    points = Polygon.pointsAsCircle(center, post.safetyRadiusMeters.toDouble())
                    fillPaint.color = AndroidColor.argb(55, 220, 38, 38)
                    outlinePaint.color = AndroidColor.rgb(185, 28, 28)
                    outlinePaint.strokeWidth = 4f
                    title = "Sikkerhetssone: ${post.name} (${post.safetyRadiusMeters} m)"
                }
                newOverlays.add(circle)
            }

            // Safe shooting sector wedge for hunting posts
            val sectorCenter = post.safeSectorCenterDeg
            if (post.category == PostCategory.POST && sectorCenter != null) {
                val wedgePoints = createSectorPoints(
                    center = center,
                    centerBearingDeg = sectorCenter,
                    widthDeg = post.safeSectorWidthDeg,
                    radiusMeters = 180.0,
                )
                val wedge = Polygon(map).apply {
                    points = wedgePoints
                    fillPaint.color = AndroidColor.argb(55, 22, 163, 74)
                    outlinePaint.color = AndroidColor.rgb(21, 128, 61)
                    outlinePaint.strokeWidth = 3f
                }
                newOverlays.add(wedge)
            }

            // Flight direction arrow for Skuddplass
            val flightBearing = post.flightBearingDeg
            if (post.category == PostCategory.SKUDDPLASS && flightBearing != null) {
                val tip = offsetPoint(center, flightBearing.toDouble(), 160.0)
                val leftWing = offsetPoint(tip, (flightBearing + 150.0) % 360.0, 28.0)
                val rightWing = offsetPoint(tip, (flightBearing + 210.0) % 360.0, 28.0)
                val arrow = Polyline(map).apply {
                    setPoints(listOf(center, tip, leftWing, tip, rightWing))
                    outlinePaint.color = AndroidColor.rgb(220, 38, 38)
                    outlinePaint.strokeWidth = 7f
                }
                newOverlays.add(arrow)
            }

            val marker = Marker(map).apply {
                position = center
                icon = MarkerIconFactory.createPostIcon(
                    context = context,
                    category = post.category,
                    label = if (state.showPostLabels) post.name else null,
                )
                title = "${post.category.label}: ${post.name}"
                snippet = listOf(post.propertyLabel, post.note)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                setOnMarkerClickListener { _, _ ->
                    selectedPostForAction = post
                    true
                }
            }
            newOverlays.add(marker)
        }

        newOverlays.forEach { map.overlays.add(it) }
        postOverlaysRef = newOverlays
        map.invalidate()
    }

    // Render live team member locations
    LaunchedEffect(state.teamMembers, state.showLiveData, state.showPostLabels, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        teamMarkersRef.forEach { map.overlays.remove(it) }
        teamMarkersRef = emptyList()
        if (state.showLiveData && state.teamMembers.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val markers = state.teamMembers.map { member ->
                val minsAgo = ((now - member.updatedAtMillis) / 60_000L).coerceAtLeast(0)
                Marker(map).apply {
                    position = GeoPoint(member.lat, member.lon)
                    icon = MarkerIconFactory.createTeamMemberIcon(
                        context = context,
                        name = member.name,
                        showLabel = state.showPostLabels,
                        status = member.status,
                    )
                    title = "Jeger: ${member.name} (${member.status})"
                    snippet = if (minsAgo == 0L) "Oppdatert nå" else "$minsAgo min siden"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                }
            }
            markers.forEach { map.overlays.add(it) }
            teamMarkersRef = markers
        }
        map.invalidate()
    }

    // Render distance measurement polyline & points
    LaunchedEffect(state.measurePoints, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        measureOverlaysRef.forEach { map.overlays.remove(it) }
        val overlays = mutableListOf<Overlay>()

        if (state.measurePoints.isNotEmpty()) {
            if (state.measurePoints.size >= 2) {
                val line = Polyline(map).apply {
                    setPoints(state.measurePoints.map { it.toGeoPoint() })
                    outlinePaint.color = AndroidColor.rgb(217, 119, 36)
                    outlinePaint.strokeWidth = 7f
                }
                overlays.add(line)
            }
            state.measurePoints.forEachIndexed { idx, pt ->
                val m = Marker(map).apply {
                    position = pt.toGeoPoint()
                    title = "Punkt ${idx + 1}"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                }
                overlays.add(m)
            }
        }
        overlays.forEach { map.overlays.add(it) }
        measureOverlaysRef = overlays
        map.invalidate()
    }

    // Render scent cone (vind/lukt) & distance rings (75m, 150m, 300m, 400m) around GPS position
    LaunchedEffect(
        state.currentGpsLat,
        state.currentGpsLon,
        state.windInfo,
        state.showScentCone,
        state.showLiveData,
        state.showDistanceRings,
        mapViewRef,
    ) {
        val map = mapViewRef ?: return@LaunchedEffect
        scentAndRingsRef.forEach { map.overlays.remove(it) }
        val newOverlays = mutableListOf<Overlay>()

        val lat = state.currentGpsLat
        val lon = state.currentGpsLon
        if (lat != null && lon != null) {
            val center = GeoPoint(lat, lon)

            if (state.showDistanceRings) {
                for (radiusM in listOf(75.0, 150.0, 300.0, 400.0)) {
                    val ringPts = Polygon.pointsAsCircle(center, radiusM)
                    val haloRing = Polygon(map).apply {
                        points = ringPts
                        fillPaint.color = AndroidColor.TRANSPARENT
                        outlinePaint.color = AndroidColor.argb(185, 16, 24, 18)
                        outlinePaint.strokeWidth = 6.5f
                    }
                    newOverlays.add(haloRing)
                    val ring = Polygon(map).apply {
                        points = ringPts
                        fillPaint.color = AndroidColor.TRANSPARENT
                        outlinePaint.color = AndroidColor.argb(225, 255, 255, 255)
                        outlinePaint.strokeWidth = 2.8f
                    }
                    newOverlays.add(ring)
                    if (radiusM in listOf(75.0, 150.0, 300.0)) {
                        val labelMarker = Marker(map).apply {
                            position = offsetPoint(center, 0.0, radiusM)
                            icon = MarkerIconFactory.createDistanceRingLabelIcon(context, "${radiusM.toInt()} m")
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        }
                        newOverlays.add(labelMarker)
                    }
                }
            }

            val wind = state.windInfo
            if (state.showLiveData && state.showScentCone && wind != null) {
                val conePts = createSectorPoints(
                    center = center,
                    centerBearingDeg = wind.blowingToDeg,
                    widthDeg = 38f,
                    radiusMeters = 350.0,
                )
                val cone = Polygon(map).apply {
                    points = conePts
                    fillPaint.color = AndroidColor.argb(75, 163, 230, 53)
                    outlinePaint.color = AndroidColor.argb(200, 101, 163, 13)
                    outlinePaint.strokeWidth = 3f
                    title = "Vitringskjegle (${wind.cardinalFrom}, ${String.format(Locale.US, "%.1f", wind.speedMs)} m/s)"
                }
                newOverlays.add(cone)
            }
        }

        newOverlays.forEach { map.overlays.add(it) }
        scentAndRingsRef = newOverlays
        map.invalidate()
    }

    // Render hunter's own breadcrumb track
    LaunchedEffect(state.ownTrack, state.showOwnTrack, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        ownTrackRef?.let { map.overlays.remove(it) }
        ownTrackRef = null
        if (state.showOwnTrack && state.ownTrack.size >= 2) {
            val line = Polyline(map).apply {
                setPoints(state.ownTrack.map { it.toGeoPoint() })
                outlinePaint.color = AndroidColor.rgb(14, 165, 233)
                outlinePaint.strokeWidth = 5.5f
            }
            map.overlays.add(line)
            ownTrackRef = line
        }
        map.invalidate()
    }

    // Render imported Garmin Astro GPX tracks
    LaunchedEffect(state.gpxTracks, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        gpxTracksRef.forEach { map.overlays.remove(it) }
        val lines = state.gpxTracks.map { trk ->
            Polyline(map).apply {
                setPoints(trk.points.map { it.toGeoPoint() })
                outlinePaint.color = AndroidColor.rgb(168, 85, 247)
                outlinePaint.strokeWidth = 6f
                title = trk.name
            }
        }
        lines.forEach { map.overlays.add(it) }
        gpxTracksRef = lines
        map.invalidate()
    }

    // Render Traccar 4G dog markers & all dog tracks
    LaunchedEffect(state.dogs, state.dogTracks, state.dogTrack, state.showLiveData, state.showPostLabels, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        dogOverlaysRef.forEach { map.overlays.remove(it) }
        val overlays = mutableListOf<Overlay>()
        if (state.showLiveData && state.dogTraccarEnabled) {
            val trackColors = listOf(
                AndroidColor.rgb(37, 99, 235),
                AndroidColor.rgb(6, 182, 212),
                AndroidColor.rgb(168, 85, 247),
                AndroidColor.rgb(245, 158, 11),
            )
            if (state.dogTracks.isNotEmpty()) {
                state.dogTracks.entries.forEachIndexed { idx, (dogName, pts) ->
                    if (pts.size >= 2) {
                        val trackLine = Polyline(map).apply {
                            setPoints(pts.map { it.toGeoPoint() })
                            outlinePaint.color = trackColors[idx % trackColors.size]
                            outlinePaint.strokeWidth = 5f
                            title = "Hundespor: $dogName"
                        }
                        overlays.add(trackLine)
                    }
                }
            } else if (state.dogTrack.size >= 2) {
                val trackLine = Polyline(map).apply {
                    setPoints(state.dogTrack.map { it.toGeoPoint() })
                    outlinePaint.color = trackColors.first()
                    outlinePaint.strokeWidth = 5f
                }
                overlays.add(trackLine)
            }
            state.dogs.forEach { dog ->
                val m = Marker(map).apply {
                    position = GeoPoint(dog.lat, dog.lon)
                    icon = MarkerIconFactory.createDogIcon(
                        context = context,
                        name = dog.name,
                        isInLos = dog.isInLos,
                        showLabel = state.showPostLabels,
                    )
                    val losText = if (dog.isInLos) "LOS / søk" else "Løper"
                    title = "Hund: ${dog.name} ($losText)"
                    snippet = String.format(Locale.US, "%.1f km/t", dog.speedKmh)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                }
                overlays.add(m)
            }
        }
        overlays.forEach { map.overlays.add(it) }
        dogOverlaysRef = overlays
        map.invalidate()
    }

    // Render editable detailed local place names (only when zoom >= 13.5)
    LaunchedEffect(state.customPlaceNames, state.showCustomPlaceNames, state.movingPlaceId, mapZoomLevel, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        placeMarkersRef.forEach { map.overlays.remove(it) }
        placeMarkersRef = emptyList()
        if (state.showCustomPlaceNames && mapZoomLevel >= 13.5 && state.customPlaceNames.isNotEmpty()) {
            val markers = state.customPlaceNames.map { place ->
                Marker(map).apply {
                    position = GeoPoint(place.lat, place.lon)
                    icon = MarkerIconFactory.createPlaceLabelIcon(
                        context = context,
                        name = place.name,
                        isHighlighted = state.movingPlaceId == place.id,
                    )
                    title = place.name
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    setOnMarkerClickListener { _, _ ->
                        selectedPlaceForAction = place
                        true
                    }
                }
            }
            markers.forEach { map.overlays.add(it) }
            placeMarkersRef = markers
        }
        map.invalidate()
    }

    val latestCompassRotation by rememberUpdatedState(state.compassRotationEnabled)
    val latestMovingPlaceId by rememberUpdatedState(state.movingPlaceId)
    val latestIsMovingObsPoint by rememberUpdatedState(isMovingObsPoint)

    // Compass heading & optional heading-up map rotation
    DisposableEffect(mapViewRef) {
        val provider = InternalCompassOrientationProvider(context).apply {
            startOrientationProvider(
                object : IOrientationConsumer {
                    override fun onOrientationChanged(orientation: Float, source: IOrientationProvider?) {
                        val normalized = ((orientation % 360f) + 360f) % 360f
                        compassHeadingDeg = normalized
                        val map = mapViewRef
                        if (map != null && latestCompassRotation) {
                            map.mapOrientation = -normalized
                            map.invalidate()
                        }
                    }
                },
            )
        }
        onDispose {
            provider.stopOrientationProvider()
        }
    }

    LaunchedEffect(state.compassRotationEnabled, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        if (state.compassRotationEnabled) {
            map.mapOrientation = -compassHeadingDeg
        } else {
            map.mapOrientation = 0f
        }
        map.invalidate()
    }

    // Toggle GPS follow mode
    LaunchedEffect(state.followGps, myLocationOverlayRef) {
        val overlay = myLocationOverlayRef ?: return@LaunchedEffect
        if (state.followGps) {
            overlay.enableFollowLocation()
        } else {
            overlay.disableFollowLocation()
        }
    }

    val isCockpit = state.hudLayout == HudLayout.COCKPIT_TELEMETRY
    val centerOnMyGps: () -> Unit = {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        } else {
            viewModel.setFollowGps(true)
            myLocationOverlayRef?.enableMyLocation()
            myLocationOverlayRef?.enableFollowLocation()
            val overlayLoc = myLocationOverlayRef?.myLocation
            val lat = state.currentGpsLat ?: overlayLoc?.latitude
            val lon = state.currentGpsLon ?: overlayLoc?.longitude
            if (lat != null && lon != null) {
                mapViewRef?.controller?.animateTo(GeoPoint(lat, lon), 15.5, 500L)
                viewModel.updateGpsLocation(lat, lon, lookupProperty = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(if (isCockpit) 0.54f else 1f)
                    .fillMaxWidth(),
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    minZoomLevel = 4.0
                    maxZoomLevel = 19.5
                    setTileSource(KartverketTileSources.createBaseTileSource(state.baseLayer))

                    controller.setZoom(14.0)
                    controller.setCenter(state.terrainCenter.toGeoPoint())

                    val eventsOverlay = MapEventsOverlay(
                        object : MapEventsReceiver {
                            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                                val movingId = latestMovingPlaceId
                                if (latestIsMovingObsPoint) {
                                    wildlifeObsDraft = wildlifeObsDraft?.copy(point = p)
                                    isMovingObsPoint = false
                                } else if (movingId != null) {
                                    viewModel.movePlaceTo(movingId, p.latitude, p.longitude)
                                } else if (state.isMeasuring) {
                                    viewModel.addMeasurePoint(p.latitude, p.longitude)
                                } else {
                                    viewModel.lookupPropertyAtTap(p.latitude, p.longitude)
                                }
                                return true
                            }

                            override fun longPressHelper(p: GeoPoint): Boolean {
                                val propLabel = state.selectedProperty?.shortLabel
                                    ?: state.currentProperty?.shortLabel
                                    ?: ""
                                pendingPostLocation = p to propLabel
                                return true
                            }
                        },
                    )
                    overlays.add(eventsOverlay)

                    addMapListener(
                        object : MapListener {
                            override fun onScroll(event: ScrollEvent?): Boolean {
                                mapCenterLat = mapCenter.latitude
                                return false
                            }

                            override fun onZoom(event: ZoomEvent?): Boolean {
                                mapZoomLevel = zoomLevelDouble
                                mapCenterLat = mapCenter.latitude
                                return false
                            }
                        },
                    )

                    val gpsProvider = GpsMyLocationProvider(ctx).apply {
                        locationUpdateMinTime = 2000L
                        locationUpdateMinDistance = 3f
                        addLocationSource(LocationManager.NETWORK_PROVIDER)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            addLocationSource(LocationManager.FUSED_PROVIDER)
                        }
                    }
                    val locationOverlay = MyLocationNewOverlay(gpsProvider, this).apply {
                        enableMyLocation()
                        if (state.followGps) enableFollowLocation()
                    }
                    overlays.add(locationOverlay)
                    myLocationOverlayRef = locationOverlay
                    mapViewRef = this
                }
            },
            onRelease = { map ->
                map.onDetach()
            },
        )

        val hudBgColor = Color(0xEB1A2D1F)
        val hudInnerBgColor = Color(0xFF233A29)
        val hudBorderColor = Color(0x2EFFFFFF)
        val hudGreenAccent = Color(0xFF4ADE80)
        val hudAmberAccent = Color(0xFFFBBF24)
        val hudOrangeFab = Color(0xFFF97316)

        // Top HUD & floating overlays (Fullscreen HUD vs Cockpit top map overlays)
        if (!isCockpit) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Card 1: Main Header
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = hudBgColor,
                border = BorderStroke(1.dp, hudBorderColor),
                shadowElevation = 10.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF102015)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "NØ",
                            color = hudGreenAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nåsøst",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Jaktkart",
                            color = Color(0xFFA7B8AC),
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }

                    IconButton(
                        onClick = { showSearchSheet = true },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Søk sted eller gnr/bnr",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    if (state.showLiveData) {
                        Spacer(modifier = Modifier.width(4.dp))
                        val wind = state.windInfo
                        if (wind != null) {
                            WindPill(wind = wind, onClick = { showWeatherSheet = true })
                        } else {
                            YrBadgeButton(onClick = { showWeatherSheet = true })
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    HudCompassDial(
                        headingDeg = compassHeadingDeg,
                        rotationEnabled = state.compassRotationEnabled,
                        onClick = { viewModel.setCompassRotationEnabled(!state.compassRotationEnabled) },
                    )
                }
            }

            if (state.isLookingUpProperty) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                    color = hudGreenAccent,
                    trackColor = hudBgColor,
                )
            }

            // Card 2: Terrain status + Distance to boundary + "Du står på: ..."
            val showStatusCard = state.showTerrainStatusBanner || (state.showLiveData && state.showCurrentPropertyLine)
            if (showStatusCard) {
                val isOutside = state.terrainStatus is TerrainStatus.Outside
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isOutside && state.showTerrainStatusBanner) Color(0xF0881313) else hudBgColor,
                    border = BorderStroke(
                        1.dp,
                        if (isOutside && state.showTerrainStatusBanner) Color(0x66FCA5A5) else hudBorderColor,
                    ),
                    shadowElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .clickable {
                                val lat = state.currentGpsLat
                                val lon = state.currentGpsLon
                                if (lat != null && lon != null) {
                                    viewModel.lookupCurrentGpsProperty(lat, lon)
                                }
                            },
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (state.showTerrainStatusBanner) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                // Left: Terrain status pill
                                when (val status = state.terrainStatus) {
                                    is TerrainStatus.Inside -> {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFF1F4B2C),
                                            border = BorderStroke(1.dp, Color(0x664ADE80)),
                                            modifier = Modifier.weight(1f, fill = false),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(hudGreenAccent),
                                                )
                                                Text(
                                                    text = "Innenfor jaktterreng (${status.matrikkelnummer})",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                    is TerrainStatus.Outside -> {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFFDC2626),
                                            border = BorderStroke(1.dp, Color(0x88FECACA)),
                                            modifier = Modifier.weight(1f, fill = false),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Text(
                                                    text = "Utenfor jaktterreng",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                    TerrainStatus.Unknown -> {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = hudInnerBgColor,
                                        ) {
                                            Text(
                                                text = if (hasLocationPermission) "Søker terrengstatus…" else "GPS ikke aktiv",
                                                color = Color(0xFFD1D5DB),
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Right: Distance to boundary
                                when (val status = state.terrainStatus) {
                                    is TerrainStatus.Inside -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = hudAmberAccent,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "${status.distanceToBoundaryMeters} m til grense",
                                                color = hudAmberAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                    is TerrainStatus.Outside -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = Color(0xFFFECACA),
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "${status.distanceToTerrainMeters} m fra grense",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                    TerrainStatus.Unknown -> Unit
                                }
                            }
                        }

                        if (state.showLiveData && state.showCurrentPropertyLine) {
                            val prop = state.currentProperty
                            val altSuffix = state.currentAltitudeMeters?.let { " • $it moh." }.orEmpty()
                            val lineText = when {
                                prop != null -> "Du står på: ${prop.fullLabel}$altSuffix"
                                state.terrainStatus is TerrainStatus.Inside -> {
                                    val inside = state.terrainStatus as TerrainStatus.Inside
                                    "Du står på: Nåsøst ${inside.matrikkelnummer}$altSuffix"
                                }
                                state.currentGpsLat != null -> String.format(
                                    Locale.US,
                                    "GPS: %.4f, %.4f$altSuffix",
                                    state.currentGpsLat,
                                    state.currentGpsLon,
                                )
                                hasLocationPermission -> "Søker etter GPS…"
                                else -> "Trykk på kartet for eiendom"
                            }
                            Text(
                                text = lineText,
                                color = Color(0xFFD1D5DB),
                                fontSize = if (state.gloveMode) 13.sp else 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (state.crossfireAlert != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDC2626),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = state.crossfireAlert ?: "",
                            color = Color.White,
                            fontSize = if (state.gloveMode) 14.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (state.showLiveData && (state.windShiftWarning != null || state.legalShootingWindow != null)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.legalShootingWindow?.let { windowText ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = hudBgColor,
                            border = BorderStroke(1.dp, hudBorderColor),
                            modifier = Modifier.clickable { showWeatherSheet = true },
                        ) {
                            Text(
                                text = "Skytelys: $windowText",
                                color = hudGreenAccent,
                                fontSize = if (state.gloveMode) 12.sp else 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    state.windShiftWarning?.let { windWarn ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF78350F),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clickable { showWeatherSheet = true },
                        ) {
                            Text(
                                text = windWarn,
                                color = Color(0xFFFEF3C7),
                                fontSize = if (state.gloveMode) 12.sp else 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Right-side compact dark circular buttons (Rain lock, 3D, Compass rotation, Measure, Offline, My GPS)
        val fabBottomOffset = when {
            state.isMeasuring || state.selectedProperty != null -> 252.dp
            state.gloveMode -> 136.dp
            else -> 124.dp
        }
        val fabSize = if (state.gloveMode) 54.dp else 40.dp
        val mainFabSize = if (state.gloveMode) 58.dp else 48.dp
        val darkFabColor = Color(0xEB1A2D1F)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 14.dp, bottom = fabBottomOffset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End,
        ) {
            if (state.showLiveData && (state.teamSyncEnabled || state.unreadChatCount > 0)) {
                Box {
                    SmallFloatingActionButton(
                        onClick = {
                            viewModel.markChatsRead()
                            viewModel.refreshTeamNow()
                            showTeamSheet = true
                        },
                        shape = CircleShape,
                        modifier = Modifier.size(fabSize),
                        containerColor = darkFabColor,
                        contentColor = Color.White,
                    ) {
                        Icon(Icons.Default.Email, contentDescription = "Lag-meldinger")
                    }
                    if (state.unreadChatCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = state.unreadChatCount.coerceAtMost(99).toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            if (state.showScreenLockButton) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = darkFabColor,
                    border = BorderStroke(1.dp, hudBorderColor),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { viewModel.setScreenLocked(true) },
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (state.gloveMode) 14.dp else 10.dp,
                            vertical = if (state.gloveMode) 14.dp else 7.dp,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Skjermlås (regn)",
                            tint = Color.White,
                            modifier = Modifier.size(if (state.gloveMode) 18.dp else 14.dp),
                        )
                        Text(
                            text = "Skjermlås (regn)",
                            color = Color.White,
                            fontSize = if (state.gloveMode) 13.sp else 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            SmallFloatingActionButton(
                onClick = { show3dDialog = true },
                shape = CircleShape,
                modifier = Modifier.size(fabSize),
                containerColor = hudOrangeFab,
                contentColor = Color.White,
            ) {
                Text("3D", fontSize = if (state.gloveMode) 15.sp else 12.sp, fontWeight = FontWeight.ExtraBold)
            }

            SmallFloatingActionButton(
                onClick = { viewModel.setCompassRotationEnabled(!state.compassRotationEnabled) },
                shape = CircleShape,
                modifier = Modifier.size(fabSize),
                containerColor = if (state.compassRotationEnabled) hudGreenAccent else darkFabColor,
                contentColor = if (state.compassRotationEnabled) Color(0xFF0A190F) else Color.White,
            ) {
                Icon(Icons.Default.NearMe, contentDescription = "Roter kart etter kompass")
            }

            SmallFloatingActionButton(
                onClick = { viewModel.toggleMeasureMode() },
                shape = CircleShape,
                modifier = Modifier.size(fabSize),
                containerColor = if (state.isMeasuring) hudOrangeFab else darkFabColor,
                contentColor = Color.White,
            ) {
                Icon(Icons.Default.Straighten, contentDescription = "Mål avstand og retning")
            }

            SmallFloatingActionButton(
                onClick = { showOfflineDialog = true },
                shape = CircleShape,
                modifier = Modifier.size(fabSize),
                containerColor = darkFabColor,
                contentColor = Color.White,
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = "Last ned offline-kart")
            }

            FloatingActionButton(
                onClick = {
                    if (!hasLocationPermission) {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    } else {
                        viewModel.setFollowGps(true)
                        myLocationOverlayRef?.enableMyLocation()
                        myLocationOverlayRef?.enableFollowLocation()
                        val overlayLoc = myLocationOverlayRef?.myLocation
                        val lat = state.currentGpsLat ?: overlayLoc?.latitude
                        val lon = state.currentGpsLon ?: overlayLoc?.longitude
                        if (lat != null && lon != null) {
                            mapViewRef?.controller?.animateTo(GeoPoint(lat, lon), 15.5, 500L)
                            viewModel.updateGpsLocation(lat, lon, lookupProperty = true)
                        }
                    }
                },
                shape = CircleShape,
                modifier = Modifier.size(mainFabSize),
                containerColor = if (state.followGps) Color(0xFF233A29) else darkFabColor,
                contentColor = if (state.followGps) hudGreenAccent else Color.White,
            ) {
                Icon(
                    imageVector = Icons.Default.GpsFixed,
                    contentDescription = "Sentrer på min posisjon",
                )
            }
        }

        // Bottom-left Team Status Pill + Bottom-right Scale Bar (above bottom nav)
        if (!state.isMeasuring && state.selectedProperty == null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 14.dp, bottom = 84.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamStatusPill(
                    state = state,
                    onClick = {
                        viewModel.markChatsRead()
                        viewModel.refreshTeamNow()
                        showTeamSheet = true
                    },
                )
                HudScaleBar(
                    zoomLevel = mapZoomLevel,
                    latitude = mapCenterLat,
                )
            }
        }

        // Compact dark forest-green bottom navigation bar with centered orange FAB
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            shape = RoundedCornerShape(24.dp),
            color = hudBgColor,
            border = BorderStroke(1.dp, hudBorderColor),
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomBarIcon(
                    icon = Icons.Default.LocationOn,
                    label = "Poster",
                    onClick = { showPostsSheet = true },
                )
                BottomBarIcon(
                    icon = Icons.Default.Group,
                    label = "Jaktlag",
                    badgeCount = state.unreadChatCount,
                    highlighted = state.teamSyncEnabled || state.unreadChatCount > 0,
                    onClick = {
                        viewModel.markChatsRead()
                        viewModel.refreshTeamNow()
                        showTeamSheet = true
                    },
                )
                FloatingActionButton(
                    onClick = { showQuickActionSheet = true },
                    shape = CircleShape,
                    modifier = Modifier.size(if (state.gloveMode) 56.dp else 48.dp),
                    containerColor = hudOrangeFab,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = "Hurtigvalg / Ny post")
                }
                BottomBarIcon(
                    icon = Icons.Default.Layers,
                    label = "Kartlag",
                    onClick = { showLayersSheet = true },
                )
                BottomBarIcon(
                    icon = Icons.Default.Settings,
                    label = "Innst.",
                    onClick = { showSettingsSheet = true },
                )
            }
        }
        } else {
            // Cockpit mode: compact map overlays on top half
            val cockpitFabSize = if (state.gloveMode) 52.dp else 38.dp
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 12.dp, top = 8.dp, end = 68.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = hudBgColor,
                    border = BorderStroke(1.dp, hudBorderColor),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { showSearchSheet = true },
                ) {
                    Text(
                        text = "NÅSØST • JAKTKART",
                        color = Color.White,
                        fontSize = if (state.gloveMode) 13.sp else 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = if (state.gloveMode) 10.dp else 7.dp),
                    )
                }
                if (state.showLiveData && (state.teamSyncEnabled || state.unreadChatCount > 0)) {
                    Box {
                        SmallFloatingActionButton(
                            onClick = {
                                viewModel.markChatsRead()
                                viewModel.refreshTeamNow()
                                showTeamSheet = true
                            },
                            shape = CircleShape,
                            modifier = Modifier.size(cockpitFabSize),
                            containerColor = hudBgColor,
                            contentColor = Color.White,
                        ) {
                            Icon(Icons.Default.Email, contentDescription = "Lag-meldinger", modifier = Modifier.size(18.dp))
                        }
                        if (state.unreadChatCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDC2626)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = state.unreadChatCount.coerceAtMost(99).toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
            if (state.showTerrainStatusBanner && state.terrainStatus is TerrainStatus.Outside) {
                val outside = state.terrainStatus as TerrainStatus.Outside
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFDC2626),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Utenfor jaktterreng (${outside.distanceToTerrainMeters} m)",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            if (state.crossfireAlert != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFDC2626),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = state.crossfireAlert ?: "",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(end = 12.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End,
            ) {
                if (state.showScreenLockButton) {
                    SmallFloatingActionButton(
                        onClick = { viewModel.setScreenLocked(true) },
                        shape = CircleShape,
                        modifier = Modifier.size(cockpitFabSize),
                        containerColor = hudBgColor,
                        contentColor = Color.White,
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Skjermlås (regn)")
                    }
                }
                SmallFloatingActionButton(
                    onClick = { show3dDialog = true },
                    shape = CircleShape,
                    modifier = Modifier.size(cockpitFabSize),
                    containerColor = hudOrangeFab,
                    contentColor = Color.White,
                ) {
                    Text("3D", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                SmallFloatingActionButton(
                    onClick = { showLayersSheet = true },
                    shape = CircleShape,
                    modifier = Modifier.size(cockpitFabSize),
                    containerColor = hudBgColor,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Default.Layers, contentDescription = "Kartlag")
                }
                SmallFloatingActionButton(
                    onClick = { viewModel.toggleMeasureMode() },
                    shape = CircleShape,
                    modifier = Modifier.size(cockpitFabSize),
                    containerColor = if (state.isMeasuring) hudOrangeFab else hudBgColor,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Default.Straighten, contentDescription = "Mål avstand")
                }
                SmallFloatingActionButton(
                    onClick = { showOfflineDialog = true },
                    shape = CircleShape,
                    modifier = Modifier.size(cockpitFabSize),
                    containerColor = hudBgColor,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = "Offline-kart")
                }
            }

            if (state.showLiveData && state.showCurrentPropertyLine) {
                val prop = state.currentProperty
                val hereLabel = when {
                    prop != null -> "DU ER HER • ${prop.shortLabel}"
                    state.terrainStatus is TerrainStatus.Inside -> {
                        val inside = state.terrainStatus as TerrainStatus.Inside
                        "DU ER HER • ${inside.matrikkelnummer}"
                    }
                    else -> null
                }
                if (hereLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = hudBgColor,
                        border = BorderStroke(1.dp, hudBorderColor),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    ) {
                        Text(
                            text = hereLabel,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 10.dp),
            ) {
                HudScaleBar(zoomLevel = mapZoomLevel, latitude = mapCenterLat)
            }
        }

        // Measurement card (priority over property card when measuring)
        val cardBottomPad = if (isCockpit) 12.dp else 78.dp
        if (state.isMeasuring) {
            MeasureCard(
                points = state.measurePoints,
                measureLabel = state.measureLabel,
                elevationProfile = state.elevationProfile,
                isFetchingElevation = state.isFetchingElevation,
                currentGps = state.currentGpsLat?.let { lat ->
                    state.currentGpsLon?.let { lon -> LatLon(lat, lon) }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .let { if (isCockpit) it else it.navigationBarsPadding() }
                    .padding(start = 12.dp, end = 12.dp, bottom = cardBottomPad),
                onAddGpsStart = { lat, lon -> viewModel.addMeasurePoint(lat, lon) },
                onPickPlaces = { showPlaceMeasureDialog = true },
                onClear = { viewModel.clearMeasurePoints() },
                onClose = { viewModel.toggleMeasureMode() },
            )
        } else {
            state.selectedProperty?.let { prop ->
                SelectedPropertyCard(
                    property = prop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .let { if (isCockpit) it else it.navigationBarsPadding() }
                        .padding(start = 12.dp, end = 12.dp, bottom = cardBottomPad),
                    onClose = { viewModel.clearSelectedProperty() },
                    onSavePost = {
                        pendingPostLocation = GeoPoint(prop.latitude, prop.longitude) to prop.shortLabel
                    },
                    onShare = {
                        shareCoordinates(
                            context = context,
                            title = "Eiendom ${prop.fullLabel}",
                            lat = prop.latitude,
                            lon = prop.longitude,
                        )
                    },
                )
            }
        }
        } // end map Box

        if (isCockpit) {
            CockpitTelemetryPanel(
                state = state,
                headingDeg = compassHeadingDeg,
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxWidth(),
                onToggleCompassRotation = { viewModel.setCompassRotationEnabled(!state.compassRotationEnabled) },
                onOpenWeather = { showWeatherSheet = true },
                onOpenPosts = { showPostsSheet = true },
                onOpenTeam = {
                    viewModel.markChatsRead()
                    viewModel.refreshTeamNow()
                    showTeamSheet = true
                },
                onCenterGps = centerOnMyGps,
                onOpenQuickAction = { showQuickActionSheet = true },
                onOpenLayers = { showLayersSheet = true },
                onOpenSettings = { showSettingsSheet = true },
            )
        }
        } // end Column

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 8.dp),
        )

        // Twilight / Night-vision subtle tint overlay (tilesOverlay already has ColorMatrixColorFilter)
        if (state.twilightMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x24280000)),
            )
        }

        // Rain screen lock overlay (blocks all taps/scrolls; hold 1.2s to unlock)
        if (state.screenLocked) {
            var isHoldingUnlock by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000))
                    .pointerInput(Unit) {
                        detectTapGestures { /* Swallow all accidental rain taps */ }
                    },
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xF0101812),
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (isHoldingUnlock) Color(0xFF4ADE80) else Color(0xFFF97316),
                    ),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 96.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isHoldingUnlock = true
                                    val releasedEarly = withTimeoutOrNull(1200L) {
                                        tryAwaitRelease()
                                    } != null
                                    isHoldingUnlock = false
                                    if (!releasedEarly) {
                                        viewModel.setScreenLocked(false)
                                    }
                                },
                            )
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (isHoldingUnlock) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = "Skjermlås aktiv",
                            tint = if (isHoldingUnlock) Color(0xFF4ADE80) else Color(0xFFF97316),
                        )
                        Text(
                            text = if (isHoldingUnlock) "Holder… låser opp" else "Skjermlås (regn) – hold 1,2 s for å låse opp",
                            color = Color.White,
                            fontSize = if (state.gloveMode) 14.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        if (isMovingObsPoint) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFF97316),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Trykk på kartet for å flytte observasjonspunktet",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Avbryt",
                        color = Color(0xFF431407),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.clickable { isMovingObsPoint = false },
                    )
                }
            }
        }

        if (state.movingPlaceId != null) {
            val movingName = state.customPlaceNames.firstOrNull { it.id == state.movingPlaceId }?.name ?: "stedsnavn"
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFF97316),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Trykk på kartet for å flytte «$movingName»",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Avbryt",
                        color = Color(0xFF431407),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.clickable { viewModel.cancelMovingPlace() },
                    )
                }
            }
        }

        if (show3dDialog) {
            BackHandler { show3dDialog = false }
            Terrain3dOverlay(
                posts = state.huntingPosts,
                placeNames = if (state.showCustomPlaceNames) state.customPlaceNames else emptyList(),
                gpsLat = state.currentGpsLat,
                gpsLon = state.currentGpsLon,
                onDismiss = { show3dDialog = false },
            )
        }
    }

    if (showLayersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLayersSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            LayersSheetContent(
                state = state,
                onSelectBaseLayer = viewModel::setBaseLayer,
                onToggleNilsTerrain = viewModel::setShowNilsTerrain,
                onToggleGunnarTerrain = viewModel::setShowGunnarTerrain,
                onToggleBoundaries = viewModel::setShowBoundaries,
                onToggleIds = viewModel::setShowPropertyIds,
                onTogglePoints = viewModel::setShowBoundaryPoints,
                onTogglePlaceNamesOnFlyfoto = viewModel::setShowPlaceNamesOnFlyfoto,
                onToggleContoursOnFlyfoto = viewModel::setShowContoursOnFlyfoto,
                onToggleForestRoads = viewModel::setShowForestRoads,
                onToggleLidarTrails = viewModel::setShowLidarTrails,
                onToggleScentCone = viewModel::setShowScentCone,
                onToggleDistanceRings = viewModel::setShowDistanceRings,
                onToggleOwnTrack = viewModel::setShowOwnTrack,
                onClearOwnTrack = viewModel::clearOwnTrack,
                onTogglePostLabels = viewModel::setShowPostLabels,
                onToggleCustomPlaceNames = viewModel::setShowCustomPlaceNames,
                onAddCustomPlaceAtCenter = {
                    showLayersSheet = false
                    mapViewRef?.mapCenter?.let { c ->
                        pendingNewPlacePoint = GeoPoint(c.latitude, c.longitude)
                    }
                },
                onSyncPlacesToCloud = viewModel::syncPlacesToCloud,
                onFetchPlacesFromCloud = viewModel::fetchPlacesFromCloud,
                onExportPlacesFile = {
                    val file = viewModel.exportPlacesFile()
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file,
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "NåsØst stedsnavn")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Del stedsnavn med laget"))
                },
                onImportPlacesFile = {
                    importPlacesLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                onRefreshAll = {
                    viewModel.refreshPlacesAndMap()
                    mapViewRef?.invalidate()
                },
                onCenterOnTerrain = {
                    viewModel.setFollowGps(false)
                    mapViewRef?.controller?.animateTo(state.terrainCenter.toGeoPoint(), 14.0, 600L)
                    showLayersSheet = false
                },
            )
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            SettingsSheetContent(
                state = state,
                onSelectLayout = viewModel::setHudLayout,
                onToggleLiveData = viewModel::setShowLiveData,
                onToggleCurrentPropertyLine = viewModel::setShowCurrentPropertyLine,
                onToggleTerrainStatusBanner = viewModel::setShowTerrainStatusBanner,
                onToggleOutOfBoundsAlert = viewModel::setOutOfBoundsAlertEnabled,
                onToggleChatNotifications = viewModel::setChatNotificationsEnabled,
                onToggleBatterySaver = viewModel::setBatterySaverOnPost,
                onToggleTwilight = viewModel::setTwilightMode,
                onToggleGloveMode = viewModel::setGloveMode,
                onToggleShowScreenLockButton = viewModel::setShowScreenLockButton,
                onResetDefaults = viewModel::resetLayoutDefaults,
            )
        }
    }

    if (showSearchSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSearchSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            SearchSheetContent(
                state = state,
                onSearch = viewModel::search,
                onSelectResult = { res ->
                    viewModel.selectSearchResult(res)
                    mapViewRef?.controller?.animateTo(GeoPoint(res.lat, res.lon), 15.5, 600L)
                    showSearchSheet = false
                },
            )
        }
    }

    if (showPostsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPostsSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            HuntingPostsSheetContent(
                posts = state.huntingPosts,
                onGoToPost = { post ->
                    viewModel.setFollowGps(false)
                    mapViewRef?.controller?.animateTo(GeoPoint(post.lat, post.lon), 16.0, 600L)
                    showPostsSheet = false
                },
                onSharePost = { post ->
                    shareCoordinates(
                        context = context,
                        title = "${post.category.label}: ${post.name} (${post.propertyLabel})",
                        lat = post.lat,
                        lon = post.lon,
                    )
                },
                onDeletePost = viewModel::deleteHuntingPost,
                onClearAlertPosts = viewModel::clearAlertPosts,
                onExportAll = {
                    val file = viewModel.exportPostsFile()
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file,
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "NåsØst jaktposter")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Del jaktposter med laget"))
                },
                onImportFile = {
                    importPostsLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                onSyncToCloud = viewModel::syncPostsToCloud,
                onFetchFromCloud = viewModel::fetchPostsFromCloud,
                onImportGpx = {
                    importGpxLauncher.launch(arrayOf("*/*"))
                },
            )
        }
    }

    if (showTeamSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTeamSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            TeamSyncSheetContent(
                state = state,
                onApply = { enabled, code, name ->
                    viewModel.configureTeamSync(enabled, code, name)
                },
                onSetHunterStatus = viewModel::setHunterStatus,
                onQuickAlert = { msg ->
                    if (msg.contains("Skutt", ignoreCase = true)) {
                        showShotHelpConfirmDialog = true
                    } else {
                        viewModel.sendQuickAlert(msg)
                    }
                },
                onFlushOutbox = viewModel::flushOutbox,
                onConfigureDog = viewModel::configureDogTraccar,
                onSendChat = viewModel::sendTeamChatMessage,
                onClearChat = viewModel::clearTeamChat,
                onJumpToMember = { lat, lon ->
                    viewModel.setFollowGps(false)
                    mapViewRef?.controller?.animateTo(GeoPoint(lat, lon), 15.5, 600L)
                    showTeamSheet = false
                },
            )
        }
    }

    if (showWeatherSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWeatherSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            WeatherSheetContent(
                wind = state.windInfo,
                sun = state.sunInfo,
                windShiftWarning = state.windShiftWarning,
                legalShootingWindow = state.legalShootingWindow,
                onRefresh = {
                    val lat = state.currentGpsLat ?: state.terrainCenter.lat
                    val lon = state.currentGpsLon ?: state.terrainCenter.lon
                    viewModel.refreshWind(lat, lon)
                },
            )
        }
    }

    if (showQuickActionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickActionSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            QuickActionSheetContent(
                isTracking = state.followGps,
                gloveMode = state.gloveMode,
                onToggleTracking = {
                    viewModel.setFollowGps(!state.followGps)
                    showQuickActionSheet = false
                },
                onOpenQuota = {
                    showQuickActionSheet = false
                    showQuotaSheet = true
                },
                onLogWildlife = {
                    showQuickActionSheet = false
                    val lat = state.currentGpsLat ?: mapViewRef?.mapCenter?.latitude ?: state.terrainCenter.lat
                    val lon = state.currentGpsLon ?: mapViewRef?.mapCenter?.longitude ?: state.terrainCenter.lon
                    val propLabel = state.selectedProperty?.shortLabel
                        ?: state.currentProperty?.shortLabel
                        ?: ""
                    isMovingObsPoint = false
                    wildlifeObsDraft = WildlifeObsDraft(
                        point = GeoPoint(lat, lon),
                        propertyLabel = propLabel,
                    )
                },
                onNewPostHere = {
                    showQuickActionSheet = false
                    val lat = state.currentGpsLat ?: mapViewRef?.mapCenter?.latitude
                    val lon = state.currentGpsLon ?: mapViewRef?.mapCenter?.longitude
                    if (lat != null && lon != null) {
                        val propLabel = state.selectedProperty?.shortLabel
                            ?: state.currentProperty?.shortLabel
                            ?: ""
                        pendingPostLocation = GeoPoint(lat, lon) to propLabel
                    }
                },
                onNewPostAtMapCenter = {
                    showQuickActionSheet = false
                    val center = mapViewRef?.mapCenter
                    if (center != null) {
                        val propLabel = state.selectedProperty?.shortLabel
                            ?: state.currentProperty?.shortLabel
                            ?: ""
                        pendingPostLocation = GeoPoint(center.latitude, center.longitude) to propLabel
                    }
                },
                onNewPlaceAtGps = {
                    showQuickActionSheet = false
                    val lat = state.currentGpsLat ?: mapViewRef?.mapCenter?.latitude
                    val lon = state.currentGpsLon ?: mapViewRef?.mapCenter?.longitude
                    if (lat != null && lon != null) {
                        pendingNewPlacePoint = GeoPoint(lat, lon)
                    }
                },
                onNewPlaceAtCenter = {
                    showQuickActionSheet = false
                    mapViewRef?.mapCenter?.let { c ->
                        pendingNewPlacePoint = GeoPoint(c.latitude, c.longitude)
                    }
                },
                onQuickShotHelp = {
                    showQuickActionSheet = false
                    showShotHelpConfirmDialog = true
                },
                onQuickTracking = {
                    showQuickActionSheet = false
                    viewModel.sendQuickAlert("ETTERSØK STARTET")
                },
                alertPostCount = state.huntingPosts.count { NasOstViewModel.isAlertPost(it) },
                onClearAlerts = {
                    showQuickActionSheet = false
                    viewModel.clearAlertPosts()
                },
            )
        }
    }

    if (showQuotaSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuotaSheet = false },
            containerColor = Color(0xFF101812),
            contentColor = Color.White,
        ) {
            QuotaAndHarvestSheetContent(
                quota = state.teamQuota,
                records = state.harvestRecords,
                currentLat = state.currentGpsLat ?: mapViewRef?.mapCenter?.latitude ?: state.terrainCenter.lat,
                currentLon = state.currentGpsLon ?: mapViewRef?.mapCenter?.longitude ?: state.terrainCenter.lon,
                gloveMode = state.gloveMode,
                onUpdateQuota = viewModel::updateTeamQuota,
                onAddRecord = viewModel::addHarvestRecord,
                onDeleteRecord = viewModel::deleteHarvestRecord,
            )
        }
    }

    if (showShotHelpConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showShotHelpConfirmDialog = false },
            containerColor = Color(0xFF18231B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFE4ECE7),
            title = { Text("Bekreft Skutt / Hjelp", fontWeight = FontWeight.Bold) },
            text = {
                Text("Dette sender et rødt varsel med din posisjon til hele jaktlaget. Vil du sende varselet?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showShotHelpConfirmDialog = false
                        viewModel.sendQuickAlert("SKUTT / HJELP")
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                    ),
                ) {
                    Text("Send varsel", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showShotHelpConfirmDialog = false }) {
                    Text("Avbryt")
                }
            },
        )
    }

    if (!isMovingObsPoint) {
        wildlifeObsDraft?.let { draft ->
            ModalBottomSheet(
                onDismissRequest = { wildlifeObsDraft = null },
                containerColor = Color(0xFF101812),
                contentColor = Color.White,
            ) {
                WildlifeObservationSheet(
                    draft = draft,
                    gpsLat = state.currentGpsLat,
                    gpsLon = state.currentGpsLon,
                    windInfo = state.windInfo,
                    teamEnabled = state.teamSyncEnabled && state.teamCode.isNotBlank(),
                    onDraftChange = { wildlifeObsDraft = it },
                    onMovePoint = { isMovingObsPoint = true },
                    onDismiss = {
                        isMovingObsPoint = false
                        wildlifeObsDraft = null
                    },
                    onSave = { saved ->
                        val catText = saved.selectedCategory.ifBlank { saved.species.label }
                        val title = "${saved.species.label} ($catText, ${saved.quantity} stk)"
                        val dirStr = saved.directionDeg?.let {
                            "${cardinalFromDeg(it.toDouble())} ${it.toInt()}°"
                        } ?: "Ukjent retning"
                        val timeStr = SimpleDateFormat("d. MMM HH:mm", Locale.forLanguageTag("nb-NO"))
                            .format(Date(saved.timestampMillis))
                        val weatherStr = state.windInfo?.let {
                            "${String.format(Locale.US, "%.0f", it.temperatureC)} °C • ${it.cardinalFrom} ${String.format(Locale.US, "%.1f", it.speedMs)} m/s"
                        } ?: ""
                        val gLat = state.currentGpsLat
                        val gLon = state.currentGpsLon
                        val distStr = if (gLat != null && gLon != null) {
                            val gpsPt = GeoPoint(gLat, gLon)
                            val distM = gpsPt.distanceToAsDouble(saved.point).toInt()
                            if (distM < 10) "0 m" else "${distM} m ${cardinalFromDeg(bearingDegrees(LatLon(gLat, gLon), LatLon(saved.point.latitude, saved.point.longitude)))}"
                        } else {
                            ""
                        }
                        val noteParts = buildList {
                            add("Tid: $timeStr")
                            add("Retning: $dirStr")
                            if (distStr.isNotBlank()) add("Avstand: $distStr")
                            if (weatherStr.isNotBlank()) add("Vær: $weatherStr")
                            if (saved.note.isNotBlank()) add("Notat: ${saved.note.trim()}")
                        }
                        viewModel.addHuntingPost(
                            name = title,
                            note = noteParts.joinToString(" • "),
                            category = PostCategory.VILT_OBSERERT,
                            lat = saved.point.latitude,
                            lon = saved.point.longitude,
                            propertyLabel = saved.propertyLabel,
                            flightBearingDeg = saved.directionDeg,
                            imageBase64 = saved.imageBase64,
                        )
                        if (saved.shareToTeamChat && state.teamSyncEnabled && state.teamCode.isNotBlank()) {
                            val chatSummary = "SETT VILT: $title • $dirStr" +
                                (if (saved.note.isNotBlank()) " • ${saved.note.trim()}" else "")
                            viewModel.sendTeamChatMessage(chatSummary, saved.imageBase64)
                        }
                        isMovingObsPoint = false
                        wildlifeObsDraft = null
                    },
                )
            }
        }
    }

    selectedPostForAction?.let { post ->
        AlertDialog(
            onDismissRequest = { selectedPostForAction = null },
            containerColor = Color(0xFF18231B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFE4ECE7),
            title = { Text("${post.category.label}: ${post.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (post.propertyLabel.isNotBlank()) {
                        Text("Eiendom: ${post.propertyLabel}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (post.note.isNotBlank()) {
                        Text(post.note, style = MaterialTheme.typography.bodySmall)
                    }
                    val postBmp = remember(post.imageBase64) { decodeBase64Bitmap(post.imageBase64) }
                    if (postBmp != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Image(
                            bitmap = postBmp.asImageBitmap(),
                            contentDescription = "Observasjonsbilde",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%.5f, %.5f", post.lat, post.lon),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteHuntingPost(post.id)
                        selectedPostForAction = null
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB91C1C),
                    ),
                ) {
                    Text("Slett punkt")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            shareCoordinates(
                                context = context,
                                title = "${post.category.label}: ${post.name}",
                                lat = post.lat,
                                lon = post.lon,
                            )
                            selectedPostForAction = null
                        },
                    ) {
                        Text("Del")
                    }
                    TextButton(onClick = { selectedPostForAction = null }) {
                        Text("Lukk")
                    }
                }
            },
        )
    }

    pendingPostLocation?.let { (point, propLabel) ->
        NewPostDialog(
            point = point,
            defaultPropertyLabel = propLabel,
            onDismiss = { pendingPostLocation = null },
            onSaveAsPlace = { placeName ->
                viewModel.addCustomPlace(placeName, point.latitude, point.longitude)
                pendingPostLocation = null
            },
            onOpenWildlifeLogger = {
                pendingPostLocation = null
                isMovingObsPoint = false
                wildlifeObsDraft = WildlifeObsDraft(
                    point = point,
                    propertyLabel = propLabel,
                )
            },
            onSave = { name, note, category, flightDeg, sectorDeg, radiusM ->
                viewModel.addHuntingPost(
                    name = name,
                    note = note,
                    category = category,
                    lat = point.latitude,
                    lon = point.longitude,
                    propertyLabel = propLabel,
                    flightBearingDeg = flightDeg,
                    safeSectorCenterDeg = sectorDeg,
                    safetyRadiusMeters = radiusM,
                )
                pendingPostLocation = null
            },
        )
    }

    selectedPlaceForAction?.let { place ->
        var editedName by remember(place.id) { mutableStateOf(place.name) }
        AlertDialog(
            onDismissRequest = { selectedPlaceForAction = null },
            containerColor = Color(0xFF18231B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFE4ECE7),
            title = { Text("Stedsnavn: ${place.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Navn") },
                        singleLine = true,
                    )
                    Text(
                        text = String.format(Locale.US, "%.5f, %.5f (%s)", place.lat, place.lon, place.source),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = {
                            viewModel.startMovingPlace(place.id)
                            selectedPlaceForAction = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Flytt på kart")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renamePlace(place.id, editedName)
                        selectedPlaceForAction = null
                    },
                ) {
                    Text("Lagre navn")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            viewModel.deleteCustomPlace(place.id)
                            selectedPlaceForAction = null
                        },
                    ) {
                        Text("Slett", color = Color(0xFFB91C1C))
                    }
                    TextButton(onClick = { selectedPlaceForAction = null }) {
                        Text("Lukk")
                    }
                }
            },
        )
    }

    pendingNewPlacePoint?.let { pt ->
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendingNewPlacePoint = null },
            containerColor = Color(0xFF18231B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFE4ECE7),
            title = { Text("Nytt stedsnavn i kartsenter") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Stedsnavn") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addCustomPlace(newName, pt.latitude, pt.longitude)
                        pendingNewPlacePoint = null
                    },
                    enabled = newName.isNotBlank(),
                ) {
                    Text("Lagre")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingNewPlacePoint = null }) {
                    Text("Avbryt")
                }
            },
        )
    }

    if (showOfflineDialog) {
        OfflineDownloadDialog(
            mapView = mapViewRef,
            terrainBounds = remember(state.terrainPolygons) { viewModel.getTerrainBoundsPair() },
            onDismiss = { showOfflineDialog = false },
        )
    }

    if (showPlaceMeasureDialog) {
        PlaceToPlaceMeasureDialog(
            places = state.customPlaceNames,
            posts = state.huntingPosts,
            currentGps = state.currentGpsLat?.let { lat ->
                state.currentGpsLon?.let { lon -> LatLon(lat, lon) }
            },
            onDismiss = { showPlaceMeasureDialog = false },
            onCalculate = { label, from, to ->
                showPlaceMeasureDialog = false
                viewModel.measureBetweenPoints(label, from, to)
                val midLat = (from.lat + to.lat) / 2.0
                val midLon = (from.lon + to.lon) / 2.0
                mapViewRef?.controller?.animateTo(GeoPoint(midLat, midLon), 13.5, 600L)
            },
        )
    }
}

@Composable
private fun Terrain3dOverlay(
    posts: List<HuntingPost>,
    placeNames: List<CustomPlaceName>,
    gpsLat: Double?,
    gpsLon: Double?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val postsJson = remember(posts) {
        JSONArray().apply {
            posts.forEach { p ->
                put(
                    JSONObject().apply {
                        put("name", p.name)
                        put("category", p.category.label)
                        put("propertyLabel", p.propertyLabel)
                        put("lat", p.lat)
                        put("lon", p.lon)
                    },
                )
            }
        }.toString()
    }
    val placesJson = remember(placeNames) {
        JSONArray().apply {
            placeNames.forEach { pl ->
                put(
                    JSONObject().apply {
                        put("id", pl.id)
                        put("name", pl.name)
                        put("lat", pl.lat)
                        put("lon", pl.lon)
                        put("source", pl.source)
                    },
                )
            }
        }.toString()
    }
    val gpsJson = remember(gpsLat, gpsLon) {
        if (gpsLat != null && gpsLon != null) {
            JSONObject().apply {
                put("lat", gpsLat)
                put("lon", gpsLon)
            }.toString()
        } else {
            "{}"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101812)),
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    setBackgroundColor(AndroidColor.rgb(16, 24, 18))
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean {
                            val path = request?.url?.path.orEmpty()
                            if (path.endsWith("/index.html")) {
                                onDismiss()
                                return true
                            }
                            return false
                        }

                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse? {
                            val url = request?.url ?: return null
                            if (url.host != "nasost.local") return null
                            val path = url.path?.removePrefix("/") ?: return null
                            val corsHeaders = mapOf(
                                "Access-Control-Allow-Origin" to "*",
                                "Access-Control-Allow-Methods" to "GET, OPTIONS",
                            )

                            if (path == "3d/posts.json" || path == "posts.json") {
                                return WebResourceResponse(
                                    "application/json",
                                    "utf-8",
                                    200,
                                    "OK",
                                    corsHeaders,
                                    ByteArrayInputStream(postsJson.toByteArray()),
                                )
                            }
                            if (path == "3d/places.json" || path == "places.json") {
                                return WebResourceResponse(
                                    "application/json",
                                    "utf-8",
                                    200,
                                    "OK",
                                    corsHeaders,
                                    ByteArrayInputStream(placesJson.toByteArray()),
                                )
                            }
                            if (path == "3d/gps.json" || path == "gps.json") {
                                return WebResourceResponse(
                                    "application/json",
                                    "utf-8",
                                    200,
                                    "OK",
                                    corsHeaders,
                                    ByteArrayInputStream(gpsJson.toByteArray()),
                                )
                            }

                            val assetPath = when {
                                path.startsWith("3d/data/") -> path.removePrefix("3d/data/")
                                path.startsWith("data/") -> path.removePrefix("data/")
                                path.startsWith("3d/") -> path
                                else -> "3d/$path"
                            }
                            val mime = when {
                                assetPath.endsWith(".html") -> "text/html"
                                assetPath.endsWith(".js") -> "application/javascript"
                                assetPath.endsWith(".css") -> "text/css"
                                assetPath.endsWith(".json") || assetPath.endsWith(".geojson") -> "application/json"
                                assetPath.endsWith(".png") -> "image/png"
                                else -> "application/octet-stream"
                            }
                            return runCatching {
                                WebResourceResponse(
                                    mime,
                                    "utf-8",
                                    200,
                                    "OK",
                                    corsHeaders,
                                    context.assets.open(assetPath),
                                )
                            }.getOrElse {
                                WebResourceResponse(
                                    "text/plain",
                                    "utf-8",
                                    404,
                                    "Not Found",
                                    corsHeaders,
                                    ByteArrayInputStream(ByteArray(0)),
                                )
                            }
                        }
                    }
                    loadUrl("https://nasost.local/3d/index.html")
                }
            },
        )
    }
}

@Composable
private fun CockpitTelemetryPanel(
    state: NasOstUiState,
    headingDeg: Float,
    modifier: Modifier = Modifier,
    onToggleCompassRotation: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenPosts: () -> Unit,
    onOpenTeam: () -> Unit,
    onCenterGps: () -> Unit,
    onOpenQuickAction: () -> Unit,
    onOpenLayers: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val panelBg = Color(0xFF101812)
    val cardBg = Color(0xFF18231B)
    val cardBorder = Color(0x24FFFFFF)
    val greenAccent = Color(0xFF4ADE80)
    val amberAccent = Color(0xFFF59E0B)
    val orangeBg = Color(0xFFF97316)

    Surface(
        modifier = modifier,
        color = panelBg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top handle & title
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(greenAccent.copy(alpha = 0.7f)),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "AKTIV JAKTMODUS • LIVE TELEMETRI",
                    color = Color(0xFF9CA3AF),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }

            // Row 1: Compass/Weather Card + Boundary Arc Gauge Card
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Card 1: Compass + Yr Wind + Temp + Altitude
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onToggleCompassRotation),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val wind = state.windInfo
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenWeather)
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (wind != null) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = null,
                                        tint = Color(0xFFD1D5DB),
                                        modifier = Modifier
                                            .size(11.dp)
                                            .rotate(wind.blowingToDeg),
                                    )
                                }
                                YrBadge(modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (wind != null) String.format(Locale.US, "%.1f m/s", wind.speedMs) else "Yr",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        // Large Compass Dial
                        val degInt = ((headingDeg.toInt() % 360) + 360) % 360
                        val cardinal = when (((degInt + 22) / 45) % 8) {
                            0 -> "N"
                            1 -> "NØ"
                            2 -> "Ø"
                            3 -> "SØ"
                            4 -> "S"
                            5 -> "SV"
                            6 -> "V"
                            else -> "NV"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                        Box(
                            modifier = Modifier.size(72.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f - 3.dp.toPx()
                                val c = Offset(size.width / 2f, size.height / 2f)
                                drawCircle(
                                    color = Color(0xFF0E1510),
                                    radius = r,
                                    center = c,
                                )
                                drawCircle(
                                    color = if (state.compassRotationEnabled) greenAccent else Color(0x44FFFFFF),
                                    radius = r,
                                    center = c,
                                    style = Stroke(width = if (state.compassRotationEnabled) 2.dp.toPx() else 1.2.dp.toPx()),
                                )
                                for (i in 0 until 36) {
                                    val rad = Math.toRadians((i * 10.0) - headingDeg)
                                    val isMajor = i % 9 == 0
                                    val innerR = r - (if (isMajor) 6.dp.toPx() else 3.dp.toPx())
                                    drawLine(
                                        color = if (isMajor) Color.White else Color(0x55FFFFFF),
                                        start = Offset(c.x + innerR * sin(rad).toFloat(), c.y - innerR * cos(rad).toFloat()),
                                        end = Offset(c.x + r * sin(rad).toFloat(), c.y - r * cos(rad).toFloat()),
                                        strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                                    )
                                }
                                val tri = Path().apply {
                                    moveTo(c.x, 1.dp.toPx())
                                    lineTo(c.x - 4.dp.toPx(), 7.dp.toPx())
                                    lineTo(c.x + 4.dp.toPx(), 7.dp.toPx())
                                    close()
                                }
                                drawPath(tri, color = greenAccent)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${degInt}°",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 17.sp,
                                )
                                Text(
                                    text = cardinal,
                                    color = Color(0xFFA7B8AC),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val tempStr = state.windInfo?.let { String.format(Locale.US, "%.0f°C", it.temperatureC) } ?: "--°C"
                            val altStr = state.currentAltitudeMeters?.let { "$it moh." } ?: "-- moh."
                            Text(tempStr, color = Color(0xFFD1D5DB), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text(altStr, color = Color(0xFFD1D5DB), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Card 2: Boundary Arc Gauge + Terrain Status
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                ) {
                    val status = state.terrainStatus
                    val distM = when (status) {
                        is TerrainStatus.Inside -> status.distanceToBoundaryMeters
                        is TerrainStatus.Outside -> status.distanceToTerrainMeters
                        TerrainStatus.Unknown -> null
                    }
                    val isOutside = status is TerrainStatus.Outside
                    val isClose = status is TerrainStatus.Inside && status.distanceToBoundaryMeters <= 50
                    val gaugeColor = when {
                        isOutside -> Color(0xFFEF4444)
                        isClose -> amberAccent
                        else -> greenAccent
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(86.dp)) {
                                val strokePx = 6.dp.toPx()
                                val arcSize = androidx.compose.ui.geometry.Size(
                                    size.width - strokePx,
                                    size.height - strokePx,
                                )
                                val topLeft = Offset(strokePx / 2f, strokePx / 2f + 6.dp.toPx())
                                drawArc(
                                    color = Color(0x28FFFFFF),
                                    startAngle = 150f,
                                    sweepAngle = 240f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                                )
                                val fraction = when {
                                    distM == null -> 0.1f
                                    isOutside -> 1f
                                    else -> (1f - (distM / 200f)).coerceIn(0.15f, 0.95f)
                                }
                                drawArc(
                                    color = gaugeColor,
                                    startAngle = 150f,
                                    sweepAngle = 240f * fraction,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 10.dp),
                            ) {
                                Text(
                                    text = if (distM != null) "$distM m" else "-- m",
                                    color = gaugeColor,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = if (isOutside) "fra grense" else "til grense",
                                    color = Color(0xFFD1D5DB),
                                    fontSize = 10.sp,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = when {
                                isOutside -> Color(0xFF7F1D1D)
                                isClose -> Color(0xFF451A03)
                                else -> Color(0xFF1A3A24)
                            },
                            border = BorderStroke(1.dp, gaugeColor.copy(alpha = 0.6f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (isOutside || isClose) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = gaugeColor,
                                        modifier = Modifier.size(11.dp),
                                    )
                                }
                                Text(
                                    text = when {
                                        isOutside -> "UTENFOR TERGENG"
                                        isClose -> "GRENSEVARSEL"
                                        else -> "TERRENG OK"
                                    }.replace("TERGENG", "TERRENG"),
                                    color = gaugeColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        val terrainText = when (status) {
                            is TerrainStatus.Inside -> "Innenfor (${status.matrikkelnummer})"
                            is TerrainStatus.Outside -> "Utenfor terreng"
                            TerrainStatus.Unknown -> "Søker terreng…"
                        }
                        Text(
                            text = terrainText,
                            color = Color(0xFFD1D5DB),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Row 2: Team Status Card + Orange Action Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Card 3: Jaktlag active & connection
                val members = if (state.showLiveData) state.teamMembers else emptyList()
                val onPostCount = members.count { it.status == HunterStatus.PA_POST.label } +
                    (if (state.teamSyncEnabled && state.hunterStatus == HunterStatus.PA_POST) 1 else 0)
                val movingCount = members.count { it.status == HunterStatus.GAR_PA_LOS.label } +
                    (if (state.teamSyncEnabled && state.hunterStatus == HunterStatus.GAR_PA_LOS) 1 else 0)
                val totalActive = onPostCount + movingCount

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenTeam),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "JAKTLAG: $totalActive AKTIVE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(greenAccent))
                            Text(
                                "$onPostCount post",
                                color = Color(0xFFD1D5DB),
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Box(Modifier.size(5.dp).clip(CircleShape).background(amberAccent))
                            Text(
                                "$movingCount beveg.",
                                color = Color(0xFFD1D5DB),
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (state.teamSyncEnabled) "Tilkoblet" else "Offline",
                                color = if (state.teamSyncEnabled) greenAccent else Color(0xFF9CA3AF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Canvas(modifier = Modifier.width(44.dp).height(14.dp)) {
                                val pts = listOf(0.8f, 0.45f, 0.65f, 0.25f)
                                val stepX = size.width / (pts.size - 1)
                                for (i in 0 until pts.size - 1) {
                                    drawLine(
                                        color = if (state.teamSyncEnabled) greenAccent else Color(0xFF6B7280),
                                        start = Offset(i * stepX, pts[i] * size.height),
                                        end = Offset((i + 1) * stepX, pts[i + 1] * size.height),
                                        strokeWidth = 1.6.dp.toPx(),
                                    )
                                }
                                pts.forEachIndexed { idx, y ->
                                    drawCircle(
                                        color = if (state.teamSyncEnabled) greenAccent else Color(0xFF6B7280),
                                        radius = 2.dp.toPx(),
                                        center = Offset(idx * stepX, y * size.height),
                                    )
                                }
                            }
                        }
                    }
                }

                // Card 4: Orange Action Card
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenQuickAction),
                    shape = RoundedCornerShape(14.dp),
                    color = orangeBg,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = null,
                            tint = Color(0xFF431407),
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (state.showOwnTrack) Color(0xFFDC2626) else Color(0xFF431407)),
                                )
                                Text(
                                    text = if (state.showOwnTrack) "SPORING AKTIV" else "SPORING KLAR",
                                    color = Color(0xFF431407),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Text(
                                text = "START SPORING /\nNY POST",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 12.sp,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            // Bottom Navigation Bar integrated at bottom of Cockpit
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BottomBarIcon(
                        icon = Icons.Default.LocationOn,
                        label = "Poster",
                        onClick = onOpenPosts,
                    )
                    BottomBarIcon(
                        icon = Icons.Default.Group,
                        label = "Jaktlag",
                        badgeCount = state.unreadChatCount,
                        highlighted = state.teamSyncEnabled || state.unreadChatCount > 0,
                        onClick = onOpenTeam,
                    )
                    Surface(
                        onClick = onCenterGps,
                        shape = CircleShape,
                        color = Color(0xFF0E1510),
                        border = BorderStroke(1.5.dp, Color(0x55FFFFFF)),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Sentrer GPS",
                                tint = greenAccent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    BottomBarIcon(
                        icon = Icons.Default.Layers,
                        label = "Kartlag",
                        onClick = onOpenLayers,
                    )
                    BottomBarIcon(
                        icon = Icons.Default.Settings,
                        label = "Innst.",
                        onClick = onOpenSettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean = false,
    badgeCount: Int = 0,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) Color(0xFF4ADE80) else Color.White,
                modifier = Modifier.size(22.dp),
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(99).toString(),
                        color = Color(0xFF052E16),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
        Text(
            text = label,
            color = if (highlighted) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun HudCompassDial(
    headingDeg: Float,
    rotationEnabled: Boolean,
    onClick: () -> Unit,
) {
    val degInt = ((headingDeg.toInt() % 360) + 360) % 360
    val cardinal = when (((degInt + 22) / 45) % 8) {
        0 -> "N"
        1 -> "NØ"
        2 -> "Ø"
        3 -> "SØ"
        4 -> "S"
        5 -> "SV"
        6 -> "V"
        else -> "NV"
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFF102015))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 2.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = if (rotationEnabled) Color(0xFF4ADE80) else Color(0x55FFFFFF),
                radius = radius,
                center = center,
                style = Stroke(width = if (rotationEnabled) 1.8.dp.toPx() else 1.dp.toPx()),
            )
            // Small tick marks around the dial
            for (i in 0 until 24) {
                val angleRad = Math.toRadians((i * 15.0) - headingDeg)
                val isMajor = i % 6 == 0
                val innerR = radius - (if (isMajor) 4.dp.toPx() else 2.dp.toPx())
                val sx = center.x + innerR * sin(angleRad).toFloat()
                val sy = center.y - innerR * cos(angleRad).toFloat()
                val ex = center.x + radius * sin(angleRad).toFloat()
                val ey = center.y - radius * cos(angleRad).toFloat()
                drawLine(
                    color = if (isMajor) Color(0xCCFFFFFF) else Color(0x44FFFFFF),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                )
            }
            // Top green pointer triangle
            val tri = Path().apply {
                moveTo(center.x, 2.dp.toPx())
                lineTo(center.x - 3.dp.toPx(), 7.dp.toPx())
                lineTo(center.x + 3.dp.toPx(), 7.dp.toPx())
                close()
            }
            drawPath(tri, color = Color(0xFF4ADE80))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${degInt}°",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 12.sp,
            )
            Text(
                text = cardinal,
                color = Color(0xFFA7B8AC),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 10.sp,
            )
        }
    }
}

@Composable
private fun TeamStatusPill(
    state: NasOstUiState,
    onClick: () -> Unit,
) {
    val members = if (state.showLiveData) state.teamMembers else emptyList()
    val onPostCount = members.count { it.status == HunterStatus.PA_POST.label } +
        (if (state.teamSyncEnabled && state.hunterStatus == HunterStatus.PA_POST) 1 else 0)
    val movingCount = members.count { it.status == HunterStatus.GAR_PA_LOS.label } +
        (if (state.teamSyncEnabled && state.hunterStatus == HunterStatus.GAR_PA_LOS) 1 else 0)

    val text = when {
        !state.showLiveData -> "Live-data skjult"
        onPostCount > 0 || movingCount > 0 -> "Jaktlag: $onPostCount på post • $movingCount i bevegelse"
        state.teamSyncEnabled -> "Jaktlag: ${state.hunterStatus.label}"
        else -> "Jaktlag: Trykk for å koble til"
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xEB1A2D1F),
        border = BorderStroke(1.dp, Color(0x2EFFFFFF)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4ADE80)),
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF38BDF8)),
            )
            Text(
                text = text,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HudScaleBar(
    zoomLevel: Double,
    latitude: Double,
) {
    val density = LocalDensity.current
    val maxWidthPx = with(density) { 104.dp.toPx() }
    val metersPerPixel = 156543.03392 * cos(Math.toRadians(latitude)) / Math.pow(2.0, zoomLevel)
    val maxMeters = metersPerPixel * maxWidthPx

    val niceSteps = listOf(10, 20, 50, 100, 200, 400, 500, 800, 1000, 2000, 5000, 10000, 20000)
    val chosenMeters = niceSteps.lastOrNull { it <= maxMeters } ?: 10
    val barWidthDp = with(density) { (chosenMeters / metersPerPixel).toFloat().coerceIn(36f, 120f).toDp() }
    val label = if (chosenMeters >= 1000) {
        val km = chosenMeters / 1000.0
        if (km % 1.0 == 0.0) "${km.toInt()} km" else String.format(Locale("nb", "NO"), "%.1f km", km)
    } else if (chosenMeters == 800) {
        "0,8 km"
    } else {
        "$chosenMeters m"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0x73000000))
            .padding(horizontal = 6.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Canvas(modifier = Modifier.width(barWidthDp).height(5.dp)) {
            val stroke = 1.6.dp.toPx()
            drawLine(Color.White, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = stroke)
            drawLine(Color.White, Offset(size.width, 0f), Offset(size.width, size.height), strokeWidth = stroke)
            drawLine(Color.White, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = stroke)
        }
    }
}

@Composable
private fun QuickActionSheetContent(
    isTracking: Boolean = true,
    gloveMode: Boolean = false,
    onToggleTracking: () -> Unit = {},
    onOpenQuota: () -> Unit = {},
    onLogWildlife: () -> Unit,
    onNewPostHere: () -> Unit,
    onNewPostAtMapCenter: () -> Unit,
    onNewPlaceAtGps: () -> Unit = {},
    onNewPlaceAtCenter: () -> Unit = {},
    onQuickShotHelp: () -> Unit,
    onQuickTracking: () -> Unit,
    alertPostCount: Int = 0,
    onClearAlerts: () -> Unit = {},
) {
    val btnHeight = if (gloveMode) 56.dp else 44.dp
    val btnFontSize = if (gloveMode) 15.sp else 13.sp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Lag post/Stedsnavn", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Button(
            onClick = onLogWildlife,
            modifier = Modifier
                .fillMaxWidth()
                .height(btnHeight),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD97706),
            ),
        ) {
            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logg sett vilt (Elg / Hjort / Rådyr)", fontSize = btnFontSize, fontWeight = FontWeight.Bold)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onToggleTracking,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isTracking) Color(0xFF1F4B2C) else Color(0xFFF97316),
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = if (isTracking) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isTracking) "Stopp sporing" else "Start sporing",
                    fontSize = btnFontSize,
                    fontWeight = FontWeight.Bold,
                )
            }
            OutlinedButton(
                onClick = onOpenQuota,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
            ) {
                Text("Kvote & Felling", fontSize = btnFontSize, fontWeight = FontWeight.Bold)
            }
        }
        Button(
            onClick = onNewPostHere,
            modifier = Modifier
                .fillMaxWidth()
                .height(btnHeight),
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Lagre post / observasjon på min GPS", fontSize = btnFontSize)
        }
        OutlinedButton(
            onClick = onNewPostAtMapCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(btnHeight),
        ) {
            Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Lagre post i kartsenter", fontSize = btnFontSize)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onNewPlaceAtGps,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
            ) {
                Text("+ Stedsnavn (GPS)", fontSize = if (gloveMode) 13.sp else 12.sp)
            }
            OutlinedButton(
                onClick = onNewPlaceAtCenter,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
            ) {
                Text("+ Stedsnavn (kart)", fontSize = if (gloveMode) 13.sp else 12.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onQuickShotHelp,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB91C1C),
                ),
            ) {
                Text("Skutt / Hjelp", fontSize = btnFontSize, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onQuickTracking,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
            ) {
                Text("Ettersøk", fontSize = btnFontSize, fontWeight = FontWeight.SemiBold)
            }
        }
        if (alertPostCount > 0) {
            OutlinedButton(
                onClick = onClearAlerts,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(btnHeight),
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFEF4444))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Fjern SOS / varsel-punkter ($alertPostCount)", color = Color(0xFFEF4444), fontSize = btnFontSize)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun YrBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(19.dp)
            .clip(CircleShape)
            .background(Color(0xFF00B9F1)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Yr",
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun YrBadgeButton(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF233A29),
        border = BorderStroke(1.dp, Color(0x26FFFFFF)),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            YrBadge()
            Text(
                text = "Vær",
                fontSize = 12.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun WindPill(wind: WindInfo, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF233A29),
        border = BorderStroke(1.dp, Color(0x26FFFFFF)),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            YrBadge(modifier = Modifier.size(17.dp))
            Text(
                text = String.format(Locale.US, "%.1f m/s", wind.speedMs),
                fontSize = 11.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
            Icon(
                imageVector = Icons.Default.Navigation,
                contentDescription = "Værmelding fra Yr",
                modifier = Modifier
                    .size(12.dp)
                    .rotate(wind.blowingToDeg),
                tint = Color(0xFFD1D5DB),
            )
            Text(
                text = String.format(Locale.US, "%.0f°", wind.temperatureC),
                fontSize = 11.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun WeatherSheetContent(
    wind: WindInfo?,
    sun: SunInfo?,
    windShiftWarning: String? = null,
    legalShootingWindow: String? = null,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Værmelding (Yr / MET)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (wind != null) {
                    Text(
                        text = "${weatherLabelFromSymbol(wind.symbolCode)} • ${String.format(Locale.US, "%.1f", wind.temperatureC)}°C • Vind ${String.format(Locale.US, "%.1f", wind.speedMs)} m/s fra ${wind.cardinalFrom}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (sun != null) {
                    Text(
                        text = "Sol opp: ${sun.sunriseTime} • Sol ned: ${sun.sunsetTime}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (legalShootingWindow != null) {
                    Text(
                        text = "Lovlig skytelys: $legalShootingWindow",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF4ADE80),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            TextButton(onClick = onRefresh) {
                Text("Oppdater")
            }
        }

        if (windShiftWarning != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF78350F),
                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(18.dp))
                    Text(
                        text = windShiftWarning,
                        color = Color(0xFFFEF3C7),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        if (wind == null || wind.hourly.isEmpty()) {
            Text(
                text = "Ingen værdata hentet ennå. Sjekk mobildekning og trykk «Oppdater».",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(wind.hourly) { item ->
                    val timeLabel = formatIsoHour(item.timeIso)
                    val blowDeg = ((item.windFromDeg + 180.0) % 360.0).toFloat()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(56.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = weatherLabelFromSymbol(item.symbolCode),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (item.precipitationMm > 0.0) {
                                    Text(
                                        text = String.format(Locale.US, "Nedbør: %.1f mm", item.precipitationMm),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Navigation,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .rotate(blowDeg),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f m/s", item.windSpeedMs),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.0f°", item.temperatureC),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(34.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatIsoHour(iso: String): String {
    val tIdx = iso.indexOf('T')
    return if (tIdx >= 0 && iso.length >= tIdx + 6) {
        iso.substring(tIdx + 1, tIdx + 6)
    } else {
        iso
    }
}

private fun weatherLabelFromSymbol(symbol: String): String {
    val base = symbol.substringBefore('_')
    return when (base) {
        "clearsky" -> "Klarvær"
        "fair" -> "Lettskyet"
        "partlycloudy" -> "Delvis skyet"
        "cloudy" -> "Skyet"
        "fog" -> "Tåke"
        "lightrain", "lightrainshowers" -> "Lett regn"
        "rain", "rainshowers" -> "Regn"
        "heavyrain", "heavyrainshowers" -> "Kraftig regn"
        "sleet", "lightsleet", "heavysleet", "sleetshowers" -> "Sludd"
        "lightsnow", "lightsnowshowers" -> "Lett snø"
        "snow", "snowshowers" -> "Snø"
        "heavysnow", "heavysnowshowers" -> "Kraftig snø"
        else -> if (base.isBlank()) "Vær" else base
    }
}

@Composable
private fun MeasureCard(
    points: List<LatLon>,
    measureLabel: String?,
    elevationProfile: ElevationProfile?,
    isFetchingElevation: Boolean,
    currentGps: LatLon?,
    modifier: Modifier = Modifier,
    onAddGpsStart: (Double, Double) -> Unit,
    onPickPlaces: () -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
) {
    val totalMeters = remember(points) {
        var sum = 0.0
        for (i in 0 until points.lastIndex) {
            sum += distanceMeters(points[i], points[i + 1])
        }
        sum
    }
    val lastBearing = remember(points) {
        if (points.size >= 2) {
            bearingDegrees(points[points.lastIndex - 1], points.last())
        } else {
            null
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF18231B),
            contentColor = Color.White,
        ),
        border = BorderStroke(1.dp, Color(0x2EFFFFFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = measureLabel ?: "Avstandsmåler (${points.size} punkt)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    val distText = if (totalMeters >= 1000) {
                        String.format(Locale.US, "%.2f km", totalMeters / 1000.0)
                    } else {
                        "${totalMeters.toInt()} m"
                    }
                    val bearingText = lastBearing?.let { deg ->
                        " • ${deg.toInt()}° (${cardinalFromDeg(deg)})"
                    }.orEmpty()
                    Text(
                        text = if (points.size < 2) {
                            "Trykk på kartet eller velg stedsnavn"
                        } else {
                            "Avstand: $distText$bearingText"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (isFetchingElevation) {
                        Text(
                            text = "Beregner høydemeter…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (elevationProfile != null) {
                        val sign = if (elevationProfile.netDiffMeters >= 0) "+" else ""
                        Text(
                            text = "Høyde: ${elevationProfile.startMeters} → ${elevationProfile.endMeters} moh. ($sign${elevationProfile.netDiffMeters} m) • ↗ +${elevationProfile.totalGainMeters} m / ↘ -${elevationProfile.totalLossMeters} m",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Lukk måling")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = onPickPlaces,
                    modifier = Modifier.weight(1.15f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Text("Stedsnavn", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                }
                if (currentGps != null) {
                    OutlinedButton(
                        onClick = { onAddGpsStart(currentGps.lat, currentGps.lon) },
                        modifier = Modifier.weight(1.1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        Text("+ Min GPS", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                    }
                }
                OutlinedButton(
                    onClick = onClear,
                    enabled = points.isNotEmpty(),
                    modifier = Modifier.weight(0.75f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Text("Tøm", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
private fun PlaceToPlaceMeasureDialog(
    places: List<CustomPlaceName>,
    posts: List<HuntingPost>,
    currentGps: LatLon?,
    onDismiss: () -> Unit,
    onCalculate: (label: String, from: LatLon, to: LatLon) -> Unit,
) {
    val allChoices = remember(places, posts, currentGps) {
        buildList {
            if (currentGps != null) add("Min GPS" to currentGps)
            places.sortedBy { it.name.lowercase() }.forEach { add(it.name to LatLon(it.lat, it.lon)) }
            posts.forEach { add("${it.category.label}: ${it.name}" to LatLon(it.lat, it.lon)) }
        }
    }
    var pickingForFrom by remember { mutableStateOf(true) }
    var search by remember { mutableStateOf("") }
    var fromItem by remember { mutableStateOf<Pair<String, LatLon>?>(allChoices.firstOrNull()) }
    var toItem by remember { mutableStateOf<Pair<String, LatLon>?>(null) }

    val filtered = remember(allChoices, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) allChoices.take(60)
        else allChoices.filter { it.first.lowercase().contains(q) }.take(60)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF18231B),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFE4ECE7),
        title = { Text("Mål avstand & høyde") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = pickingForFrom,
                        onClick = { pickingForFrom = true },
                        label = { Text("Fra: ${fromItem?.first ?: "Velg"}") },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = !pickingForFrom,
                        onClick = { pickingForFrom = false },
                        label = { Text("Til: ${toItem?.first ?: "Velg"}") },
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Søk f.eks. Dassen eller Sveinsmyrane") },
                    singleLine = true,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(filtered) { item ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (pickingForFrom) {
                                        fromItem = item
                                        pickingForFrom = false
                                    } else {
                                        toItem = item
                                    }
                                    search = ""
                                },
                        ) {
                            Text(
                                text = item.first,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = fromItem != null && toItem != null,
                onClick = {
                    val f = fromItem ?: return@Button
                    val t = toItem ?: return@Button
                    onCalculate("${f.first} → ${t.first}", f.second, t.second)
                },
            ) {
                Text("Beregn")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Avbryt")
            }
        },
    )
}

@Composable
private fun TerrainStatusBanner(status: TerrainStatus) {
    when (status) {
        TerrainStatus.Unknown -> Unit
        is TerrainStatus.Inside -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF14532D).copy(alpha = 0.92f),
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Innenfor jaktterreng (${status.matrikkelnummer}) • ${status.distanceToBoundaryMeters} m til grense",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        is TerrainStatus.Outside -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFB91C1C).copy(alpha = 0.95f),
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color.White,
                    )
                    Text(
                        text = "ADVARSEL: Du er utenfor jaktterrenget! (${status.distanceToTerrainMeters} m fra grense)",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedPropertyCard(
    property: PropertyInfo,
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    onSavePost: () -> Unit,
    onShare: () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF18231B),
            contentColor = Color.White,
        ),
        border = BorderStroke(1.dp, Color(0x2EFFFFFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = property.fullLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = buildString {
                            if (property.matrikkelnummertekst.isNotBlank()) {
                                append("Matrikkel ${property.matrikkelnummertekst} • ")
                            }
                            append(
                                String.format(
                                    Locale.US,
                                    "%.5f, %.5f",
                                    property.latitude,
                                    property.longitude,
                                ),
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Lukk")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSavePost,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lagre post")
                }
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Del med laget")
                }
            }
        }
    }
}

@Composable
private fun LayersSheetContent(
    state: NasOstUiState,
    onSelectBaseLayer: (KartverketBaseLayer) -> Unit,
    onToggleNilsTerrain: (Boolean) -> Unit,
    onToggleGunnarTerrain: (Boolean) -> Unit,
    onToggleBoundaries: (Boolean) -> Unit,
    onToggleIds: (Boolean) -> Unit,
    onTogglePoints: (Boolean) -> Unit,
    onTogglePlaceNamesOnFlyfoto: (Boolean) -> Unit,
    onToggleContoursOnFlyfoto: (Boolean) -> Unit,
    onToggleForestRoads: (Boolean) -> Unit,
    onToggleLidarTrails: (Boolean) -> Unit,
    onToggleScentCone: (Boolean) -> Unit,
    onToggleDistanceRings: (Boolean) -> Unit,
    onToggleOwnTrack: (Boolean) -> Unit,
    onClearOwnTrack: () -> Unit,
    onTogglePostLabels: (Boolean) -> Unit,
    onToggleCustomPlaceNames: (Boolean) -> Unit,
    onAddCustomPlaceAtCenter: () -> Unit,
    onSyncPlacesToCloud: () -> Unit,
    onFetchPlacesFromCloud: () -> Unit,
    onExportPlacesFile: () -> Unit,
    onImportPlacesFile: () -> Unit,
    onRefreshAll: () -> Unit,
    onCenterOnTerrain: () -> Unit,
) {
    val cardBg = Color(0xFF18231B)
    val cardBorder = Color(0x24FFFFFF)
    val greenAccent = Color(0xFF4ADE80)
    val orangeAccent = Color(0xFFF97316)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "KARTLAG & BAKGRUNN",
            color = Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )

        // 1. Bakgrunnskart (2-column dark cards)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KartverketBaseLayer.entries.chunked(2).forEach { rowLayers ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowLayers.forEach { layer ->
                        val selected = state.baseLayer == layer
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) Color(0xFF1F3826) else cardBg,
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) greenAccent else cardBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectBaseLayer(layer) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) greenAccent else Color(0x44FFFFFF)),
                                )
                                Text(
                                    text = layer.label.replace(" (Kartverket)", ""),
                                    color = if (selected) Color.White else Color(0xFFD1D5DB),
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (rowLayers.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. NåsØst jaktterreng card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "NÅSØST JAKTTERRENG (DRANGEDAL)",
                    color = greenAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                )
                DarkLayerToggleRow("Marker 7/5, 7/33, 7/34 (Nils)", state.showNilsTerrain, onToggleNilsTerrain)
                DarkLayerToggleRow("Marker 7/6 (Gunnar)", state.showGunnarTerrain, onToggleGunnarTerrain)
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedButton(
                    onClick = onCenterOnTerrain,
                    border = BorderStroke(1.dp, greenAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Gå til NåsØst jaktterreng", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 3. Stedsnavn & deling card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "STEDSNAVN & LAGSYNK",
                    color = greenAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                )
                DarkLayerToggleRow("Detaljerte stedsnavn (${state.customPlaceNames.size})", state.showCustomPlaceNames, onToggleCustomPlaceNames)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onSyncPlacesToCloud,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = orangeAccent),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Del navn (sky)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onFetchPlacesFromCloud,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Hent fra laget", color = Color.White, fontSize = 12.sp)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onAddCustomPlaceAtCenter,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("+ Nytt navn", color = Color.White, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onRefreshAll,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Oppdater nå", color = greenAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportPlacesFile,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Del fil (.json)", color = Color(0xFFD1D5DB), fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onImportPlacesFile,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Importer JSON/GPX", color = Color(0xFFD1D5DB), fontSize = 11.sp)
                    }
                }
                if (state.isSyncingPlaces) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = greenAccent)
                }
                state.placesSyncStatus?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1F3826),
                        border = BorderStroke(1.dp, greenAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = msg,
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        // 4. Eiendomsdata, veier & sporing card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "OVERLEGG & SPORING",
                    color = greenAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                )
                DarkLayerToggleRow("Eiendomsgrenser (teig)", state.showBoundaries, onToggleBoundaries)
                DarkLayerToggleRow("Gnr/Bnr-nummer på kartet", state.showPropertyIds, onToggleIds)
                DarkLayerToggleRow("Grensepunkter", state.showBoundaryPoints, onTogglePoints)
                DarkLayerToggleRow("Stedsnavn på flyfoto", state.showPlaceNamesOnFlyfoto, onTogglePlaceNamesOnFlyfoto)
                DarkLayerToggleRow("Høydekoter på flyfoto", state.showContoursOnFlyfoto, onToggleContoursOnFlyfoto)
                DarkLayerToggleRow("Skogsbilveier og traktorveier", state.showForestRoads, onToggleForestRoads)
                DarkLayerToggleRow("LiDAR-traktorveier (offline)", state.showLidarTrails, onToggleLidarTrails)
                DarkLayerToggleRow("Vitringskjegle (vind/lukt)", state.showScentCone, onToggleScentCone)
                DarkLayerToggleRow("Avstandsringer (75–400 m)", state.showDistanceRings, onToggleDistanceRings)
                DarkLayerToggleRow("Vis mitt spor", state.showOwnTrack, onToggleOwnTrack)
                DarkLayerToggleRow("Vis navn på poster & jegere", state.showPostLabels, onTogglePostLabels)
                if (state.ownTrack.isNotEmpty() || state.currentAltitudeMeters != null) {
                    val km = String.format(Locale.US, "%.2f km", state.ownTrackDistanceMeters / 1000.0)
                    val alt = state.currentAltitudeMeters?.let { "$it moh" } ?: "-- moh"
                    Text(
                        text = "Tur i dag: $km • Høyde: $alt",
                        fontSize = 12.sp,
                        color = greenAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (state.ownTrack.isNotEmpty()) {
                    TextButton(onClick = onClearOwnTrack) {
                        Text("Tøm mitt spor (${state.ownTrack.size} punkt)", color = Color(0xFFFCA5A5))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DarkLayerToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontSize = 13.sp,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF052E16),
                checkedTrackColor = Color(0xFF4ADE80),
                uncheckedThumbColor = Color(0xFF9CA3AF),
                uncheckedTrackColor = Color(0xFF101812),
                uncheckedBorderColor = Color(0x44FFFFFF),
            ),
        )
    }
}

@Composable
private fun SettingsSheetContent(
    state: NasOstUiState,
    onSelectLayout: (HudLayout) -> Unit,
    onToggleLiveData: (Boolean) -> Unit,
    onToggleCurrentPropertyLine: (Boolean) -> Unit,
    onToggleTerrainStatusBanner: (Boolean) -> Unit,
    onToggleOutOfBoundsAlert: (Boolean) -> Unit,
    onToggleChatNotifications: (Boolean) -> Unit,
    onToggleBatterySaver: (Boolean) -> Unit,
    onToggleTwilight: (Boolean) -> Unit,
    onToggleGloveMode: (Boolean) -> Unit,
    onToggleShowScreenLockButton: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Innstillinger", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            text = "Velg layout (lagres automatisk)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFB4C6BA),
        )
        HudLayout.entries.forEach { layout ->
            val selected = state.hudLayout == layout
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) Color(0xFF1F4B2C) else Color(0xFF18231B),
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) Color(0xFF4ADE80) else Color(0x2EFFFFFF),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectLayout(layout) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelectLayout(layout) },
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(layout.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(layout.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB4C6BA))
                    }
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0x22FFFFFF))
        DarkLayerToggleRow("Hanskemodus (store knapper ≥ 52 dp)", state.gloveMode, onToggleGloveMode)
        DarkLayerToggleRow("Vis skjermlås-knapp på kartet", state.showScreenLockButton, onToggleShowScreenLockButton)
        DarkLayerToggleRow("Vis live-data (vær, jaktlag, oppslag)", state.showLiveData, onToggleLiveData)
        DarkLayerToggleRow("Vis posisjonslinje (Du står på…)", state.showCurrentPropertyLine, onToggleCurrentPropertyLine)
        DarkLayerToggleRow("Vis terrengstatus (innenfor/utenfor)", state.showTerrainStatusBanner, onToggleTerrainStatusBanner)
        DarkLayerToggleRow("Advarsel utenfor terreng (vibrasjon)", state.outOfBoundsAlertEnabled, onToggleOutOfBoundsAlert)
        DarkLayerToggleRow("Varsle ved ny lag-melding", state.chatNotificationsEnabled, onToggleChatNotifications)
        DarkLayerToggleRow("Batterisparing på post (sjeldnere GPS)", state.batterySaverOnPost, onToggleBatterySaver)
        DarkLayerToggleRow("Skumringsmodus (rødt nattfilter)", state.twilightMode, onToggleTwilight)
        OutlinedButton(
            onClick = onResetDefaults,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Tilbakestill layout og kartlag til standard")
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0x22FFFFFF))
        Text(
            text = "Alle layout- og kartvalg lagres automatisk. Laget av Nils Naas 2026",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFB4C6BA),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun LayerToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SearchSheetContent(
    state: NasOstUiState,
    onSearch: (String) -> Unit,
    onSelectResult: (no.nils.nasost.data.SearchResult) -> Unit,
) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Søk sted, adresse eller gnr/bnr", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            text = "Tips: Skriv stedsnavn, adresse, «4016 7/5» eller bare «7/5» i aktiv kommune.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("F.eks. Drangedal eller 7/5") },
            )
            Button(
                onClick = { onSearch(query) },
                enabled = !state.isSearching && query.isNotBlank(),
            ) {
                if (state.isSearching) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Søk")
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(state.searchResults) { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectResult(item) },
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(item.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        if (item.subtitle.isNotBlank()) {
                            Text(
                                item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HuntingPostsSheetContent(
    posts: List<HuntingPost>,
    onGoToPost: (HuntingPost) -> Unit,
    onSharePost: (HuntingPost) -> Unit,
    onDeletePost: (String) -> Unit,
    onClearAlertPosts: () -> Unit,
    onExportAll: () -> Unit,
    onImportFile: () -> Unit,
    onSyncToCloud: () -> Unit,
    onFetchFromCloud: () -> Unit,
    onImportGpx: () -> Unit,
) {
    val timeFormat = remember { SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Lagrede poster & skuddplasser (${posts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onSyncToCloud,
                enabled = posts.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) {
                Text("Del poster i sky")
            }
            OutlinedButton(
                onClick = onFetchFromCloud,
                modifier = Modifier.weight(1f),
            ) {
                Text("Hent fra laget")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onExportAll,
                enabled = posts.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Fil")
            }
            OutlinedButton(
                onClick = onImportFile,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("JSON")
            }
            OutlinedButton(
                onClick = onImportGpx,
                modifier = Modifier.weight(1f),
            ) {
                Text("GPX-spor")
            }
        }

        val alertCount = posts.count { NasOstViewModel.isAlertPost(it) }
        if (alertCount > 0) {
            OutlinedButton(
                onClick = onClearAlertPosts,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFB91C1C))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Fjern SOS / varsel-punkter ($alertCount)", color = Color(0xFFB91C1C))
            }
        }

        if (posts.isEmpty()) {
            Text(
                text = "Ingen lagrede poster ennå. Hold inne på kartet eller trykk «+» for å legge til jaktpost, skuddplass eller sikkerhetssone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(posts, key = { it.id }) { post ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onGoToPost(post) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${post.category.label}: ${post.name}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                val extra = buildList {
                                    if (post.propertyLabel.isNotBlank()) add(post.propertyLabel)
                                    if (post.category == PostCategory.SKUDDPLASS && post.flightBearingDeg != null) {
                                        add("Flukt: ${post.flightBearingDeg.toInt()}° (${cardinalFromDeg(post.flightBearingDeg.toDouble())})")
                                    }
                                    if (post.note.isNotBlank()) add(post.note)
                                    add(timeFormat.format(Date(post.createdAtMillis)))
                                }.joinToString(" • ")
                                Text(
                                    text = extra,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onSharePost(post) }) {
                                Icon(Icons.Default.Share, contentDescription = "Del post")
                            }
                            IconButton(onClick = { onDeletePost(post.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Slett post")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamSyncSheetContent(
    state: NasOstUiState,
    onApply: (enabled: Boolean, teamCode: String, memberName: String) -> Unit,
    onSetHunterStatus: (HunterStatus) -> Unit,
    onQuickAlert: (String) -> Unit,
    onFlushOutbox: () -> Unit = {},
    onConfigureDog: (enabled: Boolean, url: String, email: String, pass: String) -> Unit,
    onSendChat: (String, String?) -> Unit,
    onClearChat: () -> Unit,
    onJumpToMember: (Double, Double) -> Unit,
) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(state.teamSyncEnabled) }
    var teamCode by remember { mutableStateOf(state.teamCode) }
    var memberName by remember { mutableStateOf(state.memberName) }
    var dogEnabled by remember { mutableStateOf(state.dogTraccarEnabled) }
    var dogUrl by remember { mutableStateOf(state.dogTraccarUrl) }
    var dogEmail by remember { mutableStateOf(state.dogTraccarEmail) }
    var dogPass by remember { mutableStateOf(state.dogTraccarPassword) }
    var showDogConfig by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewRotation by remember { mutableIntStateOf(0) }
    val chatTimeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val cameraFile = remember { File(context.cacheDir, "nasost_chat_photo.jpg") }
    val cameraUri = remember {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cameraFile)
    }
    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success && cameraFile.exists()) {
            val encoded = encodeCompressedJpegBase64(cameraFile)
            if (encoded != null) {
                onSendChat(chatInput, encoded)
                chatInput = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Jaktlag – Live posisjon & chat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            text = "Alle i laget som bruker samme lagkode ser hverandres posisjon og meldinger i sanntid.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = memberName,
            onValueChange = { memberName = it },
            label = { Text("Ditt navn / post (f.eks. Nils)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = teamCode,
            onValueChange = { teamCode = it },
            label = { Text("Lagkode (f.eks. nasost-elg26)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        DarkLayerToggleRow("Koble til jaktlag (posisjon & chat)", enabled) { enabled = it }

        if (state.pendingOutboxCount > 0) {
            OutlinedButton(
                onClick = onFlushOutbox,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Send ventende meldinger (${state.pendingOutboxCount})", color = Color(0xFFFBBF24))
            }
        }

        Button(
            onClick = { onApply(enabled, teamCode, memberName) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Lagre og synkroniser")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HunterStatus.entries.forEach { st ->
                FilterChip(
                    selected = state.hunterStatus == st,
                    onClick = { onSetHunterStatus(st) },
                    label = { Text(st.label, maxLines = 1) },
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onQuickAlert("Skutt vilt – trenger hjelp") },
                modifier = Modifier.weight(1f),
            ) {
                Text("Skutt / Hjelp", maxLines = 1)
            }
            OutlinedButton(
                onClick = { onQuickAlert("Ettersøk pågår") },
                modifier = Modifier.weight(1f),
            ) {
                Text("Ettersøk", maxLines = 1)
            }
        }

        TextButton(onClick = { showDogConfig = !showDogConfig }) {
            Text(if (showDogConfig) "Skjul hundetracker (Traccar)" else "Koble til 4G-hundetracker (Traccar)")
        }

        if (showDogConfig) {
            OutlinedTextField(
                value = dogUrl,
                onValueChange = { dogUrl = it },
                label = { Text("Traccar URL (f.eks. https://...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = dogEmail,
                onValueChange = { dogEmail = it },
                label = { Text("Traccar e-post / brukernavn") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = dogPass,
                onValueChange = { dogPass = it },
                label = { Text("Traccar passord") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            DarkLayerToggleRow("Vis hund på kartet", dogEnabled) { dogEnabled = it }
            Button(
                onClick = { onConfigureDog(dogEnabled, dogUrl, dogEmail, dogPass) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Lagre hundetracker")
            }
        }

        if (state.teamMembers.isNotEmpty()) {
            HorizontalDivider()
            Text("Jegere på nett (${state.teamMembers.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            state.teamMembers.forEach { m ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onJumpToMember(m.lat, m.lon) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(m.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    val mins = ((System.currentTimeMillis() - m.updatedAtMillis) / 60_000L).coerceAtLeast(0)
                    Text(
                        if (mins == 0L) "nå" else "$mins min siden",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (state.teamSyncEnabled) {
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Lag-chat",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClearChat) {
                    Text("Ny chat / Tøm")
                }
            }
            if (state.teamChatMessages.isEmpty()) {
                Text(
                    text = "Ingen meldinger ennå. Skriv en kort melding til laget nedenfor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.teamChatMessages.takeLast(8).forEach { msg ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = "${msg.sender} • ${chatTimeFmt.format(Date(msg.sentAtMillis))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                                val bmp = remember(msg.imageBase64) { decodeBase64Bitmap(msg.imageBase64) }
                                if (bmp != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Bilde fra ${msg.sender}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                previewRotation = 0
                                                previewBitmap = bmp
                                            },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = { takePictureLauncher.launch(cameraUri) }) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = "Ta bilde og send")
                }
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text("Skriv melding til laget…") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    enabled = chatInput.isNotBlank(),
                    onClick = {
                        onSendChat(chatInput, null)
                        chatInput = ""
                    },
                ) {
                    Text("Send")
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    previewBitmap?.let { bmp ->
        Dialog(
            onDismissRequest = { previewBitmap = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { previewBitmap = null },
            ) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Fullskjermbilde",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(previewRotation.toFloat()),
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = { previewRotation = (previewRotation + 90) % 360 }) {
                        Icon(
                            imageVector = Icons.Default.RotateRight,
                            contentDescription = "Roter 90°",
                            tint = Color.White,
                        )
                    }
                    IconButton(onClick = { previewBitmap = null }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Lukk bilde",
                            tint = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewPostDialog(
    point: GeoPoint,
    defaultPropertyLabel: String,
    onDismiss: () -> Unit,
    onSaveAsPlace: ((String) -> Unit)? = null,
    onOpenWildlifeLogger: (() -> Unit)? = null,
    onSave: (
        name: String,
        note: String,
        category: PostCategory,
        flightDeg: Float?,
        sectorDeg: Float?,
        radiusM: Int,
    ) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PostCategory.POST) }
    var isPlaceName by remember { mutableStateOf(false) }
    var flightBearing by remember { mutableFloatStateOf(0f) }
    var useSafeSector by remember { mutableStateOf(false) }
    var safeSectorCenter by remember { mutableFloatStateOf(0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF18231B),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFE4ECE7),
        title = { Text("Lag post/Stedsnavn") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (defaultPropertyLabel.isNotBlank()) {
                    Text(
                        text = "Eiendom: $defaultPropertyLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PostCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = !isPlaceName && category == cat,
                            onClick = {
                                isPlaceName = false
                                category = cat
                            },
                            label = { Text(cat.label) },
                        )
                    }
                    if (onSaveAsPlace != null) {
                        FilterChip(
                            selected = isPlaceName,
                            onClick = { isPlaceName = true },
                            label = { Text("Stedsnavn") },
                        )
                    }
                }

                if (onOpenWildlifeLogger != null && category == PostCategory.VILT_OBSERERT && !isPlaceName) {
                    Button(
                        onClick = onOpenWildlifeLogger,
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD97706),
                        ),
                    ) {
                        Text("Åpne detaljert viltlogger (Elg / Hjort / Rådyr)", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = {
                        Text(
                            if (isPlaceName) {
                                "Stedsnavn (f.eks. Svartmyra)"
                            } else {
                                when (category) {
                                    PostCategory.SKUDDPLASS -> "Beskrivelse (f.eks. Elgku påskutt)"
                                    PostCategory.SIKKERHETSSONE -> "Navn (f.eks. Hytte / vei)"
                                    else -> "Navn (f.eks. Post 4 Myra)"
                                }
                            },
                        )
                    },
                    singleLine = true,
                )

                if (!isPlaceName && category == PostCategory.SKUDDPLASS) {
                    Text(
                        text = "Fluktretning: ${flightBearing.toInt()}° (${cardinalFromDeg(flightBearing.toDouble())})",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFB91C1C),
                    )
                    Slider(
                        value = flightBearing,
                        onValueChange = { flightBearing = it },
                        valueRange = 0f..359f,
                    )
                }

                if (!isPlaceName && category == PostCategory.POST) {
                    DarkLayerToggleRow("Vis trygg skuddsektor (90°)", useSafeSector) { useSafeSector = it }
                    if (useSafeSector) {
                        Text(
                            text = "Skuddretning: ${safeSectorCenter.toInt()}° (${cardinalFromDeg(safeSectorCenter.toDouble())})",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Slider(
                            value = safeSectorCenter,
                            onValueChange = { safeSectorCenter = it },
                            valueRange = 0f..359f,
                        )
                    }
                }

                if (!isPlaceName && category == PostCategory.SIKKERHETSSONE) {
                    Text(
                        text = "Tegner rød sikkerhetssone med 150 m radius på kartet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB91C1C),
                    )
                }

                if (!isPlaceName) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Notat (valgfritt)") },
                        maxLines = 2,
                    )
                }

                Text(
                    text = String.format(Locale.US, "Posisjon: %.5f, %.5f", point.latitude, point.longitude),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isPlaceName || name.isNotBlank(),
                onClick = {
                    if (isPlaceName && onSaveAsPlace != null) {
                        onSaveAsPlace(name.trim())
                    } else {
                        onSave(
                            name,
                            note,
                            category,
                            if (category == PostCategory.SKUDDPLASS) flightBearing else null,
                            if (category == PostCategory.POST && useSafeSector) safeSectorCenter else null,
                            150,
                        )
                    }
                },
            ) {
                Text("Lagre")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Avbryt")
            }
        },
    )
}

@Composable
private fun OfflineDownloadDialog(
    mapView: MapView?,
    terrainBounds: Pair<LatLon, LatLon>,
    onDismiss: () -> Unit,
) {
    var isDownloading by remember { mutableStateOf(false) }
    var progressText by remember { mutableStateOf("Klar til å lagre synlig kartutsnitt eller hele NåsØst-terrenget (zoom 12–16) for bruk uten mobildekning.") }

    fun startDownload(bbox: BoundingBox) {
        val map = mapView ?: return
        isDownloading = true
        progressText = "Laster ned kartfliser…"
        val cacheManager = CacheManager(map)
        cacheManager.downloadAreaAsync(
            map.context,
            bbox,
            12,
            16,
            object : CacheManager.CacheManagerCallback {
                override fun onTaskComplete() {
                    isDownloading = false
                    progressText = "Ferdig! Kartutsnittet er lagret lokalt."
                }

                override fun onTaskFailed(errors: Int) {
                    isDownloading = false
                    progressText = "Nedlasting fullført med $errors feil."
                }

                override fun updateProgress(
                    progress: Int,
                    currentZoomLevel: Int,
                    zoomMin: Int,
                    zoomMax: Int,
                ) {
                    progressText = "Laster ned zoom $currentZoomLevel ($progress fliser)…"
                }

                override fun downloadStarted() {
                    progressText = "Starter nedlasting…"
                }

                override fun setPossibleTilesInArea(total: Int) {
                    progressText = "Laster ned $total kartfliser…"
                }
            },
        )
    }

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        containerColor = Color(0xFF18231B),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFE4ECE7),
        title = { Text("Offline-kart for jakt") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(progressText, style = MaterialTheme.typography.bodyMedium)
                if (isDownloading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                OutlinedButton(
                    enabled = !isDownloading && mapView != null,
                    onClick = {
                        val (sw, ne) = terrainBounds
                        startDownload(BoundingBox(ne.lat, ne.lon, sw.lat, sw.lon))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Last ned hele NåsØst offline")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isDownloading && mapView != null,
                onClick = {
                    val map = mapView ?: return@Button
                    startDownload(map.boundingBox)
                },
            ) {
                Text("Last ned område")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDownloading) {
                Text("Lukk")
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuotaAndHarvestSheetContent(
    quota: TeamQuota,
    records: List<HarvestRecord>,
    currentLat: Double,
    currentLon: Double,
    gloveMode: Boolean = false,
    onUpdateQuota: (TeamQuota) -> Unit,
    onAddRecord: (HarvestRecord) -> Unit,
    onDeleteRecord: (String) -> Unit,
) {
    var species by remember { mutableStateOf("Elg") }
    var category by remember { mutableStateOf("Okse") }
    var weightText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    val timeFmt = remember { SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()) }

    val speciesOptions = listOf("Elg", "Hjort", "Rådyr")
    val categoryOptions = when (species) {
        "Elg" -> listOf("Okse", "Ku", "Kvige", "Kalv")
        "Hjort" -> listOf("Bukk", "Kolle", "Spissbukk", "Kalv")
        else -> listOf("Bukk", "Geit", "Kje")
    }
    val btnHeight = if (gloveMode) 52.dp else 42.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Kvote & Felling", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF18231B),
            border = BorderStroke(1.dp, Color(0x2EFFFFFF)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Gjenstående lagkvote", style = MaterialTheme.typography.labelLarge, color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
                QuotaStepperRow("Elg", quota.elgRemaining) { newVal ->
                    onUpdateQuota(quota.copy(elgRemaining = newVal))
                }
                QuotaStepperRow("Hjort", quota.hjortRemaining) { newVal ->
                    onUpdateQuota(quota.copy(hjortRemaining = newVal))
                }
                QuotaStepperRow("Rådyr", quota.radyrRemaining) { newVal ->
                    onUpdateQuota(quota.copy(radyrRemaining = newVal))
                }
            }
        }

        Text("Logg ny felling", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            speciesOptions.forEach { sp ->
                FilterChip(
                    selected = species == sp,
                    onClick = {
                        species = sp
                        category = when (sp) {
                            "Elg" -> "Okse"
                            "Hjort" -> "Bukk"
                            else -> "Bukk"
                        }
                    },
                    label = { Text(sp) },
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            categoryOptions.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Slaktevekt (kg)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Notat") },
                singleLine = true,
                modifier = Modifier.weight(1.4f),
            )
        }
        Button(
            onClick = {
                onAddRecord(
                    HarvestRecord(
                        species = species,
                        category = category,
                        weightKg = weightText.toIntOrNull(),
                        lat = currentLat,
                        lon = currentLon,
                        note = noteText.trim(),
                    ),
                )
                weightText = ""
                noteText = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(btnHeight),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF97316),
                contentColor = Color.White,
            ),
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Registrer felling", fontWeight = FontWeight.Bold)
        }

        if (records.isNotEmpty()) {
            HorizontalDivider(color = Color(0x22FFFFFF))
            Text("Registrerte fellinger (${records.size})", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            records.forEach { rec ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF18231B),
                    border = BorderStroke(1.dp, Color(0x22FFFFFF)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val weightStr = rec.weightKg?.let { " • ${it} kg" }.orEmpty()
                            Text(
                                text = "${rec.species} (${rec.category})$weightStr",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = buildString {
                                    append(timeFmt.format(Date(rec.timestampMillis)))
                                    if (rec.note.isNotBlank()) append(" • ${rec.note}")
                                },
                                color = Color(0xFFB4C6BA),
                                fontSize = 11.sp,
                            )
                        }
                        IconButton(onClick = { onDeleteRecord(rec.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Slett felling", tint = Color(0xFFEF4444))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun QuotaStepperRow(
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { if (value > 0) onChange(value - 1) },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text(
                text = value.toString(),
                color = Color(0xFF4ADE80),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
            )
            OutlinedButton(
                onClick = { onChange(value + 1) },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun shareCoordinates(
    context: Context,
    title: String,
    lat: Double,
    lon: Double,
) {
    val coords = String.format(Locale.US, "%.6f, %.6f", lat, lon)
    val mapsUrl = String.format(Locale.US, "https://www.google.com/maps/search/?api=1&query=%.6f,%.6f", lat, lon)
    val text = "NåsØst – $title\nKoordinater: $coords\nKart: $mapsUrl"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Del posisjon med jaktlaget"))
}

private fun offsetPoint(start: GeoPoint, bearingDeg: Double, distanceMeters: Double): GeoPoint {
    val earthRadius = 6_371_000.0
    val angDist = distanceMeters / earthRadius
    val brng = Math.toRadians(bearingDeg)
    val lat1 = Math.toRadians(start.latitude)
    val lon1 = Math.toRadians(start.longitude)

    val lat2 = asin(sin(lat1) * cos(angDist) + cos(lat1) * sin(angDist) * cos(brng))
    val lon2 = lon1 + atan2(
        sin(brng) * sin(angDist) * cos(lat1),
        cos(angDist) - sin(lat1) * sin(lat2),
    )
    return GeoPoint(Math.toDegrees(lat2), Math.toDegrees(lon2))
}

private fun createSectorPoints(
    center: GeoPoint,
    centerBearingDeg: Float,
    widthDeg: Float,
    radiusMeters: Double,
): List<GeoPoint> {
    val half = widthDeg / 2f
    val start = centerBearingDeg - half
    val end = centerBearingDeg + half
    val pts = mutableListOf(center)
    var angle = start
    while (angle <= end) {
        pts.add(offsetPoint(center, ((angle % 360f) + 360f) % 360f.toDouble(), radiusMeters))
        angle += 10f
    }
    pts.add(offsetPoint(center, ((end % 360f) + 360f) % 360f.toDouble(), radiusMeters))
    pts.add(center)
    return pts
}

private fun distanceMeters(a: LatLon, b: LatLon): Double {
    val results = FloatArray(1)
    Location.distanceBetween(a.lat, a.lon, b.lat, b.lon, results)
    return results[0].toDouble()
}

private fun bearingDegrees(a: LatLon, b: LatLon): Double {
    val lat1 = Math.toRadians(a.lat)
    val lat2 = Math.toRadians(b.lat)
    val dLon = Math.toRadians(b.lon - a.lon)
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}

private fun encodeCompressedJpegBase64(file: File): String? {
    return runCatching {
        val raw = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        val exifOrientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val rotationDeg = when (exifOrientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val oriented = if (rotationDeg != 0f) {
            val m = Matrix().apply { postRotate(rotationDeg) }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
        } else {
            raw
        }

        val maxDim = 800f
        val scale = minOf(1f, maxDim / maxOf(oriented.width, oriented.height).toFloat())
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                oriented,
                (oriented.width * scale).toInt().coerceAtLeast(1),
                (oriented.height * scale).toInt().coerceAtLeast(1),
                true,
            )
        } else {
            oriented
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 65, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()
}

private fun decodeBase64Bitmap(b64: String?): Bitmap? {
    if (b64.isNullOrBlank()) return null
    return runCatching {
        val clean = b64.substringAfter("base64,", b64)
        val bytes = Base64.decode(clean, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}

private fun cardinalFromDeg(deg: Double): String {
    val dirs = listOf("N", "NØ", "Ø", "SØ", "S", "SV", "V", "NV")
    val idx = (((deg + 22.5) % 360.0) / 45.0).toInt().coerceIn(0, 7)
    return dirs[idx]
}

private enum class WildlifeSpecies(val label: String, val categories: List<String>) {
    ELG("Elg", listOf("Kalv", "Fjordyr", "Ungdyr", "Ku", "Spissokse", "Okse")),
    HJORT("Hjort", listOf("Kalv", "Spissbukk", "Ung kolle", "Voksen kolle", "Bukk")),
    RADYR("Rådyr", listOf("Kje", "Ungdyr", "Geit", "Bukk")),
}

private data class WildlifeObsDraft(
    val point: GeoPoint,
    val propertyLabel: String = "",
    val species: WildlifeSpecies = WildlifeSpecies.HJORT,
    val selectedCategory: String = "Voksen kolle",
    val directionDeg: Float? = 45f,
    val quantity: Int = 1,
    val note: String = "",
    val imageBase64: String? = null,
    val timestampMillis: Long = System.currentTimeMillis(),
    val shareToTeamChat: Boolean = false,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WildlifeObservationSheet(
    draft: WildlifeObsDraft,
    gpsLat: Double?,
    gpsLon: Double?,
    windInfo: WindInfo?,
    teamEnabled: Boolean,
    onDraftChange: (WildlifeObsDraft) -> Unit,
    onMovePoint: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (WildlifeObsDraft) -> Unit,
) {
    val context = LocalContext.current
    var showNoteField by remember { mutableStateOf(draft.note.isNotBlank()) }
    val timeFmt = remember { SimpleDateFormat("d. MMM HH:mm", Locale.forLanguageTag("nb-NO")) }
    val cameraFile = remember { File(context.cacheDir, "nasost_obs_photo.jpg") }
    val cameraUri = remember {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cameraFile)
    }
    val takeObsPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success && cameraFile.exists()) {
            val encoded = encodeCompressedJpegBase64(cameraFile)
            if (encoded != null) {
                onDraftChange(draft.copy(imageBase64 = encoded))
            }
        }
    }

    val distanceText = remember(draft.point, gpsLat, gpsLon) {
        if (gpsLat == null || gpsLon == null) {
            "Ukjent GPS"
        } else {
            val gpsPt = GeoPoint(gpsLat, gpsLon)
            val distM = gpsPt.distanceToAsDouble(draft.point).toInt()
            if (distM < 10) {
                "0 m (Min GPS)"
            } else {
                val brg = bearingDegrees(LatLon(gpsLat, gpsLon), LatLon(draft.point.latitude, draft.point.longitude))
                "$distM m ${cardinalFromDeg(brg)}"
            }
        }
    }

    val weatherText = windInfo?.let {
        "${String.format(Locale.US, "%.0f", it.temperatureC)} °C • ${it.cardinalFrom} ${String.format(Locale.US, "%.1f", it.speedMs)} m/s"
    } ?: "Ikke lastet"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 6.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header: • SETT + Logg det du ser + X
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444)),
                )
                Text(
                    text = "SETT • LOGG DET DU SER",
                    color = Color(0xFFD6E3D9),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Lukk", tint = Color(0xFF9EB0A3))
            }
        }

        // Species selector: Elg, Hjort, Rådyr
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WildlifeSpecies.entries.forEach { sp ->
                val selected = draft.species == sp
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) Color(0xFF1E3224) else Color(0xFF18231B),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) Color(0xFF4ADE80) else Color(0x24FFFFFF),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val defaultCat = sp.categories.firstOrNull() ?: ""
                            onDraftChange(draft.copy(species = sp, selectedCategory = defaultCat))
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = sp.label,
                            color = if (selected) Color(0xFF4ADE80) else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // HENTET FRA PUNKTET card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF18231B),
            border = BorderStroke(1.dp, Color(0x24FFFFFF)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444)),
                    )
                    Text(
                        text = "HENTET FRA PUNKTET",
                        color = Color(0xFF9EB0A3),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("POSISJON", color = Color(0xFF7D9183), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(Locale.US, "%.5f, %.5f", draft.point.latitude, draft.point.longitude),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AVSTAND", color = Color(0xFF7D9183), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = distanceText,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TIDSPUNKT", color = Color(0xFF7D9183), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = timeFmt.format(Date(draft.timestampMillis)),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("VÆR", color = Color(0xFF7D9183), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = weatherText,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Punkt satt + FLYTT PUNKT
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF18231B),
            border = BorderStroke(1.dp, Color(0x24FFFFFF)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444)),
                    )
                    Text(
                        text = "Punkt satt • $distanceText",
                        color = Color(0xFFD6E3D9),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "FLYTT PUNKT",
                    color = Color(0xFFF97316),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onMovePoint() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // KJØNN / KATEGORI
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "KJØNN / KATEGORI",
                color = Color(0xFF9EB0A3),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                draft.species.categories.forEach { cat ->
                    val selected = draft.selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Color(0xFF2B1B17) else Color(0xFF18231B),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) Color(0xFFEF4444) else Color(0x24FFFFFF),
                        ),
                        modifier = Modifier.clickable {
                            onDraftChange(draft.copy(selectedCategory = cat))
                        },
                    ) {
                        Text(
                            text = cat,
                            color = if (selected) Color.White else Color(0xFFD6E3D9),
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // RETNING DYRET GIKK (compass dial + direction readout + wind + Ukjent retning)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF18231B),
            border = BorderStroke(1.dp, Color(0x24FFFFFF)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ObservationDirectionDial(
                    angleDeg = draft.directionDeg,
                    onAngleChange = { deg ->
                        onDraftChange(draft.copy(directionDeg = deg))
                    },
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "RETNING DYRET GIKK",
                        color = Color(0xFF9EB0A3),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                    )
                    Text(
                        text = draft.directionDeg?.let {
                            "${cardinalFromDeg(it.toDouble())} · ${it.toInt()}°"
                        } ?: "Ukjent retning",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = windInfo?.let { "--- VIND FRA ${it.cardinalFrom}" } ?: "--- VIND UKJENT",
                        color = Color(0xFF9EB0A3),
                        fontSize = 12.sp,
                    )
                    val isUnknown = draft.directionDeg == null
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isUnknown) Color(0xFF2B1B17) else Color(0xFF223127),
                        border = BorderStroke(
                            1.dp,
                            if (isUnknown) Color(0xFFEF4444) else Color(0x24FFFFFF),
                        ),
                        modifier = Modifier.clickable {
                            onDraftChange(
                                draft.copy(directionDeg = if (isUnknown) 0f else null),
                            )
                        },
                    ) {
                        Text(
                            text = "UKJENT RETNING",
                            color = if (isUnknown) Color(0xFFFCA5A5) else Color(0xFFD6E3D9),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Antall (- 1 stk +) + Camera + Note
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF18231B),
                border = BorderStroke(1.dp, Color(0x24FFFFFF)),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            if (draft.quantity > 1) onDraftChange(draft.copy(quantity = draft.quantity - 1))
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Text("−", color = Color(0xFFEF4444), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "${draft.quantity} stk",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(
                        onClick = {
                            if (draft.quantity < 99) onDraftChange(draft.copy(quantity = draft.quantity + 1))
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Text("+", color = Color(0xFF4ADE80), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (draft.imageBase64 != null) Color(0xFF1E3224) else Color(0xFF18231B),
                border = BorderStroke(
                    1.dp,
                    if (draft.imageBase64 != null) Color(0xFF4ADE80) else Color(0x24FFFFFF),
                ),
                modifier = Modifier
                    .size(46.dp)
                    .clickable { takeObsPictureLauncher.launch(cameraUri) },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.PhotoCamera,
                        contentDescription = "Ta bilde",
                        tint = if (draft.imageBase64 != null) Color(0xFF4ADE80) else Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (showNoteField || draft.note.isNotBlank()) Color(0xFF1E3224) else Color(0xFF18231B),
                border = BorderStroke(
                    1.dp,
                    if (showNoteField || draft.note.isNotBlank()) Color(0xFF4ADE80) else Color(0x24FFFFFF),
                ),
                modifier = Modifier
                    .size(46.dp)
                    .clickable { showNoteField = !showNoteField },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Notat",
                        tint = if (showNoteField || draft.note.isNotBlank()) Color(0xFF4ADE80) else Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        val obsBmp = remember(draft.imageBase64) { decodeBase64Bitmap(draft.imageBase64) }
        if (obsBmp != null) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    bitmap = obsBmp.asImageBitmap(),
                    contentDescription = "Observasjonsbilde",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC000000),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clickable { onDraftChange(draft.copy(imageBase64 = null)) },
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Fjern bilde",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(16.dp),
                    )
                }
            }
        }

        if (showNoteField) {
            OutlinedTextField(
                value = draft.note,
                onValueChange = { onDraftChange(draft.copy(note = it)) },
                label = { Text("Notat (f.eks. retning, fart, kalv med ku)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
            )
        }

        if (teamEnabled) {
            DarkLayerToggleRow(
                label = "Del observasjon i lagchat",
                checked = draft.shareToTeamChat,
                onCheckedChange = { onDraftChange(draft.copy(shareToTeamChat = it)) },
            )
        }

        // Bottom actions: AVBRYT + LAGRE OBSERVASJON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
            ) {
                Text("AVBRYT", color = Color(0xFFD6E3D9), fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onSave(draft) },
                modifier = Modifier.weight(1.6f),
                shape = RoundedCornerShape(24.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF97316),
                ),
            ) {
                Text("LAGRE OBSERVASJON", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun ObservationDirectionDial(
    angleDeg: Float?,
    onAngleChange: (Float) -> Unit,
) {
    val labelPaint = remember {
        android.graphics.Paint().apply {
            color = AndroidColor.argb(200, 214, 227, 217)
            textSize = 26f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }

    fun angleFromOffset(offset: Offset, sizePx: Float): Float {
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val dx = offset.x - cx
        val dy = offset.y - cy
        val deg = Math.toDegrees(atan2(dx.toDouble(), -dy.toDouble()))
        return ((deg + 360.0) % 360.0).toFloat()
    }

    Canvas(
        modifier = Modifier
            .size(104.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onAngleChange(angleFromOffset(offset, size.width.toFloat()))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onAngleChange(angleFromOffset(change.position, size.width.toFloat()))
                }
            },
    ) {
        val r = size.minDimension / 2f
        val center = Offset(r, r)

        drawCircle(
            color = Color(0xFF101812),
            radius = r,
            center = center,
        )
        drawCircle(
            color = Color(0x33FFFFFF),
            radius = r - 2f,
            center = center,
            style = Stroke(width = 2f),
        )

        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawText("N", center.x, 24f, labelPaint)
            canvas.nativeCanvas.drawText("S", center.x, size.height - 8f, labelPaint)
            canvas.nativeCanvas.drawText("Ø", size.width - 14f, center.y + 9f, labelPaint)
            canvas.nativeCanvas.drawText("V", 14f, center.y + 9f, labelPaint)
        }

        if (angleDeg != null) {
            val rad = Math.toRadians(angleDeg.toDouble())
            val tip = Offset(
                x = center.x + (sin(rad) * (r - 22f)).toFloat(),
                y = center.y - (cos(rad) * (r - 22f)).toFloat(),
            )
            val tail = Offset(
                x = center.x - (sin(rad) * (r - 28f)).toFloat(),
                y = center.y + (cos(rad) * (r - 28f)).toFloat(),
            )

            drawLine(
                color = Color(0x88EF4444),
                start = tail,
                end = center,
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
            )
            drawLine(
                color = Color(0xFFEF4444),
                start = center,
                end = tip,
                strokeWidth = 5f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color(0xFFEF4444),
                radius = 7f,
                center = center,
            )
            drawCircle(
                color = Color(0xFFEF4444),
                radius = 6f,
                center = tip,
            )
        } else {
            drawCircle(
                color = Color(0xFF7D9183),
                radius = 5f,
                center = center,
            )
        }
    }
}
