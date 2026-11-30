package com.h9smartdrive.app.data.weather

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class WeatherKind {
    CLEAR,
    MOSTLY_CLEAR,
    PARTLY_CLOUDY,
    OVERCAST,
    FOG,
    DRIZZLE,
    RAIN,
    SLEET,
    SNOW,
    THUNDERSTORM,
    UNKNOWN,
}

data class WeatherState(
    val cityAr: String = "",
    val cityEn: String = "",
    val kind: WeatherKind = WeatherKind.UNKNOWN,
    val isDay: Boolean = true,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val updatedAtMillis: Long = 0L,
)

class WeatherRepository(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(loadCached())
    val state: StateFlow<WeatherState> = _state.asStateFlow()

    suspend fun refresh(latitude: Double, longitude: Double) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val current = _state.value
        val sameArea = current.latitude != null && current.longitude != null &&
            distanceKm(latitude, longitude, current.latitude, current.longitude) < AREA_REFRESH_KM
        if (sameArea && now - current.updatedAtMillis < REFRESH_INTERVAL_MS) return@withContext

        val nearest = nearestKnownCity(latitude, longitude)
        val cityAr = nearest?.nameAr ?: geocodeCity(latitude, longitude, Locale.forLanguageTag("ar-SA"))
            ?: "الموقع الحالي"
        val cityEn = nearest?.nameEn ?: geocodeCity(latitude, longitude, Locale.ENGLISH)
            ?: "Current location"
        val sample = runCatching { fetchCurrentWeather(latitude, longitude) }.getOrNull()
        val next = WeatherState(
            cityAr = cityAr,
            cityEn = cityEn,
            kind = sample?.kind ?: if (sameArea) current.kind else WeatherKind.UNKNOWN,
            isDay = sample?.isDay ?: if (sameArea) current.isDay else true,
            latitude = latitude,
            longitude = longitude,
            updatedAtMillis = if (sample != null) now else current.updatedAtMillis,
        )
        _state.value = next
        save(next)
    }

    @Suppress("DEPRECATION")
    private fun geocodeCity(latitude: Double, longitude: Double, locale: Locale): String? {
        if (!Geocoder.isPresent()) return null
        return runCatching {
            Geocoder(appContext, locale).getFromLocation(latitude, longitude, 1)
                ?.firstOrNull()
                ?.let { it.locality ?: it.subAdminArea ?: it.adminArea }
                ?.takeIf(String::isNotBlank)
        }.getOrNull()
    }

    private fun fetchCurrentWeather(latitude: Double, longitude: Double): WeatherSample {
        val lat = String.format(Locale.US, "%.4f", latitude)
        val lon = String.format(Locale.US, "%.4f", longitude)
        val url = URL(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon&current=weather_code,is_day&timezone=auto&forecast_days=1",
        )
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6_000
            readTimeout = 6_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "H9-Smart-Drive/${android.os.Build.VERSION.SDK_INT}")
        }
        return try {
            check(connection.responseCode in 200..299) { "Weather HTTP ${connection.responseCode}" }
            val json = connection.inputStream.bufferedReader().use { it.readText() }
            val current = JSONObject(json).getJSONObject("current")
            WeatherSample(
                kind = weatherKindForCode(current.getInt("weather_code")),
                isDay = current.optInt("is_day", 1) == 1,
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun loadCached(): WeatherState = WeatherState(
        cityAr = preferences.getString(KEY_CITY_AR, "").orEmpty(),
        cityEn = preferences.getString(KEY_CITY_EN, "").orEmpty(),
        kind = runCatching {
            WeatherKind.valueOf(preferences.getString(KEY_KIND, WeatherKind.UNKNOWN.name).orEmpty())
        }.getOrDefault(WeatherKind.UNKNOWN),
        isDay = preferences.getBoolean(KEY_IS_DAY, true),
        updatedAtMillis = preferences.getLong(KEY_UPDATED_AT, 0L),
    )

    private fun save(state: WeatherState) {
        preferences.edit()
            .putString(KEY_CITY_AR, state.cityAr)
            .putString(KEY_CITY_EN, state.cityEn)
            .putString(KEY_KIND, state.kind.name)
            .putBoolean(KEY_IS_DAY, state.isDay)
            .putLong(KEY_UPDATED_AT, state.updatedAtMillis)
            .apply()
    }

    private data class WeatherSample(val kind: WeatherKind, val isDay: Boolean)

    private companion object {
        const val PREFERENCES = "h9_weather_cache"
        const val KEY_CITY_AR = "city_ar"
        const val KEY_CITY_EN = "city_en"
        const val KEY_KIND = "kind"
        const val KEY_IS_DAY = "is_day"
        const val KEY_UPDATED_AT = "updated_at"
        const val REFRESH_INTERVAL_MS = 30 * 60 * 1_000L
        const val AREA_REFRESH_KM = 20.0
    }
}

internal fun weatherKindForCode(code: Int): WeatherKind = when (code) {
    0 -> WeatherKind.CLEAR
    1 -> WeatherKind.MOSTLY_CLEAR
    2 -> WeatherKind.PARTLY_CLOUDY
    3 -> WeatherKind.OVERCAST
    45, 48 -> WeatherKind.FOG
    51, 53, 55 -> WeatherKind.DRIZZLE
    56, 57, 66, 67 -> WeatherKind.SLEET
    61, 63, 65, 80, 81, 82 -> WeatherKind.RAIN
    71, 73, 75, 77, 85, 86 -> WeatherKind.SNOW
    95, 96, 99 -> WeatherKind.THUNDERSTORM
    else -> WeatherKind.UNKNOWN
}

private data class KnownCity(
    val nameAr: String,
    val nameEn: String,
    val latitude: Double,
    val longitude: Double,
)

private fun nearestKnownCity(latitude: Double, longitude: Double): KnownCity? = SAUDI_CITIES
    .minByOrNull { distanceKm(latitude, longitude, it.latitude, it.longitude) }
    ?.takeIf { distanceKm(latitude, longitude, it.latitude, it.longitude) <= 110.0 }

private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6_371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    return earthRadiusKm * 2 * asin(sqrt(a))
}

private val SAUDI_CITIES = listOf(
    KnownCity("الرياض", "Riyadh", 24.7136, 46.6753),
    KnownCity("بريدة", "Buraydah", 26.3592, 43.9818),
    KnownCity("جدة", "Jeddah", 21.4858, 39.1925),
    KnownCity("مكة المكرمة", "Makkah", 21.3891, 39.8579),
    KnownCity("المدينة المنورة", "Madinah", 24.5247, 39.5692),
    KnownCity("الدمام", "Dammam", 26.4207, 50.0888),
    KnownCity("الخبر", "Khobar", 26.2172, 50.1971),
    KnownCity("الأحساء", "Al Ahsa", 25.3830, 49.5860),
    KnownCity("الجبيل", "Jubail", 27.0174, 49.6225),
    KnownCity("الطائف", "Taif", 21.2703, 40.4158),
    KnownCity("تبوك", "Tabuk", 28.3838, 36.5550),
    KnownCity("حائل", "Hail", 27.5114, 41.7208),
    KnownCity("أبها", "Abha", 18.2164, 42.5053),
    KnownCity("جازان", "Jazan", 16.8894, 42.5511),
    KnownCity("نجران", "Najran", 17.5656, 44.2289),
    KnownCity("ينبع", "Yanbu", 24.0895, 38.0618),
    KnownCity("سكاكا", "Sakaka", 29.9697, 40.2064),
    KnownCity("عرعر", "Arar", 30.9753, 41.0381),
    KnownCity("الباحة", "Al Bahah", 20.0129, 41.4677),
)
