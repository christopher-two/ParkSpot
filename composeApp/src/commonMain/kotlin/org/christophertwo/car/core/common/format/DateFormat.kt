package org.christophertwo.car.core.common.format

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

fun formatDate(dateTime: LocalDateTime): String =
    "${dateTime.day.toString().padStart(2, '0')}/" +
        "${dateTime.month.number.toString().padStart(2, '0')}/" +
        dateTime.year
