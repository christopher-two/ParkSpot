package org.christophertwo.car.feature.parking.data.notification

import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.christophertwo.car.feature.parking.domain.service.ParkingNotificationService

class AndroidParkingNotificationService(
    private val appContext: Context,
) : ParkingNotificationService {

    override fun startTimer(ticketId: Long, endTimeMillis: Long) {
        if (
            ticketId <= 0L ||
            endTimeMillis <= System.currentTimeMillis() ||
            !ParkingNotificationPermissions.canPost(appContext)
        ) {
            // Sin permiso o con un tiempo ya vencido no se puede mostrar nada.
            // Además se limpia cualquier timer/notificación anterior.
            cancelAllTimers()
            return
        }

        val intent = Intent(appContext, ParkingForegroundService::class.java).apply {
            action = ParkingForegroundService.ACTION_START
            putExtra(ParkingForegroundService.EXTRA_END_TIME_MILLIS, endTimeMillis)
            putExtra(ParkingForegroundService.EXTRA_TICKET_ID, ticketId)
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    override fun cancelTimer(ticketId: Long) {
        if (ticketId <= 0L) return

        val active = ParkingTimerStorage.read(appContext)
        if (active?.ticketId == ticketId) {
            val intent = Intent(appContext, ParkingForegroundService::class.java).apply {
                action = ParkingForegroundService.ACTION_CANCEL
                putExtra(ParkingForegroundService.EXTRA_TICKET_ID, ticketId)
            }
            appContext.startService(intent)
        } else {
            // El timer activo pertenece a otro ticket: no se debe tocar.
            // Solo se limpian los avisos antiguos de este ticket.
            val manager = NotificationManagerCompat.from(appContext)
            manager.cancel(ParkingNotificationIds.milestone(ticketId, 50))
            manager.cancel(ParkingNotificationIds.milestone(ticketId, 10))
            manager.cancel(ParkingNotificationIds.completion(ticketId))
        }
    }

    override fun cancelAllTimers() {
        NotificationManagerCompat.from(appContext).cancelAll()
        if (ParkingTimerStorage.read(appContext) != null) {
            val intent = Intent(appContext, ParkingForegroundService::class.java).apply {
                action = ParkingForegroundService.ACTION_CANCEL_ALL
            }
            appContext.startService(intent)
        }
    }
}
