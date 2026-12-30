package org.christophertwo.car.feature.parking.data.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationManagerCompat
import androidx.compose.runtime.getValue

class ParkingForegroundService : Service() {

    private val notificationManager by lazy { NotificationManagerCompat.from(this) }
    private val handler = Handler(Looper.getMainLooper())

    private var ticketId: Long = -1L
    private var endTimeMillis: Long = 0L
    private var initialDurationMillis: Long = 0L
    private var milestone50Sent: Boolean = false
    private var milestone10Sent: Boolean = false
    private var completionSent: Boolean = false
    private var isForeground: Boolean = false

    private val tickerRunnable = object : Runnable {
        override fun run() {
            if (ticketId <= 0L || endTimeMillis <= 0L) return

            val remainingMillis = (endTimeMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            maybeSendMilestones(remainingMillis)

            if (remainingMillis <= 0L) {
                finishTimer()
                return
            }

            val now = System.currentTimeMillis()
            val delayToNextTick = (1_000L - (now % 1_000L)).coerceIn(100L, 1_000L)
            handler.postDelayed(this, delayToNextTick)
        }
    }

    override fun onCreate() {
        super.onCreate()
        ParkingNotifications.ensureChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return when (intent?.action) {
            ACTION_START -> {
                restoreStateFromStorage()
                handleStart(intent)
                if (ticketId > 0L) START_STICKY else START_NOT_STICKY
            }

            ACTION_CANCEL -> {
                restoreStateFromStorage()
                handleCancel(intent)
                if (ticketId > 0L) START_STICKY else START_NOT_STICKY
            }

            ACTION_CANCEL_ALL -> {
                handleCancelAll()
                START_NOT_STICKY
            }

            null -> handleStickyRestart()
            else -> if (ticketId > 0L) START_STICKY else START_NOT_STICKY
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopTicker()
        super.onDestroy()
    }

    private fun handleStart(intent: Intent) {
        val newTicketId = intent.getLongExtra(EXTRA_TICKET_ID, -1L)
        val newEndTime = intent.getLongExtra(EXTRA_END_TIME_MILLIS, 0L)
        if (newTicketId <= 0L || newEndTime <= 0L) {
            cancelEverything()
            return
        }

        val now = System.currentTimeMillis()
        val remainingMillis = (newEndTime - now).coerceAtLeast(0L)
        val isNewTimer = newTicketId != ticketId || newEndTime != endTimeMillis

        if (isNewTimer && ticketId > 0L) {
            cancelTicketAlerts(ticketId)
        }

        ticketId = newTicketId
        endTimeMillis = newEndTime

        if (isNewTimer) {
            initialDurationMillis = remainingMillis.coerceAtLeast(1_000L)
            milestone50Sent = false
            milestone10Sent = false
            completionSent = false
        }

        persistState()

        // startForeground debe llamarse siempre, incluso si el tiempo ya venció,
        // porque el servicio pudo haberse iniciado con startForegroundService().
        startForegroundCompat(ParkingNotifications.createOngoingNotification(this, ticketId, endTimeMillis))

        if (remainingMillis <= 0L) {
            if (!completionSent) {
                completionSent = true
                notifyCompletion()
            }
            finishTimer()
            return
        }

        scheduleCompletionAlarm(ticketId, endTimeMillis)
        startTicker()
    }

    private fun handleCancel(intent: Intent) {
        val requestedTicketId = intent.getLongExtra(EXTRA_TICKET_ID, -1L)
        if (requestedTicketId > 0L && requestedTicketId != ticketId) {
            cancelTicketAlerts(requestedTicketId)
            if (ticketId <= 0L) {
                cancelCompletionAlarm()
                stopSelf()
            }
            return
        }

        stopTicker()
        cancelCompletionAlarm()
        stopForegroundCompat()
        if (ticketId > 0L) {
            cancelTicketAlerts(ticketId)
        }
        resetTimerState()
        ParkingTimerStorage.clear(this)
        stopSelf()
    }

    private fun handleCancelAll() {
        cancelEverything()
    }

    private fun handleStickyRestart(): Int {
        if (!restoreStateFromStorage()) {
            stopSelf()
            return START_NOT_STICKY
        }

        val remainingMillis = (endTimeMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        startForegroundCompat(ParkingNotifications.createOngoingNotification(this, ticketId, endTimeMillis))

        if (remainingMillis <= 0L) {
            if (!completionSent) {
                completionSent = true
                notifyCompletion()
            }
            finishTimer()
            return START_NOT_STICKY
        }

        scheduleCompletionAlarm(ticketId, endTimeMillis)
        startTicker()
        return START_STICKY
    }

    private fun restoreStateFromStorage(): Boolean {
        val snapshot = ParkingTimerStorage.read(this) ?: return false
        ticketId = snapshot.ticketId
        endTimeMillis = snapshot.endTimeMillis
        initialDurationMillis = snapshot.initialDurationMillis
        milestone50Sent = snapshot.milestone50Sent
        milestone10Sent = snapshot.milestone10Sent
        completionSent = snapshot.completionSent
        return true
    }

    private fun persistState() {
        if (ticketId <= 0L || endTimeMillis <= 0L) return
        ParkingTimerStorage.write(
            this,
            ParkingTimerSnapshot(
                ticketId = ticketId,
                endTimeMillis = endTimeMillis,
                initialDurationMillis = initialDurationMillis,
                milestone50Sent = milestone50Sent,
                milestone10Sent = milestone10Sent,
                completionSent = completionSent,
            ),
        )
    }

    private fun startTicker() {
        handler.removeCallbacks(tickerRunnable)
        handler.post(tickerRunnable)
    }

    private fun stopTicker() {
        handler.removeCallbacks(tickerRunnable)
    }

    private fun maybeSendMilestones(remainingMillis: Long) {
        if (initialDurationMillis <= 0L) return

        val halfwayThreshold = (initialDurationMillis / 2L).coerceAtLeast(1_000L)
        val tenPercentThreshold = (initialDurationMillis / 10L).coerceAtLeast(1_000L)
        var stateChanged = false

        if (!milestone50Sent && remainingMillis <= halfwayThreshold) {
            milestone50Sent = true
            stateChanged = true
            // Si ya se pasó directamente a la zona del 10%, no se manda el aviso del 50%.
            if (remainingMillis > 0L && remainingMillis > tenPercentThreshold) {
                notifyMilestone(50, remainingMillis)
            }
        }

        if (!milestone10Sent && remainingMillis <= tenPercentThreshold && remainingMillis > 0L) {
            milestone10Sent = true
            stateChanged = true
            notifyMilestone(10, remainingMillis)
        }

        if (!completionSent && remainingMillis <= 0L) {
            completionSent = true
            stateChanged = true
            notifyCompletion()
        }

        if (stateChanged) persistState()
    }

    private fun notifyMilestone(percentRemaining: Int, remainingMillis: Long) {
        if (!ParkingNotificationPermissions.canPost(this)) return
        val isHalfway = percentRemaining == 50
        if (!isHalfway) {
            notificationManager.cancel(ParkingNotificationIds.milestone(ticketId, 50))
        }
        notificationManager.notify(
            ParkingNotificationIds.milestone(ticketId, percentRemaining),
            ParkingNotifications.createMilestoneNotification(
                context = this,
                ticketId = ticketId,
                isHalfway = isHalfway,
                remainingMillis = remainingMillis,
            ),
        )
    }

    @SuppressLint("MissingPermission")
    private fun notifyCompletion() {
        if (!ParkingNotificationPermissions.canPost(this)) return
        notificationManager.cancel(ParkingNotificationIds.milestone(ticketId, 50))
        notificationManager.cancel(ParkingNotificationIds.milestone(ticketId, 10))
        notificationManager.notify(
            ParkingNotificationIds.completion(ticketId),
            ParkingNotifications.createCompletionNotification(this, ticketId),
        )
    }

    private fun cancelTicketAlerts(ticketId: Long) {
        if (ticketId <= 0L) return
        notificationManager.cancel(ParkingNotificationIds.milestone(ticketId, 50))
        notificationManager.cancel(ParkingNotificationIds.milestone(ticketId, 10))
        notificationManager.cancel(ParkingNotificationIds.completion(ticketId))
    }

    private fun scheduleCompletionAlarm(ticketId: Long, endTimeMillis: Long) {
        if (ticketId <= 0L || endTimeMillis <= 0L) return
        val alarmManager = getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = completionAlarmPendingIntent(ticketId)
        val triggerAtMillis = endTimeMillis.coerceAtLeast(System.currentTimeMillis() + 100L)
        val canScheduleExact =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canScheduleExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        } else {
            // Sin permiso de alarmas exactas se usa la mejor alternativa del sistema.
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }
    }

    private fun cancelCompletionAlarm() {
        val alarmManager = getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = completionAlarmPendingIntent(-1L)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun completionAlarmPendingIntent(ticketId: Long): PendingIntent {
        val intent = Intent(this, ParkingTimerAlarmReceiver::class.java).apply {
            action = ACTION_COMPLETION_ALARM
            if (ticketId > 0L) putExtra(EXTRA_TICKET_ID, ticketId)
        }
        return PendingIntent.getBroadcast(
            this,
            COMPLETION_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun finishTimer() {
        stopTicker()
        cancelCompletionAlarm()
        stopForegroundCompat()
        resetTimerState()
        ParkingTimerStorage.clear(this)
        stopSelf()
    }

    private fun cancelEverything() {
        stopTicker()
        cancelCompletionAlarm()
        stopForegroundCompat()
        notificationManager.cancelAll()
        resetTimerState()
        ParkingTimerStorage.clear(this)
        stopSelf()
    }

    private fun resetTimerState() {
        ticketId = -1L
        endTimeMillis = 0L
        initialDurationMillis = 0L
        milestone50Sent = false
        milestone10Sent = false
        completionSent = false
    }


    private fun startForegroundCompat(notification: Notification) {
        isForeground = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                ParkingNotificationIds.ONGOING,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(ParkingNotificationIds.ONGOING, notification)
        }
    }

    private fun stopForegroundCompat() {
        if (isForeground) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            isForeground = false
        } else {
            notificationManager.cancel(ParkingNotificationIds.ONGOING)
        }
    }

    companion object {
        const val ACTION_START = "org.christophertwo.car.notification.START"
        const val ACTION_CANCEL = "org.christophertwo.car.notification.CANCEL"
        const val ACTION_CANCEL_ALL = "org.christophertwo.car.notification.CANCEL_ALL"
        const val ACTION_COMPLETION_ALARM = "org.christophertwo.car.notification.COMPLETION_ALARM"

        const val EXTRA_END_TIME_MILLIS = "extra_end_time_millis"
        const val EXTRA_TICKET_ID = "extra_ticket_id"

        private const val COMPLETION_ALARM_REQUEST_CODE = 55002
    }
}
