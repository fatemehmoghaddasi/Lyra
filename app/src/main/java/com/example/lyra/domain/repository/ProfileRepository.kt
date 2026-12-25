package com.example.lyra.domain.repository

import android.net.Uri
import com.example.data.model.ProfileModel

interface ProfileRepository {
    suspend fun saveProfile(
        profile: ProfileModel
    )

    suspend fun getProfile(): ProfileModel?

    suspend fun uploadProfileImage(
        imageUri: Uri
    ): String
}