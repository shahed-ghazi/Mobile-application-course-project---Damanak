package com.damanak.app.ui.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SearchRoute(
    onOpenWarranty: (String) -> Unit,
    onTabClick: (Int) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.factory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onToggleStatus = viewModel::onToggleStatus,
        onSortChange = viewModel::onSortChange,
        onOpenWarranty = onOpenWarranty,
        onTabClick = onTabClick
    )
}
