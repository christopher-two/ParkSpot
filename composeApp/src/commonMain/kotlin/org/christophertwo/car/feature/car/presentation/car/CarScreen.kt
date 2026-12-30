package org.christophertwo.car.feature.car.presentation.car

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.christophertwo.car.core.navigation.controller.NavigationController
import org.christophertwo.car.core.navigation.route.RouteHome
import org.christophertwo.car.core.permissions.rememberPermissionHandler
import org.christophertwo.car.feature.car.presentation.car.components.map.FullMap
import org.christophertwo.car.feature.car.presentation.car.components.map.MapOverlayControls
import org.christophertwo.car.feature.car.presentation.car.components.save_spot.SaveSpotSheet
import org.christophertwo.car.feature.car.presentation.car.effect.CarEffect
import org.christophertwo.car.feature.car.presentation.car.intent.CarIntent
import org.koin.compose.koinInject
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarScreen(
    viewModel: CarViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val permissionHandler = rememberPermissionHandler()
    val navigationController: NavigationController = koinInject()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CarEffect.ShowMessage -> launch { snackbarHostState.showSnackbar(effect.message) }
                is CarEffect.NavigateToParkingDetail -> {
                    navigationController.navigateInTab(RouteHome.ParkingDetail(effect.spotId))
                }
            }
        }
    }

    val onIntent: (CarIntent) -> Unit = { intent ->
        if (intent is CarIntent.OnSave && state.parkUntil != null) {
            permissionHandler.requestPostNotificationsPermission {
                viewModel.onIntent(intent)
            }
        } else {
            viewModel.onIntent(intent)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FullMap(
            modifier = Modifier.fillMaxSize(),
            userLocation = state.userLocation,
            parkingSpots = state.parkingSpots,
            onMapClick = { lat, lon -> onIntent(CarIntent.OnMapClicked(lat, lon)) },
            onCameraCenterChanged = { lat, lon -> onIntent(CarIntent.OnMapCenterChanged(lat, lon)) },
            onSpotClick = { spot -> onIntent(CarIntent.OnSpotClicked(spot)) },
            cameraCenterTrigger = state.cameraCenterTrigger,
            zoomLevel = state.zoomLevel,
            locationReady = state.locationReady,
            selectedSpotLatitude = state.selectedSpotLatitude,
            selectedSpotLongitude = state.selectedSpotLongitude,
            isSelectingSpotLocation = state.isSelectingSpotLocation,
            focusSpotLatitude = state.focusSpotLatitude,
            focusSpotLongitude = state.focusSpotLongitude,
            focusSpotTrigger = state.focusSpotTrigger,
        )

        MapOverlayControls(
            modifier = Modifier.fillMaxSize(),
            onZoomInClick = { onIntent(CarIntent.OnZoomIn) },
            onZoomOutClick = { onIntent(CarIntent.OnZoomOut) },
            onCenterClick = { onIntent(CarIntent.OnCenterLocation) },
            onParkHereClick = {
                if (state.isSelectingSpotLocation) onIntent(CarIntent.OnConfirmSpotSelection)
                else onIntent(CarIntent.OnParkHere)
            },
            isSelectingSpotLocation = state.isSelectingSpotLocation,
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (state.showAddSpotDialog) {
        SaveSpotSheet(state = state, onIntent = onIntent)
    }
}
