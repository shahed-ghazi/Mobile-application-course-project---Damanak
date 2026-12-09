package com.damanak.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.R
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.repository.UserRepository
import com.damanak.app.data.session.PasswordHasher
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorRes: Int? = null
)

class SignInViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorRes = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorRes = null) }
    }

    fun onSignIn(onSuccess: () -> Unit) {
        val email = _uiState.value.email.trim().lowercase()
        val password = _uiState.value.password

        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_wrong_credentials) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null) }
            val user = userRepository.getByEmail(email)
            if (user == null || PasswordHasher.hash(password) != user.passwordHash) {
                _uiState.update { it.copy(isLoading = false, errorRes = R.string.auth_error_wrong_credentials) }
            } else {
                sessionManager.saveUserId(user.userId)
                _uiState.update { it.copy(isLoading = false) }
                onSuccess()
            }
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                SignInViewModel(UserRepository(db.userDao()), SessionManager(app))
            }
        }
    }
}
