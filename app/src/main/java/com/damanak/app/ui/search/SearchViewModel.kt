package com.damanak.app.ui.search

import androidx.lifecycle.ViewModel
import com.damanak.app.ui.home.WarrantyItem
import com.damanak.app.ui.home.WarrantyStatus
import com.damanak.app.ui.home.sampleWarranties
import com.damanak.app.ui.home.sortByUrgency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

enum class SearchSort { EXPIRY_SOON, NEWEST, ALPHABETICAL }

data class SearchUiState(
    val query: String = "",
    val statuses: Set<WarrantyStatus> = WarrantyStatus.values().toSet(),
    val sort: SearchSort = SearchSort.EXPIRY_SOON,
    val results: List<WarrantyItem> = emptyList()
)

class SearchViewModel : ViewModel() {
    // TODO: replace with WarrantyRepository when the Warranty Room table is merged
    private val allWarranties = sampleWarranties()

    private val _uiState = MutableStateFlow(
        SearchUiState(
            results = computeResults("", WarrantyStatus.values().toSet(), SearchSort.EXPIRY_SOON, allWarranties)
        )
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(text: String) {
        _uiState.update { state ->
            state.copy(
                query = text,
                results = computeResults(text, state.statuses, state.sort, allWarranties)
            )
        }
    }

    fun onToggleStatus(status: WarrantyStatus) {
        _uiState.update { state ->
            val newStatuses = if (state.statuses.contains(status)) {
                state.statuses - status
            } else {
                state.statuses + status
            }
            state.copy(
                statuses = newStatuses,
                results = computeResults(state.query, newStatuses, state.sort, allWarranties)
            )
        }
    }

    fun onSortChange(sort: SearchSort) {
        _uiState.update { state ->
            state.copy(
                sort = sort,
                results = computeResults(state.query, state.statuses, sort, allWarranties)
            )
        }
    }

    private fun computeResults(
        query: String,
        statuses: Set<WarrantyStatus>,
        sort: SearchSort,
        items: List<WarrantyItem>
    ): List<WarrantyItem> {
        val today = LocalDate.now()
        val trimmed = query.trim()

        val filtered = items.filter { item ->
            val matchesQuery = trimmed.isEmpty() ||
                    item.productName.contains(trimmed, ignoreCase = true) ||
                    item.storeName.contains(trimmed, ignoreCase = true)
            val matchesStatus = item.getStatus(today) in statuses
            matchesQuery && matchesStatus
        }

        return when (sort) {
            SearchSort.EXPIRY_SOON -> filtered.sortByUrgency(today)
            SearchSort.NEWEST -> filtered.sortedByDescending { it.id.toIntOrNull() ?: 0 }
            SearchSort.ALPHABETICAL -> filtered.sortedBy { it.productName }
        }
    }
}
