package org.christophertwo.car.di

import dev.icerock.moko.permissions.PermissionsController
import org.christophertwo.car.feature.parking.data.notification.IosParkingNotificationService
import org.christophertwo.car.feature.parking.domain.service.ParkingNotificationService
import org.christophertwo.car.feature.parking.data.widget.NoOpParkingWidgetService
import org.christophertwo.car.feature.parking.domain.service.ParkingWidgetService
import org.koin.core.module.Module
import org.koin.dsl.module

actual val AppModule: Module
    get() = module {
        single<PermissionsController> {
            dev.icerock.moko.permissions.ios.PermissionsController()
        }
        single<ParkingNotificationService> {
            IosParkingNotificationService()
        }
        single<ParkingWidgetService> { NoOpParkingWidgetService }
    }
