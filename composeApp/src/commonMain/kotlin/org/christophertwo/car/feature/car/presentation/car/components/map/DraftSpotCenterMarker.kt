@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.car.presentation.car.components.map

import androidx.compose.foundation.layout.size
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Location_on
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.map

@Composable
internal fun DraftSpotCenterMarker(
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = MaterialIcons.Filled.Location_on,
        contentDescription = "Punto seleccionado",
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = modifier.size(52.dp),
    )
}
