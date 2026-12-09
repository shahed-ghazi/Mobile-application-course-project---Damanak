package com.damanak.app.ui.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.ServiceVisit
import com.damanak.app.data.repository.ServiceVisitRepository
import com.damanak.app.data.repository.WarrantyRepository
import com.damanak.app.ui.detail.VisitItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal data class MaintenanceLogUiState(
    val productName: String = "",
    val visits: List<VisitItem> = emptyList(),
    val coveredCount: Int = 0,
    val totalPaid: Double = 0.0,
    val showAddDialog: Boolean = false
)

internal class MaintenanceLogViewModel(
    private val warrantyId: Long,
    private val warrantyRepository: WarrantyRepository,
    private val serviceVisitRepository: ServiceVisitRepository
) : ViewModel() {

    private val _showAddDialog = MutableStateFlow(false)

    val uiState: StateFlow<MaintenanceLogUiState> = combine(
        warrantyRepository.getById(warrantyId),
        serviceVisitRepository.getForWarranty(warrantyId),
        _showAddDialog
    ) { warranty, serviceVisits, showAddDialog ->
        val productName = warranty?.productName ?: ""
        val visitItems = serviceVisits.map { visit ->
            val visitLocalDate = Instant.ofEpochMilli(visit.visitDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            VisitItem(
                date = visitLocalDate.toString(),
                description = visit.description,
                covered = visit.isCovered,
                cost = visit.cost ?: 0.0
            )
        }.sortedByDescending { it.date }

        val coveredCount = visitItems.count { it.covered }
        val totalPaid = visitItems.filter { !it.covered }.sumOf { it.cost }

        MaintenanceLogUiState(
            productName = productName,
            visits = visitItems,
            coveredCount = coveredCount,
            totalPaid = totalPaid,
            showAddDialog = showAddDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MaintenanceLogUiState()
    )

    fun onAddClick() {
        _showAddDialog.update { true }
    }

    fun onDismissAdd() {
        _showAddDialog.update { false }
    }

    fun onSaveVisit(visit: VisitItem) {
        viewModelScope.launch {
            val visitDateMillis = try {
                LocalDate.parse(visit.date)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }

            val serviceVisit = ServiceVisit(
                warrantyId = warrantyId,
                visitDate = visitDateMillis,
                description = visit.description,
                isCovered = visit.covered,
                cost = visit.cost
            )
            serviceVisitRepository.insert(serviceVisit)
            _showAddDialog.update { false }
        }
    }

    companion object {
        fun factory(productId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                MaintenanceLogViewModel(
                    productId.toLongOrNull() ?: 0L,
                    WarrantyRepository(db.warrantyDao()),
                    ServiceVisitRepository(db.serviceVisitDao())
                )
            }
        }
    }
}
