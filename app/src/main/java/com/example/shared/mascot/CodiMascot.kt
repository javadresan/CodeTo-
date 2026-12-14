package com.example.shared.mascot

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CodeToAccentMint
import com.example.ui.theme.CodeToBorder
import com.example.ui.theme.CodeToError
import com.example.ui.theme.CodeToMainText
import com.example.ui.theme.CodeToPrimaryBlue
import com.example.ui.theme.CodeToSecondaryPurple
import com.example.ui.theme.CodeToSurfaceSecondary
import com.example.ui.theme.CodeToWarningYellow
import com.example.ui.theme.LocalAnimationsEnabled
import kotlinx.coroutines.delay

enum class CodiMood {
    HAPPY,
    WAVING,
    THINKING,
    CELEBRATING,
    ERROR,
    ENCOURAGING,
}

@Composable
fun CodiMascot(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    mood: CodiMood = CodiMood.HAPPY,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val infiniteTransition = rememberInfiniteTransition(label = "codi_motion")

    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "codi_float",
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "codi_glow",
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(3400)
            isBlinking = true
            delay(140)
            isBlinking = false
        }
    }

    val effectiveFloat = if (animationsEnabled) floatOffset else 0f
    val effectiveGlow = if (animationsEnabled) glowAlpha else 0.75f

    val eyeAccent = when (mood) {
        CodiMood.ERROR -> CodeToError
        CodiMood.CELEBRATING -> CodeToAccentMint
        CodiMood.THINKING -> CodeToWarningYellow
        else -> Color(0xFF4CF4FF)
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val dy = (effectiveFloat / 100f) * h

        // Subtle shadow at base
        drawOval(
            color = Color.Black.copy(alpha = 0.28f),
            topLeft = Offset(w * 0.26f, h * 0.89f),
            size = Size(w * 0.48f, h * 0.08f),
        )

        // Headphone top band
        drawArc(
            brush = Brush.horizontalGradient(
                listOf(CodeToSecondaryPurple, CodeToPrimaryBlue, CodeToAccentMint)
            ),
            startAngle = 192f,
            sweepAngle = 156f,
            useCenter = false,
            topLeft = Offset(w * 0.13f, h * 0.06f + dy),
            size = Size(w * 0.74f, h * 0.50f),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round),
        )

        // Antenna
        drawLine(
            color = CodeToAccentMint,
            start = Offset(w * 0.50f, h * 0.14f + dy),
            end = Offset(w * 0.50f, h * 0.05f + dy),
            strokeWidth = w * 0.03f,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = eyeAccent.copy(alpha = effectiveGlow),
            radius = w * 0.042f,
            center = Offset(w * 0.50f, h * 0.045f + dy),
        )

        // Body (dark navy/blue rounded torso)
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1E3C8C), Color(0xFF0E1D44))
            ),
            topLeft = Offset(w * 0.27f, h * 0.57f + dy),
            size = Size(w * 0.46f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
        )

        // Chest glowing core
        drawCircle(
            color = CodeToSecondaryPurple.copy(alpha = 0.35f * effectiveGlow),
            radius = w * 0.095f,
            center = Offset(w * 0.50f, h * 0.72f + dy),
        )
        drawCircle(
            color = CodeToAccentMint.copy(alpha = effectiveGlow),
            radius = w * 0.055f,
            center = Offset(w * 0.50f, h * 0.72f + dy),
        )

        // Left & Right arms (waving or resting)
        val leftArmEnd = when (mood) {
            CodiMood.WAVING, CodiMood.CELEBRATING -> Offset(w * 0.12f, h * 0.46f + dy)
            CodiMood.THINKING -> Offset(w * 0.22f, h * 0.54f + dy)
            else -> Offset(w * 0.16f, h * 0.74f + dy)
        }
        val rightArmEnd = when (mood) {
            CodiMood.CELEBRATING -> Offset(w * 0.88f, h * 0.46f + dy)
            else -> Offset(w * 0.84f, h * 0.74f + dy)
        }
        drawLine(
            color = Color(0xFF2855C9),
            start = Offset(w * 0.28f, h * 0.64f + dy),
            end = leftArmEnd,
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color(0xFF2855C9),
            start = Offset(w * 0.72f, h * 0.64f + dy),
            end = rightArmEnd,
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round,
        )

        // Head outer shell
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF2752BD), Color(0xFF122352))
            ),
            topLeft = Offset(w * 0.19f, h * 0.14f + dy),
            size = Size(w * 0.62f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
        )

        // Headphone ear cups (left & right)
        drawRoundRect(
            color = Color(0xFF15223B),
            topLeft = Offset(w * 0.10f, h * 0.25f + dy),
            size = Size(w * 0.12f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        drawRoundRect(
            color = CodeToSecondaryPurple.copy(alpha = effectiveGlow),
            topLeft = Offset(w * 0.115f, h * 0.29f + dy),
            size = Size(w * 0.04f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )

        drawRoundRect(
            color = Color(0xFF15223B),
            topLeft = Offset(w * 0.78f, h * 0.25f + dy),
            size = Size(w * 0.12f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        drawRoundRect(
            color = CodeToAccentMint.copy(alpha = effectiveGlow),
            topLeft = Offset(w * 0.845f, h * 0.29f + dy),
            size = Size(w * 0.04f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )

        // Dark digital visor face
        drawRoundRect(
            color = Color(0xFF070D1C),
            topLeft = Offset(w * 0.25f, h * 0.20f + dy),
            size = Size(w * 0.50f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
        )

        // Expressive digital eyes
        val leftEyeCenter = Offset(w * 0.39f, h * 0.34f + dy)
        val rightEyeCenter = Offset(w * 0.61f, h * 0.34f + dy)

        if (isBlinking) {
            drawLine(
                color = eyeAccent,
                start = Offset(w * 0.34f, h * 0.34f + dy),
                end = Offset(w * 0.44f, h * 0.34f + dy),
                strokeWidth = w * 0.03f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = eyeAccent,
                start = Offset(w * 0.56f, h * 0.34f + dy),
                end = Offset(w * 0.66f, h * 0.34f + dy),
                strokeWidth = w * 0.03f,
                cap = StrokeCap.Round,
            )
        } else {
            when (mood) {
                CodiMood.CELEBRATING -> {
                    // Happy crescent eyes
                    drawArc(
                        color = eyeAccent,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(w * 0.33f, h * 0.30f + dy),
                        size = Size(w * 0.12f, h * 0.10f),
                        style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = eyeAccent,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(w * 0.55f, h * 0.30f + dy),
                        size = Size(w * 0.12f, h * 0.10f),
                        style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
                    )
                }
                CodiMood.ERROR -> {
                    // X-like worried eyes
                    val r = w * 0.042f
                    drawLine(eyeAccent, leftEyeCenter - Offset(r, r), leftEyeCenter + Offset(r, r), w * 0.03f, StrokeCap.Round)
                    drawLine(eyeAccent, leftEyeCenter + Offset(-r, r), leftEyeCenter + Offset(r, -r), w * 0.03f, StrokeCap.Round)
                    drawLine(eyeAccent, rightEyeCenter - Offset(r, r), rightEyeCenter + Offset(r, r), w * 0.03f, StrokeCap.Round)
                    drawLine(eyeAccent, rightEyeCenter + Offset(-r, r), rightEyeCenter + Offset(r, -r), w * 0.03f, StrokeCap.Round)
                }
                else -> {
                    // Bright glowing round/oval digital eyes with specular highlight
                    drawCircle(color = eyeAccent.copy(alpha = 0.25f), radius = w * 0.072f, center = leftEyeCenter)
                    drawCircle(color = eyeAccent, radius = w * 0.052f, center = leftEyeCenter)
                    drawCircle(color = Color.White, radius = w * 0.017f, center = leftEyeCenter - Offset(w * 0.016f, w * 0.016f))

                    val rightRadius = if (mood == CodiMood.THINKING) w * 0.040f else w * 0.052f
                    drawCircle(color = eyeAccent.copy(alpha = 0.25f), radius = rightRadius + w * 0.018f, center = rightEyeCenter)
                    drawCircle(color = eyeAccent, radius = rightRadius, center = rightEyeCenter)
                    drawCircle(color = Color.White, radius = w * 0.015f, center = rightEyeCenter - Offset(w * 0.015f, w * 0.015f))
                }
            }
        }

        // Digital mouth
        val mouthPath = Path()
        when (mood) {
            CodiMood.ERROR -> {
                mouthPath.moveTo(w * 0.43f, h * 0.46f + dy)
                mouthPath.quadraticTo(w * 0.50f, h * 0.41f + dy, w * 0.57f, h * 0.46f + dy)
            }
            CodiMood.THINKING -> {
                mouthPath.moveTo(w * 0.45f, h * 0.44f + dy)
                mouthPath.lineTo(w * 0.55f, h * 0.44f + dy)
            }
            else -> {
                mouthPath.moveTo(w * 0.43f, h * 0.43f + dy)
                mouthPath.quadraticTo(w * 0.50f, h * 0.49f + dy, w * 0.57f, h * 0.43f + dy)
            }
        }
        drawPath(
            path = mouthPath,
            color = eyeAccent,
            style = Stroke(width = w * 0.026f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun CodiTipBanner(
    message: String,
    title: String = "نکته کُدی",
    mood: CodiMood = CodiMood.HAPPY,
    accentColor: Color = CodeToAccentMint,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CodeToSurfaceSecondary,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                CodiMascot(size = 50.dp, mood = mood)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CodeToMainText,
                )
            }
        }
    }
}
