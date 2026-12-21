package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.OliveLight
import com.example.ui.theme.PhBlue
import com.example.ui.theme.PhRed
import com.example.ui.theme.PhYellow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SniperBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CrosshairIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = OliveLight,
    centerDotColor: Color = SniperBlue,
    description: String? = null,
) {
    val semanticsModifier = if (description != null) {
        modifier.semantics { contentDescription = description }
    } else {
        modifier
    }
    Canvas(modifier = semanticsModifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.36f
        val strokeW = minOf(w, h) * 0.08f

        // Outer ring
        drawCircle(
            color = color,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = strokeW),
        )
        // Four reticle ticks
        val inner = r * 0.52f
        val outer = r * 1.28f
        drawLine(color, Offset(cx, cy - outer), Offset(cx, cy - inner), strokeW, StrokeCap.Round)
        drawLine(color, Offset(cx, cy + inner), Offset(cx, cy + outer), strokeW, StrokeCap.Round)
        drawLine(color, Offset(cx - outer, cy), Offset(cx - inner, cy), strokeW, StrokeCap.Round)
        drawLine(color, Offset(cx + inner, cy), Offset(cx + outer, cy), strokeW, StrokeCap.Round)

        // Precision center dot
        drawCircle(
            color = centerDotColor,
            radius = minOf(w, h) * 0.095f,
            center = Offset(cx, cy),
        )
    }
}

@Composable
fun PHFlagBadge(
    modifier: Modifier = Modifier,
    width: Dp = 28.dp,
    height: Dp = 18.dp,
) {
    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .semantics { contentDescription = "Philippines Flag Badge" },
    ) {
        val w = size.width
        val h = size.height

        // Blue top half
        drawRect(color = PhBlue, topLeft = Offset.Zero, size = Size(w, h / 2f))
        // Red bottom half
        drawRect(color = PhRed, topLeft = Offset(0f, h / 2f), size = Size(w, h / 2f))
        // White hoist triangle
        val triangle = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.44f, h / 2f)
            lineTo(0f, h)
            close()
        }
        drawPath(triangle, color = PureWhite)

        // Golden sun
        val sunCenter = Offset(w * 0.145f, h / 2f)
        drawCircle(color = PhYellow, radius = h * 0.135f, center = sunCenter)

        // Sun rays
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val start = Offset(
                sunCenter.x + cos(angle).toFloat() * h * 0.15f,
                sunCenter.y + sin(angle).toFloat() * h * 0.15f,
            )
            val end = Offset(
                sunCenter.x + cos(angle).toFloat() * h * 0.23f,
                sunCenter.y + sin(angle).toFloat() * h * 0.23f,
            )
            drawLine(PhYellow, start, end, strokeWidth = h * 0.035f, cap = StrokeCap.Round)
        }

        // Three stars
        val starRadius = h * 0.055f
        drawCircle(PhYellow, starRadius, Offset(w * 0.06f, h * 0.17f))
        drawCircle(PhYellow, starRadius, Offset(w * 0.06f, h * 0.83f))
        drawCircle(PhYellow, starRadius, Offset(w * 0.34f, h * 0.50f))
    }
}

@Composable
fun HexBackdrop(
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF2B312C).copy(alpha = 0.55f),
    hexRadiusDp: Float = 26f,
) {
    Canvas(modifier = modifier) {
        val r = hexRadiusDp * density
        val dx = r * 1.5f
        val dy = (r * kotlin.math.sqrt(3.0)).toFloat()
        val stroke = Stroke(width = 1.dp.toPx())
        var col = 0
        var x = -r
        while (x < size.width + r * 2) {
            var y = if (col % 2 == 0) -r else -r + dy / 2f
            while (y < size.height + r * 2) {
                val path = Path().apply {
                    for (i in 0 until 6) {
                        val angle = PI / 3.0 * i
                        val px = x + r * cos(angle).toFloat()
                        val py = y + r * sin(angle).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path, color = lineColor, style = stroke)
                y += dy
            }
            x += dx
            col++
        }
    }
}
