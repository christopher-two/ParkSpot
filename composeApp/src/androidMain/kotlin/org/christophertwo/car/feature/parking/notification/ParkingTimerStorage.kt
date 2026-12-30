package org.christophertwo.car.feature.parking.notification

import android.content.Context
import android.content.SharedPreferences

internal data class ParkingTimerSnapshot(
    val ticketId: Long,
    val endTimeMillis: Long,
    val initialDurationMillis: Long,
    val milestone50Sent: Boolean,
    val milestone10Sent: Boolean,
    val completionSent: Boolean,
)

internal object ParkingTimerStorage {
    private const val PREFS_NAME = "parking_timer_state"

    private const val KEY_TICKET_ID = "ticket_id"
    private const val KEY_END_TIME = "end_time"
    private const val KEY_INITIAL_DURATION = "initial_duration"
    private const val KEY_MILESTONE_50 = "milestone_50"
    private const val KEY_MILESTONE_10 = "milestone_10"
    private const val KEY_COMPLETION = "completion"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun read(context: Context): ParkingTimerSnapshot? {
        val prefs = prefs(context)
        val ticketId = prefs.getLong(KEY_TICKET_ID, -1L)
        val endTimeMillis = prefs.getLong(KEY_END_TIME, 0L)
        if (ticketId <= 0L || endTimeMillis <= 0L) return null
        return ParkingTimerSnapshot(
            ticketId = ticketId,
            endTimeMillis = endTimeMillis,
            initialDurationMillis = prefs.getLong(KEY_INITIAL_DURATION, 0L),
            milestone50Sent = prefs.getBoolean(KEY_MILESTONE_50, false),
            milestone10Sent = prefs.getBoolean(KEY_MILESTONE_10, false),
            completionSent = prefs.getBoolean(KEY_COMPLETION, false),
        )
    }

    fun write(context: Context, snapshot: ParkingTimerSnapshot) {
        prefs(context).edit()
            .putLong(KEY_TICKET_ID, snapshot.ticketId)
            .putLong(KEY_END_TIME, snapshot.endTimeMillis)
            .putLong(KEY_INITIAL_DURATION, snapshot.initialDurationMillis)
            .putBoolean(KEY_MILESTONE_50, snapshot.milestone50Sent)
            .putBoolean(KEY_MILESTONE_10, snapshot.milestone10Sent)
            .putBoolean(KEY_COMPLETION, snapshot.completionSent)
            .apply()
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }
}

internal object ParkingNotificationIds {
    const val ONGOING: Int = 43121

    private fun base(ticketId: Long): Int =
        (ticketId % 1_000_000L).toInt().coerceAtLeast(1) * 100

    fun milestone(ticketId: Long, percent: Int): Int = base(ticketId) + percent

    fun completion(ticketId: Long): Int = base(ticketId) + 1
}
