package com.example.ucp2_0027.data.repository

import com.example.ucp2_0027.data.local.TokenManager
import com.example.ucp2_0027.data.model.AuthResponse
import com.example.ucp2_0027.data.model.LoginRequest
import com.example.ucp2_0027.data.model.RegisterRequest
import com.example.ucp2_0027.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    val isLoggedIn: Flow<Boolean> = tokenManager.tokenFlow.map { token ->
        !token.isNullOrBlank()
    }

    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Resource<AuthResponse> {
        return try {
            val response = apiService.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()

            if (response.isSuccessful && body != null) {
                val token = body.token
                if (!token.isNullOrBlank()) {
                    val userId = body.user?.id.orEmpty()
                    val username = body.user?.username.orEmpty()
                    tokenManager.saveAuthSession(
                        token = token,
                        userId = userId,
                        username = username
                    )
                    Resource.Success(body)
                } else {
                    Resource.Error(
                        message = "Token autentikasi tidak ditemukan pada respons server.",
                        code = response.code()
                    )
                }
            } else {
                Resource.Error(
                    message = parseErrorMessage(response.errorBody()),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(message = mapNetworkException(e))
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Resource<AuthResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Resource.Success(body)
            } else {
                Resource.Error(
                    message = parseErrorMessage(response.errorBody()),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            Resource.Error(message = mapNetworkException(e))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
