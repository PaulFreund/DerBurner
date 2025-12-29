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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.rotate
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
    val flameTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "flameTime",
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
            flameTime = flameTime,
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
    flameTime: Float,
    seed: Int,
    modifier: Modifier = Modifier,
) {
    val endFade = if (progress < 0.8f) 1f else ((1f - progress) / 0.2f).coerceIn(0f, 1f)
    val rampIn = (progress / 0.12f).coerceIn(0f, 1f)
    val emberAlpha = (0.55f + 0.45f * rampIn) * endFade
    val mailAlpha = (1f - progress * 1.10f).coerceIn(0f, 1f)
    val ashAlpha = ((progress - 0.78f) / 0.22f).coerceIn(0f, 1f)

    val sparks = remember(seed) {
        val random = Random(seed)
        List(44) {
            Spark(
                x = (random.nextFloat() * 1.05f) - 0.525f,
                phase = random.nextFloat(),
                size = (random.nextFloat() * 2.4f) + 0.8f,
            )
        }
    }
    val flames = remember(seed) {
        val random = Random(seed * 31 + 7)
        val back = List(9) {
            Flame(
                x = (random.nextFloat() * 1.25f) - 0.625f,
                phase = random.nextFloat(),
                width = (random.nextFloat() * 0.55f) + 0.85f,
                height = (random.nextFloat() * 0.45f) + 0.95f,
                speed = (random.nextFloat() * 0.9f) + 0.9f,
                isFront = false,
            )
        }
        val front = List(7) {
            Flame(
                x = (random.nextFloat() * 1.1f) - 0.55f,
                phase = random.nextFloat(),
                width = (random.nextFloat() * 0.50f) + 0.70f,
                height = (random.nextFloat() * 0.40f) + 0.70f,
                speed = (random.nextFloat() * 1.1f) + 1.0f,
                isFront = true,
            )
        }
        back + front
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h * 0.55f)
            val baseY = h * 0.86f
            val min = size.minDimension

            val wind = sin((flameTime + 0.1f) * 2f * PI).toFloat()

            // Subtle glow at the bottom.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BurnOrange.copy(alpha = 0.40f * emberAlpha),
                        Color(0xFFFF3D00).copy(alpha = 0.18f * emberAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(w / 2f, baseY),
                    radius = w * 0.72f,
                ),
                radius = w * 0.72f,
                center = Offset(w / 2f, baseY),
            )

            drawFlames(
                flames = flames,
                drawFront = false,
                baseY = baseY,
                wind = wind,
                time = flameTime,
                intensity = emberAlpha,
                minSize = min,
            )

            // Sparks rising.
            sparks.forEach { spark ->
                val t = ((sparkTime + spark.phase) % 1f)
                val life = (1f - t).coerceIn(0f, 1f)
                val x = center.x + spark.x * w * 0.42f
                val y = baseY - t * h * 0.55f
                val alpha = life * emberAlpha * 0.85f
                if (alpha > 0.02f) {
                    val color = if (spark.phase > 0.55f) BurnOrange else Color(0xFFFFD54F)
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = spark.size * 3.0f,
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val wind = sin((flameTime + 0.1f) * 2f * PI).toFloat()
            drawFlames(
                flames = flames,
                drawFront = true,
                baseY = size.height * 0.86f,
                wind = wind,
                time = flameTime,
                intensity = emberAlpha,
                minSize = size.minDimension,
            )
        }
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

private data class Flame(
    val x: Float,
    val phase: Float,
    val width: Float,
    val height: Float,
    val speed: Float,
    val isFront: Boolean,
)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFlames(
    flames: List<Flame>,
    drawFront: Boolean,
    baseY: Float,
    wind: Float,
    time: Float,
    intensity: Float,
    minSize: Float,
) {
    if (intensity <= 0.02f) return

    val maxFlameHeight = minSize * 0.98f
    val baseWidth = minSize * 0.28f
    val baseHeight = minSize * 0.86f

    val emberRed = Color(0xFF4E0700)
    val emberOrange = Color(0xFFFF3D00)
    val coreYellow = Color(0xFFFFD54F)
    val coreWhite = Color(0xFFFFF8E1)

    flames
        .asSequence()
        .filter { it.isFront == drawFront }
        .forEach { flame ->
            val local = ((time + flame.phase) % 1f) * 2f * PI.toFloat() * flame.speed
            val sway = sin(local).toFloat()
            val churn = sin(local * 1.7f + flame.phase * 6f).toFloat()

            val width = baseWidth * flame.width * (0.85f + 0.15f * (1f + churn) / 2f)
            val height = (baseHeight * flame.height * (0.82f + 0.18f * (1f + sway) / 2f))
                .coerceAtMost(maxFlameHeight)

            val x = center.x + flame.x * size.width * 0.48f + wind * size.width * 0.05f

            val rotation = (wind * 10f) + (sway * 8f) + (if (drawFront) churn * 6f else churn * 4f)
            val alpha = intensity * (if (drawFront) 0.70f else 0.42f)

            rotate(rotation, pivot = Offset(x, baseY)) {
                val outerPath = flamePath(x, baseY, width, height, tipOffset = churn * width * 0.18f)
                val outerBrush = Brush.verticalGradient(
                    colors = listOf(
                        emberOrange.copy(alpha = alpha),
                        BurnOrange.copy(alpha = alpha),
                        Color.Transparent,
                    ),
                    startY = baseY - height,
                    endY = baseY + width * 0.1f,
                )
                drawPath(outerPath, brush = outerBrush)

                val innerAlpha = alpha * 0.90f
                val innerPath = flamePath(
                    x = x + churn * width * 0.06f,
                    baseY = baseY,
                    width = width * 0.58f,
                    height = height * 0.65f,
                    tipOffset = churn * width * 0.08f,
                )
                val innerBrush = Brush.verticalGradient(
                    colors = listOf(
                        coreYellow.copy(alpha = innerAlpha),
                        BurnOrange.copy(alpha = innerAlpha),
                        Color.Transparent,
                    ),
                    startY = baseY - height * 0.70f,
                    endY = baseY,
                )
                drawPath(innerPath, brush = innerBrush)

                val coreAlpha = innerAlpha * if (drawFront) 0.75f else 0.55f
                if (coreAlpha > 0.05f) {
                    val corePath = flamePath(
                        x = x + churn * width * 0.03f,
                        baseY = baseY,
                        width = width * 0.34f,
                        height = height * 0.44f,
                        tipOffset = churn * width * 0.05f,
                    )
                    val coreBrush = Brush.verticalGradient(
                        colors = listOf(
                            coreWhite.copy(alpha = coreAlpha),
                            coreYellow.copy(alpha = coreAlpha),
                            Color.Transparent,
                        ),
                        startY = baseY - height * 0.50f,
                        endY = baseY,
                    )
                    drawPath(corePath, brush = coreBrush)
                }

                if (!drawFront) {
                    val emberPath = flamePath(
                        x = x - churn * width * 0.05f,
                        baseY = baseY,
                        width = width * 0.70f,
                        height = height * 0.55f,
                        tipOffset = -churn * width * 0.10f,
                    )
                    val emberBrush = Brush.verticalGradient(
                        colors = listOf(
                            emberRed.copy(alpha = alpha * 0.55f),
                            emberOrange.copy(alpha = alpha * 0.35f),
                            Color.Transparent,
                        ),
                        startY = baseY - height * 0.55f,
                        endY = baseY,
                    )
                    drawPath(emberPath, brush = emberBrush)
                }
            }
        }
}

private fun flamePath(
    x: Float,
    baseY: Float,
    width: Float,
    height: Float,
    tipOffset: Float,
): Path {
    val halfW = width / 2f
    val topX = x + tipOffset
    val topY = (baseY - height).coerceAtLeast(0f)

    return Path().apply {
        moveTo(x - halfW, baseY)
        cubicTo(
            x - halfW,
            baseY - height * 0.25f,
            x - halfW * 0.35f,
            baseY - height * 0.78f,
            topX,
            topY,
        )
        cubicTo(
            x + halfW * 0.35f,
            baseY - height * 0.78f,
            x + halfW,
            baseY - height * 0.25f,
            x + halfW,
            baseY,
        )
        quadraticBezierTo(x, baseY + width * 0.12f, x - halfW, baseY)
        close()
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
