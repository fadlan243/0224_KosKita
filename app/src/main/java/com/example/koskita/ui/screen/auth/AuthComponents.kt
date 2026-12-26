package com.example.koskita.ui.screen.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object KosKitaColors {
    val DeepNavy = Color(0xFF0D2C54)
    val RoyalBlue = Color(0xFF2563EB)
    val RoyalGold = Color(0xFFF59E0B)
    val Green = Color(0xFF10B981)
    val Background = Color(0xFFF4F7FC)
    val IvoryWhite = Color(0xFFF4F7FC)
    val White = Color(0xFFFFFFFF)
}

@Composable
fun MorphingLoadingButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        MorphingButtonContent(
            text = text,
            isLoading = isLoading,
            onClick = onClick,
            enabled = enabled
        )
    }
}

@Composable
private fun MorphingButtonContent(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    enabled: Boolean
) {
    val buttonWidth: Dp by animateDpAsState(
        targetValue = if (isLoading) 56.dp else 320.dp,
        animationSpec = tween(
            durationMillis = 650,
            easing = FastOutSlowInEasing
        ),
        label = "buttonWidth"
    )

    val cornerRadius by animateDpAsState(
        targetValue = if (isLoading) 50.dp else 14.dp,
        animationSpec = tween(
            durationMillis = 650,
            easing = FastOutSlowInEasing
        ),
        label = "buttonCorner"
    )

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = Modifier
            .width(buttonWidth)
            .height(54.dp),
        shape = RoundedCornerShape(cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = KosKitaColors.RoyalBlue,
            contentColor = Color.White,
            disabledContainerColor = KosKitaColors.RoyalBlue,
            disabledContentColor = Color.White
        )
    ) {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                fadeIn(
                    animationSpec = tween(350)
                ) togetherWith fadeOut(
                    animationSpec = tween(250)
                )
            },
            label = "buttonContent"
        ) { loading ->
            if (loading) {
                val rotation = remember {
                    Animatable(0f)
                }

                LaunchedEffect(loading) {
                    rotation.snapTo(0f)

                    rotation.animateTo(
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                durationMillis = 600,
                                easing = LinearEasing
                            ),
                            repeatMode = RepeatMode.Restart
                        )
                    )
                }

                CircularProgressIndicator(
                    modifier = Modifier
                        .width(24.dp)
                        .height(24.dp)
                        .graphicsLayer {
                            rotationZ = rotation.value
                        },
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}