package com.example.lyra.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ProfileModel
import com.example.lyra.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class HomeProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    val profile: StateFlow<ProfileModel?> =
        profileRepository.profile

    fun loadProfile() {
        viewModelScope.launch {
            try {
                profileRepository.getProfile()
            } catch (e: Exception) {
                // Keep the current profile state.
            }
        }
    }
}

