package com.example.mdplpluse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.model.HourlyPoint
import com.example.mdplpluse.ui.theme.FrostWhite
import com.example.mdplpluse.ui.theme.GlacierCyan
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.MistGray
import com.example.mdplpluse.ui.theme.SummitAmber
import kotlin.math.roundToInt

/**
 * Draws a sleek temperature & precipitation probability curve over the next 24 hours.
 */
@Composable
fun ForecastSparkChart(
    hourly: List<HourlyPoint>,
    modifier: Modifier = Modifier
) {
    val slice = hourly.take(24)
    if (slice.size < 2) return

    val minTemp = slice.minOf { it.tempC }
    val maxTemp = slice.maxOf { it.tempC }
    val span = (maxTemp - minTemp).coerceAtLeast(1.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Suhu ${minTemp.roundToInt()}° – ${maxTemp.roundToInt()}°C",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                color = SummitAmber
            )
            Text(
                text = "Maks Hujan ${slice.maxOf { it.rainProbPct }}%",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                color = GlacierCyan
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val w = size.width
            val h = size.height
            val padTop = 14.dp.toPx()
            val padBottom = 10.dp.toPx()
            val usableH = (h - padTop - padBottom).coerceAtLeast(10f)
            val stepX = w / (slice.size - 1).toFloat()

            // Horizontal subtle guide lines
            for (g in 0..2) {
                val gy = padTop + usableH * (g / 2f)
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Rain probability bars at bottom
            val barWidth = (stepX * 0.45f).coerceAtLeast(4f)
            slice.forEachIndexed { idx, pt ->
                val bx = idx * stepX
                val bh = (pt.rainProbPct / 100f) * (usableH * 0.65f)
                if (bh > 1f) {
                    drawLine(
                        color = GlacierCyan.copy(alpha = 0.28f),
                        start = Offset(bx, h - padBottom),
                        end = Offset(bx, h - padBottom - bh),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Temperature path
            val linePath = Path()
            val fillPath = Path()
            slice.forEachIndexed { idx, pt ->
                val x = idx * stepX
                val norm = ((pt.tempC - minTemp) / span).toFloat()
                val y = padTop + usableH * (1f - norm)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h - padBottom)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
                if (idx == slice.lastIndex) {
                    fillPath.lineTo(x, h - padBottom)
                    fillPath.close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(SummitAmber.copy(alpha = 0.26f), Color.Transparent),
                    startY = padTop,
                    endY = h
                )
            )
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(SummitAmber, FrostWhite, GlacierCyan)),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Peak dot
            val peakIdx = slice.indices.maxByOrNull { slice[it].tempC } ?: 0
            val peakPt = slice[peakIdx]
            val px = peakIdx * stepX
            val py = padTop + usableH * (1f - ((peakPt.tempC - minTemp) / span).toFloat())
            drawCircle(color = SummitAmber, radius = 4.5.dp.toPx(), center = Offset(px, py))
            drawCircle(color = FrostWhite, radius = 2.dp.toPx(), center = Offset(px, py))
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(0, 6, 12, 18, 23).forEach { i ->
                slice.getOrNull(i)?.let { pt ->
                    Text(
                        text = WeatherFormatter.formatHourLabel(pt.isoTime),
                        style = MaterialTheme.typography.labelMedium,
                        color = MistGray
                    )
                }
            }
        }
    }
}
