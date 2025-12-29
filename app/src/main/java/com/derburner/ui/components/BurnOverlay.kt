package com.derburner.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import com.derburner.ui.BurnUiState

@Composable
fun BurnOverlay(
    burn: BurnUiState,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    onDone: () -> Unit,
) {
    when (burn) {
        BurnUiState.Idle -> Unit
        is BurnUiState.Confirm -> {
            AlertDialog(
                onDismissRequest = onCancel,
                title = { Text("Burn this email?") },
                text = { Text(burn.message.subject) },
                confirmButton = { Button(onClick = onConfirm) { Text("Burn") } },
                dismissButton = { Button(onClick = onCancel) { Text("Cancel") } },
            )
        }
        is BurnUiState.Burning -> FullScreenOverlay {
            BurnContent(title = "Burning…", showDone = false, onDone = onDone)
        }
        is BurnUiState.Ashes -> FullScreenOverlay {
            BurnContent(title = "Ashes", showDone = true, onDone = onDone)
        }
        is BurnUiState.Error -> FullScreenOverlay {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Couldn’t burn email", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                Text(burn.errorMessage, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(24.dp))
                Button(onClick = onDone) { Text("Done") }
            }
        }
    }
}

@Composable
private fun FullScreenOverlay(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.padding(24.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun BurnContent(
    title: String,
    showDone: Boolean,
    onDone: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "burn")
    val flameScale by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(600), repeatMode = RepeatMode.Reverse),
        label = "flameScale",
    )
    val mailAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(900), repeatMode = RepeatMode.Reverse),
        label = "mailAlpha",
    )

    Column(
        modifier = Modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(18.dp))
        AnimatedContent(targetState = showDone, label = "burnState") { done ->
            if (!done) {
                Box(contentAlignment = Alignment.Center) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(92.dp)
                            .alpha(mailAlpha),
                    )
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFF6D00),
                        modifier = Modifier
                            .size(72.dp)
                            .scale(flameScale),
                    )
                }
            } else {
                AshPile(modifier = Modifier.size(120.dp))
            }
        }
        if (showDone) {
            Spacer(Modifier.height(18.dp))
            Button(onClick = onDone) { Text("Done") }
        } else {
            Spacer(Modifier.height(8.dp))
            Text("Deleting on server…", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AshPile(modifier: Modifier = Modifier) {
    val ash = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f + 18f)
        drawCircle(color = ash, radius = size.minDimension * 0.18f, center = center, style = Fill)
        drawCircle(color = ash, radius = size.minDimension * 0.14f, center = center + Offset(-42f, -8f), style = Fill)
        drawCircle(color = ash, radius = size.minDimension * 0.12f, center = center + Offset(38f, -12f), style = Fill)
        drawCircle(color = ash, radius = size.minDimension * 0.10f, center = center + Offset(0f, 30f), style = Fill)
    }
}

