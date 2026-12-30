package org.christophertwo.androidapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dev.icerock.moko.permissions.PermissionsController
import org.christophertwo.car.App
import org.christophertwo.car.core.navigation.model.AppTab
import org.christophertwo.car.core.navigation.coordinator.MapFocusCoordinator
import org.christophertwo.car.core.navigation.controller.NavigationController
import org.christophertwo.car.core.navigation.deep_link.ParkingNotificationDeepLink
import org.christophertwo.car.core.navigation.coordinator.ParkingWidgetCoordinator
import org.christophertwo.car.core.navigation.deep_link.ParkingWidgetDeepLink
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val permissionsController: PermissionsController by inject()
    private val navigationController: NavigationController by inject()
    private var openTicketId: Long? by mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        permissionsController.bind(this)

        enableEdgeToEdge()
        setContent {
            App(
                openTicketId = openTicketId,
                onTicketIntentConsumed = { openTicketId = null },
            )
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            ParkingWidgetDeepLink.ACTION_START_PARKING -> {
                navigationController.switchTabToRoot(AppTab.CAR)
                ParkingWidgetCoordinator.requestStartParking()
            }

            ParkingWidgetDeepLink.ACTION_OPEN_MAP -> {
                val latitude = intent.getDoubleExtra(ParkingWidgetDeepLink.EXTRA_LATITUDE, Double.NaN)
                val longitude = intent.getDoubleExtra(ParkingWidgetDeepLink.EXTRA_LONGITUDE, Double.NaN)
                if (latitude.isFinite() && longitude.isFinite()) {
                    navigationController.switchTabToRoot(AppTab.CAR)
                    MapFocusCoordinator.focusOn(latitude, longitude)
                }
            }

            else -> {
                openTicketId = intent.extractTicketId()
            }
        }
    }

    private fun Intent?.extractTicketId(): Long? {
        val value = this?.getLongExtra(ParkingNotificationDeepLink.EXTRA_TICKET_ID, -1L) ?: -1L
        return value.takeIf { it > 0L }
    }
}
