package com.damanak.app.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SignUpRoute(
    onSignUpSuccess: () -> Unit = {},
    onNavigateToSignIn: () -> Unit = {},
    viewModel: SignUpViewModel = viewModel(factory = SignUpViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SignUpScreen(
        uiState = uiState,
        onFullNameChange = viewModel::onFullNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSignUpClick = { viewModel.onSignUp(onSignUpSuccess) },
        onNavigateToSignIn = onNavigateToSignIn
    )
}
