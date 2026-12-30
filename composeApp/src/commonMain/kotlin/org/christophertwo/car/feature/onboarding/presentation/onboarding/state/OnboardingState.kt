package org.christophertwo.car.feature.onboarding.presentation.onboarding.state

data class OnboardingState(
    val currentPage: Int = 0,
    val totalPages: Int = 3,
    val isLoading: Boolean = false,
)
