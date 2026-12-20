
package com.example.koskita.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) {
            onLoginSuccess(state.role)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KosKitaColors.IvoryWhite)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    KosKitaColors.DeepNavy,
                    RoundedCornerShape(
                        bottomStart = 32.dp,
                        bottomEnd = 32.dp
                    )
                )
                .padding(
                    horizontal = 28.dp,
                    vertical = 40.dp
                )
        ) {
            Text(
                text = "KOSKITA",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = KosKitaColors.RoyalGold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Selamat Datang Kembali!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = KosKitaColors.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Masuk untuk mengelola dan menikmati layanan KosKita.",
                style = MaterialTheme.typography.bodyMedium,
                color = KosKitaColors.White.copy(alpha = 0.8f)
            )
        }

        // FORM LOGIN
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Masuk Akun",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = KosKitaColors.DeepNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Silakan masukkan email dan password Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = KosKitaColors.DeepNavy.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = { Text("Email") },
                placeholder = { Text("Masukkan email") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KosKitaColors.RoyalBlue,
                    unfocusedBorderColor = KosKitaColors.DeepNavy.copy(alpha = 0.25f),
                    focusedLabelColor = KosKitaColors.RoyalBlue,
                    cursorColor = KosKitaColors.RoyalBlue
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Password") },
                placeholder = { Text("Masukkan password") },
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (passwordVisible) {
                                "Sembunyikan password"
                            } else {
                                "Tampilkan password"
                            },
                            tint = KosKitaColors.RoyalBlue
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KosKitaColors.RoyalBlue,
                    unfocusedBorderColor = KosKitaColors.DeepNavy.copy(alpha = 0.25f),
                    focusedLabelColor = KosKitaColors.RoyalBlue,
                    cursorColor = KosKitaColors.RoyalBlue
                )
            )

            if (state.error != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = state.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            MorphingLoadingButton(
                text = "Masuk",
                isLoading = state.isLoading,
                onClick = {
                    viewModel.login()
                },
                enabled = state.email.isNotBlank() &&
                        state.password.isNotBlank()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Belum punya akun?",
                    color = KosKitaColors.DeepNavy.copy(alpha = 0.7f)
                )

                TextButton(
                    onClick = onNavigateToRegister
                ) {
                    Text(
                        text = "Daftar",
                        color = KosKitaColors.RoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
