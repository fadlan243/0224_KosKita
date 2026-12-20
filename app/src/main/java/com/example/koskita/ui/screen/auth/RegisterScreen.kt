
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
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var testLoading by remember {
        mutableStateOf(false)
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(state.registerSuccess) {
        if (state.registerSuccess) {
            onRegisterSuccess()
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
                    vertical = 36.dp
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
                text = "Buat Akun Baru",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = KosKitaColors.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Bergabung dan nikmati kemudahan layanan KosKita.",
                style = MaterialTheme.typography.bodyMedium,
                color = KosKitaColors.White.copy(alpha = 0.8f)
            )
        }

        // FORM REGISTER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Registrasi Penghuni",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = KosKitaColors.DeepNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Lengkapi informasi berikut untuk membuat akun.",
                style = MaterialTheme.typography.bodyMedium,
                color = KosKitaColors.DeepNavy.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = state.nama,
                onValueChange = viewModel::onNamaChange,
                label = { Text("Nama Lengkap") },
                placeholder = { Text("Masukkan nama lengkap") },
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

            Spacer(modifier = Modifier.height(14.dp))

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

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Password") },
                placeholder = { Text("Minimal 8 karakter") },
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

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = state.konfirmasiPassword,
                onValueChange = viewModel::onKonfirmasiChange,
                label = { Text("Konfirmasi Password") },
                placeholder = { Text("Masukkan ulang password") },
                visualTransformation = if (confirmPasswordVisible) {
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
                            confirmPasswordVisible = !confirmPasswordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (confirmPasswordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (confirmPasswordVisible) {
                                "Sembunyikan konfirmasi password"
                            } else {
                                "Tampilkan konfirmasi password"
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
                text = "Daftar",
                isLoading = testLoading,
                onClick = {
                    viewModel.register()
                },
                enabled = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah punya akun?",
                    color = KosKitaColors.DeepNavy.copy(alpha = 0.7f)
                )

                TextButton(
                    onClick = onNavigateToLogin
                ) {
                    Text(
                        text = "Masuk",
                        color = KosKitaColors.RoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
