package org.christophertwo.car

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.ComposeUIViewController
import org.christophertwo.car.feature.parking.notification.consumeIosNotificationTicketId
import org.christophertwo.car.feature.parking.notification.installIosParkingNotificationDelegate
import org.christophertwo.car.feature.parking.notification.iosNotificationTicketId

fun MainViewController() = ComposeUIViewController {
    installIosParkingNotificationDelegate()
    val openTicketId by iosNotificationTicketId.collectAsState()
    App(
        openTicketId = openTicketId,
        onTicketIntentConsumed = ::consumeIosNotificationTicketId,
    )
}
