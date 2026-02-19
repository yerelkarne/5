package com.leosoft.kendinekoc.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun BarChart(values: List<Int>, modifier: Modifier = Modifier) {
    val maxValue = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val barColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.fillMaxWidth().height(120.dp)) {
        val barWidth = size.width / (values.size * 1.5f)
        values.forEachIndexed { index, value ->
            val barHeight = size.height * (value / maxValue.toFloat())
            val x = (index * 1.5f + 0.5f) * barWidth
            drawLine(
                color = barColor,
                start = Offset(x, size.height),
                end = Offset(x, size.height - barHeight),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun LineChart(values: List<Int>, modifier: Modifier = Modifier, progress: Float = 1f) {
    val maxValue = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val lineColor = androidx.compose.material3.MaterialTheme.colorScheme.secondary
    val dotColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.fillMaxWidth().height(120.dp)) {
        if (values.size < 2) return@Canvas
        val clampedProgress = progress.coerceIn(0f, 1f)
        val step = size.width / (values.size - 1)
        val points = values.mapIndexed { index, value ->
            val x = step * index
            val y = size.height - (size.height * (value / maxValue.toFloat()))
            Offset(x, y)
        }
        val totalSegments = values.size - 1
        val progressSegments = clampedProgress * totalSegments
        val fullSegments = progressSegments.toInt().coerceAtMost(totalSegments - 1)
        val remainder = (progressSegments - fullSegments).coerceIn(0f, 1f)
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until fullSegments) {
                lineTo(points[i + 1].x, points[i + 1].y)
            }
            if (fullSegments < totalSegments) {
                val start = points[fullSegments]
                val end = points[fullSegments + 1]
                val lerpX = start.x + (end.x - start.x) * remainder
                val lerpY = start.y + (end.y - start.y) * remainder
                lineTo(lerpX, lerpY)
            }
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 6f))
        val dotCount = (fullSegments + 1).coerceAtMost(points.lastIndex)
        for (i in 0..dotCount) {
            drawCircle(color = dotColor, radius = 6f, center = points[i])
        }
    }
}
