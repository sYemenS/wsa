package com.example.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode {
    SIGN_IN,
    CREATE_ACCOUNT
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorCode: String? = null,
    val showPrivacyDialog: Boolean = false
)

sealed interface AuthNavigationEvent {
    data object NavigateToMain : AuthNavigationEvent
    data class NavigateToRegistration(val email: String, val password: String) : AuthNavigationEvent
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableStateFlow<AuthNavigationEvent?>(null)
    val navEvent: StateFlow<AuthNavigationEvent?> = _navEvent.asStateFlow()

    fun setMode(mode: AuthMode) {
        _uiState.update { it.copy(mode = mode, errorCode = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorCode = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorCode = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun setPrivacyDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showPrivacyDialog = visible) }
    }

    fun submitEmailAuth() {
        val state = _uiState.value
        val trimmedEmail = state.email.trim()
        if (trimmedEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorCode = "INVALID_EMAIL") }
            return
        }
        if (state.password.length < 4) {
            _uiState.update { it.copy(errorCode = "SHORT_PASSWORD") }
            return
        }

        if (state.mode == AuthMode.CREATE_ACCOUNT) {
            _navEvent.value = AuthNavigationEvent.NavigateToRegistration(
                email = trimmedEmail,
                password = state.password
            )
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorCode = null) }
            val result = authRepository.signInWithEmail(trimmedEmail, state.password)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false) }
                _navEvent.value = AuthNavigationEvent.NavigateToMain
            } else {
                _uiState.update {
                    it.copy(isLoading = false, errorCode = "WRONG_CREDENTIALS")
                }
            }
        }
    }

    fun quickDemoSignIn() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorCode = null) }
            val result = authRepository.quickDemoSignIn()
            _uiState.update { it.copy(isLoading = false) }
            if (result.isSuccess) {
                _navEvent.value = AuthNavigationEvent.NavigateToMain
            }
        }
    }

    fun consumeNavEvent() {
        _navEvent.value = null
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
