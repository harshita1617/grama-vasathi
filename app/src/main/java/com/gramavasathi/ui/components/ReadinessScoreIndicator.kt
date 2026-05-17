package com.gramavasathi.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramavasathi.ui.theme.Error
import com.gramavasathi.ui.theme.ScoreGold
import com.gramavasathi.ui.theme.Secondary
import com.gramavasathi.ui.theme.WarningAmber

/**
 * Animated circular progress indicator showing the host readiness score (FR-GV-02).
 */
@Composable
fun ReadinessScoreIndicator(
    score: Int,
    modifier: Modifier = Modifier,
    size: Int = 180
) {
    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(durationMillis = 800),
        label = "scoreAnimation"
    )

    val scoreColor = when {
        score >= 90 -> Secondary
        score >= 70 -> ScoreGold
        score >= 50 -> WarningAmber
        else -> Error
    }

    val animatedColor by animateColorAsState(
        targetValue = scoreColor,
        animationSpec = tween(500),
        label = "colorAnimation"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val strokeWidth = 14.dp.toPx()
            val arcSize = this.size

            // Background track
            drawArc(
                color = Color(0xFFE0D6C8),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Animated progress arc
            drawArc(
                color = animatedColor,
                startAngle = -90f,
                sweepAngle = (animatedScore / 100f) * 360f,
                useCenter = false,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${animatedScore.toInt()}%",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp
                ),
                color = animatedColor
            )
            Text(
                text = "Ready",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
