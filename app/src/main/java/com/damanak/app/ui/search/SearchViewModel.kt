package com.damanak.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.repository.StoreRepository
import com.damanak.app.data.repository.WarrantyRepository
import com.damanak.app.data.session.SessionManager
import com.damanak.app.ui.home.WarrantyItem
import com.damanak.app.ui.home.WarrantyStatus
import com.damanak.app.ui.home.sampleWarranties
import com.damanak.app.ui.home.sortByUrgency
import com.damanak.app.ui.home.toWarrantyItem
import kotlinx.coroutines.flow.*
import java.time.LocalDate

enum class SearchSort { EXPIRY_SOON, NEWEST, ALPHABETICAL }

data class SearchUiState(
    val query: String = "",
    val statuses: Set<WarrantyStatus> = WarrantyStatus.values().toSet(),
    val sort: SearchSort = SearchSort.EXPIRY_SOON,
    val results: List<WarrantyItem> = emptyList()
)

class SearchViewModel(
    private val warrantyRepository: WarrantyRepository,
    private val storeRepository: StoreRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val allWarrantiesFlow: Flow<List<WarrantyItem>> = run {
        val userId = sessionManager.getUserId()
        val warrantiesFlow = if (userId != null) {
            warrantyRepository.getAll(userId)
        } else {
            flowOf(emptyList())
        }

        combine(warrantiesFlow, storeRepository.getAll()) { warranties, stores ->
            val storeMap = stores.associateBy { it.storeId }
            warranties.map { warranty ->
                val storeName = storeMap[warranty.storeId]?.name
                warranty.toWarrantyItem(storeName)
            }
        }
    }

    private val _query = MutableStateFlow("")
    private val _statuses = MutableStateFlow(WarrantyStatus.values().toSet())
    private val _sort = MutableStateFlow(SearchSort.EXPIRY_SOON)

    val uiState: StateFlow<SearchUiState> = combine(
        allWarrantiesFlow,
        _query,
        _statuses,
        _sort
    ) { warranties, query, statuses, sort ->
        val results = computeResults(query, statuses, sort, warranties)
        SearchUiState(
            query = query,
            statuses = statuses,
            sort = sort,
            results = results
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState(results = sampleWarranties())
    )

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun onToggleStatus(status: WarrantyStatus) {
        val current = _statuses.value
        _statuses.value = if (current.contains(status)) {
            current - status
        } else {
            current + status
        }
    }

    fun onSortChange(sort: SearchSort) {
        _sort.value = sort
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

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                SearchViewModel(
                    WarrantyRepository(db.warrantyDao()),
                    StoreRepository(db.storeDao()),
                    SessionManager(app)
                )
            }
        }
    }
}
