package com.damanak.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.repository.UserRepository
import com.damanak.app.data.repository.WarrantyRepository
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val activeCount: Int = 0,
    val expiredCount: Int = 0
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val warrantyRepository: WarrantyRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val userId = sessionManager.getUserId() ?: ""
    private val now = System.currentTimeMillis()

    val uiState: StateFlow<ProfileUiState> = combine(
        userRepository.getUser(userId),
        warrantyRepository.countActive(userId, now),
        warrantyRepository.countExpired(userId, now)
    ) { user, activeCount, expiredCount ->
        ProfileUiState(
            name = user?.fullName ?: "",
            email = user?.email ?: "",
            activeCount = activeCount,
            expiredCount = expiredCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState()
    )

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clear()
            onSignedOut()
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                ProfileViewModel(
                    UserRepository(db.userDao()),
                    WarrantyRepository(db.warrantyDao()),
                    SessionManager(app)
                )
            }
        }
    }
}
