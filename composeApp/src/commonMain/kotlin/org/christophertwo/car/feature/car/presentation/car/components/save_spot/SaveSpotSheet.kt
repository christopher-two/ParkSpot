@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.car.presentation.car.components.save_spot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Photo_camera
import com.composables.icons.materialicons.filled.Schedule
import com.composables.icons.materialicons.filled.Sticky_note_2
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.christophertwo.car.core.camera.rememberCameraCaptureLauncher
import org.christophertwo.car.feature.car.presentation.car.intent.CarIntent
import org.christophertwo.car.feature.car.presentation.car.state.CarState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
public fun SaveSpotSheet(
    state: CarState,
    onIntent: (CarIntent) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    val cameraLauncher = rememberCameraCaptureLauncher { path ->
        path?.let { onIntent(CarIntent.OnPhotoAdded(it)) }
    }

    val latitude = state.selectedSpotLatitude ?: state.userLocation.latitude
    val longitude = state.selectedSpotLongitude ?: state.userLocation.longitude
    val photoShape = MaterialShapes.Cookie4Sided.toShape()

    ModalBottomSheet(
        onDismissRequest = { onIntent(CarIntent.OnAddSpotDismissed) },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                width = 40.dp,
                height = 5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SaveSpotHeader()

            LocationSummaryCard(latitude = latitude, longitude = longitude)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(
                    icon = MaterialIcons.Filled.Sticky_note_2,
                    title = "Nota",
                    optional = true,
                )
                TextField(
                    value = state.note,
                    onValueChange = { onIntent(CarIntent.OnNoteChanged(it)) },
                    placeholder = { Text("Ej: Planta 2, junto al ascensor…") },
                    leadingIcon = {
                        Icon(
                            imageVector = MaterialIcons.Filled.Sticky_note_2,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = MaterialTheme.shapes.largeIncreased,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        errorContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(
                    icon = MaterialIcons.Filled.Photo_camera,
                    title = "Fotos",
                    trailingText = when (state.photoPaths.size) {
                        0 -> null
                        1 -> "1 añadida"
                        else -> "${state.photoPaths.size} añadidas"
                    },
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    itemsIndexed(state.photoPaths) { index, path ->
                        PhotoThumbnail(
                            path = path,
                            shape = photoShape,
                            onRemove = { onIntent(CarIntent.OnPhotoRemoved(index)) },
                        )
                    }
                    item {
                        AddPhotoCard(
                            shape = photoShape,
                            onClick = { cameraLauncher.launch() },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(
                    icon = MaterialIcons.Filled.Schedule,
                    title = "Tiempo límite",
                    optional = true,
                )
                ButtonGroup(
                    overflowIndicator = { menuState ->
                        ButtonGroupDefaults.OverflowIndicator(menuState)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(
                        30 to "+30 min",
                        60 to "+1 h",
                        120 to "+2 h",
                    ).forEach { (minutes, label) ->
                        toggleableItem(
                            checked = state.selectedTimerMinutes == minutes,
                            label = label,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    onIntent(CarIntent.OnSetParkUntilMinutes(minutes))
                                }
                            },
                            weight = 1f,
                        )
                    }
                }
                state.parkUntil?.let { until ->
                    ActiveTimerCard(
                        until = until,
                        onClear = { onIntent(CarIntent.OnClearParkUntil) },
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            SaveButton(
                isSaving = state.isSaving,
                onClick = { onIntent(CarIntent.OnSave) },
            )
        }
    }
}
