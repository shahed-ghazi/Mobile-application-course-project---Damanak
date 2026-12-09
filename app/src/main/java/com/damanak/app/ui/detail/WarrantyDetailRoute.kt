package com.damanak.app.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

@Composable
internal fun WarrantyDetailRoute(
    productId: String,
    onNavigateHome: () -> Unit,
    onOpenMaintenanceLog: () -> Unit,
    onOpenCareSchedule: () -> Unit,
    onOpenTransfer: () -> Unit,
    viewModel: WarrantyDetailViewModel = viewModel(factory = WarrantyDetailViewModel.factory(productId))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            delay(2000)
            onNavigateHome()
        }
    }

    WarrantyDetailScreen(
        uiState = uiState,
        onNavigateHome = onNavigateHome,
        onOpenMaintenanceLog = onOpenMaintenanceLog,
        onOpenCareSchedule = onOpenCareSchedule,
        onOpenTransfer = onOpenTransfer,
        onDelete = viewModel::onDelete,
        onAddVisit = viewModel::onAddVisit,
        onEdit = viewModel::onEdit
    )
}
