package org.christophertwo.car.feature.parking.data.notification

internal data class ParkingTimerSnapshot(
    val ticketId: Long,
    val endTimeMillis: Long,
    val initialDurationMillis: Long,
    val milestone50Sent: Boolean,
    val milestone10Sent: Boolean,
    val completionSent: Boolean,
)
