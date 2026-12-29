package no.nils.nasost.map

import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.util.MapTileIndex
import java.util.Locale

enum class KartverketBaseLayer(
    val id: String,
    val label: String,
    val wmtsLayer: String,
) {
    TOPO("kartverket_topo", "Topokart (Kartverket)", "topo"),
    GRAATONE("kartverket_graatone", "Gråtone (best for grenser)", "topograatone"),
    TURKART("kartverket_turkart", "Turkart (Kartverket)", "toporaster"),
    TERRENGSKYGGE("kartverket_dtm", "Terrengskygge (LiDAR DTM)", "dtm"),
    FLYFOTO("esri_flyfoto", "Flyfoto / Satellitt", "flyfoto"),
}

object KartverketTileSources {
    private const val WEB_MERCATOR_HALF_WORLD = 20037508.342789244

    fun createBaseTileSource(layer: KartverketBaseLayer): OnlineTileSourceBase {
        if (layer == KartverketBaseLayer.TERRENGSKYGGE) {
            return object : OnlineTileSourceBase(
                layer.id,
                6,
                19,
                256,
                ".png",
                arrayOf("https://wms.geonorge.no/skwms1/wms.hoyde-dtm"),
                "© Kartverket / Høydedata",
            ) {
                override fun getTileURLString(pMapTileIndex: Long): String {
                    val z = MapTileIndex.getZoom(pMapTileIndex)
                    val x = MapTileIndex.getX(pMapTileIndex)
                    val y = MapTileIndex.getY(pMapTileIndex)

                    val mapSize = 2.0 * WEB_MERCATOR_HALF_WORLD
                    val tileSize = mapSize / (1 shl z).toDouble()
                    val minX = -WEB_MERCATOR_HALF_WORLD + x * tileSize
                    val maxX = -WEB_MERCATOR_HALF_WORLD + (x + 1) * tileSize
                    val maxY = WEB_MERCATOR_HALF_WORLD - y * tileSize
                    val minY = WEB_MERCATOR_HALF_WORLD - (y + 1) * tileSize

                    val bbox = String.format(
                        Locale.US,
                        "%.4f,%.4f,%.4f,%.4f",
                        minX,
                        minY,
                        maxX,
                        maxY,
                    )

                    return "https://wms.geonorge.no/skwms1/wms.hoyde-dtm" +
                        "?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap" +
                        "&LAYERS=DTM:multiskyggerelieff" +
                        "&STYLES=" +
                        "&SRS=EPSG:3857" +
                        "&BBOX=$bbox" +
                        "&WIDTH=256&HEIGHT=256" +
                        "&FORMAT=image/png"
                }
            }
        }

        if (layer == KartverketBaseLayer.FLYFOTO) {
            val esriUrl = "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/"
            return object : OnlineTileSourceBase(
                layer.id,
                2,
                19,
                256,
                ".jpg",
                arrayOf(esriUrl),
                "© Esri / Maxar / Earthstar Geographics",
            ) {
                override fun getTileURLString(pMapTileIndex: Long): String {
                    val z = MapTileIndex.getZoom(pMapTileIndex)
                    val x = MapTileIndex.getX(pMapTileIndex)
                    val y = MapTileIndex.getY(pMapTileIndex)
                    return "$esriUrl$z/$y/$x"
                }
            }
        }

        val baseUrl = "https://cache.kartverket.no/v1/wmts/1.0.0/${layer.wmtsLayer}/default/webmercator/"
        return object : OnlineTileSourceBase(
            layer.id,
            2,
            19,
            256,
            ".png",
            arrayOf(baseUrl),
            "© Kartverket",
            TileSourcePolicy(
                4,
                TileSourcePolicy.FLAG_NO_BULK or
                    TileSourcePolicy.FLAG_NO_PREVENTIVE or
                    TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL or
                    TileSourcePolicy.FLAG_USER_AGENT_NORMALIZED,
            ),
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                val z = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)
                return "$baseUrl$z/$y/$x.png"
            }
        }
    }

    /**
     * Creates a transparent WMS tile source against Kartverket's open Matrikkel WMS
     * (https://wms.geonorge.no/skwms1/wms.matrikkel) for property boundaries, IDs, and points.
     */
    fun createMatrikkelWmsTileSource(
        showBoundaries: Boolean,
        showPropertyIds: Boolean,
        showBoundaryPoints: Boolean,
    ): OnlineTileSourceBase {
        val layers = buildList {
            if (showBoundaries) add("eiendomsgrense")
            if (showBoundaryPoints) add("grensepunkt")
            if (showPropertyIds) add("eiendoms_id")
        }
        val layersParam = layers.joinToString(",")
        val sourceName = "kartverket_matrikkel_${layers.joinToString("_")}"

        return object : OnlineTileSourceBase(
            sourceName,
            11,
            20,
            256,
            ".png",
            arrayOf("https://wms.geonorge.no/skwms1/wms.matrikkel"),
            "© Kartverket / Geonorge",
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                if (layersParam.isEmpty()) return ""
                val z = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)

                val mapSize = 2.0 * WEB_MERCATOR_HALF_WORLD
                val tileSize = mapSize / (1 shl z).toDouble()
                val minX = -WEB_MERCATOR_HALF_WORLD + x * tileSize
                val maxX = -WEB_MERCATOR_HALF_WORLD + (x + 1) * tileSize
                val maxY = WEB_MERCATOR_HALF_WORLD - y * tileSize
                val minY = WEB_MERCATOR_HALF_WORLD - (y + 1) * tileSize

                val bbox = String.format(
                    Locale.US,
                    "%.4f,%.4f,%.4f,%.4f",
                    minX,
                    minY,
                    maxX,
                    maxY,
                )

                return "https://wms.geonorge.no/skwms1/wms.matrikkel" +
                    "?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap" +
                    "&LAYERS=$layersParam" +
                    "&STYLES=" +
                    "&SRS=EPSG:3857" +
                    "&BBOX=$bbox" +
                    "&WIDTH=256&HEIGHT=256" +
                    "&FORMAT=image/png" +
                    "&TRANSPARENT=TRUE"
            }
        }
    }

    /**
     * Transparent WMS overlay with Norwegian place names (https://wms.geonorge.no/skwms1/wms.stedsnavnenkel)
     * ideal for showing place names on top of Flyfoto / Satellite imagery.
     */
    fun createStedsnavnWmsTileSource(): OnlineTileSourceBase {
        return object : OnlineTileSourceBase(
            "kartverket_stedsnavnenkel",
            10,
            19,
            256,
            ".png",
            arrayOf("https://wms.geonorge.no/skwms1/wms.stedsnavnenkel"),
            "© Kartverket / Geonorge",
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                val z = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)

                val mapSize = 2.0 * WEB_MERCATOR_HALF_WORLD
                val tileSize = mapSize / (1 shl z).toDouble()
                val minX = -WEB_MERCATOR_HALF_WORLD + x * tileSize
                val maxX = -WEB_MERCATOR_HALF_WORLD + (x + 1) * tileSize
                val maxY = WEB_MERCATOR_HALF_WORLD - y * tileSize
                val minY = WEB_MERCATOR_HALF_WORLD - (y + 1) * tileSize

                val bbox = String.format(
                    Locale.US,
                    "%.4f,%.4f,%.4f,%.4f",
                    minX,
                    minY,
                    maxX,
                    maxY,
                )

                return "https://wms.geonorge.no/skwms1/wms.stedsnavnenkel" +
                    "?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap" +
                    "&LAYERS=stedsnavnenkel" +
                    "&STYLES=" +
                    "&SRS=EPSG:3857" +
                    "&BBOX=$bbox" +
                    "&WIDTH=256&HEIGHT=256" +
                    "&FORMAT=image/png" +
                    "&TRANSPARENT=TRUE"
            }
        }
    }

    /**
     * Transparent WMS overlay with Kartverket scale-dependent contour lines and elevation points
     * (https://wms.geonorge.no/skwms1/wms.topo) for Flyfoto / Satellite imagery.
     */
    fun createHoydekurverWmsTileSource(): OnlineTileSourceBase {
        return object : OnlineTileSourceBase(
            "kartverket_hoydekurver",
            10,
            19,
            256,
            ".png",
            arrayOf("https://wms.geonorge.no/skwms1/wms.topo"),
            "© Kartverket / Geonorge",
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                val z = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)

                val mapSize = 2.0 * WEB_MERCATOR_HALF_WORLD
                val tileSize = mapSize / (1 shl z).toDouble()
                val minX = -WEB_MERCATOR_HALF_WORLD + x * tileSize
                val maxX = -WEB_MERCATOR_HALF_WORLD + (x + 1) * tileSize
                val maxY = WEB_MERCATOR_HALF_WORLD - y * tileSize
                val minY = WEB_MERCATOR_HALF_WORLD - (y + 1) * tileSize

                val bbox = String.format(
                    Locale.US,
                    "%.4f,%.4f,%.4f,%.4f",
                    minX,
                    minY,
                    maxX,
                    maxY,
                )

                return "https://wms.geonorge.no/skwms1/wms.topo" +
                    "?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap" +
                    "&LAYERS=kd_hoydekurver,kd_hoydepunkt" +
                    "&STYLES=" +
                    "&SRS=EPSG:3857" +
                    "&BBOX=$bbox" +
                    "&WIDTH=256&HEIGHT=256" +
                    "&FORMAT=image/png" +
                    "&TRANSPARENT=TRUE"
            }
        }
    }

    /**
     * Transparent WMS overlay for Norwegian forest roads and tractor trails
     * (https://wms.geonorge.no/skwms1/wms.traktorveg_skogsbilveger).
     */
    fun createForestRoadsWmsTileSource(): OnlineTileSourceBase {
        return object : OnlineTileSourceBase(
            "geonorge_forest_roads",
            10,
            19,
            256,
            ".png",
            arrayOf("https://wms.geonorge.no/skwms1/wms.traktorveg_skogsbilveger"),
            "© Geonorge / Landbruksdirektoratet",
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                val z = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)

                val mapSize = 2.0 * WEB_MERCATOR_HALF_WORLD
                val tileSize = mapSize / (1 shl z).toDouble()
                val minX = -WEB_MERCATOR_HALF_WORLD + x * tileSize
                val maxX = -WEB_MERCATOR_HALF_WORLD + (x + 1) * tileSize
                val maxY = WEB_MERCATOR_HALF_WORLD - y * tileSize
                val minY = WEB_MERCATOR_HALF_WORLD - (y + 1) * tileSize

                val bbox = String.format(
                    Locale.US,
                    "%.4f,%.4f,%.4f,%.4f",
                    minX,
                    minY,
                    maxX,
                    maxY,
                )

                return "https://wms.geonorge.no/skwms1/wms.traktorveg_skogsbilveger" +
                    "?SERVICE=WMS&VERSION=1.1.1&REQUEST=GetMap" +
                    "&LAYERS=skogsbilveg,traktorveg_sti" +
                    "&STYLES=" +
                    "&SRS=EPSG:3857" +
                    "&BBOX=$bbox" +
                    "&WIDTH=256&HEIGHT=256" +
                    "&FORMAT=image/png" +
                    "&TRANSPARENT=TRUE"
            }
        }
    }
}
