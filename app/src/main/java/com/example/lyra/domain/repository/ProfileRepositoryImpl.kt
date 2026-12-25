package com.example.lyra.domain.repository

import android.content.Context
import android.net.Uri
import com.example.data.model.ProfileModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL


@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    @param:ApplicationContext private val context: Context
) : ProfileRepository {

    companion object {
        private const val CLOUD_NAME = "qqcyo9ev"
        private const val UPLOAD_PRESET = "lyra_profile_upload"
        private const val MAX_IMAGE_SIZE = 5 * 1024 * 1024
    }

    private var cachedUserId: String? = null
    private val _profile = MutableStateFlow<ProfileModel?>(null)

    override val profile: StateFlow<ProfileModel?> = _profile.asStateFlow()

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

        cachedUserId = userId
        _profile.value = profile
    }
    override suspend fun getProfile(): ProfileModel? {
        val userId = firebaseAuth.currentUser?.uid
            ?: throw IllegalStateException("User is not logged in")

        if (cachedUserId != userId) {
            cachedUserId = userId
            _profile.value = null
        }

        _profile.value?.let {
            return it
        }

        val profile = firestore.collection("users")
            .document(userId)
            .get()
            .await()
            .toObject(ProfileModel::class.java)

        _profile.value = profile

        return profile
    }

    override fun clearProfile() {
        cachedUserId = null
        _profile.value = null
    }

    override suspend fun uploadProfileImage(
        imageUri: Uri
    ): String = withContext(Dispatchers.IO) {

        if (firebaseAuth.currentUser == null) {
            throw IllegalStateException("User is not logged in")
        }

        val mimeType = context.contentResolver.getType(imageUri)
            ?: throw IllegalArgumentException("Invalid image type")

        if (mimeType !in listOf(
                "image/jpeg",
                "image/png",
                "image/webp"
            )
        ) {
            throw IllegalArgumentException("Unsupported image format")
        }

        val imageBytes = context.contentResolver
            .openInputStream(imageUri)
            ?.use { it.readBytes() }
            ?: throw IllegalStateException("Cannot read image")

        if (imageBytes.size > MAX_IMAGE_SIZE) {
            throw IllegalArgumentException(
                "Image size must be less than 5 MB"
            )
        }

        val boundary = "LyraBoundary${System.currentTimeMillis()}"

        val url = URL(
            "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
        )

        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 30000

            connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=$boundary"
            )

            DataOutputStream(connection.outputStream).use { output ->

                fun writeField(
                    name: String,
                    value: String
                ) {
                    output.writeBytes("--$boundary\r\n")
                    output.writeBytes(
                        "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                    )
                    output.writeBytes("$value\r\n")
                }

                writeField(
                    "upload_preset",
                    UPLOAD_PRESET
                )

                output.writeBytes("--$boundary\r\n")
                output.writeBytes(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"profile_image\"\r\n"
                )
                output.writeBytes(
                    "Content-Type: $mimeType\r\n\r\n"
                )

                output.write(imageBytes)
                output.writeBytes("\r\n")
                output.writeBytes("--$boundary--\r\n")
                output.flush()
            }

            val responseCode = connection.responseCode

            val response = if (responseCode in 200..299) {
                connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }
            } else {
                connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    .orEmpty()
            }

            if (responseCode !in 200..299) {
                throw IllegalStateException(
                    "Cloudinary upload failed: $response"
                )
            }

            JSONObject(response).getString("secure_url")

        } finally {
            connection.disconnect()
        }
    }
}
