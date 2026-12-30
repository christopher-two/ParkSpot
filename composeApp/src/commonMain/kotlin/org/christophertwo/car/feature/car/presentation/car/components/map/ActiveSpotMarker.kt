@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.car.presentation.car.components.map

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Location_on
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Marcador del aparcamiento activo.
 * El pin y el contador se dibujan sin fondos para señalar el punto con mayor precisión.
 */
@Composable
internal fun ActiveSpotMarker(
    spot: ParkingSpot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasTimer = spot.isActive && spot.parkUntil != null
    var remainingSeconds by remember(spot.parkUntil, spot.isActive) {
        val initial: Long = if (hasTimer) {
            val now = kotlin.time.Clock.System.now()
            val untilInstant = spot.parkUntil.toInstant(TimeZone.currentSystemDefault())
            (untilInstant.epochSeconds - now.epochSeconds).coerceAtLeast(0L)
        } else {
            -1L
        }
        mutableLongStateOf(initial)
    }

    LaunchedEffect(spot.parkUntil, spot.isActive) {
        if (hasTimer) {
            while (remainingSeconds > 0L) {
                delay(1_000L)
                val now = kotlin.time.Clock.System.now()
                val untilInstant = spot.parkUntil.toInstant(TimeZone.currentSystemDefault())
                remainingSeconds = (untilInstant.epochSeconds - now.epochSeconds).coerceAtLeast(0L)
            }
        }
    }

    val isExpired = hasTimer && remainingSeconds <= 0L
    val isWarning = hasTimer && remainingSeconds in 1L..300L
    val stateColor = when {
        isExpired || isWarning -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable { onClick() },
    ) {
        if (hasTimer) {
            val hours = remainingSeconds / 3600L
            val minutes = (remainingSeconds % 3600L) / 60L
            val seconds = remainingSeconds % 60L
            val timerText = when {
                isExpired -> "EXP"
                hours > 0L -> "${hours}h${minutes.toString().padStart(2, '0')}m"
                else -> "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
            }
            Text(
                text = timerText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = stateColor,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }

        Icon(
            imageVector = MaterialIcons.Filled.Location_on,
            contentDescription = "Aparcamiento activo",
            tint = stateColor,
            modifier = Modifier.size(42.dp),
        )
    }
}
