package com.h9smartdrive.app.data.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrayerTimelineTest {
    private val fajr = PrayerMoment(PrayerName.FAJR, 1_000_000L)
    private val dhuhr = PrayerMoment(PrayerName.DHUHR, 20_000_000L)
    private val asr = PrayerMoment(PrayerName.ASR, 40_000_000L)
    private val moments = listOf(fajr, dhuhr, asr)

    @Test
    fun beforePrayerShowsNextPrayer() {
        val result = PrayerTimeline.resolve(moments, fajr.timeMillis - 60_000L)!!

        assertEquals(PrayerName.FAJR, result.prayer)
        assertEquals(PrayerTimingMode.UNTIL_NEXT, result.mode)
        assertEquals(60_000L, result.durationMillis)
    }

    @Test
    fun firstMinuteShowsAdhanNow() {
        val result = PrayerTimeline.resolve(moments, dhuhr.timeMillis + 59_999L)!!

        assertEquals(PrayerName.DHUHR, result.prayer)
        assertEquals(PrayerTimingMode.NOW, result.mode)
    }

    @Test
    fun withinThirtyMinutesShowsElapsedTime() {
        val result = PrayerTimeline.resolve(moments, dhuhr.timeMillis + 12 * 60_000L)!!

        assertEquals(PrayerName.DHUHR, result.prayer)
        assertEquals(PrayerTimingMode.SINCE_ADHAN, result.mode)
        assertEquals(12 * 60_000L, result.durationMillis)
    }

    @Test
    fun exactlyThirtyMinutesShowsNextPrayer() {
        val result = PrayerTimeline.resolve(moments, dhuhr.timeMillis + 30 * 60_000L)!!

        assertEquals(PrayerName.ASR, result.prayer)
        assertEquals(PrayerTimingMode.UNTIL_NEXT, result.mode)
    }

    @Test
    fun afterThirtyMinutesShowsNextPrayer() {
        val now = dhuhr.timeMillis + 30 * 60_000L + 1L
        val result = PrayerTimeline.resolve(moments, now)!!

        assertEquals(PrayerName.ASR, result.prayer)
        assertEquals(PrayerTimingMode.UNTIL_NEXT, result.mode)
        assertEquals(asr.timeMillis - now, result.durationMillis)
    }

    @Test
    fun noMomentsReturnsNull() {
        assertNull(PrayerTimeline.resolve(emptyList(), 0L))
    }
}
