package org.christophertwo.car.feature.parking.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Date

internal object ParkingNotificationPermissions {
    fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}

internal object ParkingNotifications {
    private const val CHANNEL_ONGOING = "parking_timer_ongoing_v2"
    private const val CHANNEL_ALERTS = "parking_timer_alerts_v2"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        // Canal antiguo que mezclaba timer y alertas; se deja de usar.
        manager.deleteNotificationChannel("parking_timer_channel")

        val ongoingChannel = NotificationChannel(
            CHANNEL_ONGOING,
            "Aparcamiento activo",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Contador silencioso del tiempo de aparcamiento restante"
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }

        val alertsChannel = NotificationChannel(
            CHANNEL_ALERTS,
            "Avisos de aparcamiento",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Avisos para recordarte cuándo queda poco tiempo y cuándo termina tu aparcamiento"
        }

        manager.createNotificationChannels(listOf(ongoingChannel, alertsChannel))
    }

    fun createOngoingNotification(
        context: Context,
        ticketId: Long,
        endTimeMillis: Long,
    ): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ONGOING)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(ParkingNotificationText.ONGOING_TITLE)
            .setContentText(ParkingNotificationText.ongoingBody(formatEndTime(context, endTimeMillis)))
            .setWhen(endTimeMillis)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setOngoing(true)
            .setContentIntent(createContentPendingIntent(context, ticketId))
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun createMilestoneNotification(
        context: Context,
        ticketId: Long,
        isHalfway: Boolean,
        remainingMillis: Long,
    ): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(ParkingNotificationText.milestoneTitle(isHalfway))
            .setContentText(ParkingNotificationText.milestoneBody(isHalfway, remainingMillis))
            .setAutoCancel(true)
            .setContentIntent(createContentPendingIntent(context, ticketId))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
    }

    fun createCompletionNotification(
        context: Context,
        ticketId: Long,
    ): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(ParkingNotificationText.COMPLETION_TITLE)
            .setContentText(ParkingNotificationText.COMPLETION_BODY)
            .setAutoCancel(true)
            .setContentIntent(createContentPendingIntent(context, ticketId))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
    }

    private fun createContentPendingIntent(context: Context, ticketId: Long): PendingIntent {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setPackage(context.packageName)
            }

        launchIntent.apply {
            putExtra(ParkingNotificationDeepLink.EXTRA_TICKET_ID, ticketId)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        return PendingIntent.getActivity(
            context,
            ticketId.toInt(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun formatEndTime(context: Context, millis: Long): String {
        val timeFormat = DateFormat.getTimeFormat(context)
        return timeFormat.format(Date(millis))
    }
}
