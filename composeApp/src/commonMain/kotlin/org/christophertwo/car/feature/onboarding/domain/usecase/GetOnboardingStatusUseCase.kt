package org.christophertwo.car.feature.onboarding.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.christophertwo.car.feature.onboarding.domain.repository.OnboardingRepository

class GetOnboardingStatusUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke(): Flow<Boolean> = repository.isOnboardingCompleted()
}

