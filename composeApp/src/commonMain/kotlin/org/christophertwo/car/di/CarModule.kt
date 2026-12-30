@file:OptIn(org.koin.core.annotation.KoinExperimentalAPI::class)

package org.christophertwo.car.di

import org.christophertwo.car.core.navigation.route.RouteHome
import org.christophertwo.car.feature.car.data.repository.LocationPermissionRepositoryImpl
import org.christophertwo.car.feature.car.data.repository.LocationRepositoryImpl
import org.christophertwo.car.feature.car.data.repository.ParkingMarkerRepositoryImpl
import org.christophertwo.car.feature.car.domain.repository.LocationPermissionRepository
import org.christophertwo.car.feature.car.domain.repository.LocationRepository
import org.christophertwo.car.feature.car.domain.repository.ParkingMarkerRepository
import org.christophertwo.car.feature.car.domain.usecase.GetCurrentLocationUseCase
import org.christophertwo.car.feature.car.domain.usecase.GetMapParkingSpotsUseCase
import org.christophertwo.car.feature.car.domain.usecase.GetParkingMarkerDetailUseCase
import org.christophertwo.car.feature.car.domain.usecase.GetParkingMarkersUseCase
import org.christophertwo.car.feature.car.domain.usecase.RequestLocationPermissionUseCase
import org.christophertwo.car.feature.car.presentation.car.CarScreen
import org.christophertwo.car.feature.car.presentation.car.CarViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

val CarModule: Module
    get() = module {
        single<LocationRepositoryImpl>().bind(LocationRepository::class)
        single<ParkingMarkerRepositoryImpl>().bind(ParkingMarkerRepository::class)
        single<LocationPermissionRepositoryImpl>().bind(LocationPermissionRepository::class)

        factory<GetCurrentLocationUseCase>()
        factory<GetParkingMarkersUseCase>()
        factory<GetParkingMarkerDetailUseCase>()
        factory<RequestLocationPermissionUseCase>()
        factory<GetMapParkingSpotsUseCase>()

        viewModel<CarViewModel>()

        navigation<RouteHome.Car> { CarScreen(koinViewModel()) }
    }
