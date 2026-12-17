package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

val IslamicArchShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val archHeight = (w * 0.28f).coerceAtMost(h * 0.45f)
    moveTo(0f, h)
    lineTo(0f, archHeight)
    cubicTo(
        0f, archHeight * 0.28f,
        w * 0.24f, 0f,
        w * 0.5f, 0f
    )
    cubicTo(
        w * 0.76f, 0f,
        w, archHeight * 0.28f,
        w, archHeight
    )
    lineTo(w, h)
    close()
}

@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    lineColor: Color = AntiqueGold.copy(alpha = 0.14f)
) {
    Canvas(modifier = modifier) {
        val step = 64.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        val r = step * 0.36f
        for (row in 0..rows) {
            for (col in 0..cols) {
                val cx = col * step + if (row % 2 == 1) step * 0.5f else 0f
                val cy = row * step
                drawEightPointStar(
                    center = Offset(cx, cy),
                    outerRadius = r,
                    innerRadius = r * 0.52f,
                    color = lineColor,
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEightPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    val points = 16
    for (i in 0 until points) {
        val angle = (i * Math.PI / 8.0)
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
}

@Composable
fun AyahNumberMedallion(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    tint: Color = AntiqueGold,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.minDimension / 2f - 2.dp.toPx()
            drawEightPointStar(
                center = c,
                outerRadius = r,
                innerRadius = r * 0.72f,
                color = tint,
                strokeWidth = 1.5.dp.toPx()
            )
            drawCircle(
                color = tint.copy(alpha = 0.25f),
                radius = r * 0.62f,
                center = c
            )
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (number >= 100) 10.sp else 11.sp
            ),
            color = textColor
        )
    }
}

@Composable
fun LuxuryIslamicCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp
    ) {
        Box(content = content)
    }
}

@Composable
fun GoldOrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = AntiqueGold.copy(alpha = 0.5f)
) {
    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(0f, midY),
            end = Offset(midX - 16.dp.toPx(), midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(midX + 16.dp.toPx(), midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )
        drawEightPointStar(
            center = Offset(midX, midY),
            outerRadius = 7.dp.toPx(),
            innerRadius = 3.8.dp.toPx(),
            color = color,
            strokeWidth = 1.2.dp.toPx()
        )
    }
}

@Composable
fun BrandEmblemBadge(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(RoyalForestGreen, RoundedCornerShape(size * 0.28f))
            .border(1.5.dp, AntiqueGold, RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.minDimension / 2f
            drawEightPointStar(
                center = c,
                outerRadius = r,
                innerRadius = r * 0.58f,
                color = AntiqueGold,
                strokeWidth = 1.8.dp.toPx()
            )
            drawCircle(
                color = IvoryCream.copy(alpha = 0.9f),
                radius = r * 0.22f,
                center = c
            )
        }
    }
}
