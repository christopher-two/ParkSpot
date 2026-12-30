package org.christophertwo.car.feature.home.presentation.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.christophertwo.car.core.navigation.controller.NavigationController
import org.christophertwo.car.core.navigation.navigator.HomeNavigator
import org.christophertwo.car.core.navigation.wrappers.HomeNavigationWrapper
import org.christophertwo.car.feature.home.presentation.home.components.HomeBottomBar
import org.christophertwo.car.feature.home.presentation.home.effect.HomeEffect
import org.christophertwo.car.feature.home.presentation.home.intent.HomeIntent
import org.koin.compose.koinInject
import androidx.compose.runtime.getValue

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val homeNavigator: HomeNavigator = koinInject()
    val navigationController: NavigationController = koinInject()
    val currentTab = homeNavigator.currentTab

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToTab -> navigationController.switchTab(effect.tab)
            }
        }
    }

    Scaffold(
        bottomBar = {
            HomeBottomBar(
                selectedTab = state.copy(selectedTab = currentTab).selectedTab,
                onTabSelected = { tab ->
                    viewModel.onIntent(HomeIntent.OnNavigateToTab(tab))
                },
            )
        },
        content = { innerPadding ->
            HomeNavigationWrapper(
                modifier = Modifier.padding(innerPadding),
            )
        },
    )
}
