package com.example.lyra.domain.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ) {
        val result = firebaseAuth
            .createUserWithEmailAndPassword(email, password)
            .await()

        val profileUpdates = userProfileChangeRequest {
            displayName = fullName
        }

        result.user?.updateProfile(profileUpdates)?.await()
    }

    override suspend fun login(
        email: String,
        password: String
    ) {
        firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .await()
    }

    override suspend fun sendPasswordResetEmail(email: String) {
        firebaseAuth
            .sendPasswordResetEmail(email)
            .await()
    }

    override fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    override fun logout() {
        firebaseAuth.signOut()
    }
}
