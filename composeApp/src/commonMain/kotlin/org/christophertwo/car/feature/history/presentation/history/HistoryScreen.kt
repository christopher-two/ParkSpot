package org.christophertwo.car.feature.history.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.christophertwo.car.core.navigation.controller.NavigationController
import org.christophertwo.car.core.navigation.route.RouteHome
import org.christophertwo.car.feature.history.presentation.history.components.EmptyHistoryPlaceholder
import org.christophertwo.car.feature.history.presentation.history.components.HistoryFilterBar
import org.christophertwo.car.feature.history.presentation.history.components.HistoryHeader
import org.christophertwo.car.feature.history.presentation.history.components.HistorySearchBar
import org.christophertwo.car.feature.history.presentation.history.components.ParkingSpotCard
import org.christophertwo.car.feature.history.presentation.history.effect.HistoryEffect
import org.christophertwo.car.feature.history.presentation.history.intent.HistoryIntent
import org.koin.compose.koinInject
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigationController: NavigationController = koinInject()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HistoryEffect.NavigateToParkingDetail -> {
                    navigationController.navigateInTab(RouteHome.ParkingDetail(effect.spotId))
                }
            }
        }
    }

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
                onQueryChange = { viewModel.onIntent(HistoryIntent.OnSearchQueryChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            HistoryFilterBar(
                selectedFilter = state.filter,
                onFilterSelected = { viewModel.onIntent(HistoryIntent.OnFilterChanged(it)) },
            )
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
                    onClick = { viewModel.onIntent(HistoryIntent.OnParkingSpotClicked(spot.id)) },
                    onDelete = { viewModel.onIntent(HistoryIntent.OnDeleteParkingSpot(spot.id)) },
                )
            }
        }
    }
}
