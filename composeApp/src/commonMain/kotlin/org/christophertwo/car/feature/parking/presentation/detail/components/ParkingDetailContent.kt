@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.parking.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.presentation.detail.intent.ParkingDetailIntent

@Composable
internal fun ParkingDetailContent(
    spot: ParkingSpot,
    remainingSeconds: Long?,
    onIntent: (ParkingDetailIntent) -> Unit,
    onPhotoClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (remainingSeconds != null || spot.parkUntil != null) {
            item {
                TimerCard(
                    spot = spot,
                    remainingSeconds = remainingSeconds,
                    onSetTimer = { onIntent(ParkingDetailIntent.OnShowParkUntilPicker) },
                    onClearTimer = { onIntent(ParkingDetailIntent.OnClearParkUntil) },
                )
            }
        } else {
            item {
                ConfigureTimerButton(
                    onClick = { onIntent(ParkingDetailIntent.OnShowParkUntilPicker) },
                )
            }
        }

        item {
            LocationCard(
                spot = spot,
                onClick = { onIntent(ParkingDetailIntent.OnShowLocationMap) },
            )
        }

        item {
            DateTimeCard(spot = spot)
        }

        if (spot.note.isNotBlank()) {
            item {
                NoteCard(note = spot.note)
            }
        }

        if (spot.photoPaths.isNotEmpty()) {
            item {
                PhotosSection(
                    photoPaths = spot.photoPaths,
                    onPhotoClick = onPhotoClick,
                )
            }
        }

        if (spot.isActive) {
            item {
                MarkInactiveButton(
                    onClick = { onIntent(ParkingDetailIntent.OnMarkInactive) },
                )
            }
        } else {
            item {
                ReuseSpotButton(
                    onClick = { onIntent(ParkingDetailIntent.OnReuseSpot) },
                )
            }
        }
    }
}
