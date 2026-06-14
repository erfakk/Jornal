package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.LossRed
import com.example.ui.theme.ProfitGreen

@Composable
fun WinRatePieChart(
    winCount: Int,
    lossCount: Int,
    modifier: Modifier = Modifier
) {
    val total = winCount + lossCount
    val winAngle = if (total == 0) 0f else (winCount.toFloat() / total.toFloat()) * 360f
    val lossAngle = if (total == 0) 360f else (lossCount.toFloat() / total.toFloat()) * 360f

    Canvas(modifier = modifier) {
        val strokeWidth = size.width * 0.15f
        if (total == 0) {
            drawArc(
                color = Color.Gray.copy(alpha = 0.3f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
            return@Canvas
        }

        drawArc(
            color = ProfitGreen,
            startAngle = -90f,
            sweepAngle = winAngle,
            useCenter = false,
            style = Stroke(width = strokeWidth)
        )

        drawArc(
            color = LossRed,
            startAngle = -90f + winAngle,
            sweepAngle = lossAngle,
            useCenter = false,
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun GrowthLineChart(
    dataPoints: List<Double>,
    modifier: Modifier = Modifier,
    lineColor: Color = ProfitGreen
) {
    Canvas(modifier = modifier) {
        if (dataPoints.isEmpty()) return@Canvas
        
        val maxVal = dataPoints.maxOrNull() ?: 1.0
        val minVal = dataPoints.minOrNull() ?: 0.0
        
        val range = (maxVal - minVal).coerceAtLeast(1.0)
        
        val widthPerPoint = if (dataPoints.size > 1) size.width / (dataPoints.size - 1) else size.width
        
        val pts = dataPoints.mapIndexed { index, value ->
            val normalizedY = 1f - ((value - minVal) / range).toFloat()
            Offset(
                x = index * widthPerPoint,
                y = (normalizedY * size.height).coerceIn(0f, size.height)
            )
        }
        
        for (i in 0 until pts.size - 1) {
            drawLine(
                color = lineColor,
                start = pts[i],
                end = pts[i+1],
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }
    }
}
