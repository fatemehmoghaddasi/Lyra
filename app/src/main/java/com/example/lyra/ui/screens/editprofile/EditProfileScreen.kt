package com.example.lyra.ui.screens.editprofile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.ProfileModel
import com.example.lyra.domain.toProfileImageUrl
import com.example.lyra.ui.theme.LyraAccountColors
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val profileRepository = viewModel.profileRepository

    var fullName by remember { mutableStateOf(currentUser?.displayName.orEmpty()) }
    var username by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val profile by profileRepository.profile.collectAsStateWithLifecycle()

    var savedPhotoUrl by remember {
        mutableStateOf(
            profile?.photoUrl
                ?: currentUser?.photoUrl?.toString().orEmpty()
        )
    }
    var expandedGender by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    var isSaving by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    val profileColor = remember(currentUser?.uid) {
        LyraAccountColors.getProfileBackground(currentUser?.uid)
    }
    // Load saved profile
    LaunchedEffect(Unit) {
        try {
            val loadedProfile = profileRepository.getProfile()

            if (loadedProfile != null) {
                fullName = loadedProfile.fullName
                username = loadedProfile.username
                gender = loadedProfile.gender
                birthDate = loadedProfile.birthDate
                savedPhotoUrl = loadedProfile.photoUrl
            }

        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Couldn't load profile information",
                Toast.LENGTH_SHORT
            ).show()
        } finally {
            isLoading = false
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
    }

    if (showDatePicker) {
        BirthdayWheelPickerScreen(
            initialDate = birthDate,
            accentColor = profileColor,
            onBackClick = {
                showDatePicker = false
            },
            onSaveClick = { selectedDate ->
                birthDate = selectedDate
                showDatePicker = false
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to profileColor,
                        0.20f to profileColor.copy(alpha = 0.65f),
                        0.43f to Color.Black,
                        1f to Color.Black
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // Header

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(vertical = 4.dp)
                    .offset(y = (-5).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.12f),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Edit Profile",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Light
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Profile Image

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(profileColor)
                        .border(
                            width = 1.5.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = fullName.firstOrNull()?.uppercase() ?: "U",
                        color = Color.White,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Light
                    )

                    if (selectedImageUri != null || savedPhotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = selectedImageUri ?: savedPhotoUrl.toProfileImageUrl(),
                            contentDescription = "Profile Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Change Photo",
                    color = profileColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.clickable {
                        imagePicker.launch("image/*")
                    }
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Personal Information

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
            ) {
                Text(
                    text = "PERSONAL INFORMATION",
                    color = LyraAccountColors.Secondary,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(22.dp))

                ProfileFieldLabel("Full Name")

                ProfileTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = "Your full name",
                    accentColor = profileColor
                )

                Spacer(modifier = Modifier.height(22.dp))

                ProfileFieldLabel("Username")

                ProfileTextField(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = "@username",
                    accentColor = profileColor
                )

                Spacer(modifier = Modifier.height(22.dp))

                ProfileFieldLabel("Gender")

                ExposedDropdownMenuBox(
                    expanded = expandedGender,
                    onExpandedChange = {
                        expandedGender = !expandedGender
                    }
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Select gender",
                                color = LyraAccountColors.Secondary
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = expandedGender
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(14.dp),
                        colors = profileTextFieldColors(profileColor)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedGender,
                        onDismissRequest = {
                            expandedGender = false
                        },
                        modifier = Modifier.background(Color(0xFF292929))
                    ) {
                        listOf(
                            "Female",
                            "Male",
                            "Other",
                            "Prefer not to say"
                        ).forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        color = LyraAccountColors.Text,
                                        fontWeight = FontWeight.Light
                                    )
                                },
                                onClick = {
                                    gender = option
                                    expandedGender = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                ProfileFieldLabel("Date of Birth")

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showDatePicker = true
                        }
                ) {
                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Your date of birth",
                                color = LyraAccountColors.Secondary
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Select date",
                                tint = profileColor,
                                modifier = Modifier.size(21.dp)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = profileTextFieldColors(profileColor)
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))

                Button(
                    onClick = {
                        if (fullName.isBlank()) {
                            Toast.makeText(
                                context,
                                "Please enter your full name",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        scope.launch {
                            isSaving = true

                            try {
                                // Upload new image to Cloudinary if selected
                                val uploadedPhotoUrl = selectedImageUri?.let { uri ->
                                    profileRepository.uploadProfileImage(uri)
                                }

                                // Keep old photo if no new image was selected
                                val finalPhotoUrl = uploadedPhotoUrl ?: savedPhotoUrl

                                // Save profile information in Firestore
                                profileRepository.saveProfile(
                                    ProfileModel(
                                        fullName = fullName.trim(),
                                        username = username.trim(),
                                        email = currentUser?.email.orEmpty(),
                                        gender = gender,
                                        birthDate = birthDate,
                                        photoUrl = finalPhotoUrl
                                    )
                                )

                                savedPhotoUrl = finalPhotoUrl
                                selectedImageUri = null

                                Toast.makeText(
                                    context,
                                    "Profile updated successfully",
                                    Toast.LENGTH_SHORT
                                ).show()

                                onSaveClick()

                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Failed to save profile: ${e.localizedMessage}",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving && !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = profileColor
                    )
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Save Changes",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// Field Label

@Composable
private fun ProfileFieldLabel(text: String) {
    Text(
        text = text,
        color = LyraAccountColors.Text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Light,
        modifier = Modifier.padding(bottom = 9.dp)
    )
}

// Text Field

@Composable
private fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    accentColor: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = LyraAccountColors.Secondary
            )
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = profileTextFieldColors(accentColor)
    )
}

// Shared Field Colors

@Composable
private fun profileTextFieldColors(
    accentColor: Color
) =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentColor.copy(alpha = 0.8f),
        unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
        disabledBorderColor = Color.White.copy(alpha = 0.10f),
        focusedTextColor = LyraAccountColors.Text,
        unfocusedTextColor = LyraAccountColors.Text,
        disabledTextColor = LyraAccountColors.Text,
        cursorColor = accentColor,
        focusedContainerColor = Color(0xFF292929).copy(alpha = 0.55f),
        unfocusedContainerColor = Color(0xFF292929).copy(alpha = 0.55f),
        disabledContainerColor = Color(0xFF292929).copy(alpha = 0.55f),
        disabledPlaceholderColor = LyraAccountColors.Secondary
    )

@Composable
private fun BirthdayWheelPickerScreen(
    initialDate: String,
    accentColor: Color,
    onBackClick: () -> Unit,
    onSaveClick: (String) -> Unit
) {
    val months = listOf(
        "January", "February", "March", "April",
        "May", "June", "July", "August",
        "September", "October", "November", "December"
    )

    val currentYear = LocalDate.now().year
    val years = (1900..currentYear).toList()

    val formatter = DateTimeFormatter
        .ofPattern("dd/MM/yyyy", Locale.ENGLISH)

    val parsedDate = remember(initialDate) {
        runCatching {
            LocalDate.parse(initialDate, formatter)
        }.getOrNull()
    }

    var selectedDate by remember {
        mutableStateOf(
            parsedDate ?: LocalDate.of(2000, 1, 1)
        )
    }

    val days = (1..selectedDate.lengthOfMonth()).toList()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF171717))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(start = 12.dp, top = 8.dp)
                    .size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Update your birthday",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(42.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(accentColor.copy(alpha = 0.25f))
                        .border(
                            1.dp,
                            accentColor.copy(alpha = 0.35f),
                            RoundedCornerShape(24.dp)
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 34.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WheelColumn(
                        items = days.map { it.toString() },
                        selectedIndex = selectedDate.dayOfMonth - 1,
                        modifier = Modifier.weight(0.8f),
                        onSelectedIndexChange = { index ->
                            selectedDate = selectedDate.withDayOfMonth(index + 1)
                        }
                    )

                    WheelColumn(
                        items = months,
                        selectedIndex = selectedDate.monthValue - 1,
                        modifier = Modifier.weight(1.5f),
                        onSelectedIndexChange = { index ->
                            selectedDate = selectedDate.withMonth(index + 1)
                        }
                    )

                    WheelColumn(
                        items = years.map { it.toString() },
                        selectedIndex = selectedDate.year - 1900,
                        modifier = Modifier.weight(1f),
                        onSelectedIndexChange = { index ->
                            selectedDate = selectedDate.withYear(years[index])
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(52.dp))

            Button(
                onClick = {
                    onSaveClick(selectedDate.format(formatter))
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(250.dp)
                    .height(58.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                )
            ) {
                Text(
                    text = "Save",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelectedIndexChange: (Int) -> Unit
) {
    val density = LocalDensity.current
    val itemHeight = 48.dp

    var dragAmount by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .height(240.dp)
            .pointerInput(items.size, density) {
                val threshold = with(density) {
                    itemHeight.toPx()
                }

                detectVerticalDragGestures(
                    onDragEnd = {
                        dragAmount = 0f
                    },
                    onDragCancel = {
                        dragAmount = 0f
                    }
                ) { change, amount ->

                    change.consume()
                    dragAmount += amount

                    while (dragAmount <= -threshold) {
                        onSelectedIndexChange(
                            (selectedIndex + 1).coerceAtMost(items.lastIndex)
                        )
                        dragAmount += threshold
                    }

                    while (dragAmount >= threshold) {
                        onSelectedIndexChange(
                            (selectedIndex - 1).coerceAtLeast(0)
                        )
                        dragAmount -= threshold
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            for (offset in -2..2) {
                val index = selectedIndex + offset

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable(
                            enabled = index in items.indices
                        ) {
                            onSelectedIndexChange(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (index in items.indices) {
                        Text(
                            text = items[index],
                            color = Color.White.copy(
                                alpha = when (abs(offset)) {
                                    0 -> 1f
                                    1 -> 0.45f
                                    else -> 0.18f
                                }
                            ),
                            fontSize = if (offset == 0) 20.sp else 17.sp,
                            fontWeight = if (offset == 0) {
                                FontWeight.Medium
                            } else {
                                FontWeight.Light
                            },
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

