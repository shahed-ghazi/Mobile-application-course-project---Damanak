package com.damanak.app.ui.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.damanak.app.ui.detail.VisitItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal data class MaintenanceLogUiState(
    val productName: String = "",
    val visits: List<VisitItem> = emptyList(),
    val coveredCount: Int = 0,
    val totalPaid: Double = 0.0,
    val showAddDialog: Boolean = false
)

internal class MaintenanceLogViewModel(
    val productId: String
) : ViewModel() {

    // TODO: replace with ServiceVisitRepository when the ServiceVisit Room table is merged
    private val initialVisits = listOf(
        VisitItem(
            date = "2026-03-20",
            description = "كسر في الشاشة",
            covered = false,
            cost = 350.0
        ),
        VisitItem(
            date = "2026-03-12",
            description = "الشاشة لا تعمل",
            covered = true,
            cost = 0.0
        ),
        VisitItem(
            date = "2026-01-15",
            description = "فحص الصوت والسماعات",
            covered = true,
            cost = 0.0
        )
    )

    private val _uiState = MutableStateFlow(
        createUiState(
            productName = "آيفون 15 برو",
            rawVisits = initialVisits
        )
    )
    val uiState: StateFlow<MaintenanceLogUiState> = _uiState.asStateFlow()

    fun onAddClick() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun onDismissAdd() {
        _uiState.update { it.copy(showAddDialog = false) }
    }

    fun onSaveVisit(visit: VisitItem) {
        _uiState.update { currentState ->
            val updatedVisits = currentState.visits + visit
            createUiState(
                productName = currentState.productName,
                rawVisits = updatedVisits,
                showAddDialog = false
            )
        }
    }

    private fun createUiState(
        productName: String,
        rawVisits: List<VisitItem>,
        showAddDialog: Boolean = false
    ): MaintenanceLogUiState {
        val sortedVisits = rawVisits.sortedByDescending { it.date }
        val covered = sortedVisits.count { it.covered }
        val paid = sortedVisits.filter { !it.covered }.sumOf { it.cost }
        return MaintenanceLogUiState(
            productName = productName,
            visits = sortedVisits,
            coveredCount = covered,
            totalPaid = paid,
            showAddDialog = showAddDialog
        )
    }

    companion object {
        fun factory(productId: String): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MaintenanceLogViewModel(productId) as T
            }
        }
    }
}
