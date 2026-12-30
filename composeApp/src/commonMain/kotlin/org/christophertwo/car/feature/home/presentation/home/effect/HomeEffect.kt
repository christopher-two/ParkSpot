package org.christophertwo.car.feature.home.presentation.home.effect

import org.christophertwo.car.core.navigation.model.AppTab

sealed interface HomeEffect {
    data class NavigateToTab(val tab: AppTab) : HomeEffect
}
