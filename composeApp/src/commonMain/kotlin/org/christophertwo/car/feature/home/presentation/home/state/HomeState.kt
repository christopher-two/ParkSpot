package org.christophertwo.car.feature.home.presentation.home.state

import org.christophertwo.car.core.navigation.model.AppTab

data class HomeState(
    val selectedTab: AppTab = AppTab.CAR,
)
