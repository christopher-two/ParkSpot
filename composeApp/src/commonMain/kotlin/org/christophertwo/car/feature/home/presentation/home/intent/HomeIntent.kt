package org.christophertwo.car.feature.home.presentation.home.intent

import org.christophertwo.car.core.navigation.model.AppTab

sealed interface HomeIntent {
    data class OnNavigateToTab(val tab: AppTab) : HomeIntent
}
