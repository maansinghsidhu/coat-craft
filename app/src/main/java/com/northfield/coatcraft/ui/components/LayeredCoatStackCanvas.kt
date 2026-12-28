package com.northfield.coatcraft.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.model.CoatStage
import com.northfield.coatcraft.domain.model.RecipeStep

/**
 * Interactive Vertical Layered-Coat Stack Canvas.
 * Visualizes primer -> base -> wash -> drybrush -> highlight -> glaze layers
 * as physical paint strata with translucent glaze/wash bands.
 */
@Composable
fun LayeredCoatStackCanvas(
    steps: List<RecipeStep>,
    selectedStepIndex: Int,
    modifier: Modifier = Modifier,
) {
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val activeHighlight = MaterialTheme.colorScheme.primary
    val count = steps.size

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .semantics {
                contentDescription = "Layered paint stack preview with $count coat layers"
            }
            .testTag("layered_coat_stack_canvas"),
    ) {
        if (steps.isEmpty()) {
            drawRoundRect(
                color = outlineColor,
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx()),
            )
            return@Canvas
        }

        val padding = 6.dp.toPx()
        val gap = 4.dp.toPx()
        val usableHeight = size.height - padding * 2f - gap * (steps.size - 1).coerceAtLeast(0)
        val bandHeight = (usableHeight / steps.size).coerceAtLeast(10.dp.toPx())
        val bandWidth = size.width - padding * 2f

        // Render bottom-to-top (primer at bottom, highlight at top) like physical miniature paint layers
        steps.forEachIndexed { idx, step ->
            val reverseIdx = steps.lastIndex - idx
            val yTop = padding + reverseIdx * (bandHeight + gap)
            val baseColor = Color(ColorSpaceMath.hexToColorInt(step.hex))
            val alpha = when (step.stage) {
                CoatStage.WASH, CoatStage.GLAZE -> 0.78f
                else -> 1f
            }
            val brush = Brush.horizontalGradient(
                colors = listOf(
                    baseColor.copy(alpha = alpha),
                    baseColor.copy(alpha = (alpha * 0.88f).coerceIn(0.4f, 1f)),
                    baseColor.copy(alpha = alpha),
                ),
            )
            drawRoundRect(
                brush = brush,
                topLeft = Offset(padding, yTop),
                size = Size(bandWidth, bandHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )

            if (idx == selectedStepIndex) {
                drawRoundRect(
                    color = activeHighlight,
                    topLeft = Offset(padding, yTop),
                    size = Size(bandWidth, bandHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
    }
}
