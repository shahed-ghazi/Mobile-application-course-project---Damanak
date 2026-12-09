package com.damanak.app.ui.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SplashRoute(
    onFinished: (isLoggedIn: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModel.factory())
) {
    SplashScreen(
        onSplashFinished = {
            onFinished(viewModel.isLoggedIn())
        },
        modifier = modifier
    )
}
