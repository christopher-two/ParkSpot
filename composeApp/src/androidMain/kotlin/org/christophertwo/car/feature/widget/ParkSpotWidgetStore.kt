package org.christophertwo.car.feature.widget

import android.content.Context
import android.content.SharedPreferences
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import java.io.File

internal data class ParkSpotWidgetState(
    val ticketId: Long,
    val latitude: Double,
    val longitude: Double,
    val note: String,
    val savedAtLabel: String,
    val parkUntilMillis: Long?,
    val userLatitude: Double?,
    val userLongitude: Double?,
) {
    fun mapSignature(): String = buildString {
        append(ticketId).append('|')
        append(latitude).append('|')
        append(longitude).append('|')
        append(userLatitude ?: "none").append('|')
        append(userLongitude ?: "none")
    }
}

internal object ParkSpotWidgetStore {
    private const val PREFS_NAME = "parkspot_widget_state"

    private const val KEY_TICKET_ID = "ticket_id"
    private const val KEY_LATITUDE = "latitude"
    private const val KEY_LONGITUDE = "longitude"
    private const val KEY_NOTE = "note"
    private const val KEY_SAVED_AT_LABEL = "saved_at_label"
    private const val KEY_PARK_UNTIL = "park_until"
    private const val KEY_USER_LATITUDE = "user_latitude"
    private const val KEY_USER_LONGITUDE = "user_longitude"
    private const val KEY_USER_LOCATION_SET = "user_location_set"
    private const val KEY_MAP_SIGNATURE = "map_signature"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun read(context: Context): ParkSpotWidgetState? {
        val prefs = prefs(context)
        val ticketId = prefs.getLong(KEY_TICKET_ID, -1L)
        if (ticketId <= 0L) return null
        val parkUntil = prefs.getLong(KEY_PARK_UNTIL, 0L).takeIf { it > 0L }
        val userLat = if (prefs.getBoolean(KEY_USER_LOCATION_SET, false)) {
            Double.fromBits(prefs.getLong(KEY_USER_LATITUDE, 0L))
        } else {
            null
        }
        val userLon = if (prefs.getBoolean(KEY_USER_LOCATION_SET, false)) {
            Double.fromBits(prefs.getLong(KEY_USER_LONGITUDE, 0L))
        } else {
            null
        }
        return ParkSpotWidgetState(
            ticketId = ticketId,
            latitude = Double.fromBits(prefs.getLong(KEY_LATITUDE, 0L)),
            longitude = Double.fromBits(prefs.getLong(KEY_LONGITUDE, 0L)),
            note = prefs.getString(KEY_NOTE, "").orEmpty(),
            savedAtLabel = prefs.getString(KEY_SAVED_AT_LABEL, "").orEmpty(),
            parkUntilMillis = parkUntil,
            userLatitude = userLat,
            userLongitude = userLon,
        )
    }

    fun writeActiveSpot(context: Context, spot: ParkingSpot): ParkSpotWidgetState {
        val prefs = prefs(context)
        val previous = read(context)
        val parkUntilMillis = spot.parkUntil
            ?.toInstant(TimeZone.currentSystemDefault())
            ?.toEpochMilliseconds()
            ?.takeIf { it > 0L }
        val savedAtLabel = buildString {
            append(spot.savedAt.day.toString().padStart(2, '0'))
            append('/')
            append(spot.savedAt.month.number.toString().padStart(2, '0'))
            append(' ')
            append(spot.savedAt.hour.toString().padStart(2, '0'))
            append(':')
            append(spot.savedAt.minute.toString().padStart(2, '0'))
        }
        val editor = prefs.edit()
            .putLong(KEY_TICKET_ID, spot.id)
            .putLong(KEY_LATITUDE, spot.latitude.toRawBits())
            .putLong(KEY_LONGITUDE, spot.longitude.toRawBits())
            .putString(KEY_NOTE, spot.note)
            .putString(KEY_SAVED_AT_LABEL, savedAtLabel)
            .putLong(KEY_PARK_UNTIL, parkUntilMillis ?: 0L)

        val updated = ParkSpotWidgetState(
            ticketId = spot.id,
            latitude = spot.latitude,
            longitude = spot.longitude,
            note = spot.note,
            savedAtLabel = savedAtLabel,
            parkUntilMillis = parkUntilMillis,
            userLatitude = previous?.userLatitude,
            userLongitude = previous?.userLongitude,
        )
        if (previous?.mapSignature() != updated.mapSignature()) {
            editor.remove(KEY_MAP_SIGNATURE)
        }
        editor.apply()
        return updated
    }

    fun clearActiveSpot(context: Context) {
        prefs(context).edit()
            .remove(KEY_TICKET_ID)
            .remove(KEY_LATITUDE)
            .remove(KEY_LONGITUDE)
            .remove(KEY_NOTE)
            .remove(KEY_SAVED_AT_LABEL)
            .remove(KEY_PARK_UNTIL)
            .remove(KEY_MAP_SIGNATURE)
            .apply()
    }

    fun writeUserLocation(context: Context, latitude: Double, longitude: Double): Boolean {
        val prefs = prefs(context)
        if (prefs.getBoolean(KEY_USER_LOCATION_SET, false)) {
            val oldLat = Double.fromBits(prefs.getLong(KEY_USER_LATITUDE, 0L))
            val oldLon = Double.fromBits(prefs.getLong(KEY_USER_LONGITUDE, 0L))
            if (oldLat == latitude && oldLon == longitude) return false
        }
        prefs.edit()
            .putBoolean(KEY_USER_LOCATION_SET, true)
            .putLong(KEY_USER_LATITUDE, latitude.toRawBits())
            .putLong(KEY_USER_LONGITUDE, longitude.toRawBits())
            .remove(KEY_MAP_SIGNATURE)
            .apply()
        return true
    }

    fun mapSignature(context: Context): String? =
        prefs(context).getString(KEY_MAP_SIGNATURE, null)

    fun setMapSignature(context: Context, signature: String) {
        prefs(context).edit().putString(KEY_MAP_SIGNATURE, signature).apply()
    }

    fun mapFile(context: Context): File = File(context.filesDir, "parkspot_widget_map.png")
}
