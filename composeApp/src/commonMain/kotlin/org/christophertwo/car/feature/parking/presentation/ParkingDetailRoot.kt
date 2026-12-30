@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.parking.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Arrow_back
import com.composables.icons.materialicons.filled.Calendar_today
import com.composables.icons.materialicons.filled.Cancel
import com.composables.icons.materialicons.filled.Close
import com.composables.icons.materialicons.filled.History
import com.composables.icons.materialicons.filled.Location_on
import com.composables.icons.materialicons.filled.Photo_camera
import com.composables.icons.materialicons.filled.Schedule
import com.composables.icons.materialicons.filled.Sticky_note_2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.christophertwo.car.core.common.format
import org.christophertwo.car.core.permissions.rememberPermissionHandler
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

@Composable
fun ParkingDetailRoot(
    id: Long,
    viewModel: ParkingDetailViewModel,
) {
    val permissionHandler = rememberPermissionHandler()

    LaunchedEffect(id) { viewModel.loadSpot(id) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    ParkingDetailScreen(
        state = state,
        onAction = viewModel::onAction,
        permissionHandler = permissionHandler,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkingDetailScreen(
    state: ParkingDetailState,
    onAction: (ParkingDetailAction) -> Unit,
    permissionHandler: org.christophertwo.car.core.permissions.PermissionHandler,
) {
    var expandedImagePath by remember { mutableStateOf<String?>(null) }
    val spot = state.spot

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detalle del aparcamiento",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = { onAction(ParkingDetailAction.OnBack) },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Arrow_back,
                            contentDescription = "Volver",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when {
            state.isLoading -> {
                Box(modifier = contentModifier, contentAlignment = Alignment.Center) {
                    LoadingIndicator(
                        modifier = Modifier.size(56.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            spot == null -> {
                Box(modifier = contentModifier, contentAlignment = Alignment.Center) {
                    NotFoundState()
                }
            }

            else -> {
                ParkingDetailContent(
                    spot = spot,
                    remainingSeconds = state.remainingSeconds,
                    onAction = onAction,
                    onPhotoClick = { expandedImagePath = it },
                    modifier = contentModifier,
                )

                if (state.showParkUntilPicker) {
                    ParkUntilPickerDialog(
                        initialHours = state.pickerHours,
                        initialMinutes = state.pickerMinutes,
                        onHoursChanged = { onAction(ParkingDetailAction.OnPickerHoursChanged(it)) },
                        onMinutesChanged = { onAction(ParkingDetailAction.OnPickerMinutesChanged(it)) },
                        onConfirm = {
                            val now = kotlin.time.Clock.System.now()
                                .toLocalDateTime(TimeZone.currentSystemDefault())
                            val parkUntil = LocalDateTime(
                                now.year,
                                now.month,
                                now.day,
                                state.pickerHours.coerceIn(0, 23),
                                state.pickerMinutes.coerceIn(0, 59),
                                0,
                                0,
                            )

                            permissionHandler.requestPostNotificationsPermission {
                                onAction(ParkingDetailAction.OnSaveParkUntil(parkUntil))
                            }
                        },
                        onDismiss = { onAction(ParkingDetailAction.OnDismissParkUntilPicker) },
                    )
                }

                if (expandedImagePath != null) {
                    PhotoZoomDialog(
                        imagePath = expandedImagePath!!,
                        onDismiss = { expandedImagePath = null },
                    )
                }
            }
        }
    }
}

@Composable
private fun NotFoundState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(84.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = MaterialIcons.Filled.Location_on,
                    contentDescription = null,
                    modifier = Modifier.size(38.dp),
                )
            }
        }
        Text(
            text = "Aparcamiento no encontrado",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ParkingDetailContent(
    spot: ParkingSpot,
    remainingSeconds: Long?,
    onAction: (ParkingDetailAction) -> Unit,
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
                    onSetTimer = { onAction(ParkingDetailAction.OnShowParkUntilPicker) },
                    onClearTimer = { onAction(ParkingDetailAction.OnClearParkUntil) },
                )
            }
        } else {
            item {
                ConfigureTimerButton(
                    onClick = { onAction(ParkingDetailAction.OnShowParkUntilPicker) },
                )
            }
        }

        item {
            LocationCard(
                spot = spot,
                onClick = { onAction(ParkingDetailAction.OnShowLocationMap) },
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
                    onClick = { onAction(ParkingDetailAction.OnMarkInactive) },
                )
            }
        } else {
            item {
                ReuseSpotButton(
                    onClick = { onAction(ParkingDetailAction.OnReuseSpot) },
                )
            }
        }
    }
}

@Composable
private fun ConfigureTimerButton(
    onClick: () -> Unit,
) {
    FilledTonalButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonDefaults.LargeContainerHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.LargeContainerHeight),
    ) {
        Icon(
            imageVector = MaterialIcons.Filled.Schedule,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.LargeIconSize),
        )
        Spacer(Modifier.width(ButtonDefaults.LargeIconSpacing))
        Text(
            text = "Configurar tiempo límite",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TimerCard(
    spot: ParkingSpot,
    remainingSeconds: Long?,
    onSetTimer: () -> Unit,
    onClearTimer: () -> Unit,
) {
    val isExpired = remainingSeconds != null && remainingSeconds <= 0L
    val isWarning = remainingSeconds != null && remainingSeconds in 1L..300L
    val accentContainer = when {
        isExpired || isWarning -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val accentContent = when {
        isExpired || isWarning -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = MaterialShapes.Cookie4Sided.toShape(),
                    color = accentContainer,
                    contentColor = accentContent,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tiempo de aparcamiento",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    spot.parkUntil?.let { until ->
                        Text(
                            text = "Hasta las ${formatTime(until)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (remainingSeconds != null) {
                val hours = remainingSeconds / 3600
                val minutes = (remainingSeconds % 3600) / 60
                val seconds = remainingSeconds % 60
                Text(
                    text = if (isExpired) {
                        "¡Tiempo expirado!"
                    } else {
                        "${hours.toString().padStart(2, '0')}:${
                            minutes.toString().padStart(2, '0')
                        }:${seconds.toString().padStart(2, '0')}"
                    },
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isExpired || isWarning -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                )
            }

            ButtonGroup(
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                clickableItem(
                    onClick = onSetTimer,
                    label = "Cambiar hora",
                    icon = {
                        Icon(
                            imageVector = MaterialIcons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    weight = 1f,
                )
                clickableItem(
                    onClick = onClearTimer,
                    label = "Quitar",
                    icon = {
                        Icon(
                            imageVector = MaterialIcons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    weight = 1f,
                )
            }
        }
    }
}

@Composable
private fun LocationCard(
    spot: ParkingSpot,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = MaterialShapes.Cookie4Sided.toShape(),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = MaterialIcons.Filled.Location_on,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Ubicación exacta",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Latitud: ${spot.latitude.format(7)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Longitud: ${spot.longitude.format(7)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Toca para ver en el mapa",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = MaterialIcons.Filled.Location_on,
                        contentDescription = "Ver en mapa",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DateTimeCard(spot: ParkingSpot) {
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DateInfoItem(
                icon = MaterialIcons.Filled.Calendar_today,
                label = "Fecha",
                value = "${spot.savedAt.day.toString().padStart(2, '0')}/" +
                    "${spot.savedAt.month.number.toString().padStart(2, '0')}/" +
                    "${spot.savedAt.year}",
                modifier = Modifier.weight(1f),
            )
            DateInfoItem(
                icon = MaterialIcons.Filled.Schedule,
                label = "Hora",
                value = formatTime(spot.savedAt),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DateInfoItem(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun NoteCard(note: String) {
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = MaterialShapes.Cookie4Sided.toShape(),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Sticky_note_2,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = "Nota",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = note,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun PhotosSection(
    photoPaths: List<String>,
    onPhotoClick: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(30.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = MaterialIcons.Filled.Photo_camera,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = "Fotos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Text(
                    text = photoPaths.size.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(photoPaths) { _, path ->
                Surface(
                    onClick = { onPhotoClick(path) },
                    shape = MaterialTheme.shapes.largeIncreased,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.size(120.dp),
                ) {
                    AsyncImage(
                        model = toImageModel(path),
                        contentDescription = "Foto del aparcamiento",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReuseSpotButton(
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonDefaults.LargeContainerHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.LargeContainerHeight),
    ) {
        Icon(
            imageVector = MaterialIcons.Filled.History,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.LargeIconSize),
        )
        Spacer(Modifier.width(ButtonDefaults.LargeIconSpacing))
        Text(
            text = "Reutilizar este aparcamiento",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun MarkInactiveButton(
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonDefaults.LargeContainerHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.LargeContainerHeight),
    ) {
        Icon(
            imageVector = MaterialIcons.Filled.Cancel,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.LargeIconSize),
        )
        Spacer(Modifier.width(ButtonDefaults.LargeIconSpacing))
        Text(
            text = "Ya no estoy aquí",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ParkUntilPickerDialog(
    initialHours: Int,
    initialMinutes: Int,
    onHoursChanged: (Int) -> Unit,
    onMinutesChanged: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "¿Hasta qué hora?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(
                    text = "Selecciona la hora hasta la que estarás aparcado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TimeUnitSelector(
                        label = "Horas",
                        value = initialHours.toString().padStart(2, '0'),
                        onDecrease = { onHoursChanged((initialHours - 1).coerceIn(0, 23)) },
                        onIncrease = { onHoursChanged((initialHours + 1).coerceIn(0, 23)) },
                        modifier = Modifier.weight(1f),
                    )
                    TimeUnitSelector(
                        label = "Minutos",
                        value = initialMinutes.toString().padStart(2, '0'),
                        onDecrease = {
                            val options = listOf(0, 15, 30, 45)
                            val idx = options.indexOf(initialMinutes).coerceAtLeast(0)
                            onMinutesChanged(options[if (idx == 0) options.lastIndex else idx - 1])
                        },
                        onIncrease = {
                            val options = listOf(0, 15, 30, 45)
                            val idx = options.indexOf(initialMinutes).coerceAtLeast(0)
                            onMinutesChanged(options[if (idx == options.lastIndex) 0 else idx + 1])
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            ButtonGroup(
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState)
                },
            ) {
                clickableItem(
                    onClick = onDismiss,
                    label = "Cancelar",
                )
                clickableItem(
                    onClick = onConfirm,
                    label = "Guardar",
                )
            }
        },
    )
}

@Composable
private fun TimeUnitSelector(
    label: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        ButtonGroup(
            overflowIndicator = { menuState ->
                ButtonGroupDefaults.OverflowIndicator(menuState)
            },
        ) {
            customItem(
                buttonGroupContent = {
                    FilledTonalIconButton(
                        onClick = onDecrease,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                menuContent = { menuState ->
                    DropdownMenuItem(
                        text = { Text("Disminuir") },
                        onClick = {
                            onDecrease()
                            menuState.dismiss()
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                },
            )
            customItem(
                buttonGroupContent = {
                    FilledTonalIconButton(
                        onClick = onIncrease,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                menuContent = { menuState ->
                    DropdownMenuItem(
                        text = { Text("Aumentar") },
                        onClick = {
                            onIncrease()
                            menuState.dismiss()
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                },
            )
        }
    }
}

@Composable
private fun PhotoZoomDialog(
    imagePath: String,
    onDismiss: () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 4f)
        offsetX += panChange.x
        offsetY += panChange.y
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable { onDismiss() },
        ) {
            AsyncImage(
                model = toImageModel(imagePath),
                contentDescription = "Foto ampliada",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offsetX
                        translationY = offsetY
                    }
                    .transformable(transformableState),
            )

            FilledIconButton(
                onClick = onDismiss,
                shapes = IconButtonDefaults.shapes(),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.55f),
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            ) {
                Icon(
                    imageVector = MaterialIcons.Filled.Close,
                    contentDescription = "Cerrar",
                )
            }
        }
    }
}

private fun formatTime(until: LocalDateTime): String {
    return "${until.hour.toString().padStart(2, '0')}:${until.minute.toString().padStart(2, '0')}"
}

private fun toImageModel(path: String): String {
    if (path.startsWith("file://") || path.startsWith("content://") || path.startsWith("http")) {
        return path
    }
    return "file://$path"
}
