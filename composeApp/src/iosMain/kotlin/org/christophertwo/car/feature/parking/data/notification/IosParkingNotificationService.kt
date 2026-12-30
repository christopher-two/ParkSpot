package org.christophertwo.car.feature.parking.data.notification

import kotlin.math.max
import org.christophertwo.car.feature.parking.domain.service.ParkingNotificationService
import kotlin.time.Clock
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

class IosParkingNotificationService : ParkingNotificationService {

    private val center: UNUserNotificationCenter =
        UNUserNotificationCenter.currentNotificationCenter()

    private var generation: Long = 0L
    private var activeTicketId: Long? = null

    override fun startTimer(ticketId: Long, endTimeMillis: Long) {
        cancelAllTimers()

        val nowMillis = Clock.System.now().toEpochMilliseconds()
        val totalMillis = endTimeMillis - nowMillis
        val totalSeconds = totalMillis.toDouble() / 1000.0
        if (ticketId <= 0L || totalSeconds <= 0.0) return

        val myGeneration = ++generation
        activeTicketId = ticketId
        val baseId = identifierPrefix(ticketId)
        val requests = buildList {
            if (totalSeconds >= 2.0) {
                add(
                    buildRequest(
                        identifier = "$baseId-50",
                        seconds = max(1.0, totalSeconds * 0.5),
                        title = ParkingNotificationText.milestoneTitle(isHalfway = true),
                        body = ParkingNotificationText.milestoneBody(
                            isHalfway = true,
                            remainingMillis = totalMillis / 2L,
                        ),
                    ),
                )
                add(
                    buildRequest(
                        identifier = "$baseId-10",
                        seconds = max(1.0, totalSeconds * 0.9),
                        title = ParkingNotificationText.milestoneTitle(isHalfway = false),
                        body = ParkingNotificationText.milestoneBody(
                            isHalfway = false,
                            remainingMillis = totalMillis / 10L,
                        ),
                    ),
                )
            }
            add(
                buildRequest(
                    identifier = "$baseId-finished",
                    seconds = max(1.0, totalSeconds),
                    title = ParkingNotificationText.COMPLETION_TITLE,
                    body = ParkingNotificationText.COMPLETION_BODY,
                ),
            )
        }

        center.requestAuthorizationWithOptions(
            options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
            completionHandler = { granted, _ ->
                if (granted && generation == myGeneration && activeTicketId == ticketId) {
                    requests.forEach { request ->
                        center.addNotificationRequest(request) { _ -> }
                    }
                }
            },
        )
    }

    override fun cancelTimer(ticketId: Long) {
        if (ticketId <= 0L) return
        if (activeTicketId == ticketId) {
            activeTicketId = null
            generation++
        }
        val baseId = identifierPrefix(ticketId)
        val identifiers = listOf(
            "$baseId-50",
            "$baseId-10",
            "$baseId-finished",
            baseId,
        )
        center.removePendingNotificationRequestsWithIdentifiers(identifiers)
        center.removeDeliveredNotificationsWithIdentifiers(identifiers)
    }

    override fun cancelAllTimers() {
        generation++
        activeTicketId = null
        center.removeAllPendingNotificationRequests()
        center.removeAllDeliveredNotifications()
    }

    private fun buildRequest(
        identifier: String,
        seconds: Double,
        title: String,
        body: String,
    ): UNNotificationRequest {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
            setSound(UNNotificationSound.defaultSound)
        }
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
            timeInterval = seconds,
            repeats = false,
        )
        return UNNotificationRequest.requestWithIdentifier(
            identifier = identifier,
            content = content,
            trigger = trigger,
        )
    }

    private fun identifierPrefix(ticketId: Long): String = "parking-ticket-$ticketId"
}
