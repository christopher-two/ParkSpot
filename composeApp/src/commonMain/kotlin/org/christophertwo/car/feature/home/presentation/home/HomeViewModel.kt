package org.christophertwo.car.feature.home.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.christophertwo.car.feature.home.presentation.home.effect.HomeEffect
import org.christophertwo.car.feature.home.presentation.home.intent.HomeIntent
import org.christophertwo.car.feature.home.presentation.home.state.HomeState

class HomeViewModel : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state = _state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeState(),
    )

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.OnNavigateToTab -> {
                _state.update { it.copy(selectedTab = intent.tab) }
                _effect.trySend(HomeEffect.NavigateToTab(intent.tab))
            }
        }
    }
}
