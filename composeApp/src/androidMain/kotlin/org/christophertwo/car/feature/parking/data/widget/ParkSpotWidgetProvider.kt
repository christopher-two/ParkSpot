package org.christophertwo.car.feature.parking.data.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import org.christophertwo.car.R
import org.christophertwo.car.core.navigation.deep_link.ParkingNotificationDeepLink
import org.christophertwo.car.core.navigation.deep_link.ParkingWidgetDeepLink
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class ParkSpotWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == ACTION_WIDGET_REFRESH) {
            refreshAllWidgets(context)
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelRefreshAlarm(context)
    }

    companion object {
        private const val ACTION_WIDGET_REFRESH = "org.christophertwo.car.widget.REFRESH"
        private const val REFRESH_ALARM_REQUEST_CODE = 55003

        private const val REQUEST_START_PARKING = 70001
        private const val REQUEST_OPEN_MAP = 70002
        private const val REQUEST_OPEN_DETAIL_BASE = 71000

        private var placeholderBitmap: Bitmap? = null

        internal fun refreshAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, ParkSpotWidgetProvider::class.java),
            )
            if (ids.isEmpty()) {
                cancelRefreshAlarm(appContext)
                return
            }
            updateWidgets(appContext, manager, ids)
        }

        private fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
        ) {
            if (ids.isEmpty()) return
            val state = ParkSpotWidgetStore.read(context)
            if (state == null) {
                ids.forEach { widgetId ->
                    val options = manager.getAppWidgetOptions(widgetId)
                    val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
                    manager.updateAppWidget(widgetId, buildQuickWidget(context, minWidth))
                }
                cancelRefreshAlarm(context)
                return
            }

            ids.forEach { widgetId ->
                val options = manager.getAppWidgetOptions(widgetId)
                val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
                val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
                val views = when {
                    minWidth >= 250 && minHeight >= 100 -> buildMapWidget(context, state)
                    minHeight >= 180 && minWidth >= 180 -> buildTimerWidget(context, state)
                    minWidth >= 300 -> buildCompactWidget(context, state, narrow = false)
                    else -> buildCompactWidget(context, state, narrow = true)
                }
                manager.updateAppWidget(widgetId, views)
            }

            scheduleRefreshAlarm(context, state.parkUntilMillis)
            ParkSpotWidgetMapGenerator.request(context, state)
        }

        private fun buildQuickWidget(context: Context, widthDp: Int): RemoteViews {
            val wide = widthDp >= 300
            val layout = if (wide) {
                R.layout.parkspot_widget_quick
            } else {
                R.layout.parkspot_widget_quick_narrow
            }
            val views = RemoteViews(context.packageName, layout)
            val pendingIntent = startParkingPendingIntent(context)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            if (wide) {
                views.setOnClickPendingIntent(R.id.widget_action, pendingIntent)
            }
            return views
        }

        private fun buildCompactWidget(
            context: Context,
            state: ParkSpotWidgetState,
            narrow: Boolean,
        ): RemoteViews {
            val layout = if (narrow) {
                R.layout.parkspot_widget_compact_narrow
            } else {
                R.layout.parkspot_widget_compact
            }
            val views = RemoteViews(context.packageName, layout)
            val detailIntent = openDetailPendingIntent(context, state.ticketId)
            views.setOnClickPendingIntent(R.id.widget_root, detailIntent)
            views.setOnClickPendingIntent(R.id.widget_open, detailIntent)
            bindTimer(context, views, state)
            return views
        }

        private fun buildTimerWidget(
            context: Context,
            state: ParkSpotWidgetState,
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.parkspot_widget_timer)
            val detailIntent = openDetailPendingIntent(context, state.ticketId)
            views.setOnClickPendingIntent(R.id.widget_root, detailIntent)
            views.setOnClickPendingIntent(R.id.widget_open, detailIntent)
            views.setTextViewText(R.id.widget_subtitle, subtitleText(context, state))
            bindTimer(context, views, state)
            return views
        }

        private fun buildMapWidget(
            context: Context,
            state: ParkSpotWidgetState,
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.parkspot_widget_map)
            val mapIntent = openMapPendingIntent(context, state)
            val detailIntent = openDetailPendingIntent(context, state.ticketId)
            views.setOnClickPendingIntent(R.id.widget_root, mapIntent)
            views.setOnClickPendingIntent(R.id.widget_map, mapIntent)
            views.setOnClickPendingIntent(R.id.widget_map_action, mapIntent)
            views.setOnClickPendingIntent(R.id.widget_detail_action, detailIntent)

            views.setTextViewText(R.id.widget_title, context.getString(R.string.widget_map_title))
            views.setTextViewText(R.id.widget_subtitle, subtitleText(context, state))
            views.setTextViewText(
                R.id.widget_distance,
                distanceText(context, state) ?: context.getString(R.string.widget_map_hint),
            )
            views.setTextViewText(
                R.id.widget_map_attribution,
                context.getString(R.string.widget_map_attribution),
            )
            bindTimer(context, views, state)

            val mapFile = ParkSpotWidgetStore.mapFile(context)
            val cachedMap = if (
                mapFile.exists() &&
                ParkSpotWidgetStore.mapSignature(context) == state.mapSignature()
            ) {
                runCatching { BitmapFactory.decodeFile(mapFile.absolutePath) }.getOrNull()
            } else {
                null
            }
            views.setImageViewBitmap(R.id.widget_map, cachedMap ?: placeholderMapBitmap(context))
            return views
        }

        private fun bindTimer(
            context: Context,
            views: RemoteViews,
            state: ParkSpotWidgetState,
        ) {
            val countdownId = R.id.widget_countdown
            val timeTextId = R.id.widget_time_text
            val endTime = state.parkUntilMillis
            val now = System.currentTimeMillis()

            when {
                endTime == null -> {
                    views.setViewVisibility(countdownId, View.GONE)
                    views.setTextViewText(timeTextId, context.getString(R.string.widget_no_timer))
                }

                endTime <= now -> {
                    views.setViewVisibility(countdownId, View.GONE)
                    views.setTextViewText(timeTextId, context.getString(R.string.widget_timer_finished))
                }

                else -> {
                    views.setViewVisibility(countdownId, View.VISIBLE)
                    views.setChronometerCountDown(countdownId, true)
                    views.setChronometer(
                        countdownId,
                        SystemClock.elapsedRealtime() + (endTime - now),
                        null,
                        true,
                    )
                    views.setTextViewText(
                        timeTextId,
                        context.getString(R.string.widget_until_time, formatTime(context, endTime)),
                    )
                }
            }
        }

        private fun subtitleText(context: Context, state: ParkSpotWidgetState): String {
            val note = state.note.trim()
            if (note.isNotEmpty()) return note
            return if (state.savedAtLabel.isNotBlank()) {
                context.getString(R.string.widget_saved_at, state.savedAtLabel)
            } else {
                context.getString(R.string.widget_timer_title)
            }
        }

        private fun distanceText(context: Context, state: ParkSpotWidgetState): String? {
            val userLat = state.userLatitude ?: return null
            val userLon = state.userLongitude ?: return null
            val meters = ParkSpotWidgetMapGenerator.haversineMeters(
                state.latitude,
                state.longitude,
                userLat,
                userLon,
            )
            val distanceLabel = if (meters < 1_000.0) {
                "${meters.roundToInt()} m"
            } else {
                String.format(Locale.getDefault(), "%.1f km", meters / 1_000.0)
            }
            return context.getString(R.string.widget_distance, distanceLabel)
        }

        private fun formatTime(context: Context, millis: Long): String {
            return DateFormat.getTimeFormat(context).format(Date(millis))
        }

        private fun placeholderMapBitmap(context: Context): Bitmap {
            placeholderBitmap?.let { return it }

            val width = 640
            val height = 240
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            canvas.drawColor(android.graphics.Color.parseColor("#0C0C0C"))

            paint.style = Paint.Style.FILL
            paint.color = android.graphics.Color.parseColor("#17110F")
            canvas.drawRect(20f, 20f, 160f, 70f, paint)
            canvas.drawRect(250f, 120f, 420f, 190f, paint)
            canvas.drawRect(490f, 30f, 620f, 110f, paint)

            paint.style = Paint.Style.STROKE
            paint.color = android.graphics.Color.parseColor("#2A2A2A")
            paint.strokeWidth = 22f
            canvas.drawLine(0f, 78f, width.toFloat(), 112f, paint)
            canvas.drawLine(0f, 175f, width.toFloat(), 150f, paint)
            canvas.drawLine(180f, 0f, 220f, height.toFloat(), paint)
            canvas.drawLine(430f, 0f, 470f, height.toFloat(), paint)
            paint.color = android.graphics.Color.parseColor("#3A3A3A")
            paint.strokeWidth = 10f
            canvas.drawLine(0f, 78f, width.toFloat(), 112f, paint)
            canvas.drawLine(180f, 0f, 220f, height.toFloat(), paint)

            paint.style = Paint.Style.FILL
            paint.color = android.graphics.Color.parseColor("#FFB0A3")
            canvas.drawCircle(width / 2f, height / 2f, 34f, paint)
            paint.color = android.graphics.Color.parseColor("#2B130A")
            canvas.drawCircle(width / 2f, height / 2f, 15f, paint)
            paint.color = android.graphics.Color.parseColor("#FFF1ED")
            paint.strokeWidth = 7f
            paint.style = Paint.Style.STROKE
            canvas.drawCircle(width / 2f, height / 2f, 34f, paint)
            paint.style = Paint.Style.FILL

            paint.color = android.graphics.Color.parseColor("#D49F8D")
            paint.textSize = 22f
            paint.textAlign = Paint.Align.CENTER
            val text = context.getString(R.string.widget_map_hint)
            canvas.drawText(text, width / 2f, height - 22f, paint)

            placeholderBitmap = bitmap
            return bitmap
        }

        private fun baseLaunchIntent(context: Context): Intent {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setPackage(context.packageName)
                }
            return launchIntent.apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
        }

        private fun startParkingPendingIntent(context: Context): PendingIntent {
            val intent = baseLaunchIntent(context).apply {
                action = ParkingWidgetDeepLink.ACTION_START_PARKING
            }
            return PendingIntent.getActivity(
                context,
                REQUEST_START_PARKING,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun openMapPendingIntent(
            context: Context,
            state: ParkSpotWidgetState,
        ): PendingIntent {
            val intent = baseLaunchIntent(context).apply {
                action = ParkingWidgetDeepLink.ACTION_OPEN_MAP
                putExtra(ParkingWidgetDeepLink.EXTRA_LATITUDE, state.latitude)
                putExtra(ParkingWidgetDeepLink.EXTRA_LONGITUDE, state.longitude)
                putExtra(ParkingNotificationDeepLink.EXTRA_TICKET_ID, state.ticketId)
            }
            return PendingIntent.getActivity(
                context,
                REQUEST_OPEN_MAP,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun openDetailPendingIntent(
            context: Context,
            ticketId: Long,
        ): PendingIntent {
            val intent = baseLaunchIntent(context).apply {
                action = ParkingWidgetDeepLink.ACTION_OPEN_DETAIL
                putExtra(ParkingNotificationDeepLink.EXTRA_TICKET_ID, ticketId)
            }
            val requestCode = REQUEST_OPEN_DETAIL_BASE + (ticketId % 100_000L).toInt()
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun refreshAlarmPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, ParkSpotWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_REFRESH
            }
            return PendingIntent.getBroadcast(
                context,
                REFRESH_ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun scheduleRefreshAlarm(context: Context, endTimeMillis: Long?) {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val pendingIntent = refreshAlarmPendingIntent(context)
            if (endTimeMillis == null || endTimeMillis <= System.currentTimeMillis()) {
                alarmManager.cancel(pendingIntent)
                return
            }
            val canScheduleExact =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canScheduleExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    endTimeMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    endTimeMillis,
                    pendingIntent,
                )
            }
        }

        private fun cancelRefreshAlarm(context: Context) {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val pendingIntent = refreshAlarmPendingIntent(context)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
