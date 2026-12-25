package com.example.lyra.domain.repository

interface AuthRepository {
    suspend fun register(
        fullName: String,
        email: String,
        password: String
    )

    suspend fun login(
        email: String,
        password: String
    )

    suspend fun sendPasswordResetEmail(
        email: String
    )

    fun isUserLoggedIn(): Boolean

    fun logout()
}
