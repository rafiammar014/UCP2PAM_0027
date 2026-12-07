package com.example.ucp2_0027.ui.viewmodel

import android.content.Context
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2_0027.data.local.TokenManager
import com.example.ucp2_0027.data.remote.RetrofitClient
import com.example.ucp2_0027.data.repository.AuthRepository
import com.example.ucp2_0027.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthCheckState {
    Loading,
    Authenticated,
    Unauthenticated
}

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSuccess: Boolean = false
)

data class RegisterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val authCheckState: StateFlow<AuthCheckState> = authRepository.isLoggedIn
        .map { loggedIn ->
            if (loggedIn) AuthCheckState.Authenticated else AuthCheckState.Unauthenticated
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthCheckState.Loading
        )

    val usernameFlow: StateFlow<String?> = authRepository.usernameFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _loginUiState = MutableStateFlow(LoginUiState())
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    private val _registerUiState = MutableStateFlow(RegisterUiState())
    val registerUiState: StateFlow<RegisterUiState> = _registerUiState.asStateFlow()

    fun login(email: String, password: String) {
        val validationError = validateLoginForm(email, password)
        if (validationError != null) {
            _loginUiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = validationError,
                    successMessage = null,
                    isSuccess = false
                )
            }
            return
        }

        viewModelScope.launch {
            _loginUiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    isSuccess = false
                )
            }

            when (val result = authRepository.login(email, password)) {
                is Resource.Success -> {
                    _loginUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            successMessage = result.data.message.ifBlank { "Login berhasil" },
                            isSuccess = true
                        )
                    }
                }
                is Resource.Error -> {
                    _loginUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            successMessage = null,
                            isSuccess = false
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val validationError = validateRegisterForm(username, email, password)
        if (validationError != null) {
            _registerUiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = validationError,
                    successMessage = null,
                    isSuccess = false
                )
            }
            return
        }

        viewModelScope.launch {
            _registerUiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    isSuccess = false
                )
            }

            when (val result = authRepository.register(username, email, password)) {
                is Resource.Success -> {
                    _registerUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            successMessage = result.data.message.ifBlank {
                                "Registrasi berhasil! Silakan login."
                            },
                            isSuccess = true
                        )
                    }
                }
                is Resource.Error -> {
                    _registerUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            successMessage = null,
                            isSuccess = false
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun resetLoginState() {
        _loginUiState.value = LoginUiState()
    }

    fun resetRegisterState() {
        _registerUiState.value = RegisterUiState()
    }

    fun clearLoginError() {
        _loginUiState.update { it.copy(errorMessage = null) }
    }

    fun clearRegisterError() {
        _registerUiState.update { it.copy(errorMessage = null) }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            resetLoginState()
        }
    }

    private fun validateLoginForm(email: String, password: String): String? {
        val trimmedEmail = email.trim()
        return when {
            trimmedEmail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email salah"
            password.isEmpty() -> "Password wajib diisi"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
    }

    private fun validateRegisterForm(
        username: String,
        email: String,
        password: String
    ): String? {
        val trimmedUsername = username.trim()
        val trimmedEmail = email.trim()
        return when {
            trimmedUsername.isEmpty() -> "Username wajib diisi"
            trimmedUsername.length < 3 -> "Username minimal 3 karakter"
            trimmedUsername.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            trimmedEmail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email salah"
            password.isEmpty() -> "Password wajib diisi"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
    }

    class Factory(private val repository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }

        companion object {
            fun provide(context: Context): Factory {
                val appContext = context.applicationContext
                val apiService = RetrofitClient.getApiService(appContext)
                val tokenManager = TokenManager(appContext)
                val repository = AuthRepository(apiService, tokenManager)
                return Factory(repository)
            }
        }
    }
}
