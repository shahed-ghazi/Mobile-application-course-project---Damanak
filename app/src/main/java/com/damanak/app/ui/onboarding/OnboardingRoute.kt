package com.damanak.app.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun OnboardingRoute(
    onFinishOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    OnboardingScreen(
        onFinishOnboarding = onFinishOnboarding,
        modifier = modifier
    )
}
