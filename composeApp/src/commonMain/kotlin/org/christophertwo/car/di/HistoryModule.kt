@file:OptIn(org.koin.core.annotation.KoinExperimentalAPI::class)

package org.christophertwo.car.di

import org.christophertwo.car.core.navigation.route.RouteHome
import org.christophertwo.car.feature.history.presentation.history.HistoryScreen
import org.christophertwo.car.feature.history.presentation.history.HistoryViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import org.koin.plugin.module.dsl.viewModel

val HistoryModule: Module
    get() = module {
        viewModel<HistoryViewModel>()

        navigation<RouteHome.History> { HistoryScreen(koinViewModel()) }
    }
