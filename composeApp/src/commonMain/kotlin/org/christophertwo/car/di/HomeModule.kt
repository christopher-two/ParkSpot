@file:OptIn(org.koin.core.annotation.KoinExperimentalAPI::class)

package org.christophertwo.car.di

import org.christophertwo.car.core.navigation.route.RouteGlobal
import org.christophertwo.car.feature.home.presentation.home.HomeScreen
import org.christophertwo.car.feature.home.presentation.home.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import org.koin.plugin.module.dsl.viewModel

val HomeModule: Module
    get() = module {
        viewModel<HomeViewModel>()

        navigation<RouteGlobal.Home> { HomeScreen(koinViewModel()) }
    }
