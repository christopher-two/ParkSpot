package org.christophertwo.car.feature.car.presentation.car

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.christophertwo.car.core.navigation.coordinator.MapFocusCoordinator
import org.christophertwo.car.core.navigation.coordinator.ParkingWidgetCoordinator
import org.christophertwo.car.feature.car.domain.usecase.GetCurrentLocationUseCase
import org.christophertwo.car.feature.car.domain.usecase.GetMapParkingSpotsUseCase
import org.christophertwo.car.feature.car.domain.usecase.RequestLocationPermissionUseCase
import org.christophertwo.car.feature.car.presentation.car.effect.CarEffect
import org.christophertwo.car.feature.car.presentation.car.intent.CarIntent
import org.christophertwo.car.feature.car.presentation.car.state.CarState
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.usecase.CancelAllParkingTimersUseCase
import org.christophertwo.car.feature.parking.domain.usecase.SaveParkingSpotUseCase
import org.christophertwo.car.feature.parking.domain.usecase.StartParkingTimerUseCase
import org.christophertwo.car.feature.parking.domain.usecase.SyncActiveWidgetUseCase
import org.christophertwo.car.feature.parking.domain.usecase.UpdateWidgetLocationUseCase
import kotlin.time.Duration.Companion.minutes

class CarViewModel(
    private val saveParkingSpotUseCase: SaveParkingSpotUseCase,
    private val getMapParkingSpotsUseCase: GetMapParkingSpotsUseCase,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val requestLocationPermissionUseCase: RequestLocationPermissionUseCase,
    private val startParkingTimerUseCase: StartParkingTimerUseCase,
    private val cancelAllParkingTimersUseCase: CancelAllParkingTimersUseCase,
    private val syncActiveWidgetUseCase: SyncActiveWidgetUseCase,
    private val updateWidgetLocationUseCase: UpdateWidgetLocationUseCase,
) : ViewModel() {

    private var pendingWidgetStartParking = false

    private val _state = MutableStateFlow(CarState())
    val state = _state
        .onStart {
            if (requestLocationPermissionUseCase()) {
                loadLocation()
            } else {
                _state.update { it.copy(permissionsGranted = false) }
            }
            viewModelScope.launch {
                getMapParkingSpotsUseCase().collect { spots ->
                    _state.update { it.copy(parkingSpots = spots) }
                    syncActiveWidgetUseCase(spots.firstOrNull { spot -> spot.isActive })
                }
            }
            viewModelScope.launch {
                ParkingWidgetCoordinator.startParkingPending.collect { pending ->
                    if (pending) {
                        pendingWidgetStartParking = true
                        ParkingWidgetCoordinator.consumeStartParking()
                        maybeStartParkingFromWidget()
                    }
                }
            }
            viewModelScope.launch {
                MapFocusCoordinator.focusRequest.collect { request ->
                    request ?: return@collect
                    _state.update {
                        it.copy(
                            focusSpotLatitude = request.latitude,
                            focusSpotLongitude = request.longitude,
                            focusSpotTrigger = it.focusSpotTrigger + 1,
                            zoomLevel = 18.0,
                        )
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CarState(),
        )

    private val _effect = Channel<CarEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private fun loadLocation() {
        viewModelScope.launch {
            val location = getCurrentLocationUseCase()
            _state.update {
                it.copy(
                    userLocation = location,
                    locationReady = true,
                    permissionsGranted = true,
                    latitude = location.latitude,
                    longitude = location.longitude,
                )
            }
            updateWidgetLocationUseCase(location.latitude, location.longitude)
            maybeStartParkingFromWidget()
        }
    }

    private fun maybeStartParkingFromWidget() {
        if (pendingWidgetStartParking && _state.value.locationReady) {
            pendingWidgetStartParking = false
            onIntent(CarIntent.OnParkHere)
        }
    }

    fun onIntent(intent: CarIntent) {
        when (intent) {
            is CarIntent.OnMapClicked -> _state.update {
                if (it.isSelectingSpotLocation) {
                    it.copy(
                        selectedSpotLatitude = intent.latitude,
                        selectedSpotLongitude = intent.longitude,
                    )
                } else {
                    it
                }
            }

            is CarIntent.OnMapCenterChanged -> _state.update {
                if (!it.isSelectingSpotLocation) {
                    it
                } else {
                    val latDiff = kotlin.math.abs((it.selectedSpotLatitude ?: 0.0) - intent.latitude)
                    val lonDiff = kotlin.math.abs((it.selectedSpotLongitude ?: 0.0) - intent.longitude)
                    if (latDiff < CENTER_EPSILON && lonDiff < CENTER_EPSILON) {
                        it
                    } else {
                        it.copy(
                            selectedSpotLatitude = intent.latitude,
                            selectedSpotLongitude = intent.longitude,
                        )
                    }
                }
            }

            is CarIntent.OnSpotClicked -> {
                _effect.trySend(CarEffect.NavigateToParkingDetail(intent.spot.id))
            }

            is CarIntent.OnParkHere -> _state.update {
                it.copy(
                    isSelectingSpotLocation = true,
                    showAddSpotDialog = false,
                    selectedSpotLatitude = it.userLocation.latitude,
                    selectedSpotLongitude = it.userLocation.longitude,
                    focusSpotLatitude = it.userLocation.latitude,
                    focusSpotLongitude = it.userLocation.longitude,
                    focusSpotTrigger = it.focusSpotTrigger + 1,
                    note = "",
                    photoPaths = emptyList(),
                    parkUntil = null,
                    selectedTimerMinutes = null,
                )
            }

            is CarIntent.OnConfirmSpotSelection -> _state.update {
                if (it.isSelectingSpotLocation) it.copy(showAddSpotDialog = true) else it
            }

            is CarIntent.OnAddSpotDismissed -> _state.update {
                it.copy(
                    showAddSpotDialog = false,
                    isSelectingSpotLocation = false,
                    selectedSpotLatitude = null,
                    selectedSpotLongitude = null,
                    note = "",
                    photoPaths = emptyList(),
                    parkUntil = null,
                    selectedTimerMinutes = null,
                )
            }

            is CarIntent.OnZoomIn -> _state.update {
                it.copy(zoomLevel = minOf(it.zoomLevel + 1.0, 20.0))
            }

            is CarIntent.OnZoomOut -> _state.update {
                it.copy(zoomLevel = maxOf(it.zoomLevel - 1.0, 0.0))
            }

            is CarIntent.OnCenterLocation -> _state.update {
                it.copy(cameraCenterTrigger = it.cameraCenterTrigger + 1, zoomLevel = 16.0)
            }

            is CarIntent.OnMarkerSelected -> _state.update { it.copy(selectedMarker = intent.marker) }

            is CarIntent.OnMarkerDismissed -> _state.update { it.copy(selectedMarker = null) }

            is CarIntent.OnSave -> saveParking()

            is CarIntent.OnNoteChanged -> _state.update { it.copy(note = intent.text) }

            is CarIntent.OnPhotoAdded -> _state.update {
                it.copy(photoPaths = it.photoPaths + intent.path)
            }

            is CarIntent.OnPhotoRemoved -> _state.update {
                it.copy(
                    photoPaths = it.photoPaths.toMutableList().also { list ->
                        list.removeAt(intent.index)
                    },
                )
            }

            is CarIntent.OnSetParkUntilMinutes -> {
                val parkUntil = kotlin.time.Clock.System.now()
                    .plus(intent.minutes.minutes)
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                _state.update {
                    it.copy(
                        parkUntil = parkUntil,
                        selectedTimerMinutes = intent.minutes,
                    )
                }
            }

            is CarIntent.OnClearParkUntil -> _state.update {
                it.copy(parkUntil = null, selectedTimerMinutes = null)
            }
        }
    }

    private fun saveParking() {
        if (_state.value.isSaving) return
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                val now = kotlin.time.Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                val latitudeToSave = _state.value.selectedSpotLatitude ?: _state.value.userLocation.latitude
                val longitudeToSave = _state.value.selectedSpotLongitude ?: _state.value.userLocation.longitude
                val selectedParkUntil = _state.value.parkUntil

                val spot = ParkingSpot(
                    latitude = latitudeToSave,
                    longitude = longitudeToSave,
                    photoPaths = _state.value.photoPaths,
                    savedAt = now,
                    note = _state.value.note,
                    isActive = true,
                    parkUntil = selectedParkUntil,
                )
                val savedSpotId = saveParkingSpotUseCase(spot)
                val endTimeMillis = selectedParkUntil
                    ?.toInstant(TimeZone.currentSystemDefault())
                    ?.toEpochMilliseconds()

                if (savedSpotId > 0L && endTimeMillis != null) {
                    startParkingTimerUseCase(savedSpotId, endTimeMillis)
                } else {
                    cancelAllParkingTimersUseCase()
                }

                _state.update {
                    it.copy(
                        isSaving = false,
                        showAddSpotDialog = false,
                        isSelectingSpotLocation = false,
                        selectedSpotLatitude = null,
                        selectedSpotLongitude = null,
                        selectedMarker = null,
                        note = "",
                        photoPaths = emptyList(),
                        parkUntil = null,
                        selectedTimerMinutes = null,
                    )
                }
                _effect.trySend(CarEffect.ShowMessage("¡Aparcamiento guardado!"))

                loadLocation()
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false) }
                _effect.trySend(CarEffect.ShowMessage("Error al guardar: ${e.message}"))
            }
        }
    }

    private companion object {
        const val CENTER_EPSILON = 0.000001
    }
}
