package org.christophertwo.car.core.navigation.model

import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Directions_car
import com.composables.icons.materialicons.filled.History

enum class AppTab(
    val label: String,
    val icon: ImageVector
) {
    CAR(label = "Car", icon = MaterialIcons.Filled.Directions_car),
    HISTORY(label = "History", icon = MaterialIcons.Filled.History),
}