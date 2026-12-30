package org.christophertwo.car.core.common.format

import kotlin.math.abs
import kotlin.math.roundToLong

fun Double.toCoordinateString(): String {
    val scaled = (this * 1_000_000.0).roundToLong()
    val sign = if (scaled < 0) "-" else ""
    val absolute = abs(scaled)
    val whole = absolute / 1_000_000
    val fraction = (absolute % 1_000_000).toString().padStart(6, '0')
    return "$sign$whole.$fraction"
}
