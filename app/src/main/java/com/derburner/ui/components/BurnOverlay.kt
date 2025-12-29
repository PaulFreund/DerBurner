package com.derburner.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.derburner.R
import com.derburner.data.MailMessageSummary
import com.derburner.ui.BurnAnimation
import com.derburner.ui.BurnUiState
import com.derburner.ui.asString
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private val BurnOrange = Color(0xFFFF6D00)

@Composable
fun BurnOverlay(
    burn: BurnUiState,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    onDone: () -> Unit,
) {
    when (burn) {
        BurnUiState.Idle -> Unit
        is BurnUiState.Confirm -> FullScreenDialog(
            onDismissRequest = onCancel,
            dismissOnBackPress = true,
        ) {
            BurnConfirmScreen(message = burn.message, onCancel = onCancel, onConfirm = onConfirm)
        }
        is BurnUiState.Burning -> FullScreenDialog(
            onDismissRequest = {},
            dismissOnBackPress = false,
        ) {
            BurningScreen(burn.message)
        }
        is BurnUiState.Ashes -> FullScreenDialog(
            onDismissRequest = {},
            dismissOnBackPress = false,
        ) {
            AshesScreen(message = burn.message, onDone = onDone)
        }
        is BurnUiState.Error -> FullScreenDialog(
            onDismissRequest = onDone,
            dismissOnBackPress = true,
        ) {
            ErrorScreen(message = burn.message, error = burn.errorMessage.asString(), onDone = onDone)
        }
    }
}

@Composable
private fun FullScreenDialog(
    onDismissRequest: () -> Unit,
    dismissOnBackPress: Boolean,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(dialogBackground())
                .systemBarsPadding(),
        ) {
            content()
        }
    }
}

@Composable
private fun dialogBackground(): Brush {
    val background = MaterialTheme.colorScheme.background
    val ember = Color(0xFF2A0E00)
    return Brush.verticalGradient(listOf(background, background, ember))
}

@Composable
private fun BurnConfirmScreen(
    message: MailMessageSummary,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    val subject = message.subject.ifBlank { stringResource(R.string.mail_no_subject) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = BurnOrange,
                    modifier = Modifier.size(28.dp),
                )
            }

            Text(
                text = stringResource(R.string.burn_confirm_title),
                style = MaterialTheme.typography.headlineMedium,
            )

            Text(
                text = subject,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = stringResource(R.string.burn_confirm_warning),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FilledTonalButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.button_cancel))
            }
            Button(
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BurnOrange,
                    contentColor = Color.Black,
                ),
            ) {
                Text(stringResource(R.string.button_burn))
            }
        }
    }
}

@Composable
private fun BurningScreen(
    message: MailMessageSummary,
) {
    val subject = message.subject.ifBlank { stringResource(R.string.mail_no_subject) }
    val burnProgress = remember(message.id) { Animatable(0f) }
    LaunchedEffect(message.id) {
        burnProgress.snapTo(0f)
        burnProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = BurnAnimation.DURATION_MS.toInt(), easing = LinearEasing),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "burning")
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "flicker",
    )
    val sparkTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "sparkTime",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.burn_burning_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }

        BurningVisual(
            progress = burnProgress.value,
            flicker = flicker,
            sparkTime = sparkTime,
            seed = message.id.hashCode(),
            modifier = Modifier.size(280.dp),
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.burn_burning_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (burnProgress.value >= 0.98f) {
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator(strokeWidth = 3.dp, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun BurningVisual(
    progress: Float,
    flicker: Float,
    sparkTime: Float,
    seed: Int,
    modifier: Modifier = Modifier,
) {
    val emberAlpha = (1f - progress * 0.9f).coerceIn(0f, 1f)
    val mailAlpha = (1f - progress * 1.15f).coerceIn(0f, 1f)
    val ashAlpha = ((progress - 0.55f) / 0.45f).coerceIn(0f, 1f)

    val sparks = remember(seed) {
        val random = Random(seed)
        List(24) {
            Spark(
                x = (random.nextFloat() * 0.8f) - 0.4f,
                phase = random.nextFloat(),
                size = (random.nextFloat() * 1.6f) + 0.6f,
            )
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h * 0.55f)

            // Subtle glow at the bottom.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BurnOrange.copy(alpha = 0.25f * emberAlpha), Color.Transparent),
                    center = Offset(w / 2f, h * 0.72f),
                    radius = w * 0.55f,
                ),
                radius = w * 0.55f,
                center = Offset(w / 2f, h * 0.72f),
            )

            // Sparks rising.
            sparks.forEach { spark ->
                val t = ((sparkTime + spark.phase) % 1f)
                val life = (1f - t).coerceIn(0f, 1f)
                val x = center.x + spark.x * w * 0.35f
                val y = (h * 0.72f) - t * h * 0.45f
                val alpha = life * emberAlpha * 0.75f
                if (alpha > 0.02f) {
                    drawCircle(
                        color = BurnOrange.copy(alpha = alpha),
                        radius = spark.size * 2.2f,
                        center = Offset(x, y),
                        style = Fill,
                    )
                }
            }
        }

        AshPile(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
                .size(170.dp)
                .alpha(ashAlpha),
        )

        val wobble = sin((flicker - 1f) * PI).toFloat()
        val density = LocalDensity.current
        val mailLiftPx = with(density) { (-28).dp.toPx() } * progress
        val mailRotation = (-12f * progress) + wobble * 6f
        val mailScale = 1f - progress * 0.25f
        Icon(
            imageVector = Icons.Outlined.Email,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(150.dp)
                .graphicsLayer {
                    alpha = mailAlpha
                    translationY = mailLiftPx
                    rotationZ = mailRotation
                    scaleX = mailScale
                    scaleY = mailScale
                },
        )

        val flameScale = 0.95f + 0.12f * wobble
        val flameLiftPx = with(density) { 10.dp.toPx() } * wobble
        Icon(
            imageVector = Icons.Default.LocalFireDepartment,
            contentDescription = null,
            tint = BurnOrange.copy(alpha = emberAlpha),
            modifier = Modifier
                .size(140.dp)
                .graphicsLayer {
                    alpha = emberAlpha
                    translationY = flameLiftPx
                    scaleX = flameScale
                    scaleY = flameScale
                },
        )
    }
}

@Composable
private fun AshesScreen(
    message: MailMessageSummary,
    onDone: () -> Unit,
) {
    val subject = message.subject.ifBlank { stringResource(R.string.mail_no_subject) }
    val infiniteTransition = rememberInfiniteTransition(label = "ashes")
    val smokeTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "smokeTime",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.burn_ashes_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }

        Box(modifier = Modifier.size(280.dp), contentAlignment = Alignment.Center) {
            Smoke(modifier = Modifier.fillMaxSize(), time = smokeTime)
            AshPile(modifier = Modifier.size(190.dp))
        }

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.button_done))
        }
    }
}

@Composable
private fun Smoke(
    modifier: Modifier = Modifier,
    time: Float,
) {
    val smoke = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val baseY = h * 0.35f

        for (i in 0 until 3) {
            val phase = (time + i * 0.33f) % 1f
            val x = w * (0.4f + 0.2f * sin((phase + i) * PI).toFloat())
            val y = baseY - phase * h * 0.22f
            val r = (w * 0.10f) * (0.7f + 0.6f * phase)
            val alpha = (1f - phase) * 0.9f
            drawCircle(color = smoke.copy(alpha = smoke.alpha * alpha), radius = r, center = Offset(x, y))
        }
    }
}

@Composable
private fun ErrorScreen(
    message: MailMessageSummary,
    error: String,
    onDone: () -> Unit,
) {
    val subject = message.subject.ifBlank { stringResource(R.string.mail_no_subject) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.burn_error_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.button_done))
        }
    }
}

private data class Spark(
    val x: Float,
    val phase: Float,
    val size: Float,
)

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
