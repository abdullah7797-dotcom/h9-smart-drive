package com.h9smartdrive.app.data.prayer

import android.icu.util.IslamicCalendar
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.util.Calendar
import java.util.TimeZone

enum class PrayerName(val labelAr: String, val labelEn: String) {
    FAJR("الفجر", "Fajr"),
    DHUHR("الظهر", "Dhuhr"),
    ASR("العصر", "Asr"),
    MAGHRIB("المغرب", "Maghrib"),
    ISHA("العشاء", "Isha"),
}

data class PrayerMoment(
    val prayer: PrayerName,
    val timeMillis: Long,
)

enum class PrayerTimingMode { NOW, SINCE_ADHAN, UNTIL_NEXT }

data class PrayerTiming(
    val prayer: PrayerName,
    val prayerTimeMillis: Long,
    val durationMillis: Long,
    val mode: PrayerTimingMode,
)

object PrayerTimeline {
    const val POST_ADHAN_WINDOW_MILLIS = 30 * 60 * 1_000L

    fun resolve(moments: List<PrayerMoment>, nowMillis: Long): PrayerTiming? {
        if (moments.isEmpty()) return null
        val sorted = moments.sortedBy(PrayerMoment::timeMillis)
        val previous = sorted.lastOrNull { it.timeMillis <= nowMillis }
        if (previous != null) {
            val elapsed = nowMillis - previous.timeMillis
            if (elapsed < POST_ADHAN_WINDOW_MILLIS) {
                return PrayerTiming(
                    prayer = previous.prayer,
                    prayerTimeMillis = previous.timeMillis,
                    durationMillis = elapsed,
                    mode = if (elapsed < 60_000L) PrayerTimingMode.NOW else PrayerTimingMode.SINCE_ADHAN,
                )
            }
        }

        val next = sorted.firstOrNull { it.timeMillis > nowMillis } ?: return null
        return PrayerTiming(
            prayer = next.prayer,
            prayerTimeMillis = next.timeMillis,
            durationMillis = next.timeMillis - nowMillis,
            mode = PrayerTimingMode.UNTIL_NEXT,
        )
    }
}

object PrayerTimesEngine {
    fun momentsAround(
        latitude: Double,
        longitude: Double,
        nowMillis: Long,
        timeZone: TimeZone,
    ): List<PrayerMoment> {
        require(latitude in -90.0..90.0)
        require(longitude in -180.0..180.0)

        val coordinates = Coordinates(latitude, longitude)
        val localDay = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }

        return (-1..1).flatMap { dayOffset ->
            val day = (localDay.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, dayOffset)
            }
            val date = DateComponents(
                day.get(Calendar.YEAR),
                day.get(Calendar.MONTH) + 1,
                day.get(Calendar.DAY_OF_MONTH),
            )
            val parameters = CalculationMethod.UMM_AL_QURA.parameters.apply {
                if (isRamadan(day, timeZone)) adjustments.isha = 30
            }
            val times = PrayerTimes(coordinates, date, parameters)
            listOf(
                PrayerMoment(PrayerName.FAJR, times.fajr.time),
                PrayerMoment(PrayerName.DHUHR, times.dhuhr.time),
                PrayerMoment(PrayerName.ASR, times.asr.time),
                PrayerMoment(PrayerName.MAGHRIB, times.maghrib.time),
                PrayerMoment(PrayerName.ISHA, times.isha.time),
            )
        }.sortedBy(PrayerMoment::timeMillis)
    }

    private fun isRamadan(day: Calendar, timeZone: TimeZone): Boolean {
        val hijri = IslamicCalendar(android.icu.util.TimeZone.getTimeZone(timeZone.id)).apply {
            calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            timeInMillis = day.timeInMillis
        }
        return hijri.get(Calendar.MONTH) == 8
    }
}
