@file:OptIn(org.koin.core.annotation.KoinExperimentalAPI::class)

package org.christophertwo.car.di

import org.christophertwo.car.core.navigation.route.RouteGlobal
import org.christophertwo.car.feature.onboarding.data.local.datastore.createDataStore
import org.christophertwo.car.feature.onboarding.data.repository.OnboardingRepositoryImpl
import org.christophertwo.car.feature.onboarding.domain.repository.OnboardingRepository
import org.christophertwo.car.feature.onboarding.domain.usecase.CompleteOnboardingUseCase
import org.christophertwo.car.feature.onboarding.domain.usecase.GetOnboardingStatusUseCase
import org.christophertwo.car.feature.onboarding.presentation.onboarding.OnboardingScreen
import org.christophertwo.car.feature.onboarding.presentation.onboarding.OnboardingViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

val OnboardingModule: Module
    get() = module {
        single { createDataStore() }
        single<OnboardingRepositoryImpl>().bind(OnboardingRepository::class)

        factory<GetOnboardingStatusUseCase>()
        factory<CompleteOnboardingUseCase>()

        viewModel<OnboardingViewModel>()

        navigation<RouteGlobal.Onboarding> { OnboardingScreen(koinViewModel()) }
    }
