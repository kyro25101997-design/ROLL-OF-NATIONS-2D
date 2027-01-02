package com.kyro.rollofnations2d

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.min

private const val MAP_ASSET = "world_countries_110m.geojson"
private const val MAP_BASE_WIDTH = 720f
private const val MAP_BASE_HEIGHT = 360f

internal data class WorldMapFeature(
    val iso3: String,
    val paths: List<Path>,
    val hitRings: List<List<Offset>> = emptyList(),
    val marker: Offset? = null
) {
    fun contains(point: Offset): Boolean {
        var inside = false
        hitRings.forEach { ring ->
            if (pointInRing(point, ring)) inside = !inside
        }
        return inside
    }

    private fun pointInRing(point: Offset, ring: List<Offset>): Boolean {
        if (ring.size < 3) return false
        var inside = false
        var previous = ring.last()
        ring.forEach { current ->
            if ((current.y > point.y) != (previous.y > point.y)) {
                val crossingX = (previous.x - current.x) *
                    (point.y - current.y) / (previous.y - current.y) + current.x
                if (point.x < crossingX) inside = !inside
            }
            previous = current
        }
        return inside
    }
}

internal object WorldMapProjection {
    fun project(longitude: Double, latitude: Double): Offset = Offset(
        ((longitude + 180.0) / 360.0 * MAP_BASE_WIDTH).toFloat(),
        ((90.0 - latitude) / 180.0 * MAP_BASE_HEIGHT).toFloat()
    )
}

private object WorldMapGeometry {
    fun load(context: Context): List<WorldMapFeature> {
        val validCountries = WorldCountryData.countries.mapTo(HashSet()) { it.id }
        val json = context.assets.open(MAP_ASSET).bufferedReader().use { it.readText() }
        val features = JSONObject(json).getJSONArray("features")
        val output = ArrayList<WorldMapFeature>(validCountries.size)
        val renderedCodes = HashSet<String>()
        for (index in 0 until features.length()) {
            val feature = features.getJSONObject(index)
            val properties = feature.getJSONObject("properties")
            val code = sequenceOf("ISO_A3_EH", "ISO_A3", "ADM0_A3")
                .mapNotNull { key -> properties.optString(key).takeIf { it.length == 3 && it != "-99" } }
                .firstOrNull { it in validCountries } ?: continue
            val geometry = feature.optJSONObject("geometry") ?: continue
            val coordinates = geometry.optJSONArray("coordinates") ?: continue
            val paths = ArrayList<Path>()
            val hitRings = ArrayList<List<Offset>>()
            when (geometry.optString("type")) {
                "Polygon" -> {
                    val built = polygonPath(coordinates)
                    paths += built.first
                    hitRings += built.second
                }
                "MultiPolygon" -> for (i in 0 until coordinates.length()) {
                    coordinates.optJSONArray(i)?.let { polygon ->
                        val built = polygonPath(polygon)
                        paths += built.first
                        hitRings += built.second
                    }
                }
            }
            if (paths.isNotEmpty() && renderedCodes.add(code)) {
                output += WorldMapFeature(code, paths, hitRings)
            }
        }
        // Natural Earth 110m omits many microstates at this scale; retain all 195
        // playable countries as selectable coordinate markers rather than dropping them.
        WorldCountryData.countries.filter { it.id !in renderedCodes }.forEach { country ->
            val latitude = country.latitude
            val longitude = country.longitude
            if (latitude != null && longitude != null) {
                output += WorldMapFeature(country.id, emptyList(), marker = WorldMapProjection.project(longitude, latitude))
            }
        }
        return output
    }

    private fun polygonPath(rings: org.json.JSONArray): Pair<Path, List<List<Offset>>> {
        val path = Path().apply { fillType = PathFillType.EvenOdd }
        val hitRings = ArrayList<List<Offset>>()
        for (ringIndex in 0 until rings.length()) {
            val ring = rings.optJSONArray(ringIndex) ?: continue
            if (ring.length() < 3) continue
            val points = ArrayList<Offset>(ring.length())
            for (pointIndex in 0 until ring.length()) {
                val point = ring.optJSONArray(pointIndex) ?: continue
                if (point.length() < 2) continue
                val projected = WorldMapProjection.project(point.optDouble(0), point.optDouble(1))
                points += projected
                if (points.size == 1) path.moveTo(projected.x, projected.y)
                else path.lineTo(projected.x, projected.y)
            }
            if (points.size >= 3) {
                path.close()
                hitRings += points
            }
        }
        return path to hitRings
    }
}

@Composable
fun WorldMapPanel(
    language: String,
    selectedCountryId: String?,
    onCountrySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val features by produceState<List<WorldMapFeature>>(emptyList(), context) {
        value = withContext(Dispatchers.IO) {
            runCatching { WorldMapGeometry.load(context.applicationContext) }.getOrDefault(emptyList())
        }
    }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val latestZoom = rememberUpdatedState(zoom)
    val latestPan = rememberUpdatedState(pan)
    val my = language == "my"

    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1B241D)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                LocalizedText(
                    if (my) "ကမ္ဘာ့မြေပုံ" else "WORLD MAP",
                    color = Color(0xFF9BAF75), fontSize = 14.sp, fontWeight = FontWeight.Bold
                )
                LocalizedText(
                    if (my) "နိုင်ငံကိုနှိပ်ပြီး ရွေးချယ်ပါ • လက်နှစ်ချောင်းဖြင့် ချဲ့/ချုံ့ပါ"
                    else "Tap a country to select • Pinch to zoom",
                    color = Color(0xFF9AA69A), fontSize = 9.sp
                )
            }
            androidx.compose.material3.TextButton(onClick = { zoom = 1f; pan = Offset.Zero }) {
                LocalizedText(if (my) "ပြန်ညှိ" else "RESET", color = Color(0xFF9BAF75), fontSize = 10.sp)
            }
        }
        Box(
            Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111B22))
        ) {
            Canvas(
                Modifier.fillMaxSize()
                    .pointerInput(features) {
                        detectTapGestures { tap ->
                            val baseScale = min(size.width / MAP_BASE_WIDTH, size.height / MAP_BASE_HEIGHT)
                            val left = (size.width - MAP_BASE_WIDTH * baseScale) / 2f
                            val top = (size.height - MAP_BASE_HEIGHT * baseScale) / 2f
                            val point = Offset(
                                (tap.x - left - latestPan.value.x) / (baseScale * latestZoom.value),
                                (tap.y - top - latestPan.value.y) / (baseScale * latestZoom.value)
                            )
                            val hit = features.asReversed().firstOrNull { feature ->
                                feature.contains(point) ||
                                    (feature.marker?.let { (it - point).getDistance() <= 6f } == true)
                            }
                            if (hit != null) onCountrySelected(hit.iso3)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { centroid, panChange, zoomChange, _ ->
                            val currentZoom = latestZoom.value
                            val currentPan = latestPan.value
                            val nextZoom = (currentZoom * zoomChange).coerceIn(1f, 7f)
                            pan = centroid - (centroid - currentPan) * (nextZoom / currentZoom) + panChange
                            zoom = nextZoom
                            if (nextZoom == 1f) pan = Offset.Zero
                        }
                    }
            ) {
                val baseScale = min(size.width / MAP_BASE_WIDTH, size.height / MAP_BASE_HEIGHT)
                val left = (size.width - MAP_BASE_WIDTH * baseScale) / 2f
                val top = (size.height - MAP_BASE_HEIGHT * baseScale) / 2f
                withTransform({
                    translate(left + pan.x, top + pan.y)
                    scale(baseScale * zoom, baseScale * zoom, Offset.Zero)
                }) {
                    features.forEach { feature ->
                        val fill = if (feature.iso3 == selectedCountryId) Color(0xFFE0B45B)
                            else Color(0xFF627B65)
                        feature.paths.forEach { path ->
                            drawPath(path, fill)
                            drawPath(path, Color(0xFF17251D), style = Stroke(width = 0.55f / zoom))
                        }
                        feature.marker?.let { marker ->
                            drawCircle(fill, radius = 3.8f / zoom, center = marker)
                            drawCircle(Color(0xFF17251D), radius = 3.8f / zoom, center = marker,
                                style = Stroke(width = 0.9f / zoom))
                        }
                    }
                }
            }
            if (features.isEmpty()) {
                LocalizedText(
                    if (my) "မြေပုံဒေတာ ဖွင့်နေသည်..." else "Loading offline map...",
                    color = Color(0xFFCAD5D0), modifier = Modifier.align(Alignment.Center), fontSize = 11.sp
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            LocalizedText(
                if (my) "မြေပုံဒေတာ: Natural Earth 110m • Offline"
                else "Map data: Natural Earth 110m • Offline • ${features.size}/195",
                color = Color(0xFF9AA69A), fontSize = 9.sp, modifier = Modifier.weight(1f)
            )
            LocalizedText(
                if (my) "ချဲ့ ${zoom.toInt()}×" else "ZOOM ${"%.1f".format(zoom)}×",
                color = Color(0xFF9BAF75), fontSize = 10.sp
            )
        }
    }
}
