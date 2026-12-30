package org.christophertwo.car.feature.onboarding.presentation.onboarding.model

import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Directions_car
import com.composables.icons.materialicons.filled.Location_on
import com.composables.icons.materialicons.filled.Wifi

object OnboardingPages {
    val pages = listOf(
        OnboardingPage(
            icon = MaterialIcons.Filled.Directions_car,
            title = "Bienvenido a ParkSpot",
            description = "Nunca más olvides dónde aparcaste tu carro. Guarda la ubicación exacta con un solo toque.",
        ),
        OnboardingPage(
            icon = MaterialIcons.Filled.Wifi,
            title = "100% sin internet",
            description = "Tus datos nunca salen de tu dispositivo. ParkSpot funciona completamente sin conexión a internet y no comparte nada con la nube.",
        ),
        OnboardingPage(
            icon = MaterialIcons.Filled.Location_on,
            title = "Cómo funciona",
            description = "Cuando aparques, abre la app y guarda tu ubicación. Añade fotos y notas. Consulta tu historial de aparcamientos cuando lo necesites.",
        ),
    )
}
