@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.car.presentation.car.components.map

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.map
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

@Composable
internal fun PreviousSpotMarker(
    spot: ParkingSpot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = MaterialIcons.Filled.History,
        contentDescription = "Aparcamiento anterior",
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        modifier = modifier
            .size(28.dp)
            .clickable { onClick() },
    )
}
