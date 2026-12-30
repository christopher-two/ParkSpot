package org.christophertwo.car.feature.onboarding.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import org.christophertwo.car.core.navigation.controller.NavigationController
import org.christophertwo.car.core.navigation.route.RouteGlobal
import org.christophertwo.car.feature.onboarding.presentation.onboarding.components.OnboardingNavigationButtons
import org.christophertwo.car.feature.onboarding.presentation.onboarding.components.OnboardingPageContent
import org.christophertwo.car.feature.onboarding.presentation.onboarding.components.OnboardingPageIndicator
import org.christophertwo.car.feature.onboarding.presentation.onboarding.effect.OnboardingEffect
import org.christophertwo.car.feature.onboarding.presentation.onboarding.intent.OnboardingIntent
import org.christophertwo.car.feature.onboarding.presentation.onboarding.model.OnboardingPages
import org.koin.compose.koinInject
import androidx.compose.runtime.getValue

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigationController: NavigationController = koinInject()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                OnboardingEffect.NavigateToHome -> {
                    navigationController.clearAndNavigateTo(RouteGlobal.Home)
                }
            }
        }
    }

    val pagerState = rememberPagerState(
        initialPage = state.currentPage,
        pageCount = { state.totalPages },
    )

    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                viewModel.onIntent(OnboardingIntent.OnPageChanged(page))
            }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { pageIndex ->
                val page = OnboardingPages.pages[pageIndex]
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    OnboardingPageContent(
                        icon = page.icon,
                        title = page.title,
                        description = page.description,
                    )
                }
            }

            OnboardingPageIndicator(
                totalPages = state.totalPages,
                currentPage = state.currentPage,
            )

            Spacer(modifier = Modifier.height(24.dp))

            OnboardingNavigationButtons(
                currentPage = state.currentPage,
                totalPages = state.totalPages,
                onNext = { viewModel.onIntent(OnboardingIntent.OnNextPage) },
                onPrevious = { viewModel.onIntent(OnboardingIntent.OnPreviousPage) },
                onComplete = { viewModel.onIntent(OnboardingIntent.OnComplete) },
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }
}
