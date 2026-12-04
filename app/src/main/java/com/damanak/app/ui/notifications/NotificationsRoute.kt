package com.damanak.app.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NotificationsRoute(
    onOpenWarranty: (Long) -> Unit,
    onTabClick: (Int) -> Unit,
    viewModel: NotificationsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationsScreen(
        uiState = uiState,
        onNotificationClick = { item ->
            viewModel.onNotificationClick(item.id)
            onOpenWarranty(item.warrantyId)
        },
        onTabClick = onTabClick
    )
}
