package com.damanak.app.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeRoute(
    onAddClick: () -> Unit,
    onWarrantyClick: (WarrantyItem) -> Unit,
    onTabClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        userName = uiState.userName,
        warranties = uiState.warranties,
        isOffline = false,
        onAddClick = onAddClick,
        onWarrantyClick = onWarrantyClick,
        onTabClick = onTabClick
    )
}
