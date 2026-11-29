package com.h9smartdrive.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Returns the current system time and keeps it fresh while the composable is visible.
 *
 * The formatter is recreated on every tick so changes made by the vehicle to the
 * system time, locale, or time zone are reflected without restarting the app.
 */
@Composable
internal fun rememberLiveTime(pattern: String = "HH:mm"): String {
    val nowMillis = rememberCurrentTimeMillis()
    return remember(nowMillis / 1_000L, pattern) { formatCurrentTime(pattern, nowMillis) }
}

@Composable
internal fun rememberClockTime(use24HourClock: Boolean, arabic: Boolean): String {
    val time = rememberLiveTime(if (use24HourClock) "HH:mm" else "h:mm a")
    return if (arabic && !use24HourClock) {
        time.replace("AM", "ص").replace("PM", "م")
    } else {
        time
    }
}

@Composable
internal fun rememberCurrentTimeMillis(): Long {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val remainder = nowMillis % 1_000L
            delay((1_000L - remainder).coerceAtLeast(50L))
        }
    }

    return nowMillis
}

private fun formatCurrentTime(pattern: String, nowMillis: Long): String =
    SimpleDateFormat(pattern, Locale.US).format(Date(nowMillis)).toEnglishNumerals()
