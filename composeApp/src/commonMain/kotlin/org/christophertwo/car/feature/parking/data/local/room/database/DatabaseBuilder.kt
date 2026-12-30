package org.christophertwo.car.feature.parking.data.local.room.database

import androidx.room.RoomDatabase

expect fun getDatabaseBuilder(): RoomDatabase.Builder<CarLocateDatabase>

