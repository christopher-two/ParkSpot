package org.christophertwo.car.feature.parking.data.notification

internal object ParkingNotificationIds {
    const val ONGOING: Int = 43121

    private fun base(ticketId: Long): Int =
        (ticketId % 1_000_000L).toInt().coerceAtLeast(1) * 100

    fun milestone(ticketId: Long, percent: Int): Int = base(ticketId) + percent

    fun completion(ticketId: Long): Int = base(ticketId) + 1
}
