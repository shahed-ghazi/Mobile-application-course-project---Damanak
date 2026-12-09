package com.damanak.app.ui.addedit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AddEditWarrantyRoute(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddEditWarrantyViewModel = viewModel(
        factory = AddEditWarrantyViewModel.factory()
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AddEditWarrantyScreen(
        uiState = uiState,
        onProductNameChange = viewModel::onProductNameChange,
        onStoreNameChange = viewModel::onStoreNameChange,
        onPurchaseDateChange = viewModel::onPurchaseDateChange,
        onWarrantyDurationChange = viewModel::onWarrantyDurationChange,
        onCustomMonthsChange = viewModel::onCustomMonthsChange,
        onReminderEnabledChange = viewModel::onReminderEnabledChange,
        onBackClick = onBackClick,
        onSaveClick = { viewModel.onSave(onSaved) }
    )
}