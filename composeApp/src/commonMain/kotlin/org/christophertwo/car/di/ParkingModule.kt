@file:OptIn(org.koin.core.annotation.KoinExperimentalAPI::class)

package org.christophertwo.car.di

import org.christophertwo.car.core.navigation.route.RouteHome
import org.christophertwo.car.feature.parking.data.local.room.database.CarLocateDatabase
import org.christophertwo.car.feature.parking.data.local.room.database.getDatabaseBuilder
import org.christophertwo.car.feature.parking.data.repository.ParkingRepositoryImpl
import org.christophertwo.car.feature.parking.domain.repository.ParkingRepository
import org.christophertwo.car.feature.parking.domain.usecase.CancelAllParkingTimersUseCase
import org.christophertwo.car.feature.parking.domain.usecase.CancelParkingTimerUseCase
import org.christophertwo.car.feature.parking.domain.usecase.DeleteParkingSpotUseCase
import org.christophertwo.car.feature.parking.domain.usecase.GetAllParkingSpotsUseCase
import org.christophertwo.car.feature.parking.domain.usecase.GetParkingSpotByIdUseCase
import org.christophertwo.car.feature.parking.domain.usecase.MarkSpotInactiveUseCase
import org.christophertwo.car.feature.parking.domain.usecase.ReuseParkingSpotUseCase
import org.christophertwo.car.feature.parking.domain.usecase.SaveParkingSpotUseCase
import org.christophertwo.car.feature.parking.domain.usecase.StartParkingTimerUseCase
import org.christophertwo.car.feature.parking.domain.usecase.SyncActiveWidgetUseCase
import org.christophertwo.car.feature.parking.domain.usecase.UpdateParkUntilUseCase
import org.christophertwo.car.feature.parking.domain.usecase.UpdateWidgetLocationUseCase
import org.christophertwo.car.feature.parking.presentation.detail.ParkingDetailScreen
import org.christophertwo.car.feature.parking.presentation.detail.ParkingDetailViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

val ParkingModule: Module
    get() = module {
        single<CarLocateDatabase> { getDatabaseBuilder().build() }
        single { get<CarLocateDatabase>().parkingSpotDao() }

        single<ParkingRepositoryImpl>().bind(ParkingRepository::class)

        factory<SaveParkingSpotUseCase>()
        factory<GetAllParkingSpotsUseCase>()
        factory<GetParkingSpotByIdUseCase>()
        factory<DeleteParkingSpotUseCase>()
        factory<MarkSpotInactiveUseCase>()
        factory<UpdateParkUntilUseCase>()
        factory<ReuseParkingSpotUseCase>()
        factory<StartParkingTimerUseCase>()
        factory<CancelParkingTimerUseCase>()
        factory<CancelAllParkingTimersUseCase>()
        factory<SyncActiveWidgetUseCase>()
        factory<UpdateWidgetLocationUseCase>()

        viewModel<ParkingDetailViewModel>()
        navigation<RouteHome.ParkingDetail> { route ->
            ParkingDetailScreen(id = route.id, viewModel = koinViewModel())
        }
    }
