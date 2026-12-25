package com.example.lyra.ui.screens.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lyra.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _authSuccess = MutableStateFlow(false)
    val authSuccess = _authSuccess.asStateFlow()

    fun register(
        fullName: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                authRepository.register(
                    fullName = fullName,
                    email = email,
                    password = password
                )

                _authSuccess.value = true

            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
                    ?: "Registration failed. Please try again."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun login(
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                authRepository.login(
                    email = email,
                    password = password
                )

                _authSuccess.value = true

            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
                    ?: "Login failed. Please try again."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                authRepository.sendPasswordResetEmail(email)
                _authSuccess.value = true

            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
                    ?: "Could not send password reset email."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }

    fun logout() {
        authRepository.logout()
        _authSuccess.value = false
    }

    fun clearAuthState() {
        _authSuccess.value = false
        _errorMessage.value = null
    }
}
