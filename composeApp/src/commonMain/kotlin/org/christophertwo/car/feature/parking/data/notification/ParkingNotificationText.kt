package org.christophertwo.car.feature.parking.data.notification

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
        val durationText = ParkingNotificationDurationFormatter.format(remainingMillis)
        if (!isHalfway) {
            return "Tu aparcamiento termina en $durationText"
        }
        val verb = if (ParkingNotificationDurationFormatter.hasSingularMainUnit(remainingMillis)) {
            "queda"
        } else {
            "quedan"
        }
        return "Aún te $verb $durationText"
    }
}
