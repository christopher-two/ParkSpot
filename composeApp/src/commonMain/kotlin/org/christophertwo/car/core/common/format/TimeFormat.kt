package org.christophertwo.car.core.common.format

import kotlinx.datetime.LocalDateTime

fun formatTime(dateTime: LocalDateTime): String =
    "${dateTime.hour.toString().padStart(2, '0')}:${dateTime.minute.toString().padStart(2, '0')}"
