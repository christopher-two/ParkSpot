package org.christophertwo.car.core.common.format

import kotlinx.datetime.LocalDateTime

fun formatDateTime(dateTime: LocalDateTime): String =
    "${formatDate(dateTime)}  ${formatTime(dateTime)}"
