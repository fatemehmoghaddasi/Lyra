package com.example.lyra.domain.repository

import android.net.Uri
import com.example.data.model.ProfileModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.tasks.await


@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage
) : ProfileRepository {

    override suspend fun saveProfile(
        profile: ProfileModel
    ) {
        val userId = firebaseAuth.currentUser?.uid
            ?: throw IllegalStateException("User is not logged in")

        firestore.collection("users")
            .document(userId)
            .set(profile)
            .await()

        firebaseAuth.currentUser
            ?.updateProfile(
                userProfileChangeRequest {
                    displayName = profile.fullName
                }
            )
            ?.await()
    }

    override suspend fun getProfile(): ProfileModel? {
        val userId = firebaseAuth.currentUser?.uid
            ?: throw IllegalStateException("User is not logged in")

        return firestore.collection("users")
            .document(userId)
            .get()
            .await()
            .toObject(ProfileModel::class.java)
    }

    override suspend fun uploadProfileImage(
        imageUri: Uri
    ): String {
        val userId = firebaseAuth.currentUser?.uid
            ?: throw IllegalStateException("User is not logged in")

        val imageRef = firebaseStorage.reference
            .child("profile_images/$userId/profile.jpg")

        imageRef.putFile(imageUri).await()

        return imageRef.downloadUrl.await().toString()
    }
}
