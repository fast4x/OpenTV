package it.fast4x.opentv.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/** Formatta un intervallo temporale come "20:15 – 21:00". */
fun formatHourRange(start: Long, stop: Long): String {
    val format = SimpleDateFormat("HH:mm", Locale.getDefault())
    return "${format.format(Date(start))} – ${format.format(Date(stop))}"
}

/** "Mancano X min" / "in onda da X min" per l'orario relativo. */
fun minutesUntil(timestamp: Long, now: Long = System.currentTimeMillis()): Int =
    TimeUnit.MILLISECONDS.toMinutes((timestamp - now).coerceAtLeast(0)).toInt()

/**
 * Formatta una durata/posizione di riproduzione (millisecondi) come
 * "m:ss" oppure "h:mm:ss" quando la durata supera l'ora. Usata dalle barre
 * del tempo del Rivedi (Android e desktop). I valori negativi o non validi
 * vengono trattati come 0, così la UI non mostra mai "-1:-1".
 */
fun formatPlaybackTime(millis: Long): String {
    val totalSeconds = (millis.coerceAtLeast(0L)) / 1000L
    val seconds = (totalSeconds % 60L).toInt()
    val minutes = ((totalSeconds / 60L) % 60L).toInt()
    val hours = (totalSeconds / 3600L).toInt()
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

/**
 * Chiave del giorno civile di un istante (anno, giorno dell'anno): usata per
 * raggruppare la programmazione EPG in sezioni "Oggi" / "Domani" / data.
 */
fun dayKey(timestamp: Long): Pair<Int, Int> {
    val calendar = java.util.Calendar.getInstance().apply { timeInMillis = timestamp }
    return calendar.get(java.util.Calendar.YEAR) to
        calendar.get(java.util.Calendar.DAY_OF_YEAR)
}
