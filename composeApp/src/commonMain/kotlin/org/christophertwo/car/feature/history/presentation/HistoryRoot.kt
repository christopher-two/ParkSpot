package org.christophertwo.car.feature.history.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.History
import org.christophertwo.car.core.ui.CarLocateTheme
import org.christophertwo.car.feature.history.presentation.components.EmptyHistoryPlaceholder
import org.christophertwo.car.feature.history.presentation.components.HistorySearchBar
import org.christophertwo.car.feature.history.presentation.components.ParkingSpotCard

@Composable
fun HistoryRoot(
    viewModel: HistoryViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HistoryScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HistoryScreen(
    state: HistoryState,
    onAction: (HistoryAction) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HistoryHeader(
                totalCount = state.parkingSpots.size,
                activeCount = state.parkingSpots.count { it.isActive },
            )
        }

        item {
            HistorySearchBar(
                query = state.searchQuery,
                onQueryChange = { onAction(HistoryAction.OnSearchQueryChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            ButtonGroup(
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                HistoryFilter.entries.forEach { filter ->
                    toggleableItem(
                        checked = state.filter == filter,
                        label = filter.label,
                        onCheckedChange = { checked ->
                            if (checked) {
                                onAction(HistoryAction.OnFilterChanged(filter))
                            }
                        },
                        weight = 1f,
                    )
                }
            }
        }

        if (state.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        } else if (state.filteredSpots.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyHistoryPlaceholder()
                }
            }
        } else {
            items(
                items = state.filteredSpots,
                key = { it.id },
            ) { spot ->
                ParkingSpotCard(
                    spot = spot,
                    onClick = { onAction(HistoryAction.OnParkingSpotClicked(spot.id)) },
                    onDelete = { onAction(HistoryAction.OnDeleteParkingSpot(spot.id)) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HistoryHeader(
    totalCount: Int,
    activeCount: Int,
) {
    val savedLabel = when (totalCount) {
        0 -> "Tus aparcamientos guardados"
        1 -> "1 aparcamiento guardado"
        else -> "$totalCount aparcamientos guardados"
    }
    val activeLabel = when (activeCount) {
        0 -> "ninguno activo"
        1 -> "1 activo"
        else -> "$activeCount activos"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(56.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = MaterialIcons.Filled.History,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Historial",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (totalCount == 0) savedLabel else "$savedLabel · $activeLabel",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    CarLocateTheme {
        HistoryScreen(
            state = HistoryState(),
            onAction = {}
        )
    }
}
