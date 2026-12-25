package com.example.lyra.domain.repository

import android.net.Uri
import com.example.data.model.ProfileModel
import kotlinx.coroutines.flow.StateFlow

interface ProfileRepository {

    val profile: StateFlow<ProfileModel?>

    suspend fun saveProfile(profile: ProfileModel)

    suspend fun getProfile(): ProfileModel?

    suspend fun uploadProfileImage(imageUri: Uri): String

    fun clearProfile()
}