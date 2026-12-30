package org.christophertwo.car.di

import dev.icerock.moko.permissions.PermissionsController
import org.christophertwo.car.feature.parking.notification.IosParkingNotificationService
import org.christophertwo.car.feature.parking.notification.ParkingNotificationService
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
    }
