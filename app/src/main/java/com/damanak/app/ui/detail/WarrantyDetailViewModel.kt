package com.damanak.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.ServiceVisit
import com.damanak.app.data.local.entity.Store
import com.damanak.app.data.repository.ServiceVisitRepository
import com.damanak.app.data.repository.StoreRepository
import com.damanak.app.data.repository.WarrantyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal data class WarrantyDetailUiState(
    val productName: String = "",
    val storeName: String = "",
    val purchaseDate: LocalDate? = null,
    val expiryDate: LocalDate? = null,
    val visits: List<VisitItem> = emptyList(),
    val isDeleted: Boolean = false
)

internal class WarrantyDetailViewModel(
    private val warrantyId: Long,
    private val warrantyRepository: WarrantyRepository,
    private val storeRepository: StoreRepository,
    private val serviceVisitRepository: ServiceVisitRepository
) : ViewModel() {

    private val _isDeleted = MutableStateFlow(false)

    val uiState: StateFlow<WarrantyDetailUiState> = combine(
        warrantyRepository.getById(warrantyId),
        storeRepository.getAll(),
        serviceVisitRepository.getForWarranty(warrantyId),
        _isDeleted
    ) { warranty, stores, serviceVisits, isDeleted ->
        if (warranty == null || isDeleted) {
            WarrantyDetailUiState(isDeleted = true)
        } else {
            val storeName = stores.find { it.storeId == warranty.storeId }?.name ?: ""
            val purchaseLocalDate = Instant.ofEpochMilli(warranty.purchaseDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            val expiryLocalDate = Instant.ofEpochMilli(warranty.expiryDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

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

            WarrantyDetailUiState(
                productName = warranty.productName,
                storeName = storeName,
                purchaseDate = purchaseLocalDate,
                expiryDate = expiryLocalDate,
                visits = visitItems,
                isDeleted = false
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WarrantyDetailUiState()
    )

    fun onDelete() {
        viewModelScope.launch {
            val currentWarranty = warrantyRepository.getById(warrantyId).firstOrNull()
            if (currentWarranty != null) {
                warrantyRepository.delete(currentWarranty)
            }
            _isDeleted.value = true
        }
    }

    fun onAddVisit(visit: VisitItem) {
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
        }
    }

    fun onEdit(name: String, storeName: String, expiryDateStr: String) {
        viewModelScope.launch {
            val currentWarranty = warrantyRepository.getById(warrantyId).firstOrNull() ?: return@launch

            val trimmedStore = storeName.trim()
            val storeId = if (trimmedStore.isNotBlank()) {
                val existingStore = storeRepository.findByName(trimmedStore)
                if (existingStore != null) {
                    existingStore.storeId
                } else {
                    val insertedId = storeRepository.insert(Store(name = trimmedStore))
                    if (insertedId == -1L) {
                        storeRepository.findByName(trimmedStore)?.storeId
                    } else {
                        insertedId
                    }
                }
            } else {
                null
            }

            val newExpiryMillis = try {
                LocalDate.parse(expiryDateStr)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
            } catch (e: Exception) {
                currentWarranty.expiryDate
            }

            val updatedWarranty = currentWarranty.copy(
                productName = name.trim(),
                storeId = storeId,
                expiryDate = newExpiryMillis
            )

            warrantyRepository.update(updatedWarranty)
        }
    }

    companion object {
        fun factory(productId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                WarrantyDetailViewModel(
                    productId.toLongOrNull() ?: 0L,
                    WarrantyRepository(db.warrantyDao()),
                    StoreRepository(db.storeDao()),
                    ServiceVisitRepository(db.serviceVisitDao())
                )
            }
        }
    }
}
