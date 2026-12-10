package com.damanak.app.ui.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProfileRoute(
    onEdit: () -> Unit,
    onReset: () -> Unit,
    onSignedOut: () -> Unit,
    onTabClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileScreen(
        uiState = uiState,
        onEdit = onEdit,
        onReset = onReset,
        onSignOut = { viewModel.signOut(onSignedOut) },
        onTabClick = onTabClick,
        modifier = modifier
    )
}
