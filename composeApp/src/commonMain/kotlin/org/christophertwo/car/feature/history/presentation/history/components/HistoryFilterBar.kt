package org.christophertwo.car.feature.history.presentation.history.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.christophertwo.car.feature.history.presentation.history.state.HistoryFilter

@Composable
fun HistoryFilterBar(
    selectedFilter: HistoryFilter,
    onFilterSelected: (HistoryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    ButtonGroup(
        overflowIndicator = { menuState ->
            ButtonGroupDefaults.OverflowIndicator(menuState)
        },
        modifier = modifier.fillMaxWidth(),
    ) {
        HistoryFilter.entries.forEach { filter ->
            toggleableItem(
                checked = selectedFilter == filter,
                label = filter.label,
                onCheckedChange = { checked ->
                    if (checked) onFilterSelected(filter)
                },
                weight = 1f,
            )
        }
    }
}
