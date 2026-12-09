package com.damanak.app.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.session.SessionManager

class SplashViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                SplashViewModel(SessionManager(app))
            }
        }
    }
}
