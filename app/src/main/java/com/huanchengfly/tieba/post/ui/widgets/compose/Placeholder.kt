package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.dp

sealed interface PlaceholderHighlight {
    data class Fade(val highlightColor: Color) : PlaceholderHighlight

    companion object {
        @Composable
        fun fade(
            highlightColor: Color = MaterialTheme.colors.surface.copy(alpha = 0.35f),
        ): PlaceholderHighlight = Fade(highlightColor)
    }
}

fun Modifier.placeholder(
    visible: Boolean,
    color: Color = Color.Unspecified,
    shape: Shape = RoundedCornerShape(4.dp),
    highlight: PlaceholderHighlight? = null,
): Modifier = composed {
    if (!visible) return@composed this

    val baseColor = if (color.isSpecified) {
        color
    } else {
        MaterialTheme.colors.onSurface.copy(alpha = 0.10f)
    }

    val fadeAlpha = if (highlight is PlaceholderHighlight.Fade) {
        val transition = rememberInfiniteTransition(label = "placeholder_fade")
        val alpha by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 750),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "placeholder_fade_alpha",
        )
        alpha
    } else {
        0f
    }

    drawWithContent {
        val outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(outline = outline, color = baseColor)
        if (highlight is PlaceholderHighlight.Fade && fadeAlpha > 0f) {
            drawOutline(
                outline = outline,
                color = highlight.highlightColor.copy(
                    alpha = highlight.highlightColor.alpha * fadeAlpha
                ),
            )
        }
    }
}
