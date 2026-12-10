package com.damanak.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.User
import com.damanak.app.data.repository.UserRepository
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val name: String = "",
    val email: String = "",
    val error: String? = null,
    val isInitialized: Boolean = false
)

class EditProfileViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val userId = sessionManager.getUserId() ?: ""
    private var currentUser: User? = null

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        if (userId.isNotEmpty()) {
            viewModelScope.launch {
                userRepository.getUser(userId).collect { user ->
                    if (user != null) {
                        currentUser = user
                        _uiState.update { state ->
                            if (!state.isInitialized) {
                                state.copy(
                                    name = user.fullName,
                                    email = user.email,
                                    isInitialized = true
                                )
                            } else {
                                state
                            }
                        }
                    }
                }
            }
        }
    }

    fun onNameChange(newName: String) {
        _uiState.update { it.copy(name = newName, error = null) }
    }

    fun onEmailChange(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, error = null) }
    }

    fun onSave(onSaved: () -> Unit) {
        val currentState = _uiState.value
        val name = currentState.name.trim()
        val email = currentState.email.trim().lowercase()

        if (name.isBlank()) {
            _uiState.update { it.copy(error = "الرجاء إدخال الاسم الكامل") }
            return
        }

        if (!email.contains("@")) {
            _uiState.update { it.copy(error = "البريد الإلكتروني غير صحيح") }
            return
        }

        viewModelScope.launch {
            val user = currentUser
            if (user == null) {
                _uiState.update { it.copy(error = "تعذر تحميل بيانات المستخدم") }
                return@launch
            }

            val existingUser = userRepository.getByEmail(email)
            if (existingUser != null && existingUser.userId != user.userId) {
                _uiState.update { it.copy(error = "البريد الإلكتروني مسجل بالفعل") }
                return@launch
            }

            userRepository.update(
                user.copy(
                    fullName = name,
                    email = email
                )
            )
            onSaved()
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                EditProfileViewModel(
                    UserRepository(db.userDao()),
                    SessionManager(app)
                )
            }
        }
    }
}
