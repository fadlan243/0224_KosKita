package com.example.koskita.ui.screen.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

@Composable
fun RegisterScreen(
    role: String = "Penghuni",
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    // 8. Card Entrance Animation state
    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { showContent = true }

    // 10. Success Animation sebelum pindah ke Login
    var showSuccess by remember { mutableStateOf(false) }
    LaunchedEffect(state.registerSuccess) {
        if (state.registerSuccess) {
            showSuccess = true
            delay(650)
            onRegisterSuccess()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color(0xFFF8FAFC),
        unfocusedContainerColor = Color(0xFFF8FAFC),
        focusedBorderColor = KosKitaColors.RoyalBlue,
        unfocusedBorderColor = Color(0xFFE2E8F0),
        focusedLabelColor = KosKitaColors.DeepNavy,
        cursorColor = KosKitaColors.RoyalBlue
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Header Navy
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KosKitaColors.DeepNavy)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(enabled = !state.isLoading && !showSuccess) { onNavigateToLogin() },
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = "Registrasi $role",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Buat akun KosKita Anda",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 8. Card Entrance Animation (fade-in + slide-up)
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(tween(420, delayMillis = 60)) +
                        slideInVertically(tween(420, delayMillis = 60)) { 48 }
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = KosKitaColors.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        // Nama Lengkap *
                        Text(
                            text = "Nama Lengkap *",
                            color = KosKitaColors.DeepNavy,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.nama,
                            onValueChange = viewModel::onNamaChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Contoh: Raka Pratama", color = Color(0xFF94A3B8)) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = Color(0xFF64748B)) },
                            singleLine = true,
                            enabled = !state.isLoading && !showSuccess,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Email *
                        Text(
                            text = "Email *",
                            color = KosKitaColors.DeepNavy,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.email,
                            onValueChange = viewModel::onEmailChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("raka@email.com", color = Color(0xFF94A3B8)) },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = Color(0xFF64748B)) },
                            singleLine = true,
                            enabled = !state.isLoading && !showSuccess,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Gunakan email aktif yang belum pernah terdaftar.",
                            color = Color(0xFF64748B),
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Password *
                        Text(
                            text = "Password *",
                            color = KosKitaColors.DeepNavy,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.password,
                            onValueChange = viewModel::onPasswordChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Minimal 8 karakter", color = Color(0xFF94A3B8)) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF64748B)) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Tampilkan password",
                                        tint = Color(0xFF64748B)
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            enabled = !state.isLoading && !showSuccess,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Minimal 8 karakter kombinasi huruf dan angka.",
                            color = Color(0xFF64748B),
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Konfirmasi Password *
                        Text(
                            text = "Konfirmasi Password *",
                            color = KosKitaColors.DeepNavy,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.konfirmasiPassword,
                            onValueChange = viewModel::onKonfirmasiChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Ulangi password Anda", color = Color(0xFF94A3B8)) },
                            leadingIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color(0xFF64748B)) },
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Tampilkan konfirmasi password",
                                        tint = Color(0xFF64748B)
                                    )
                                }
                            },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            enabled = !state.isLoading && !showSuccess,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Kotak info role otomatis Penghuni
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFDBEAFE).copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = KosKitaColors.DeepNavy,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Pendaftaran otomatis membuat akun ber-role $role. Akun Pemilik dikelola melalui seed sistem.",
                                    color = KosKitaColors.DeepNavy,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = state.error != null,
                            enter = fadeIn() + slideInVertically { -12 },
                            exit = fadeOut()
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFEF2F2)
                            ) {
                                Text(
                                    text = state.error.orEmpty(),
                                    color = Color(0xFFB91C1C),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 1. Morphing Loading Button + 2. Text-to-Spinner + 9. Button Interaction + 10. Success
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            KosKitaMorphingButton(
                                text = "Daftar",
                                icon = Icons.Rounded.PersonAdd,
                                isLoading = state.isLoading,
                                isSuccess = showSuccess,
                                enabled = !state.isLoading && !showSuccess,
                                onClick = { viewModel.register() }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(tween(420, delayMillis = 160))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Sudah memiliki akun? ",
                        color = Color(0xFF475569),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Masuk di sini",
                        color = KosKitaColors.RoyalBlue,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.clickable(enabled = !state.isLoading && !showSuccess) { onNavigateToLogin() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}