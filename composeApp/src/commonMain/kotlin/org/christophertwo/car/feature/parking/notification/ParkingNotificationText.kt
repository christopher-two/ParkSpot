package org.christophertwo.car.feature.parking.notification

/**
 * Textos de las notificaciones de aparcamiento pensados para cualquier usuario,
 * sin porcentajes ni cálculos mentales.
 */
internal object ParkingNotificationText {
    const val ONGOING_TITLE = "Aparcamiento activo"
    const val COMPLETION_TITLE = "Aparcamiento finalizado"
    const val COMPLETION_BODY =
        "Tu tiempo de aparcamiento ha terminado. Toca para ver los detalles."

    fun ongoingBody(endTimeText: String): String = "Termina a las $endTimeText"

    fun milestoneTitle(isHalfway: Boolean): String =
        if (isHalfway) "Aparcamiento en curso" else "Queda poco para terminar"

    fun milestoneBody(isHalfway: Boolean, remainingMillis: Long): String {
        val durationText = formatRemainingDuration(remainingMillis)
        if (!isHalfway) {
            return "Tu aparcamiento termina en $durationText"
        }
        val verb = if (hasSingularMainUnit(remainingMillis)) "queda" else "quedan"
        return "Aún te $verb $durationText"
    }
}

internal fun formatRemainingDuration(remainingMillis: Long): String {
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

private fun hasSingularMainUnit(remainingMillis: Long): Boolean {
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
