@file:OptIn(org.koin.core.annotation.KoinExperimentalAPI::class)

package org.christophertwo.car.di

import org.christophertwo.car.core.navigation.controller.NavigationController
import org.christophertwo.car.core.navigation.controller.NavigationControllerImpl
import org.christophertwo.car.core.navigation.navigator.GlobalNavigator
import org.christophertwo.car.core.navigation.navigator.HomeNavigator
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

val FeaturesModules: Module
    get() = module {
        single<GlobalNavigator>()
        single<HomeNavigator>()
        single<NavigationControllerImpl>().bind(NavigationController::class)

        includes(
            ParkingModule,
            CarModule,
            HistoryModule,
            HomeModule,
            OnboardingModule,
            AppModule,
        )
    }
