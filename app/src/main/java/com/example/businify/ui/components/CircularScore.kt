package com.example.businify.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CircularScore(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    strokeWidth: Dp = 6.dp,
    animationDuration: Int = 1200
) {
    var animationPlayed by remember { mutableStateOf(false) }
    val currentScore = animateFloatAsState(
        targetValue = if (animationPlayed) score.toFloat() else 0f,
        animationSpec = tween(
            durationMillis = animationDuration,
            delayMillis = 200
        ),
        label = "score_animation"
    )

    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }

    val scoreColor = when {
        score < 40 -> MaterialTheme.colorScheme.error
        score < 70 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            // Background ring
            drawArc(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
            // Foreground ring
            drawArc(
                color = scoreColor,
                startAngle = -90f,
                sweepAngle = 360 * (currentScore.value / 100),
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = "${currentScore.value.toInt()}",
            fontSize = (size.value / 4).sp,
            fontWeight = FontWeight.Bold,
            color = scoreColor
        )
    }
}
