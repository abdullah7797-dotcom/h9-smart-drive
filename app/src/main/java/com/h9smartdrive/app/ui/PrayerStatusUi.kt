package com.h9smartdrive.app.ui

import android.icu.util.IslamicCalendar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.h9smartdrive.app.data.prayer.PrayerTimeline
import com.h9smartdrive.app.data.prayer.PrayerTimesEngine
import com.h9smartdrive.app.data.prayer.PrayerTimingMode
import com.h9smartdrive.app.data.vehicle.VehicleSnapshot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.round

internal data class PrayerStatusUi(
    val hijriDate: String,
    val gregorianDate: String,
    val headline: String,
    val supporting: String,
    val isPostAdhan: Boolean = false,
    val prayerName: String? = null,
    val prayerTime: String? = null,
    val timingText: String? = null,
)

@Composable
internal fun rememberPrayerStatus(vehicle: VehicleSnapshot, arabic: Boolean): PrayerStatusUi {
    val nowMillis = rememberCurrentTimeMillis()
    val locale = remember(arabic) { if (arabic) Locale.forLanguageTag("ar-SA") else Locale.ENGLISH }
    val timeZone = TimeZone.getDefault()
    val hijriDate = remember(nowMillis / 60_000L, arabic, timeZone.id) {
        formatHijriDate(nowMillis, timeZone, arabic)
    }
    val gregorianDate = remember(nowMillis / 60_000L, arabic, timeZone.id) {
        SimpleDateFormat(if (arabic) "d MMMM yyyy 'م'" else "d MMMM yyyy", locale).apply {
            this.timeZone = timeZone
        }.format(Date(nowMillis)).toEnglishNumerals()
    }

    val latitude = vehicle.latitude.value?.let { round(it * 100.0) / 100.0 }
    val longitude = vehicle.longitude.value?.let { round(it * 100.0) / 100.0 }
    if (latitude == null || longitude == null) {
        return PrayerStatusUi(
            hijriDate = hijriDate,
            gregorianDate = gregorianDate,
            headline = if (arabic) "بانتظار موقع السيارة" else "Waiting for vehicle location",
            supporting = if (arabic) "فعّل GPS لحساب مواقيت الصلاة" else "Enable GPS to calculate prayer times",
        )
    }

    val localDay = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
        .format(Date(nowMillis))
    val moments = remember(latitude, longitude, localDay, timeZone.id) {
        runCatching {
            PrayerTimesEngine.momentsAround(latitude, longitude, nowMillis, timeZone)
        }.getOrDefault(emptyList())
    }
    val timing = PrayerTimeline.resolve(moments, nowMillis)
        ?: return PrayerStatusUi(
            hijriDate,
            gregorianDate,
            if (arabic) "تعذر حساب مواقيت الصلاة" else "Prayer times unavailable",
            if (arabic) "تحقق من الوقت والموقع" else "Check the time and location",
        )

    val prayerName = if (arabic) timing.prayer.labelAr else timing.prayer.labelEn
    val prayerLabel = if (arabic) "صلاة $prayerName" else prayerName
    val prayerTime = SimpleDateFormat(if (arabic) "h:mm a" else "h:mm a", locale).apply {
        this.timeZone = timeZone
    }.format(Date(timing.prayerTimeMillis)).toEnglishNumerals()
    val duration = formatDuration(timing.durationMillis)

    return when (timing.mode) {
        PrayerTimingMode.NOW -> PrayerStatusUi(
            hijriDate,
            gregorianDate,
            if (arabic) "حان الآن أذان صلاة $prayerName" else "$prayerName adhan is now",
            if (arabic) "وقت الأذان $prayerTime" else "Adhan at $prayerTime",
            isPostAdhan = true,
            prayerName = prayerLabel,
            prayerTime = prayerTime,
            timingText = if (arabic) "حان الآن وقت الأذان" else "Adhan is now",
        )
        PrayerTimingMode.SINCE_ADHAN -> PrayerStatusUi(
            hijriDate,
            gregorianDate,
            if (arabic) "مرّ على أذان صلاة $prayerName" else "Time since $prayerName adhan",
            if (arabic) "منذ $duration · الأذان $prayerTime" else "$duration ago · Adhan $prayerTime",
            isPostAdhan = true,
            prayerName = prayerLabel,
            prayerTime = prayerTime,
            timingText = if (arabic) "مرّ على الأذان $duration" else "$duration since adhan",
        )
        PrayerTimingMode.UNTIL_NEXT -> PrayerStatusUi(
            hijriDate,
            gregorianDate,
            if (arabic) "موعد أذان صلاة $prayerName · $prayerTime" else "$prayerName adhan · $prayerTime",
            if (arabic) "الوقت المتبقي $duration" else "$duration remaining",
            prayerName = prayerLabel,
            prayerTime = prayerTime,
            timingText = if (arabic) "الوقت المتبقي $duration" else "$duration remaining",
        )
    }
}

private fun formatHijriDate(nowMillis: Long, timeZone: TimeZone, arabic: Boolean): String {
    val calendar = IslamicCalendar(android.icu.util.TimeZone.getTimeZone(timeZone.id)).apply {
        calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        timeInMillis = nowMillis
    }
    val monthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
    )
    val monthsEn = listOf(
        "Muharram", "Safar", "Rabi I", "Rabi II", "Jumada I", "Jumada II",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qidah", "Dhu al-Hijjah",
    )
    val day = calendar.get(Calendar.DAY_OF_MONTH).toString().toEnglishNumerals()
    val year = calendar.get(Calendar.YEAR).toString().toEnglishNumerals()
    val month = (if (arabic) monthsAr else monthsEn)[calendar.get(Calendar.MONTH)]
    return if (arabic) "$day $month $year هـ" else "$day $month $year AH"
}

private fun formatDuration(durationMillis: Long): String {
    val totalMinutes = (durationMillis.coerceAtLeast(0L) / 60_000L).toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return "%02d:%02d".format(Locale.US, hours, minutes).toEnglishNumerals()
}
