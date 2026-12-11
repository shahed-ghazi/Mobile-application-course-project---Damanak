package com.damanak.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.repository.StoreRepository
import com.damanak.app.data.repository.UserRepository
import com.damanak.app.data.repository.WarrantyRepository
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val userName: String = "",
    val warranties: List<WarrantyItem> = emptyList(),
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val warrantyRepository: WarrantyRepository,
    private val storeRepository: StoreRepository,
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = run {
        val userId = sessionManager.getUserId()
        val warrantiesFlow = if (userId != null) {
            warrantyRepository.getAll(userId)
        } else {
            flowOf(emptyList())
        }
        val userFlow = if (userId != null) {
            userRepository.getUser(userId)
        } else {
            flowOf(null)
        }

        combine(warrantiesFlow, storeRepository.getAll(), userFlow) { warranties, stores, user ->
            val storeMap = stores.associateBy { it.storeId }
            val items = warranties.map { warranty ->
                val storeName = storeMap[warranty.storeId]?.name
                warranty.toWarrantyItem(storeName)
            }.sortByUrgency()

            val name = user?.fullName?.takeIf { it.isNotBlank() } ?: "شهد"

            HomeUiState(
                userName = name,
                warranties = items,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeUiState()
        )
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                HomeViewModel(
                    WarrantyRepository(db.warrantyDao()),
                    StoreRepository(db.storeDao()),
                    UserRepository(db.userDao()),
                    SessionManager(app)
                )
            }
        }
    }
}
