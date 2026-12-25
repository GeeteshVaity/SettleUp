package com.gdevs.settleup.ui.theme

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draws the signature look of the theme: a flat fill, a thick ink border,
 * and a hard (not blurred) shadow that sits bottom-right of the shape.
 * The shadow area is reserved with padding, so the shape is never clipped.
 */
fun Modifier.neoSurface(
    shape: Shape = RoundedCornerShape(18.dp),
    background: Color = NeoCream,
    borderColor: Color = NeoInk,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    shadowColor: Color = NeoInk
): Modifier = this
    .padding(end = shadowOffset, bottom = shadowOffset)
    .drawBehind {
        val shadow = shadowOffset.toPx()
        if (shadow > 0f) {
            translate(shadow, shadow) {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this@drawBehind),
                    color = shadowColor
                )
            }
        }
        drawOutline(
            outline = shape.createOutline(size, layoutDirection, this@drawBehind),
            color = background
        )
        val stroke = borderWidth.toPx()
        if (stroke > 0f) {
            val inset = stroke / 2f
            translate(inset, inset) {
                drawOutline(
                    outline = shape.createOutline(
                        Size(size.width - stroke, size.height - stroke),
                        layoutDirection,
                        this@drawBehind
                    ),
                    color = borderColor,
                    style = Stroke(stroke)
                )
            }
        }
    }

/**
 * Page background: warm yellow with a grid of small dots, as in the reference.
 */
fun Modifier.neoDotsBackground(
    background: Color = NeoBackground,
    dotColor: Color = NeoBackgroundDot,
    spacing: Dp = 22.dp,
    dotRadius: Dp = 1.6.dp
): Modifier = drawBehind {
    drawRect(background)
    val step = spacing.toPx()
    val radius = dotRadius.toPx()
    var y = step / 2f
    while (y < size.height) {
        var x = step / 2f
        while (x < size.width) {
            drawCircle(dotColor, radius, Offset(x, y))
            x += step
        }
        y += step
    }
}
