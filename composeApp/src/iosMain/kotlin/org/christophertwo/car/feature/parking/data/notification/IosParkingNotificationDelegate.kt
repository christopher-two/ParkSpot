package org.christophertwo.car.feature.parking.data.notification

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.UserNotifications.UNUserNotificationCenter

object IosParkingNotificationDelegate {
    private val _notificationTicketId = MutableStateFlow<Long?>(null)
    val notificationTicketId = _notificationTicketId.asStateFlow()

    private var installedDelegate: ParkingNotificationDelegate? = null

    fun consumeTicketId() {
        _notificationTicketId.value = null
    }

    fun install() {
        if (installedDelegate != null) return
        val delegate = ParkingNotificationDelegate { ticketId ->
            _notificationTicketId.value = ticketId
        }
        installedDelegate = delegate
        UNUserNotificationCenter.currentNotificationCenter().delegate = delegate
    }
}
