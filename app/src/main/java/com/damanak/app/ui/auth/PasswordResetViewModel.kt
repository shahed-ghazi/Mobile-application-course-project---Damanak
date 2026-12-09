package com.damanak.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.R
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.repository.UserRepository
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasswordResetUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val errorRes: Int? = null,
    val infoRes: Int? = null
)

class PasswordResetViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PasswordResetUiState())
    val uiState: StateFlow<PasswordResetUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorRes = null, infoRes = null) }
    }

    fun onSend() {
        val email = _uiState.value.email.trim().lowercase()

        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_invalid_email, infoRes = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null, infoRes = null) }
            val user = userRepository.getByEmail(email)
            if (user == null) {
                _uiState.update { it.copy(isLoading = false, errorRes = R.string.auth_error_email_not_found, infoRes = null) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorRes = null,
                        infoRes = R.string.auth_reset_info_message
                    )
                }
            }
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                PasswordResetViewModel(UserRepository(db.userDao()), SessionManager(app))
            }
        }
    }
}
