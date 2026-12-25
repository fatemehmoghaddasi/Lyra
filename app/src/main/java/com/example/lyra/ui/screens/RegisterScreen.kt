package com.example.lyra.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lyra.ui.screens.auth.AuthViewModel


@Composable
fun RegisterScreen(
    onBackClick: () -> Unit,
    //onRegisterClick: (String, String, String) -> Unit,
    onSignInClick: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    val textColor = Color(0xFFF0EDF3)
    val secondaryTextColor = Color(0xFFC8C3CE)
    val lavender = Color(0xFFB99ACD)
    val fieldBackground = Color(0xFF19141F)
    val fieldBorder = Color(0xFF493A54)
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val authSuccess by viewModel.authSuccess.collectAsStateWithLifecycle()

    LaunchedEffect(authSuccess) {
        if (authSuccess) {
            viewModel.clearAuthState()
            onRegisterSuccess()
        }
    }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val passwordsMatch = password == confirmPassword
    val canRegister = fullName.isNotBlank() &&
            email.isNotBlank() &&
            password.isNotBlank() &&
            confirmPassword.isNotBlank() &&
            passwordsMatch &&
            !isLoading
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF09070D),
                        0.35f to Color(0xFF130D1B),
                        0.70f to Color(0xFF0C0912),
                        1.0f to Color(0xFF07060A)
                    )
                )
            )
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp)
            .padding(top = 18.dp, bottom = 30.dp)
    ) {
        // Back Button
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.10f),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Filled.ChevronLeft,
                contentDescription = "Back",
                tint = textColor,
                modifier = Modifier.size(25.dp)
            )
        }

        Spacer(modifier = Modifier.height(42.dp))

        Text(
            text = "Create Account",
            fontSize = 30.sp,
            fontWeight = FontWeight.Normal,
            color = textColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Create an account to enjoy your music.",
            fontSize = 14.sp,
            fontWeight = FontWeight.Light,
            color = secondaryTextColor
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Full Name
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp),
            singleLine = true,
            placeholder = {
                Text(
                    "Enter your full name",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Light
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    tint = secondaryTextColor
                )
            },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedContainerColor = fieldBackground,
                unfocusedContainerColor = fieldBackground,
                focusedBorderColor = lavender,
                unfocusedBorderColor = fieldBorder,
                focusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                unfocusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                cursorColor = lavender
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp),
            singleLine = true,
            placeholder = {
                Text(
                    "Enter your email",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Light
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Email,
                    contentDescription = null,
                    tint = secondaryTextColor
                )
            },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedContainerColor = fieldBackground,
                unfocusedContainerColor = fieldBackground,
                focusedBorderColor = lavender,
                unfocusedBorderColor = fieldBorder,
                focusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                unfocusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                cursorColor = lavender
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp),
            singleLine = true,
            placeholder = {
                Text(
                    "Create a password",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Light
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = secondaryTextColor
                )
            },
            trailingIcon = {
                IconButton(onClick = {
                    passwordVisible = !passwordVisible
                }) {
                    Icon(
                        imageVector = if (passwordVisible)
                            Icons.Outlined.VisibilityOff
                        else
                            Icons.Outlined.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = secondaryTextColor
                    )
                }
            },
            visualTransformation = if (passwordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedContainerColor = fieldBackground,
                unfocusedContainerColor = fieldBackground,
                focusedBorderColor = lavender,
                unfocusedBorderColor = fieldBorder,
                focusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                unfocusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                cursorColor = lavender
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Confirm Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp),
            singleLine = true,
            placeholder = {
                Text(
                    "Confirm your password",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Light
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = secondaryTextColor
                )
            },
            trailingIcon = {
                IconButton(onClick = {
                    confirmPasswordVisible = !confirmPasswordVisible
                }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible)
                            Icons.Outlined.VisibilityOff
                        else
                            Icons.Outlined.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = secondaryTextColor
                    )
                }
            },
            visualTransformation = if (confirmPasswordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            isError = confirmPassword.isNotEmpty() && !passwordsMatch,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedContainerColor = fieldBackground,
                unfocusedContainerColor = fieldBackground,
                focusedBorderColor = lavender,
                unfocusedBorderColor = fieldBorder,
                errorBorderColor = Color(0xFFE58B9B),
                focusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                unfocusedPlaceholderColor = secondaryTextColor.copy(alpha = 0.55f),
                cursorColor = lavender
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            )
        )

        if (confirmPassword.isNotEmpty() && !passwordsMatch) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Passwords do not match.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFFE58B9B)
            )
        }
        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFFFF8A8A)
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Create Account Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFFB99ACD),
                            Color(0xFF9661B4)
                        )
                    )
                )
                .clickable(enabled = canRegister) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    viewModel.register(fullName.trim(), email.trim(), password)
                },
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(21.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Create Account",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Sign In Link
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account? ",
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                color = secondaryTextColor
            )

            Text(
                text = "Sign In",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = lavender,
                modifier = Modifier.clickable {
                    onSignInClick()
                }
            )
        }
    }
}
