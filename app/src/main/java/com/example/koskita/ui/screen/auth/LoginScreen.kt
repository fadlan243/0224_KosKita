package com.example.koskita.ui.screen.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }

    // 8. Card Entrance Animation state
    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { showContent = true }

    // 10. Success Animation sebelum pindah halaman
    var showSuccessOverlay by remember { mutableStateOf(false) }
    LaunchedEffect(state.loginSuccess, state.role) {
        if (state.loginSuccess && state.role.isNotBlank()) {
            showSuccessOverlay = true
            delay(650)
            onLoginSuccess(state.role)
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
    ) {
        // Header gradient biru ke navy
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1D4ED8),
                            KosKitaColors.DeepNavy
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // Logo Box
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { -24 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Apartment,
                                contentDescription = "Logo KosKita",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "KosKita",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Kelola kamar, penghuni, tagihan, dan keluhan dalam\nsatu aplikasi",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // 8. Card Entrance Animation (fade-in + slide-up)
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(tween(420, delayMillis = 80)) +
                        slideInVertically(tween(420, delayMillis = 80)) { 48 }
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = KosKitaColors.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        Text(
                            text = "Masuk ke Akun",
                            color = KosKitaColors.DeepNavy,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Gunakan email dan password yang terdaftar sebagai Pemilik atau Penghuni.",
                            color = Color(0xFF64748B),
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Email",
                            color = KosKitaColors.DeepNavy,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = state.email,
                            onValueChange = viewModel::onEmailChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("nama@koskita.id", color = Color(0xFF94A3B8)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            enabled = !state.isLoading && !showSuccessOverlay,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Password",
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
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B)
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password",
                                        tint = Color(0xFF64748B)
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            enabled = !state.isLoading && !showSuccessOverlay,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors
                        )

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

                        Spacer(modifier = Modifier.height(20.dp))

                        // 1. Morphing Loading Button + 2. Text-to-Spinner + 9. Button Interaction + 10. Success
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            KosKitaMorphingButton(
                                text = "Masuk",
                                icon = Icons.AutoMirrored.Rounded.Login,
                                isLoading = state.isLoading,
                                isSuccess = showSuccessOverlay,
                                enabled = state.email.isNotBlank() &&
                                        state.password.isNotBlank() &&
                                        !state.isLoading &&
                                        !showSuccessOverlay,
                                onClick = { viewModel.login() }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 8. Card Entrance (delayed) untuk kartu ajakan daftar
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(tween(420, delayMillis = 160)) +
                        slideInVertically(tween(420, delayMillis = 160)) { 56 }
            ) {
                val registerCardInteraction = remember { MutableInteractionSource() }
                val isRegisterPressed by registerCardInteraction.collectIsPressedAsState()
                val cardScale by animateFloatAsState(
                    targetValue = if (isRegisterPressed) 0.97f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "registerCardScale"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                        }
                        .clickable(
                            interactionSource = registerCardInteraction,
                            indication = null,
                            enabled = !state.isLoading && !showSuccessOverlay
                        ) { onNavigateToRegister() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Penghuni baru KosKita?",
                                color = KosKitaColors.DeepNavy,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Buat akun untuk melihat tagihan & keluhan",
                                color = Color(0xFF475569),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFDBEAFE)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daftar",
                                    color = KosKitaColors.RoyalBlue,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = KosKitaColors.RoyalBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(tween(420, delayMillis = 240))
            ) {
                Text(
                    text = "Sesi dilindungi JWT Access Token & Refresh Token tersimpan\naman di penyimpanan lokal perangkat.",
                    color = Color(0xFF64748B),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * 1. Morphing Loading Button (320.dp -> 56.dp, radius 14.dp -> 50.dp)
 * 2. Text-to-Spinner Animation
 * 9. Button Interaction Animation (scale down saat ditekan)
 * 10. Success Animation (centang hijau saat sukses)
 */
@Composable
fun KosKitaMorphingButton(
    text: String,
    icon: ImageVector,
    isLoading: Boolean,
    isSuccess: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isCollapsed = isLoading || isSuccess
    val buttonWidth by animateDpAsState(
        targetValue = if (isCollapsed) 56.dp else 320.dp,
        animationSpec = tween(durationMillis = 320),
        label = "morphWidth"
    )
    val buttonRadius by animateDpAsState(
        targetValue = if (isCollapsed) 50.dp else 14.dp,
        animationSpec = tween(durationMillis = 320),
        label = "morphRadius"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "btnPressScale"
    )

    val containerColor = if (isSuccess) Color(0xFF10B981) else KosKitaColors.RoyalBlue

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(buttonRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
            disabledContainerColor = if (isCollapsed) containerColor else KosKitaColors.RoyalBlue.copy(alpha = 0.45f),
            disabledContentColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .width(buttonWidth)
            .height(52.dp)
            .graphicsLayer {
                scaleX = buttonScale
                scaleY = buttonScale
            }
    ) {
        AnimatedContent(
            targetState = when {
                isSuccess -> "success"
                isLoading -> "loading"
                else -> "idle"
            },
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(tween(180))) togetherWith
                        (fadeOut(tween(120)) + scaleOut(tween(120)))
            },
            label = "textToSpinner"
        ) { state ->
            when (state) {
                "success" -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Berhasil",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                "loading" -> {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
                else -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = text, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}