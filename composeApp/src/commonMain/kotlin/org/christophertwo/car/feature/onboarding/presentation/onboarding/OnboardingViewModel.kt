package org.christophertwo.car.feature.onboarding.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.christophertwo.car.feature.onboarding.domain.usecase.CompleteOnboardingUseCase
import org.christophertwo.car.feature.onboarding.presentation.onboarding.effect.OnboardingEffect
import org.christophertwo.car.feature.onboarding.presentation.onboarding.intent.OnboardingIntent
import org.christophertwo.car.feature.onboarding.presentation.onboarding.state.OnboardingState

class OnboardingViewModel(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state = _state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = OnboardingState(),
    )

    private val _effect = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.OnNextPage -> {
                _state.update {
                    it.copy(currentPage = (it.currentPage + 1).coerceAtMost(it.totalPages - 1))
                }
            }

            is OnboardingIntent.OnPreviousPage -> {
                _state.update {
                    it.copy(currentPage = (it.currentPage - 1).coerceAtLeast(0))
                }
            }

            is OnboardingIntent.OnPageChanged -> {
                _state.update {
                    it.copy(currentPage = intent.page.coerceIn(0, it.totalPages - 1))
                }
            }

            is OnboardingIntent.OnComplete -> {
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true) }
                    completeOnboardingUseCase()
                    _effect.send(OnboardingEffect.NavigateToHome)
                }
            }
        }
    }
}
