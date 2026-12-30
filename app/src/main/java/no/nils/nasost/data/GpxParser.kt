package no.nils.nasost.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

object GpxParser {
    fun parseTrack(input: InputStream, defaultName: String = "Garmin GPX-spor"): GpxTrack {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(input, null)
        }
        val pts = mutableListOf<LatLon>()
        var trackName = defaultName
        var inTrkName = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase()) {
                        "name" -> inTrkName = true
                        "trkpt", "rtept", "wpt" -> {
                            val lat = parser.getAttributeValue(null, "lat")?.toDoubleOrNull()
                            val lon = parser.getAttributeValue(null, "lon")?.toDoubleOrNull()
                            if (lat != null && lon != null) {
                                pts.add(LatLon(lat, lon))
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inTrkName && parser.text.isNotBlank()) {
                        trackName = parser.text.trim()
                        inTrkName = false
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("name", ignoreCase = true)) {
                        inTrkName = false
                    }
                }
            }
            event = parser.next()
        }
        return GpxTrack(name = trackName, points = pts)
    }
}
