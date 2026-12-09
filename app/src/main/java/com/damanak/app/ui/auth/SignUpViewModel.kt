package com.damanak.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.R
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.User
import com.damanak.app.data.repository.UserRepository
import com.damanak.app.data.session.PasswordHasher
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class SignUpUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorRes: Int? = null
)

class SignUpViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onFullNameChange(name: String) {
        _uiState.update { it.copy(fullName = name, errorRes = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorRes = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorRes = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, errorRes = null) }
    }

    fun onSignUp(onSuccess: () -> Unit) {
        val name = _uiState.value.fullName.trim()
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

        if (name.isBlank()) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_name_empty) }
            return
        }
        if (!email.contains("@")) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_invalid_email) }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_short_password) }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(errorRes = R.string.auth_error_passwords_mismatch) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null) }
            val existingUser = userRepository.getByEmail(email.lowercase())
            if (existingUser != null) {
                _uiState.update { it.copy(isLoading = false, errorRes = R.string.auth_error_email_registered) }
            } else {
                val userId = UUID.randomUUID().toString()
                val user = User(
                    userId = userId,
                    fullName = name,
                    email = email.lowercase(),
                    passwordHash = PasswordHasher.hash(password)
                )
                userRepository.insert(user)
                sessionManager.saveUserId(userId)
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
                SignUpViewModel(UserRepository(db.userDao()), SessionManager(app))
            }
        }
    }
}
