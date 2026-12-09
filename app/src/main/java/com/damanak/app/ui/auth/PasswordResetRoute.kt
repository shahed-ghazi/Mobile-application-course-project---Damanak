package com.damanak.app.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PasswordResetRoute(
    onResetSent: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    viewModel: PasswordResetViewModel = viewModel(factory = PasswordResetViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PasswordResetScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onSendClick = viewModel::onSend,
        onNavigateBack = onNavigateBack
    )
}
