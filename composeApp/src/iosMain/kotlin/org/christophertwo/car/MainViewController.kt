package org.christophertwo.car

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.window.ComposeUIViewController
import org.christophertwo.car.feature.parking.data.notification.IosParkingNotificationDelegate
import androidx.compose.runtime.getValue

fun MainViewController() = ComposeUIViewController {
    IosParkingNotificationDelegate.install()
    val openTicketId by IosParkingNotificationDelegate.notificationTicketId.collectAsState()
    App(
        openTicketId = openTicketId,
        onTicketIntentConsumed = IosParkingNotificationDelegate::consumeTicketId,
    )
}
