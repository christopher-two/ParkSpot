package org.christophertwo.car.feature.parking.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.usecase.CancelAllParkingTimersUseCase
import org.christophertwo.car.feature.parking.domain.usecase.CancelParkingTimerUseCase
import org.christophertwo.car.feature.parking.domain.usecase.GetParkingSpotByIdUseCase
import org.christophertwo.car.feature.parking.domain.usecase.MarkSpotInactiveUseCase
import org.christophertwo.car.feature.parking.domain.usecase.ReuseParkingSpotUseCase
import org.christophertwo.car.feature.parking.domain.usecase.StartParkingTimerUseCase
import org.christophertwo.car.feature.parking.domain.usecase.UpdateParkUntilUseCase
import org.christophertwo.car.feature.parking.presentation.detail.effect.ParkingDetailEffect
import org.christophertwo.car.feature.parking.presentation.detail.intent.ParkingDetailIntent
import org.christophertwo.car.feature.parking.presentation.detail.state.ParkingDetailState

class ParkingDetailViewModel(
    private val getParkingSpotByIdUseCase: GetParkingSpotByIdUseCase,
    private val markSpotInactiveUseCase: MarkSpotInactiveUseCase,
    private val updateParkUntilUseCase: UpdateParkUntilUseCase,
    private val reuseParkingSpotUseCase: ReuseParkingSpotUseCase,
    private val startParkingTimerUseCase: StartParkingTimerUseCase,
    private val cancelParkingTimerUseCase: CancelParkingTimerUseCase,
    private val cancelAllParkingTimersUseCase: CancelAllParkingTimersUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ParkingDetailState())
    val state = _state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ParkingDetailState(),
    )

    private val _effect = Channel<ParkingDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var timerJob: Job? = null
    private var scheduledTicketId: Long? = null
    private var scheduledEndTimeMillis: Long? = null

    private fun loadSpot(id: Long) {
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
                cancelParkingTimerUseCase(spot.id)
                scheduledTicketId = null
                scheduledEndTimeMillis = null
            } else if (!spot.isActive) {
                cancelParkingTimerUseCase(spot.id)
            }
            _state.update { it.copy(remainingSeconds = null) }
            return
        }

        val untilInstant = parkUntil.toInstant(TimeZone.currentSystemDefault())
        val endTimeMillis = untilInstant.toEpochMilliseconds()
        val nowMillis = kotlin.time.Clock.System.now().toEpochMilliseconds()

        if (!spot.isActive) {
            cancelParkingTimerUseCase(spot.id)
            scheduledTicketId = null
            scheduledEndTimeMillis = null
            _state.update { it.copy(remainingSeconds = 0L) }
            return
        }

        if (endTimeMillis <= nowMillis) {
            if (scheduledTicketId == spot.id) {
                cancelParkingTimerUseCase(spot.id)
                scheduledTicketId = null
                scheduledEndTimeMillis = null
            }
            _state.update { it.copy(remainingSeconds = 0L) }
            return
        }

        if (scheduledTicketId != spot.id || scheduledEndTimeMillis != endTimeMillis) {
            startParkingTimerUseCase(spot.id, endTimeMillis)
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

    fun onIntent(intent: ParkingDetailIntent) {
        when (intent) {
            is ParkingDetailIntent.LoadSpot -> loadSpot(intent.id)

            is ParkingDetailIntent.OnBack -> _effect.trySend(ParkingDetailEffect.NavigateBack)

            is ParkingDetailIntent.OnMarkInactive -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    timerJob?.cancel()
                    cancelParkingTimerUseCase(id)
                    scheduledTicketId = null
                    scheduledEndTimeMillis = null
                    markSpotInactiveUseCase(id)
                    _effect.send(ParkingDetailEffect.NavigateBack)
                }
            }

            is ParkingDetailIntent.OnReuseSpot -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    timerJob?.cancel()
                    cancelAllParkingTimersUseCase()
                    scheduledTicketId = null
                    scheduledEndTimeMillis = null
                    val now = kotlin.time.Clock.System.now()
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                    reuseParkingSpotUseCase(id, now)
                }
            }

            is ParkingDetailIntent.OnShowLocationMap -> {
                val spot = _state.value.spot ?: return
                _effect.trySend(
                    ParkingDetailEffect.OpenOnMap(spot.latitude, spot.longitude),
                )
            }

            is ParkingDetailIntent.OnShowParkUntilPicker -> {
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

            is ParkingDetailIntent.OnDismissParkUntilPicker ->
                _state.update { it.copy(showParkUntilPicker = false) }

            is ParkingDetailIntent.OnPickerHoursChanged ->
                _state.update { it.copy(pickerHours = intent.hours) }

            is ParkingDetailIntent.OnPickerMinutesChanged ->
                _state.update { it.copy(pickerMinutes = intent.minutes) }

            is ParkingDetailIntent.OnSaveParkUntil -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    updateParkUntilUseCase(id, intent.parkUntil)
                    _state.update { it.copy(showParkUntilPicker = false) }
                }
            }

            is ParkingDetailIntent.OnClearParkUntil -> {
                val id = _state.value.spot?.id ?: return
                viewModelScope.launch {
                    timerJob?.cancel()
                    cancelParkingTimerUseCase(id)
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
