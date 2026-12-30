package org.christophertwo.car.feature.onboarding.presentation.onboarding.intent

sealed interface OnboardingIntent {
    data object OnNextPage : OnboardingIntent
    data object OnPreviousPage : OnboardingIntent
    data class OnPageChanged(val page: Int) : OnboardingIntent
    data object OnComplete : OnboardingIntent
}
