package com.example.ui.components

import android.content.Context
import android.location.Geocoder
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.KoraPlumInk
import com.example.ui.theme.KoraVioletPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tan

data class KoraGeoLocation(
    val lat: Double,
    val lon: Double,
    val zoneLabel: String,
    val primaryStreet: String,
    val landmark: String,
    val secondaryStreet: String,
    val hasWaterfront: Boolean = false,
    val suggestedPinX: Float = 0.5f,
    val suggestedPinY: Float = 0.5f,
    val isLiveGeocoded: Boolean = false
)

private data class PeruPlacePreset(
    val keywords: List<String>,
    val lat: Double,
    val lon: Double,
    val zoneLabel: String,
    val primaryStreet: String,
    val landmark: String,
    val secondaryStreet: String,
    val hasWaterfront: Boolean
)

private val peruPlacePresets = listOf(
    PeruPlacePreset(
        keywords = listOf("chiclayo", "lambayeque", "pimentel", "victoria", "monsefu", "ferrenafe", "jlo", "leonardo ortiz"),
        lat = -6.7714,
        lon = -79.8409,
        zoneLabel = "Chiclayo, Lambayeque",
        primaryStreet = "Av. José Balta",
        landmark = "Parque Principal",
        secondaryStreet = "Av. Bolognesi",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("miraflores", "larco", "kennedy", "pardo", "benavides"),
        lat = -12.1211,
        lon = -77.0293,
        zoneLabel = "Miraflores, Lima",
        primaryStreet = "Av. Pardo",
        landmark = "Parque Kennedy",
        secondaryStreet = "Av. Larco",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("san isidro", "olivar", "camino real", "begonias"),
        lat = -12.0977,
        lon = -77.0365,
        zoneLabel = "San Isidro, Lima",
        primaryStreet = "Av. Javier Prado",
        landmark = "Bosque El Olivar",
        secondaryStreet = "Av. Camino Real",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("barranco", "suspiros"),
        lat = -12.1490,
        lon = -77.0216,
        zoneLabel = "Barranco, Lima",
        primaryStreet = "Av. Grau",
        landmark = "Puente de los Suspiros",
        secondaryStreet = "Av. San Martín",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("surco", "santiago de surco", "caminos del inca", "higuereta"),
        lat = -12.1394,
        lon = -76.9912,
        zoneLabel = "Surco, Lima",
        primaryStreet = "Av. Benavides",
        landmark = "Parque de la Amistad",
        secondaryStreet = "Caminos del Inca",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("san borja", "pentagonito", "aviacion"),
        lat = -12.0942,
        lon = -77.0014,
        zoneLabel = "San Borja, Lima",
        primaryStreet = "Av. Aviación",
        landmark = "Parque Pentagonito",
        secondaryStreet = "San Borja Sur",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("san miguel", "marina"),
        lat = -12.0772,
        lon = -77.0825,
        zoneLabel = "San Miguel, Lima",
        primaryStreet = "Av. La Marina",
        landmark = "Plaza San Miguel",
        secondaryStreet = "Av. Universitaria",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("la molina", "molina", "fontana"),
        lat = -12.0793,
        lon = -76.9422,
        zoneLabel = "La Molina, Lima",
        primaryStreet = "Av. Javier Prado Este",
        landmark = "Óvalo La Fontana",
        secondaryStreet = "Av. La Molina",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("los olivos", "olivos", "izaguirre", "independencia", "comas", "lima norte"),
        lat = -11.9915,
        lon = -77.0706,
        zoneLabel = "Los Olivos, Lima",
        primaryStreet = "Av. Carlos Izaguirre",
        landmark = "Óvalo Izaguirre",
        secondaryStreet = "Av. Universitaria",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("jesus maria", "pueblo libre", "magdalena", "lince"),
        lat = -12.0748,
        lon = -77.0488,
        zoneLabel = "Jesús María, Lima",
        primaryStreet = "Av. Salaverry",
        landmark = "Campo de Marte",
        secondaryStreet = "Av. Brasil",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("callao", "bellavista", "la punta"),
        lat = -12.0566,
        lon = -77.1181,
        zoneLabel = "Callao",
        primaryStreet = "Av. Sáenz Peña",
        landmark = "Plaza Grau",
        secondaryStreet = "Av. Guardia Chalaca",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("arequipa", "yanahuara", "cayma", "cerro colorado"),
        lat = -16.4090,
        lon = -71.5375,
        zoneLabel = "Arequipa",
        primaryStreet = "Av. Ejército",
        landmark = "Plaza de Armas",
        secondaryStreet = "Calle Mercaderes",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("trujillo", "la libertad", "victor larco", "huanchaco"),
        lat = -8.1116,
        lon = -79.0287,
        zoneLabel = "Trujillo, La Libertad",
        primaryStreet = "Av. España",
        landmark = "Plaza Mayor",
        secondaryStreet = "Av. Larco",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("cusco", "cuzco", "wanchaq", "san sebastian"),
        lat = -13.5319,
        lon = -71.9675,
        zoneLabel = "Cusco",
        primaryStreet = "Av. El Sol",
        landmark = "Plaza de Armas",
        secondaryStreet = "Av. de la Cultura",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("piura", "castilla", "sullana"),
        lat = -5.1945,
        lon = -80.6328,
        zoneLabel = "Piura",
        primaryStreet = "Av. Sánchez Cerro",
        landmark = "Plaza de Armas",
        secondaryStreet = "Av. Grau",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("huancayo", "tambo", "junin"),
        lat = -12.0651,
        lon = -75.2049,
        zoneLabel = "Huancayo, Junín",
        primaryStreet = "Calle Real",
        landmark = "Parque Huamanmarca",
        secondaryStreet = "Av. Ferrocarril",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("iquitos", "maynas", "loreto"),
        lat = -3.7437,
        lon = -73.2516,
        zoneLabel = "Iquitos, Loreto",
        primaryStreet = "Malecón Tarapacá",
        landmark = "Plaza 28 de Julio",
        secondaryStreet = "Av. Quiñones",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("tacna"),
        lat = -18.0146,
        lon = -70.2536,
        zoneLabel = "Tacna",
        primaryStreet = "Av. Bolognesi",
        landmark = "Paseo Cívico",
        secondaryStreet = "Av. San Martín",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("cajamarca"),
        lat = -7.1617,
        lon = -78.5128,
        zoneLabel = "Cajamarca",
        primaryStreet = "Jr. Dos de Mayo",
        landmark = "Plaza de Armas",
        secondaryStreet = "Av. Atahualpa",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("ica", "paracas", "chincha"),
        lat = -14.0678,
        lon = -75.7286,
        zoneLabel = "Ica",
        primaryStreet = "Av. San Martín",
        landmark = "Plaza de Armas",
        secondaryStreet = "Av. Municipalidad",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("chimbote", "ancash", "nuevo chimbote"),
        lat = -9.0745,
        lon = -78.5936,
        zoneLabel = "Chimbote, Áncash",
        primaryStreet = "Av. Pardo",
        landmark = "Plaza 28 de Julio",
        secondaryStreet = "Av. Pacífico",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("puno", "juliaca"),
        lat = -15.8402,
        lon = -70.0219,
        zoneLabel = "Puno",
        primaryStreet = "Jr. Lima",
        landmark = "Plaza de Armas",
        secondaryStreet = "Av. El Sol",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("tarapoto", "san martin", "moyobamba"),
        lat = -6.4869,
        lon = -76.3653,
        zoneLabel = "Tarapoto, San Martín",
        primaryStreet = "Jr. Jiménez Pimentel",
        landmark = "Plaza Mayor",
        secondaryStreet = "Av. Alfonso Ugarte",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("pucallpa", "ucayali"),
        lat = -8.3791,
        lon = -74.5539,
        zoneLabel = "Pucallpa, Ucayali",
        primaryStreet = "Jr. Tarapacá",
        landmark = "Plaza de Armas",
        secondaryStreet = "Av. Centenario",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("ayacucho", "huamanga"),
        lat = -13.1631,
        lon = -74.2236,
        zoneLabel = "Ayacucho",
        primaryStreet = "Jr. 28 de Julio",
        landmark = "Plaza Mayor",
        secondaryStreet = "Av. Mariscal Cáceres",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("huaraz"),
        lat = -9.5261,
        lon = -77.5288,
        zoneLabel = "Huaraz, Áncash",
        primaryStreet = "Av. Luzuriaga",
        landmark = "Plaza de Armas",
        secondaryStreet = "Av. Fitzcarrald",
        hasWaterfront = false
    ),
    PeruPlacePreset(
        keywords = listOf("tumbes"),
        lat = -3.5669,
        lon = -80.4515,
        zoneLabel = "Tumbes",
        primaryStreet = "Av. Tumbes",
        landmark = "Plaza de Armas",
        secondaryStreet = "Paseo Libertadores",
        hasWaterfront = true
    ),
    PeruPlacePreset(
        keywords = listOf("lima", "cercado"),
        lat = -12.0464,
        lon = -77.0428,
        zoneLabel = "Lima Centro",
        primaryStreet = "Jr. de la Unión",
        landmark = "Plaza Mayor",
        secondaryStreet = "Av. Abancay",
        hasWaterfront = false
    )
)

private fun normalizeGeoText(raw: String): String {
    val decomposed = Normalizer.normalize(raw.lowercase(Locale.ROOT).trim(), Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
}

fun resolveLocalPeruLocation(street: String, district: String): KoraGeoLocation {
    val combined = normalizeGeoText("$street $district")
    val normDistrict = normalizeGeoText(district)

    val preset = peruPlacePresets.firstOrNull { place ->
        place.keywords.any { kw ->
            combined.contains(kw) || (normDistrict.length >= 4 && kw.startsWith(normDistrict))
        }
    }

    val cleanStreet = street.trim()
    val cleanDistrict = district.trim()

    val baseLat: Double
    val baseLon: Double
    val zoneName: String
    val primaryStreetName: String
    val landmarkName: String
    val secondaryStreetName: String
    val waterfront: Boolean

    if (preset != null) {
        baseLat = preset.lat
        baseLon = preset.lon
        zoneName = preset.zoneLabel
        primaryStreetName = if (cleanStreet.isNotBlank()) cleanStreet.take(28) else preset.primaryStreet
        landmarkName = preset.landmark
        secondaryStreetName = preset.secondaryStreet
        waterfront = preset.hasWaterfront
    } else if (cleanDistrict.isNotBlank()) {
        val hash = abs(normDistrict.hashCode())
        baseLat = -12.0464 + ((hash % 600) - 300) * 0.004
        baseLon = -77.0428 + (((hash / 600) % 600) - 300) * 0.004
        zoneName = cleanDistrict.take(28)
        primaryStreetName = if (cleanStreet.isNotBlank()) cleanStreet.take(28) else "Av. Principal"
        landmarkName = "Plaza $zoneName".take(22)
        secondaryStreetName = "Jr. Central"
        waterfront = false
    } else {
        val miraflores = peruPlacePresets[1]
        baseLat = miraflores.lat
        baseLon = miraflores.lon
        zoneName = miraflores.zoneLabel
        primaryStreetName = if (cleanStreet.isNotBlank()) cleanStreet.take(28) else miraflores.primaryStreet
        landmarkName = miraflores.landmark
        secondaryStreetName = miraflores.secondaryStreet
        waterfront = miraflores.hasWaterfront
    }

    val normStreet = normalizeGeoText(cleanStreet)
    val streetOffsetX = if (normStreet.isBlank()) 0.5f else 0.34f + ((abs(normStreet.hashCode()) % 33) / 100f)
    val streetOffsetY = if (normStreet.isBlank()) 0.5f else 0.36f + ((abs(normStreet.reversed().hashCode()) % 29) / 100f)
    val latDelta = if (normStreet.isBlank()) 0.0 else -(streetOffsetY - 0.5) * 0.005
    val lonDelta = if (normStreet.isBlank()) 0.0 else (streetOffsetX - 0.5) * 0.005

    return KoraGeoLocation(
        lat = baseLat + latDelta,
        lon = baseLon + lonDelta,
        zoneLabel = zoneName,
        primaryStreet = primaryStreetName,
        landmark = landmarkName,
        secondaryStreet = secondaryStreetName,
        hasWaterfront = waterfront,
        suggestedPinX = streetOffsetX,
        suggestedPinY = streetOffsetY,
        isLiveGeocoded = false
    )
}

@Suppress("DEPRECATION")
suspend fun geocodeAddressLive(
    context: Context,
    street: String,
    district: String
): KoraGeoLocation? = withContext(Dispatchers.IO) {
    val cleanStreet = street.trim()
    val cleanDistrict = district.trim()
    val query = listOf(cleanStreet, cleanDistrict, "Perú")
        .filter { it.isNotBlank() }
        .joinToString(", ")

    if (cleanStreet.length < 3 && cleanDistrict.length < 3) return@withContext null

    val localFallback = resolveLocalPeruLocation(cleanStreet, cleanDistrict)

    try {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = URL("https://nominatim.openstreetmap.org/search?format=jsonv2&addressdetails=1&limit=1&countrycodes=pe&q=$encoded")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 3500
            readTimeout = 3500
            setRequestProperty("User-Agent", "KoraStoreAndroid/1.0 (https://kora.pe)")
            setRequestProperty("Accept-Language", "es")
        }
        if (conn.responseCode == HttpURLConnection.HTTP_OK) {
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val array = JSONArray(body)
            if (array.length() > 0) {
                val obj = array.getJSONObject(0)
                val lat = obj.optDouble("lat", Double.NaN)
                val lon = obj.optDouble("lon", Double.NaN)
                val addr = obj.optJSONObject("address")
                val road = addr?.optString("road").orEmpty().ifBlank {
                    cleanStreet.ifBlank { localFallback.primaryStreet }
                }
                val cityPart = listOfNotNull(
                    addr?.optString("suburb")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("city_district")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("city")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("town")?.takeIf { it.isNotBlank() },
                    addr?.optString("state")?.takeIf { it.isNotBlank() }
                ).distinct().take(2).joinToString(", ")
                if (!lat.isNaN() && !lon.isNaN()) {
                    return@withContext localFallback.copy(
                        lat = lat,
                        lon = lon,
                        zoneLabel = cityPart.ifBlank { cleanDistrict.ifBlank { localFallback.zoneLabel } },
                        primaryStreet = road.take(28),
                        suggestedPinX = 0.5f,
                        suggestedPinY = 0.5f,
                        isLiveGeocoded = true
                    )
                }
            }
        }
        conn.disconnect()
    } catch (_: Exception) {
        // Fallback to Android Geocoder / local Peruvian catalog
    }

    try {
        if (Geocoder.isPresent()) {
            val geocoder = Geocoder(context, Locale("es", "PE"))
            val results = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                null
            } else {
                geocoder.getFromLocationName(query, 1)
            }
            val first = results?.firstOrNull()
            if (first != null) {
                val road = first.thoroughfare ?: cleanStreet.ifBlank { localFallback.primaryStreet }
                val locality = listOfNotNull(first.locality ?: first.subAdminArea, first.adminArea)
                    .distinct()
                    .take(2)
                    .joinToString(", ")
                return@withContext localFallback.copy(
                    lat = first.latitude,
                    lon = first.longitude,
                    zoneLabel = locality.ifBlank { localFallback.zoneLabel },
                    primaryStreet = road.take(28),
                    suggestedPinX = 0.5f,
                    suggestedPinY = 0.5f,
                    isLiveGeocoded = true
                )
            }
        }
    } catch (_: Exception) {
        // Use local Peruvian preset fallback
    }

    return@withContext null
}

/**
 * Loads clean, bright CartoDB Voyager @2x retina map tiles (Uber/Airbnb/Rappi-style vector raster)
 * directly over our bright architectural fallback canvas.
 */
@Composable
private fun KoraModernTileLayer(
    centerLat: Double,
    centerLon: Double,
    zoom: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val n = 2.0.pow(zoom.toDouble())
    val safeLat = centerLat.coerceIn(-85.0, 85.0)
    val latRad = Math.toRadians(safeLat)
    val exactTileX = (centerLon + 180.0) / 360.0 * n
    val exactTileY = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n

    val centerTileX = floor(exactTileX).toInt()
    val centerTileY = floor(exactTileY).toInt()
    val fracX = (exactTileX - centerTileX).toFloat()
    val fracY = (exactTileY - centerTileY).toFloat()

    val tileSizeDp = 240.dp
    val maxTileIndex = (1 shl zoom) - 1

    BoxWithConstraints(modifier = modifier.clip(RoundedCornerShape(20.dp))) {
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }
        val tilePx = with(density) { tileSizeDp.toPx() }

        val originX = boxW / 2f - (1f + fracX) * tilePx
        val originY = boxH / 2f - (1f + fracY) * tilePx

        for (dx in -1..1) {
            for (dy in -1..1) {
                val tx = ((centerTileX + dx) % (maxTileIndex + 1) + (maxTileIndex + 1)) % (maxTileIndex + 1)
                val ty = (centerTileY + dy).coerceIn(0, maxTileIndex)
                val sub = listOf("a", "b", "c", "d")[abs(tx + ty) % 4]
                val tileUrl = "https://$sub.basemaps.cartocdn.com/rastertiles/voyager/$zoom/$tx/$ty@2x.png"

                val request = remember(tileUrl) {
                    ImageRequest.Builder(context)
                        .data(tileUrl)
                        .addHeader("User-Agent", "KoraStoreAndroid/1.0")
                        .crossfade(true)
                        .build()
                }

                AsyncImage(
                    model = request,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (originX + (dx + 1) * tilePx).roundToInt(),
                                y = (originY + (dy + 1) * tilePx).roundToInt()
                            )
                        }
                        .size(tileSizeDp)
                )
            }
        }
    }
}

/**
 * Bright, crisp Apple-Maps / Carto-Voyager inspired urban canvas rendered instantly offline
 * or while retina tiles fade in. Always airy, luminous and modern — never dark or gloomy.
 */
@Composable
fun KoraCityMapBackground(
    primaryStreet: String = "Av. Pardo",
    landmark: String = "Parque Kennedy",
    secondaryStreet: String = "Av. Larco",
    hasWaterfront: Boolean = true,
    modifier: Modifier = Modifier
) {
    val landColor = Color(0xFFF3F6FA)
    val waterDeep = Color(0xFFA7DCFB)
    val waterShore = Color(0xFFD5EFFD)
    val parkBase = Color(0xFFC8F3DB)
    val parkBorder = Color(0xFF96DDB7)
    val parkTreeLight = Color(0xFF8BE2B2)
    val parkTreeDeep = Color(0xFF55C689)
    val buildingShadow = Color(0xFFDCE3EF)
    val buildingTop = Color(0xFFFFFFFF)
    val buildingWarmTop = Color(0xFFF7F4FD)
    val streetBorder = Color(0xFFDCE3EE)
    val streetFill = Color(0xFFFFFFFF)
    val avenueBorder = Color(0xFFEDD182)
    val avenueFill = Color(0xFFFFF6D9)

    Box(modifier = modifier.background(landColor)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bShadowOffset = 2.5.dp.toPx()

            if (hasWaterfront) {
                val waterPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.14f, 0f)
                    cubicTo(w * 0.18f, h * 0.34f, w * 0.09f, h * 0.68f, w * 0.16f, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(waterPath, color = waterDeep)

                val shoreFoam = Path().apply {
                    moveTo(w * 0.125f, 0f)
                    lineTo(w * 0.155f, 0f)
                    cubicTo(w * 0.195f, h * 0.34f, w * 0.105f, h * 0.68f, w * 0.175f, h)
                    lineTo(w * 0.145f, h)
                    cubicTo(w * 0.075f, h * 0.68f, w * 0.165f, h * 0.34f, w * 0.125f, 0f)
                    close()
                }
                drawPath(shoreFoam, color = waterShore)

                val maleconPark = Path().apply {
                    moveTo(w * 0.155f, 0f)
                    lineTo(w * 0.21f, 0f)
                    cubicTo(w * 0.25f, h * 0.34f, w * 0.16f, h * 0.68f, w * 0.23f, h)
                    lineTo(w * 0.175f, h)
                    cubicTo(w * 0.105f, h * 0.68f, w * 0.195f, h * 0.34f, w * 0.155f, 0f)
                    close()
                }
                drawPath(maleconPark, color = parkBase)
            }

            // Crisp 3D-feel architectural city blocks
            val blocks = listOf(
                Triple(0.25f, 0.09f, Pair(0.13f, 0.15f)),
                Triple(0.43f, 0.08f, Pair(0.16f, 0.16f)),
                Triple(0.65f, 0.09f, Pair(0.14f, 0.15f)),
                Triple(0.84f, 0.08f, Pair(0.12f, 0.16f)),
                Triple(0.24f, 0.34f, Pair(0.14f, 0.17f)),
                Triple(0.65f, 0.34f, Pair(0.15f, 0.18f)),
                Triple(0.85f, 0.33f, Pair(0.11f, 0.17f)),
                Triple(0.25f, 0.62f, Pair(0.15f, 0.15f)),
                Triple(0.46f, 0.65f, Pair(0.13f, 0.14f)),
                Triple(0.66f, 0.62f, Pair(0.14f, 0.16f)),
                Triple(0.85f, 0.63f, Pair(0.11f, 0.15f)),
                Triple(0.27f, 0.84f, Pair(0.16f, 0.11f)),
                Triple(0.67f, 0.84f, Pair(0.15f, 0.11f))
            )
            val blockRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
            blocks.forEachIndexed { idx, (bx, by, dims) ->
                val topLeft = Offset(w * bx, h * by)
                val sz = Size(w * dims.first, h * dims.second)
                drawRoundRect(
                    color = buildingShadow,
                    topLeft = Offset(topLeft.x + bShadowOffset, topLeft.y + bShadowOffset),
                    size = sz,
                    cornerRadius = blockRadius
                )
                drawRoundRect(
                    color = if (idx % 3 == 0) buildingWarmTop else buildingTop,
                    topLeft = topLeft,
                    size = sz,
                    cornerRadius = blockRadius
                )
            }

            if (!hasWaterfront) {
                listOf(
                    Triple(0.04f, 0.10f, Pair(0.14f, 0.15f)),
                    Triple(0.04f, 0.35f, Pair(0.14f, 0.17f)),
                    Triple(0.04f, 0.63f, Pair(0.14f, 0.15f))
                ).forEach { (bx, by, dims) ->
                    val topLeft = Offset(w * bx, h * by)
                    val sz = Size(w * dims.first, h * dims.second)
                    drawRoundRect(
                        color = buildingShadow,
                        topLeft = Offset(topLeft.x + bShadowOffset, topLeft.y + bShadowOffset),
                        size = sz,
                        cornerRadius = blockRadius
                    )
                    drawRoundRect(
                        color = buildingTop,
                        topLeft = topLeft,
                        size = sz,
                        cornerRadius = blockRadius
                    )
                }
            }

            // Lush central park / plaza with tree canopies
            val parkTopLeft = Offset(w * 0.43f, h * 0.41f)
            val parkSize = Size(w * 0.17f, h * 0.19f)
            val parkRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            drawRoundRect(color = parkBase, topLeft = parkTopLeft, size = parkSize, cornerRadius = parkRadius)
            drawRoundRect(
                color = parkBorder,
                topLeft = parkTopLeft,
                size = parkSize,
                cornerRadius = parkRadius,
                style = Stroke(width = 1.2.dp.toPx())
            )
            // Organic tree clusters inside park
            val trees = listOf(
                Offset(w * 0.465f, h * 0.46f) to 7.dp.toPx(),
                Offset(w * 0.545f, h * 0.455f) to 6.dp.toPx(),
                Offset(w * 0.48f, h * 0.545f) to 6.5.dp.toPx(),
                Offset(w * 0.56f, h * 0.54f) to 7.5.dp.toPx()
            )
            trees.forEach { (center, r) ->
                drawCircle(color = parkTreeLight, radius = r, center = center)
                drawCircle(color = parkTreeDeep, radius = r * 0.55f, center = Offset(center.x - r * 0.15f, center.y - r * 0.15f))
            }

            // Secondary crisp white streets
            val leftEdge = if (hasWaterfront) w * 0.21f else 0f
            val secondaryStreets = listOf(
                Offset(leftEdge, h * 0.28f) to Offset(w, h * 0.28f),
                Offset(leftEdge, h * 0.57f) to Offset(w, h * 0.57f),
                Offset(leftEdge, h * 0.81f) to Offset(w, h * 0.81f),
                Offset(w * 0.405f, 0f) to Offset(w * 0.405f, h),
                Offset(w * 0.62f, 0f) to Offset(w * 0.62f, h),
                Offset(w * 0.82f, 0f) to Offset(w * 0.82f, h),
                Offset(w * 0.22f, 0f) to Offset(w * 0.22f, h)
            )
            secondaryStreets.forEach { (start, end) ->
                drawLine(streetBorder, start, end, strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
            }
            secondaryStreets.forEach { (start, end) ->
                drawLine(streetFill, start, end, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
            }

            // Main airy avenues
            val avenues = listOf(
                Offset(if (hasWaterfront) w * 0.18f else 0f, h * 0.31f) to Offset(w, h * 0.30f),
                Offset(w * 0.47f, h * 0.31f) to Offset(w * 0.52f, h),
                Offset(w * 0.47f, h * 0.31f) to Offset(w * 0.92f, 0f),
                Offset(if (hasWaterfront) w * 0.20f else 0f, h * 0.77f) to Offset(w, h * 0.73f)
            )
            avenues.forEach { (start, end) ->
                drawLine(avenueBorder, start, end, strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
            }
            avenues.forEach { (start, end) ->
                drawLine(avenueFill, start, end, strokeWidth = 7.5.dp.toPx(), cap = StrokeCap.Round)
            }

            // Roundabout plaza
            val ovaloCenter = Offset(w * 0.47f, h * 0.31f)
            drawCircle(color = avenueBorder, radius = 15.dp.toPx(), center = ovaloCenter)
            drawCircle(color = avenueFill, radius = 12.5.dp.toPx(), center = ovaloCenter)
            drawCircle(color = parkBase, radius = 7.dp.toPx(), center = ovaloCenter)
            drawCircle(color = parkBorder, radius = 7.dp.toPx(), center = ovaloCenter, style = Stroke(1.2.dp.toPx()))
        }

        // Subtle legible city street badges (kept clear of corners)
        MapStreetLabel(
            text = primaryStreet,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 74.dp, top = 46.dp)
        )
        MapStreetLabel(
            text = landmark,
            isPark = true,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 28.dp, start = 20.dp)
        )
        MapStreetLabel(
            text = secondaryStreet,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp, start = 48.dp)
        )
    }
}

@Composable
private fun MapStreetLabel(
    text: String,
    isPark: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isPark) Color(0xFFE8F9EF) else Color.White.copy(alpha = 0.92f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(
            0.8.dp,
            if (isPark) Color(0xFF79D4A1) else Color(0xFFD5DCE8)
        ),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isPark) Color(0xFF176641) else KoraPlumInk.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
        )
    }
}

@Composable
fun KoraInteractiveAddressMap(
    pinX: Float,
    pinY: Float,
    onPinMoved: (Float, Float) -> Unit,
    centerLat: Double = -12.1211,
    centerLon: Double = -77.0293,
    zoomLevel: Int = 15,
    zoneLabel: String = "Miraflores, Lima",
    primaryStreetLabel: String = "Av. Pardo",
    landmarkLabel: String = "Parque Kennedy",
    secondaryStreetLabel: String = "Av. Larco",
    hasWaterfront: Boolean = true,
    isSearching: Boolean = false,
    isLiveGeocoded: Boolean = false,
    manualOverride: Boolean = false,
    onRecenterToAddress: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var zoomOffset by remember { mutableIntStateOf(0) }
    val effectiveZoom = (zoomLevel + zoomOffset).coerceIn(12, 18)

    var isDragging by remember { mutableStateOf(false) }

    val animatedPinX by animateFloatAsState(
        targetValue = pinX,
        animationSpec = if (isDragging) spring(stiffness = Spring.StiffnessHigh) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pinX"
    )
    val animatedPinY by animateFloatAsState(
        targetValue = pinY,
        animationSpec = if (isDragging) spring(stiffness = Spring.StiffnessHigh) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pinY"
    )

    val pinLiftPx by animateDpAsState(
        targetValue = if (isDragging) 10.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pinLift"
    )

    val pulseTransition = rememberInfiniteTransition(label = "pinPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.34f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.5.dp,
                color = KoraVioletPrimary.copy(alpha = 0.28f),
                shape = RoundedCornerShape(22.dp)
            )
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    isDragging = false
                    val nx = (offset.x / size.width).coerceIn(0.12f, 0.88f)
                    val ny = (offset.y / size.height).coerceIn(0.20f, 0.84f)
                    onPinMoved(nx, ny)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false }
                ) { change, _ ->
                    change.consume()
                    val nx = (change.position.x / size.width).coerceIn(0.12f, 0.88f)
                    val ny = (change.position.y / size.height).coerceIn(0.20f, 0.84f)
                    onPinMoved(nx, ny)
                }
            }
    ) {
        val mapWidthPx = constraints.maxWidth.toFloat()
        val mapHeightPx = constraints.maxHeight.toFloat()

        // Bright architectural base
        KoraCityMapBackground(
            primaryStreet = primaryStreetLabel,
            landmark = landmarkLabel,
            secondaryStreet = secondaryStreetLabel,
            hasWaterfront = hasWaterfront,
            modifier = Modifier.fillMaxSize()
        )

        // Retina CartoDB Voyager tiles synced live to typed city & street
        KoraModernTileLayer(
            centerLat = centerLat,
            centerLon = centerLon,
            zoom = effectiveZoom,
            modifier = Modifier.fillMaxSize()
        )

        // Pulsing location halo + ground shadow + modern 3D Kora Pin
        Canvas(modifier = Modifier.fillMaxSize()) {
            val px = size.width * animatedPinX
            val py = size.height * animatedPinY
            val lift = pinLiftPx.toPx()

            // Animated pulsing radar ring at ground target
            drawCircle(
                color = KoraVioletPrimary.copy(alpha = pulseAlpha),
                radius = 22.dp.toPx() * pulseScale,
                center = Offset(px, py)
            )
            drawCircle(
                color = KoraVioletPrimary.copy(alpha = 0.16f),
                radius = 16.dp.toPx(),
                center = Offset(px, py)
            )

            // Crosshair ground anchor dot when lifting
            if (isDragging) {
                drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = Offset(px, py))
                drawCircle(color = KoraVioletPrimary, radius = 3.dp.toPx(), center = Offset(px, py))
            }

            // Ground shadow
            val shadowScale = if (isDragging) 0.72f else 1f
            drawOval(
                color = KoraPlumInk.copy(alpha = if (isDragging) 0.22f else 0.30f),
                topLeft = Offset(px - 9.dp.toPx() * shadowScale, py - 3.dp.toPx() * shadowScale),
                size = Size(18.dp.toPx() * shadowScale, 6.dp.toPx() * shadowScale)
            )

            // 3D Violet Pin body lifted by pinLiftPx
            val pinTipY = py - lift
            val pinH = 36.dp.toPx()
            val pinR = 14.dp.toPx()
            val headCenterY = pinTipY - pinH + pinR
            val pinPath = Path().apply {
                moveTo(px, pinTipY)
                cubicTo(
                    px - pinR * 0.45f, pinTipY - pinH * 0.32f,
                    px - pinR, headCenterY + pinR * 0.48f,
                    px - pinR, headCenterY
                )
                cubicTo(
                    px - pinR, headCenterY - pinR * 0.88f,
                    px + pinR, headCenterY - pinR * 0.88f,
                    px + pinR, headCenterY
                )
                cubicTo(
                    px + pinR, headCenterY + pinR * 0.48f,
                    px + pinR * 0.45f, pinTipY - pinH * 0.32f,
                    px, pinTipY
                )
                close()
            }
            drawPath(
                path = pinPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF936BF5), KoraVioletPrimary, Color(0xFF5D34CB)),
                    startY = headCenterY - pinR,
                    endY = pinTipY
                )
            )
            drawPath(pinPath, color = Color.White, style = Stroke(width = 2.dp.toPx()))
            drawCircle(Color.White, radius = pinR * 0.42f, center = Offset(px, headCenterY))
            drawCircle(KoraVioletPrimary.copy(alpha = 0.25f), radius = pinR * 0.16f, center = Offset(px, headCenterY))
        }

        // Floating callout pill right above the pin head
        val pinXpx = mapWidthPx * animatedPinX
        val pinYpx = mapHeightPx * animatedPinY
        val density = LocalDensity.current
        val pillOffsetX = with(density) { (pinXpx - 56.dp.toPx()).roundToInt() }
        val pillOffsetY = with(density) { (pinYpx - 68.dp.toPx() - pinLiftPx.toPx()).roundToInt() }

        Surface(
            color = if (isDragging) KoraVioletPrimary else Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 4.dp,
            border = BorderStroke(
                1.dp,
                if (isDragging) Color.White.copy(alpha = 0.5f) else KoraVioletPrimary.copy(alpha = 0.3f)
            ),
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = pillOffsetX.coerceIn(10, (mapWidthPx - with(density) { 124.dp.toPx() }).roundToInt().coerceAtLeast(10)),
                        y = pillOffsetY.coerceAtLeast(38)
                    )
                }
        ) {
            Text(
                text = if (isDragging) "Suelta para fijar" else "Entrega aquí",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDragging) Color.White else KoraPlumInk,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
            )
        }

        // Top-left active zone badge
        Surface(
            color = Color.White.copy(alpha = 0.95f),
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSearching) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(13.dp),
                        color = KoraVioletPrimary
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isLiveGeocoded) EmeraldSuccess else KoraVioletPrimary)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = zoneLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = KoraPlumInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Top-right recenter button or drag instruction chip
        Surface(
            color = if (manualOverride && onRecenterToAddress != null) KoraVioletPrimary else Color.White.copy(alpha = 0.95f),
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 3.dp,
            border = BorderStroke(
                1.dp,
                if (manualOverride && onRecenterToAddress != null) KoraVioletPrimary else Color(0xFFE2E8F0)
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .then(
                    if (manualOverride && onRecenterToAddress != null) {
                        Modifier.clickable {
                            zoomOffset = 0
                            onRecenterToAddress()
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = if (manualOverride && onRecenterToAddress != null) Color.White else KoraVioletPrimary,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (manualOverride && onRecenterToAddress != null) "Centrar pin" else "Toca o arrastra",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (manualOverride && onRecenterToAddress != null) Color.White else KoraPlumInk
                )
            }
        }

        // Bottom-left friendly street pill
        Surface(
            color = Color.White.copy(alpha = 0.95f),
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 10.dp, end = 64.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = KoraVioletPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = primaryStreetLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = KoraPlumInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Bottom-right intuitive Zoom + / - capsule
        Surface(
            color = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { if (effectiveZoom < 18) zoomOffset++ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Acercar mapa",
                        tint = if (effectiveZoom < 18) KoraPlumInk else KoraPlumInk.copy(alpha = 0.35f),
                        modifier = Modifier.size(17.dp)
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.width(24.dp),
                    color = Color(0xFFE2E8F0)
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { if (effectiveZoom > 12) zoomOffset-- },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Alejar mapa",
                        tint = if (effectiveZoom > 12) KoraPlumInk else KoraPlumInk.copy(alpha = 0.35f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun KoraLiveTrackingMap(
    progress: Float,
    destinationStreet: String = "",
    destinationLabel: String = "",
    modifier: Modifier = Modifier
) {
    val routeColor = KoraVioletPrimary
    val geo = remember(destinationStreet, destinationLabel) {
        resolveLocalPeruLocation(destinationStreet, destinationLabel)
    }

    val pulseTransition = rememberInfiniteTransition(label = "trackingPulse")
    val pulseRadiusFactor by pulseTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    val clamped = progress.coerceIn(0.08f, 0.94f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .shadow(3.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 1.2.dp,
                color = KoraVioletPrimary.copy(alpha = 0.25f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        val density = LocalDensity.current
        val boxW = constraints.maxWidth.toFloat()
        val boxH = constraints.maxHeight.toFloat()

        KoraCityMapBackground(
            primaryStreet = geo.primaryStreet,
            landmark = geo.landmark,
            secondaryStreet = geo.secondaryStreet,
            hasWaterfront = geo.hasWaterfront,
            modifier = Modifier.fillMaxSize()
        )

        KoraModernTileLayer(
            centerLat = geo.lat,
            centerLon = geo.lon,
            zoom = 14,
            modifier = Modifier.fillMaxSize()
        )

        // Smooth curved delivery route on Canvas
        val startFrac = Offset(0.18f, 0.74f)
        val ctrl1Frac = Offset(0.32f, 0.34f)
        val ctrl2Frac = Offset(0.62f, 0.56f)
        val endFrac = Offset(0.82f, 0.28f)

        fun evalCubic(t: Float): Offset {
            val u = 1f - t
            val tt = t * t
            val uu = u * u
            val uuu = uu * u
            val ttt = tt * t
            val x = uuu * startFrac.x + 3f * uu * t * ctrl1Frac.x + 3f * u * tt * ctrl2Frac.x + ttt * endFrac.x
            val y = uuu * startFrac.y + 3f * uu * t * ctrl1Frac.y + 3f * u * tt * ctrl2Frac.y + ttt * endFrac.y
            return Offset(x * boxW, y * boxH)
        }

        val courierPx = evalCubic(clamped)
        val startPx = Offset(startFrac.x * boxW, startFrac.y * boxH)
        val endPx = Offset(endFrac.x * boxW, endFrac.y * boxH)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val start = Offset(startFrac.x * size.width, startFrac.y * size.height)
            val c1 = Offset(ctrl1Frac.x * size.width, ctrl1Frac.y * size.height)
            val c2 = Offset(ctrl2Frac.x * size.width, ctrl2Frac.y * size.height)
            val end = Offset(endFrac.x * size.width, endFrac.y * size.height)

            val fullRoute = Path().apply {
                moveTo(start.x, start.y)
                cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)
            }

            // Soft white casing + dashed remaining track
            drawPath(
                path = fullRoute,
                color = Color.White.copy(alpha = 0.85f),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = fullRoute,
                color = routeColor.copy(alpha = 0.35f),
                style = Stroke(
                    width = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )

            // Sampled completed curve up to courier
            val steps = 28
            val completedPath = Path()
            for (i in 0..steps) {
                val t = clamped * (i / steps.toFloat())
                val u = 1f - t
                val x = (u * u * u * startFrac.x + 3f * u * u * t * ctrl1Frac.x + 3f * u * t * t * ctrl2Frac.x + t * t * t * endFrac.x) * size.width
                val y = (u * u * u * startFrac.y + 3f * u * u * t * ctrl1Frac.y + 3f * u * t * t * ctrl2Frac.y + t * t * t * endFrac.y) * size.height
                if (i == 0) completedPath.moveTo(x, y) else completedPath.lineTo(x, y)
            }

            drawPath(
                path = completedPath,
                brush = Brush.horizontalGradient(listOf(routeColor, EmeraldSuccess)),
                style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Pulsing halo at destination & courier
            drawCircle(
                color = EmeraldSuccess.copy(alpha = pulseAlpha),
                radius = 18.dp.toPx() * pulseRadiusFactor,
                center = end
            )
            drawCircle(
                color = routeColor.copy(alpha = 0.22f),
                radius = 18.dp.toPx(),
                center = Offset(courierPx.x, courierPx.y)
            )
        }

        // Origin Store Badge
        Surface(
            color = KoraPlumInk,
            shape = CircleShape,
            shadowElevation = 4.dp,
            border = BorderStroke(2.dp, Color.White),
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (startPx.x - with(density) { 14.dp.toPx() }).roundToInt(),
                        y = (startPx.y - with(density) { 14.dp.toPx() }).roundToInt()
                    )
                }
                .size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = "Tienda Kora",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        // Destination Target Badge
        Surface(
            color = EmeraldSuccess,
            shape = CircleShape,
            shadowElevation = 4.dp,
            border = BorderStroke(2.dp, Color.White),
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (endPx.x - with(density) { 15.dp.toPx() }).roundToInt(),
                        y = (endPx.y - with(density) { 15.dp.toPx() }).roundToInt()
                    )
                }
                .size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Tu destino",
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        // Live Moving Courier Scooter Badge
        Surface(
            color = Color.White,
            shape = CircleShape,
            shadowElevation = 6.dp,
            border = BorderStroke(2.5.dp, KoraVioletPrimary),
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (courierPx.x - with(density) { 17.dp.toPx() }).roundToInt(),
                        y = (courierPx.y - with(density) { 17.dp.toPx() }).roundToInt()
                    )
                }
                .size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.DeliveryDining,
                    contentDescription = "Repartidor en camino",
                    tint = KoraVioletPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Top-left Route Summary Pill
        Surface(
            color = Color.White.copy(alpha = 0.95f),
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                text = "Kora Studio → ${geo.primaryStreet}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = KoraPlumInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // Top-right Active Zone Pill
        Surface(
            color = EmeraldSuccess,
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Text(
                text = geo.zoneLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
