package com.example.lyra.ui.screens.editprofile

import androidx.lifecycle.ViewModel
import com.example.lyra.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    val profileRepository: ProfileRepository
) : ViewModel()