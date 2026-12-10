package com.damanak.app.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NotificationsRoute(
    onOpenWarranty: (Long) -> Unit,
    onTabClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotificationsViewModel = viewModel(factory = NotificationsViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationsScreen(
        uiState = uiState,
        onNotificationClick = { item ->
            viewModel.onNotificationClick(item.id)
            if (item.warrantyId > 0) {
                onOpenWarranty(item.warrantyId)
            }
        },
        onTabClick = onTabClick,
        modifier = modifier
    )
}
