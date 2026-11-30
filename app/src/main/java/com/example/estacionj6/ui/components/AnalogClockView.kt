package com.example.estacionj6.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.estacionj6.data.model.ClockStyle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogClockView(
    hour: Int,
    minute: Int,
    second: Int,
    style: ClockStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (style) {
            ClockStyle.MODERNO -> drawModernDial(hour, minute, second)
            ClockStyle.CLASICO -> drawClassicDial(hour, minute, second)
            ClockStyle.NOCTURNO -> drawNightDial(hour, minute, second)
        }
    }
}

private fun DrawScope.drawModernDial(hour: Int, minute: Int, second: Int) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2f
    drawCircle(Color(0xFF22252E), radius, center, style = Stroke(3.dp.toPx()))
    for (i in 0 until 60) {
        val angle = Math.toRadians((i * 6 - 90).toDouble())
        val isHour = i % 5 == 0
        val len = if (isHour) 12.dp.toPx() else 5.dp.toPx()
        drawLine(
            color = if (isHour) Color.White else Color(0xFF444854),
            start = Offset(center.x + cos(angle).toFloat() * (radius - len - 5.dp.toPx()), center.y + sin(angle).toFloat() * (radius - len - 5.dp.toPx())),
            end = Offset(center.x + cos(angle).toFloat() * (radius - 5.dp.toPx()), center.y + sin(angle).toFloat() * (radius - 5.dp.toPx())),
            strokeWidth = if (isHour) 3.dp.toPx() else 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    drawDialHands(hour, minute, second, center, radius, Color.White, Color(0xFF4FC3F7), Color(0xFFFF5252), false)
}

private fun DrawScope.drawClassicDial(hour: Int, minute: Int, second: Int) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2f
    drawCircle(Color(0xFFB0BEC5), radius, center, style = Stroke(2.dp.toPx()))
    for (i in 0 until 60) {
        val angle = Math.toRadians((i * 6 - 90).toDouble())
        val isHour = i % 5 == 0
        val len = if (isHour) 10.dp.toPx() else 4.dp.toPx()
        drawLine(
            color = if (isHour) Color(0xFFECEFF1) else Color(0xFF607D8B),
            start = Offset(center.x + cos(angle).toFloat() * (radius - len - 6.dp.toPx()), center.y + sin(angle).toFloat() * (radius - len - 6.dp.toPx())),
            end = Offset(center.x + cos(angle).toFloat() * (radius - 6.dp.toPx()), center.y + sin(angle).toFloat() * (radius - 6.dp.toPx())),
            strokeWidth = if (isHour) 3.5.dp.toPx() else 1.5.dp.toPx()
        )
    }
    val paint = Paint().apply {
        color = Color(0xFFECEFF1).toArgb()
        textSize = radius * 0.15f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    val textRadius = radius * 0.68f
    for (num in 1..12) {
        val angle = Math.toRadians((num * 30 - 90).toDouble())
        val x = center.x + cos(angle).toFloat() * textRadius
        val y = center.y + sin(angle).toFloat() * textRadius - ((paint.descent() + paint.ascent()) / 2f)
        drawContext.canvas.nativeCanvas.drawText(num.toString(), x, y, paint)
    }
    drawDialHands(hour, minute, second, center, radius, Color(0xFFECEFF1), Color(0xFFECEFF1), Color(0xFFE53935), true)
}

private fun DrawScope.drawNightDial(hour: Int, minute: Int, second: Int) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2f
    val lume = Color(0xFF69F0AE)
    val tri = Path().apply {
        moveTo(center.x, center.y - radius + 5.dp.toPx())
        lineTo(center.x - 7.dp.toPx(), center.y - radius + 18.dp.toPx())
        lineTo(center.x + 7.dp.toPx(), center.y - radius + 18.dp.toPx())
        close()
    }
    drawPath(tri, lume)
    for (i in 1 until 12) {
        val angle = Math.toRadians((i * 30 - 90).toDouble())
        val isCard = i % 3 == 0
        val len = if (isCard) 15.dp.toPx() else 10.dp.toPx()
        drawLine(
            color = if (isCard) lume else Color(0xFF2E7D32),
            start = Offset(center.x + cos(angle).toFloat() * (radius - len - 5.dp.toPx()), center.y + sin(angle).toFloat() * (radius - len - 5.dp.toPx())),
            end = Offset(center.x + cos(angle).toFloat() * (radius - 5.dp.toPx()), center.y + sin(angle).toFloat() * (radius - 5.dp.toPx())),
            strokeWidth = if (isCard) 5.dp.toPx() else 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    drawDialHands(hour, minute, second, center, radius, lume, lume, Color(0xFFFFB74D), false)
}

private fun DrawScope.drawDialHands(
    hour: Int,
    minute: Int,
    second: Int,
    center: Offset,
    radius: Float,
    hourColor: Color,
    minuteColor: Color,
    secondColor: Color,
    lollipop: Boolean
) {
    val h12 = hour % 12
    val hAngle = Math.toRadians(((h12 + minute / 60f) * 30f - 90f).toDouble())
    drawLine(
        color = hourColor,
        start = center,
        end = Offset(center.x + cos(hAngle).toFloat() * (radius * 0.48f), center.y + sin(hAngle).toFloat() * (radius * 0.48f)),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )

    val mAngle = Math.toRadians(((minute + second / 60f) * 6f - 90f).toDouble())
    drawLine(
        color = minuteColor,
        start = center,
        end = Offset(center.x + cos(mAngle).toFloat() * (radius * 0.72f), center.y + sin(mAngle).toFloat() * (radius * 0.72f)),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    val sAngle = Math.toRadians((second * 6f - 90f).toDouble())
    val tip = Offset(center.x + cos(sAngle).toFloat() * (radius * 0.78f), center.y + sin(sAngle).toFloat() * (radius * 0.78f))
    drawLine(
        color = secondColor,
        start = Offset(center.x - cos(sAngle).toFloat() * (radius * 0.15f), center.y - sin(sAngle).toFloat() * (radius * 0.15f)),
        end = tip,
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )
    if (lollipop) drawCircle(secondColor, 4.5.dp.toPx(), tip)
    drawCircle(secondColor, 4.5.dp.toPx(), center)
    drawCircle(Color(0xFF08080A), 2.dp.toPx(), center)
}