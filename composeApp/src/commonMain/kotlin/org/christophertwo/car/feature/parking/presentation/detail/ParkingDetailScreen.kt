@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.parking.presentation.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Arrow_back
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.christophertwo.car.core.navigation.controller.NavigationController
import org.christophertwo.car.core.navigation.coordinator.MapFocusCoordinator
import org.christophertwo.car.core.navigation.model.AppTab
import org.christophertwo.car.core.permissions.rememberPermissionHandler
import org.christophertwo.car.feature.parking.presentation.detail.components.NotFoundState
import org.christophertwo.car.feature.parking.presentation.detail.components.ParkUntilPickerDialog
import org.christophertwo.car.feature.parking.presentation.detail.components.ParkingDetailContent
import org.christophertwo.car.feature.parking.presentation.detail.components.PhotoZoomDialog
import org.christophertwo.car.feature.parking.presentation.detail.effect.ParkingDetailEffect
import org.christophertwo.car.feature.parking.presentation.detail.intent.ParkingDetailIntent
import org.koin.compose.koinInject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkingDetailScreen(
    id: Long,
    viewModel: ParkingDetailViewModel,
) {
    val permissionHandler = rememberPermissionHandler()
    val navigationController: NavigationController = koinInject()

    LaunchedEffect(id) { viewModel.onIntent(ParkingDetailIntent.LoadSpot(id)) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ParkingDetailEffect.NavigateBack -> navigationController.backInTab()
                is ParkingDetailEffect.OpenOnMap -> {
                    MapFocusCoordinator.focusOn(effect.latitude, effect.longitude)
                    navigationController.switchTabToRoot(AppTab.CAR)
                }
            }
        }
    }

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
                        onClick = { viewModel.onIntent(ParkingDetailIntent.OnBack) },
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
                    onIntent = viewModel::onIntent,
                    onPhotoClick = { expandedImagePath = it },
                    modifier = contentModifier,
                )

                if (state.showParkUntilPicker) {
                    ParkUntilPickerDialog(
                        initialHours = state.pickerHours,
                        initialMinutes = state.pickerMinutes,
                        onHoursChanged = {
                            viewModel.onIntent(ParkingDetailIntent.OnPickerHoursChanged(it))
                        },
                        onMinutesChanged = {
                            viewModel.onIntent(ParkingDetailIntent.OnPickerMinutesChanged(it))
                        },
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
                                viewModel.onIntent(ParkingDetailIntent.OnSaveParkUntil(parkUntil))
                            }
                        },
                        onDismiss = {
                            viewModel.onIntent(ParkingDetailIntent.OnDismissParkUntilPicker)
                        },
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
