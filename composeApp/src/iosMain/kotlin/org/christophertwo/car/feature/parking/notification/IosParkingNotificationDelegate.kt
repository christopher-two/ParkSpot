package org.christophertwo.car.feature.parking.notification

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject

private val _iosNotificationTicketId = MutableStateFlow<Long?>(null)
val iosNotificationTicketId = _iosNotificationTicketId.asStateFlow()

fun consumeIosNotificationTicketId() {
    _iosNotificationTicketId.value = null
}

private var installedNotificationDelegate: ParkingNotificationDelegate? = null

fun installIosParkingNotificationDelegate() {
    if (installedNotificationDelegate != null) return
    val delegate = ParkingNotificationDelegate { ticketId ->
        _iosNotificationTicketId.value = ticketId
    }
    installedNotificationDelegate = delegate
    UNUserNotificationCenter.currentNotificationCenter().delegate = delegate
}

private class ParkingNotificationDelegate(
    private val onOpenTicket: (Long) -> Unit,
) : NSObject(), UNUserNotificationCenterDelegateProtocol {

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
    ) {
        withCompletionHandler(
            UNNotificationPresentationOptionBanner or
                UNNotificationPresentationOptionList or
                UNNotificationPresentationOptionSound,
        )
    }

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        val identifier = didReceiveNotificationResponse.notification.request.identifier
        parseTicketId(identifier)?.let(onOpenTicket)
        withCompletionHandler()
    }
}

private fun parseTicketId(identifier: String): Long? {
    val prefix = "parking-ticket-"
    if (!identifier.startsWith(prefix)) return null
    return identifier.removePrefix(prefix).substringBefore('-').toLongOrNull()
}
