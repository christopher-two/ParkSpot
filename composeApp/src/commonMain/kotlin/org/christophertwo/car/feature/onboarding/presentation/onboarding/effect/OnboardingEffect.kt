package org.christophertwo.car.feature.onboarding.presentation.onboarding.effect

sealed interface OnboardingEffect {
    data object NavigateToHome : OnboardingEffect
}
