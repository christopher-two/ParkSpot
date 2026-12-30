package org.christophertwo.car.feature.parking.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.christophertwo.car.core.common.AppTab
import org.christophertwo.car.feature.map.presentation.MapFocusCoordinator
import org.christophertwo.car.feature.navigation.controller.NavigationController
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.usecase.GetParkingSpotByIdUseCase
import org.christophertwo.car.feature.parking.domain.usecase.MarkSpotInactiveUseCase
import org.christophertwo.car.feature.parking.domain.usecase.ReuseParkingSpotUseCase
import org.christophertwo.car.feature.parking.domain.usecase.UpdateParkUntilUseCase
import org.christophertwo.car.feature.parking.notification.ParkingNotificationService

class ParkingDetailViewModel(
    private val getParkingSpotByIdUseCase: GetParkingSpotByIdUseCase,
    private val markSpotInactiveUseCase: MarkSpotInactiveUseCase,
    private val updateParkUntilUseCase: UpdateParkUntilUseCase,
    private val reuseParkingSpotUseCase: ReuseParkingSpotUseCase,
    private val navigationController: NavigationController,
    private val notificationService: ParkingNotificationService,
) : ViewModel() {

    private val _state = MutableStateFlow(ParkingDetailState())
    val state = _state
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ParkingDetailState(),
        )

    private var timerJob: Job? = null
    private var scheduledTicketId: Long? = null
    private var scheduledEndTimeMillis: Long? = null

    fun loadSpot(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getParkingSpotByIdUseCase(id).collect { spot ->
                _state.update { it.copy(spot = spot, isLoading = false) }
                syncTimer(spot)
            }
        }
    }

    private fun syncTimer(spot: ParkingSpot?) {
        timerJob?.cancel()

        if (spot == null) {
            _state.update { it.copy(remainingSeconds = null) }
            return
        }

        val parkUntil = spot.parkUntil
        if (parkUntil == null) {
            if (scheduledTicketId == spot.id) {
                notificationService.cancelTimer(spot.id)
                scheduledTicketId = null
                scheduledEndTimeMillis = null
            } else if (!spot.isActive) {
                notificationService.cancelTimer(spot.id)
            }
            _state.update { it.copy(remainingSeconds = null) }
            return
        }

        val untilInstant = parkUntil.toInstant(TimeZone.currentSystemDefault())
        val endTimeMillis = untilInstant.toEpochMilliseconds()
        val nowMillis = kotlin.time.Clock.System.now().toEpochMilliseconds()

        if (!spot.isActive) {
            notificationService.cancelTimer(spot.id)
            scheduledTicketId = null
            scheduledEndTimeMillis = null
            _state.update { it.copy(remainingSeconds = 0L) }
            return
        }

        if (endTimeMillis <= nowMillis) {
            // Si este ticket tenía un timer futuro programado y ahora ya venció,
            // se cancela. Si ya estaba vencido antes de abrir el detalle no se
            // toca nada para no borrar la notificación final que pudo enviar el servicio.
            if (scheduledTicketId == spot.id) {
                notificationService.cancelTimer(spot.id)
                scheduledTicketId = null
                scheduledEndTimeMillis = null
            }
            _state.update { it.copy(remainingSeconds = 0L) }
            return
        }

        if (scheduledTicketId != spot.id || scheduledEndTimeMillis != endTimeMillis) {
            notificationService.startTimer(spot.id, endTimeMillis)
            scheduledTicketId = spot.id
            scheduledEndTimeMillis = endTimeMillis
        }

        timerJob = viewModelScope.launch {
            var lastReported: Long? = null
            while (true) {
                val now = kotlin.time.Clock.System.now()
                val diff = (untilInstant - now).inWholeSeconds
                val safeDiff = if (diff > 0) diff else 0L
                if (safeDiff != lastReported) {
                    lastReported = safeDiff
                    _state.update { it.copy(remainingSeconds = safeDiff) }
                }
                if (diff <= 0) break
                delay(1_000L)
            }
        }
    }

    fun onAction(action: ParkingDetailAction) {
        when (action) {
            is ParkingDetailAction.OnBack -> navigationController.backInTab()

            is ParkingDetailAction.OnMarkInactive -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    timerJob?.cancel()
                    notificationService.cancelTimer(id)
                    scheduledTicketId = null
                    scheduledEndTimeMillis = null
                    markSpotInactiveUseCase(id)
                    navigationController.backInTab()
                }
            }

            is ParkingDetailAction.OnReuseSpot -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    timerJob?.cancel()
                    notificationService.cancelAllTimers()
                    scheduledTicketId = null
                    scheduledEndTimeMillis = null
                    val now = kotlin.time.Clock.System.now()
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                    reuseParkingSpotUseCase(id, now)
                }
            }

            is ParkingDetailAction.OnShowLocationMap -> {
                val spot = _state.value.spot ?: return
                MapFocusCoordinator.focusOn(spot.latitude, spot.longitude)
                navigationController.switchTabToRoot(AppTab.CAR)
            }

            is ParkingDetailAction.OnShowParkUntilPicker -> {
                val now = kotlin.time.Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                _state.update {
                    it.copy(
                        showParkUntilPicker = true,
                        pickerHours = now.hour + 1,
                        pickerMinutes = 0,
                    )
                }
            }

            is ParkingDetailAction.OnDismissParkUntilPicker ->
                _state.update { it.copy(showParkUntilPicker = false) }

            is ParkingDetailAction.OnPickerHoursChanged ->
                _state.update { it.copy(pickerHours = action.hours) }

            is ParkingDetailAction.OnPickerMinutesChanged ->
                _state.update { it.copy(pickerMinutes = action.minutes) }

            is ParkingDetailAction.OnSaveParkUntil -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    updateParkUntilUseCase(id, action.parkUntil)
                    _state.update { it.copy(showParkUntilPicker = false) }
                }
            }

            is ParkingDetailAction.OnClearParkUntil -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    timerJob?.cancel()
                    notificationService.cancelTimer(id)
                    scheduledTicketId = null
                    scheduledEndTimeMillis = null
                    updateParkUntilUseCase(id, null)
                    _state.update { it.copy(remainingSeconds = null) }
                }
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
