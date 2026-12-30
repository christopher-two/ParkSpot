package org.christophertwo.car.feature.parking.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

/**
 * Red de seguridad para garantizar la notificación final aunque el ticker del
 * servicio se retrase por el sueño/doze del dispositivo.
 */
class ParkingTimerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ParkingForegroundService.ACTION_COMPLETION_ALARM) return

        val alarmTicketId = intent.getLongExtra(ParkingForegroundService.EXTRA_TICKET_ID, -1L)
        val snapshot = ParkingTimerStorage.read(context) ?: return
        if (alarmTicketId > 0L && snapshot.ticketId != alarmTicketId) return
        if (snapshot.completionSent) return
        if (System.currentTimeMillis() + 500L < snapshot.endTimeMillis) return

        ParkingNotifications.ensureChannels(context)
        val manager = NotificationManagerCompat.from(context)
        if (ParkingNotificationPermissions.canPost(context)) {
            manager.cancel(ParkingNotificationIds.milestone(snapshot.ticketId, 50))
            manager.cancel(ParkingNotificationIds.milestone(snapshot.ticketId, 10))
            manager.notify(
                ParkingNotificationIds.completion(snapshot.ticketId),
                ParkingNotifications.createCompletionNotification(context, snapshot.ticketId),
            )
        }

        manager.cancel(ParkingNotificationIds.ONGOING)
        context.stopService(Intent(context, ParkingForegroundService::class.java))
        ParkingTimerStorage.clear(context)
    }
}
