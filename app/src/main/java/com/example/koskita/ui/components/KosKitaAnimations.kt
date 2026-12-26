
package com.example.koskita.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private val DeepNavy = Color(0xFF0D2C54)
private val RoyalBlue = Color(0xFF2563EB)
private val RoyalGold = Color(0xFFF59E0B)
private val SuccessGreen = Color(0xFF10B981)
private val BackgroundLight = Color(0xFFF4F7FC)

/**
 * Skeleton shimmer untuk placeholder data.
 */
@Composable
fun KosKitaSkeleton(
    modifier: Modifier = Modifier,
    height: Int = 18,
    radius: Int = 10
) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )

    Box(
        modifier = modifier
            .height(height.dp)
            .clip(RoundedCornerShape(radius.dp))
            .background(Color(0xFFDCE5F0))
            .alpha(alpha)
    )
}

/**
 * Skeleton card untuk halaman daftar.
 */
@Composable
fun KosKitaSkeletonCard(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KosKitaSkeleton(
                modifier = Modifier.size(52.dp),
                height = 52,
                radius = 14
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KosKitaSkeleton(
                    modifier = Modifier.fillMaxWidth(0.65f),
                    height = 16
                )
                KosKitaSkeleton(
                    modifier = Modifier.fillMaxWidth(0.4f),
                    height = 12
                )
            }
        }

        KosKitaSkeleton(
            modifier = Modifier.fillMaxWidth(),
            height = 12
        )

        KosKitaSkeleton(
            modifier = Modifier.fillMaxWidth(0.55f),
            height = 12
        )
    }
}

/**
 * Kumpulan skeleton card.
 */
@Composable
fun KosKitaSkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 5
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(count) {
            KosKitaSkeletonCard()
        }
    }
}

/**
 * Entrance animation untuk card.
 */
@Composable
fun KosKitaCardEntrance(
    visible: Boolean = true,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(350)) +
                slideInVertically(
                    animationSpec = tween(350),
                    initialOffsetY = { it / 5 }
                ),
        exit = fadeOut(tween(200))
    ) {
        content()
    }
}

/**
 * Loading indicator KosKita.
 */
@Composable
fun KosKitaLoadingIndicator(
    modifier: Modifier = Modifier,
    message: String = "Memuat data..."
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(34.dp),
            color = RoyalBlue,
            strokeWidth = 3.dp
        )

        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/**
 * Success feedback setelah tindakan berhasil.
 * Panggil hanya setelah respons operasi menyatakan berhasil.
 */
@Composable
fun KosKitaSuccessFeedback(
    message: String,
    visible: Boolean,
    onFinished: () -> Unit = {}
) {
    LaunchedEffect(visible) {
        if (visible) {
            delay(1800)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)) +
                slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = tween(300)
                ),
        exit = fadeOut(tween(250)) +
                slideOutVertically(
                    targetOffsetY = { -it / 3 },
                    animationSpec = tween(250)
                )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFE8F8F0))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Berhasil",
                    tint = Color.White
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = message,
                color = Color(0xFF087443),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Swipe action row.
 * Konten card digeser ke kiri untuk membuka Detail, Edit, Hapus.
 */
@Composable
fun KosKitaSwipeActions(
    onDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            content()
        }

        if (expanded) {
            SwipeActionButton(
                color = RoyalBlue,
                icon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Detail",
                        tint = Color.White
                    )
                },
                label = "Detail",
                onClick = {
                    expanded = false
                    onDetail()
                }
            )

            SwipeActionButton(
                color = RoyalGold,
                icon = {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = Color.White
                    )
                },
                label = "Edit",
                onClick = {
                    expanded = false
                    onEdit()
                }
            )

            SwipeActionButton(
                color = Color(0xFFDC2626),
                icon = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = Color.White
                    )
                },
                label = "Hapus",
                onClick = {
                    expanded = false
                    onDelete()
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clickable { expanded = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "•••",
                    color = DeepNavy
                )
            }
        }
    }
}

@Composable
private fun SwipeActionButton(
    color: Color,
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(62.dp)
            .height(76.dp)
            .background(color)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

/**
 * Expand/collapse dengan transisi.
 */
@Composable
fun KosKitaExpandable(
    expanded: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(tween(200)) +
                slideInVertically(tween(250)),
        exit = fadeOut(tween(150)) +
                slideOutVertically(tween(150))
    ) {
        content()
    }
}

/**
 * Empty state dengan entrance animation.
 */
@Composable
fun KosKitaEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(450)) +
                slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(450)
                )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(BackgroundLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "—",
                    color = DeepNavy,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Text(
                text = title,
                color = DeepNavy,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
