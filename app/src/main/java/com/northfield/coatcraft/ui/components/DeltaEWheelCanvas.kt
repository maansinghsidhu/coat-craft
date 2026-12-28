package com.northfield.coatcraft.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.model.DeltaETier
import com.northfield.coatcraft.ui.theme.MonoMetricStyle
import java.util.Locale
import kotlin.math.min

/**
 * Interactive Split Swatch-Comparison Delta-E Wheel Canvas.
 */
@Composable
fun DeltaEWheelCanvas(
    targetHex: String,
    candidateHex: String,
    targetLabel: String,
    candidateLabel: String,
    deltaE: Double,
    tier: DeltaETier,
    modifier: Modifier = Modifier,
) {
    val targetColor = Color(ColorSpaceMath.hexToColorInt(targetHex))
    val candidateColor = Color(ColorSpaceMath.hexToColorInt(candidateHex))
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val ringColor = when (tier) {
        DeltaETier.EXACT -> MaterialTheme.colorScheme.tertiary
        DeltaETier.CLOSE -> MaterialTheme.colorScheme.secondary
        DeltaETier.SHIFT -> MaterialTheme.colorScheme.primary
        DeltaETier.DISTANT -> MaterialTheme.colorScheme.error
    }
    val closenessFraction = (1f - (deltaE.toFloat() / 20f)).coerceIn(0.08f, 1f)
    val deltaText = String.format(Locale.US, "ΔE %.1f", deltaE)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "$targetLabel vs $candidateLabel perceptual difference $deltaText"
            }
            .testTag("delta_e_wheel_canvas"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DeltaEWheelDial(
            targetColor = targetColor,
            candidateColor = candidateColor,
            trackColor = trackColor,
            ringColor = ringColor,
            closenessFraction = closenessFraction,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = targetLabel,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = targetHex, style = MonoMetricStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(text = deltaText, style = MonoMetricStyle, color = ringColor)
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(
                    text = candidateLabel,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = candidateHex, style = MonoMetricStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DeltaEWheelDial(
    targetColor: Color,
    candidateColor: Color,
    trackColor: Color,
    ringColor: Color,
    closenessFraction: Float,
) {
    Box(
        modifier = Modifier.size(164.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(164.dp)) {
            val diameter = min(size.width, size.height)
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerStroke = 10.dp.toPx()

            drawCircle(
                color = trackColor,
                radius = radius - outerStroke / 2f,
                center = center,
                style = Stroke(width = outerStroke),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * closenessFraction,
                useCenter = false,
                topLeft = Offset(outerStroke / 2f, outerStroke / 2f),
                size = Size(diameter - outerStroke, diameter - outerStroke),
                style = Stroke(width = outerStroke, cap = StrokeCap.Round),
            )

            val innerInset = outerStroke + 8.dp.toPx()
            val innerDiameter = diameter - innerInset * 2f
            val innerTopLeft = Offset(innerInset, innerInset)
            val innerSize = Size(innerDiameter, innerDiameter)

            drawArc(
                color = targetColor,
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = innerTopLeft,
                size = innerSize,
            )
            drawArc(
                color = candidateColor,
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = innerTopLeft,
                size = innerSize,
            )
            drawLine(
                color = trackColor,
                start = Offset(center.x, innerInset),
                end = Offset(center.x, diameter - innerInset),
                strokeWidth = 2.dp.toPx(),
            )
        }
    }
}
