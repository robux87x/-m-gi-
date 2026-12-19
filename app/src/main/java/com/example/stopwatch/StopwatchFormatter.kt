package com.example.stopwatch

import java.util.Locale

object StopwatchFormatter {
    private const val MILLIS_PER_SECOND = 1_000L
    private const val SECONDS_PER_MINUTE = 60L
    private const val MINUTES_PER_HOUR = 60L

    fun formatElapsedMillis(rawMillis: Long): String {
        val safeMillis = rawMillis.coerceAtLeast(0L)
        val millis = safeMillis % MILLIS_PER_SECOND
        val totalSeconds = safeMillis / MILLIS_PER_SECOND
        val seconds = totalSeconds % SECONDS_PER_MINUTE
        val totalMinutes = totalSeconds / SECONDS_PER_MINUTE
        val minutes = totalMinutes % MINUTES_PER_HOUR
        val hours = totalMinutes / MINUTES_PER_HOUR

        return when {
            hours > 0L -> String.format(Locale.ROOT, "%d:%02d:%02d.%03d", hours, minutes, seconds, millis)
            totalMinutes > 0L -> String.format(Locale.ROOT, "%d:%02d.%03d", totalMinutes, seconds, millis)
            else -> String.format(Locale.ROOT, "%d.%03d", seconds, millis)
        }
    }
}
