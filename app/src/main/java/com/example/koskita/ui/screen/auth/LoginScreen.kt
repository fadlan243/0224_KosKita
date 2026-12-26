
package com.example.koskita.ui.screen.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.koskita.R

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(state.loginSuccess, state.role) {
        if (state.loginSuccess && state.role.isNotBlank()) {
            onLoginSuccess(state.role)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // BACKGROUND IMAGE KOSKITA
        Image(
            painter = painterResource(
                id = R.drawable.login_background
            ),
            contentDescription = "Background Login KosKita",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // LAPISAN TIPIS AGAR WARNA BACKGROUND LEBIH LEMBUT
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    KosKitaColors.DeepNavy.copy(alpha = 0.06f)
                )
        )

        // KONTEN HALAMAN LOGIN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {

            // ==========================================
            // HEADER KOSKITA
            // ==========================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = 24.dp,
                            vertical = 24.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    // LOGO KOSKITA
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Logo KosKita",
                            tint = KosKitaColors.RoyalGold,
                            modifier = Modifier.size(42.dp)
                        )

                        Text(
                            text = "KosKita",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    Text(
                        text = "Kelola Kos,",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Lebih Mudah Bersama KosKita",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = "Satu aplikasi untuk Pemilik dan Penghuni.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ==========================================
            // FORM LOGIN
            // ==========================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 22.dp,
                        vertical = 16.dp
                    )
            ) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = KosKitaColors.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 6.dp
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {

                        // JUDUL FORM
                        Text(
                            text = "Selamat Datang!",
                            color = KosKitaColors.DeepNavy,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "Masuk menggunakan akun KosKita Anda.",
                            color = KosKitaColors.DeepNavy.copy(
                                alpha = 0.65f
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(
                            modifier = Modifier.height(24.dp)
                        )

                        // ==================================
                        // EMAIL
                        // ==================================

                        OutlinedTextField(
                            value = state.email,
                            onValueChange = viewModel::onEmailChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Email")
                            },
                            placeholder = {
                                Text("Masukkan email")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email
                            ),
                            singleLine = true,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KosKitaColors.RoyalBlue,
                                unfocusedBorderColor = KosKitaColors.DeepNavy.copy(
                                    alpha = 0.25f
                                ),
                                focusedLabelColor = KosKitaColors.RoyalBlue,
                                cursorColor = KosKitaColors.RoyalBlue
                            )
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        // ==================================
                        // PASSWORD
                        // ==================================

                        OutlinedTextField(
                            value = state.password,
                            onValueChange = viewModel::onPasswordChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Password")
                            },
                            placeholder = {
                                Text("Masukkan password")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        passwordVisible = !passwordVisible
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Default.VisibilityOff
                                        } else {
                                            Icons.Default.Visibility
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
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            ),
                            singleLine = true,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KosKitaColors.RoyalBlue,
                                unfocusedBorderColor = KosKitaColors.DeepNavy.copy(
                                    alpha = 0.25f
                                ),
                                focusedLabelColor = KosKitaColors.RoyalBlue,
                                cursorColor = KosKitaColors.RoyalBlue
                            )
                        )

                        // ==================================
                        // PESAN ERROR
                        // ==================================

                        if (state.error != null) {

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = state.error.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(24.dp)
                        )

                        // ==================================
                        // TOMBOL LOGIN
                        // ==================================

                        MorphingLoadingButton(
                            text = "Login",
                            isLoading = state.isLoading,
                            onClick = {
                                viewModel.login()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = state.email.isNotBlank() &&
                                    state.password.isNotBlank() &&
                                    !state.isLoading
                        )

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        // ==================================
                        // TOMBOL REGISTRASI
                        // ==================================

                        OutlinedButton(
                            onClick = onNavigateToRegister,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = KosKitaColors.DeepNavy
                            ),
                            enabled = !state.isLoading
                        ) {
                            Text(
                                text = "Registrasi Penghuni",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(18.dp)
                        )

                        // INFORMASI ROLE
                        Text(
                            text = "Login untuk Pemilik maupun Penghuni. Sistem akan mengenali jenis akun secara otomatis.",
                            modifier = Modifier.fillMaxWidth(),
                            color = KosKitaColors.DeepNavy.copy(
                                alpha = 0.65f
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                // FOOTER
                Text(
                    text = "Tempat Tinggal Nyaman dengan KosKita",
                    modifier = Modifier.fillMaxWidth(),
                    color = KosKitaColors.DeepNavy.copy(
                        alpha = 0.8f
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )
            }
        }
    }
}
