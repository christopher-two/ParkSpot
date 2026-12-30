package org.christophertwo.car.feature.parking.data.notification

internal object ParkingNotificationDurationFormatter {

    fun format(remainingMillis: Long): String {
        if (remainingMillis <= 0L) return "0 minutos"
        if (remainingMillis < 60_000L) return "menos de 1 minuto"

        val roundedMinutes = ((remainingMillis + 30_000L) / 60_000L).coerceAtLeast(1L)
        val hours = roundedMinutes / 60L
        val minutes = roundedMinutes % 60L

        return when {
            hours > 0L && minutes > 0L -> {
                val hourText = if (hours == 1L) "1 hora" else "$hours horas"
                val minuteText = if (minutes == 1L) "1 minuto" else "$minutes minutos"
                "$hourText y $minuteText"
            }

            hours > 0L -> if (hours == 1L) "1 hora" else "$hours horas"
            else -> if (minutes == 1L) "1 minuto" else "$minutes minutos"
        }
    }

    fun hasSingularMainUnit(remainingMillis: Long): Boolean {
        if (remainingMillis < 60_000L) return true
        val roundedMinutes = ((remainingMillis + 30_000L) / 60_000L).coerceAtLeast(1L)
        val hours = roundedMinutes / 60L
        val minutes = roundedMinutes % 60L
        return when {
            hours == 1L -> true
            hours > 1L -> false
            else -> minutes == 1L
        }
    }
}
