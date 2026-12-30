package org.christophertwo.car.feature.parking.data.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.service.ParkingWidgetService

class AndroidParkingWidgetService(
    private val appContext: Context,
) : ParkingWidgetService {

    override fun syncActiveSpot(spot: ParkingSpot?) {
        val previous = ParkSpotWidgetStore.read(appContext)
        val updated = if (spot == null) {
            ParkSpotWidgetStore.clearActiveSpot(appContext)
            null
        } else {
            ParkSpotWidgetStore.writeActiveSpot(appContext, spot)
        }

        if (updated != previous) {
            postRefreshWidgets()
        }
        if (updated != null) {
            if (hasWidgets()) ParkSpotWidgetMapGenerator.request(appContext, updated)
        } else {
            ParkSpotWidgetMapGenerator.cancel()
        }
    }

    override fun updateUserLocation(latitude: Double, longitude: Double) {
        if (!ParkSpotWidgetStore.writeUserLocation(appContext, latitude, longitude)) return
        val state = ParkSpotWidgetStore.read(appContext)
        postRefreshWidgets()
        if (state != null && hasWidgets()) {
            ParkSpotWidgetMapGenerator.request(appContext, state)
        }
    }

    private fun hasWidgets(): Boolean {
        val manager = AppWidgetManager.getInstance(appContext)
        val ids = manager.getAppWidgetIds(
            ComponentName(appContext, ParkSpotWidgetProvider::class.java),
        )
        return ids.isNotEmpty()
    }

    private fun postRefreshWidgets() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            ParkSpotWidgetProvider.refreshAllWidgets(appContext)
        } else {
            Handler(Looper.getMainLooper()).post {
                ParkSpotWidgetProvider.refreshAllWidgets(appContext)
            }
        }
    }
}
