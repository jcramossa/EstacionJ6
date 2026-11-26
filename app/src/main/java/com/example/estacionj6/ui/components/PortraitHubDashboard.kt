package com.example.estacionj6.ui.components

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionj6.data.model.HubUiState
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

enum class ClockStyle(val displayName: String) {
    MODERNO("Moderno"),
    CLASICO("Clásico"),
    NOCTURNO("Nocturno");

    fun next(): ClockStyle {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

@Composable
fun PortraitHubDashboard(
    state: HubUiState,
    onToggleRelay: (Boolean) -> Unit,
    onUserInteraction: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("hub_j6_prefs", Context.MODE_PRIVATE) }

    var clockStyle by remember {
        val saved = prefs.getString("clock_style", ClockStyle.MODERNO.name)
        mutableStateOf(
            runCatching { ClockStyle.valueOf(saved ?: ClockStyle.MODERNO.name) }
                .getOrDefault(ClockStyle.MODERNO)
        )
    }

    var calendar by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            calendar = Calendar.getInstance()
            val waitMs = 1000L - (System.currentTimeMillis() % 1000L)
            delay(waitMs)
        }
    }

    val bgColor = Color(0xFF08080A)
    val cardColor = Color(0xFF16181D)
    val accentBlue = Color(0xFF4FC3F7)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onUserInteraction() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Error superior si existe
            state.error?.let { err ->
                Surface(
                    color = Color(0xFFD32F2F),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // ==========================================================
            // MITAD SUPERIOR: RELOJ ANALÓGICO SELECCIONABLE
            // ==========================================================
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                SelectableAnalogClockPortrait(
                    calendar = calendar,
                    style = clockStyle,
                    onStyleChange = { next ->
                        onUserInteraction()
                        clockStyle = next
                        prefs.edit().putString("clock_style", next.name).apply()
                    },
                    modifier = Modifier
                        .fillMaxHeight(0.86f)
                        .aspectRatio(1f)
                )
            }

            // ==========================================================
            // MITAD INFERIOR: CARD CON VALORES DE TU HUB
            // ==========================================================
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                border = BorderStroke(1.dp, Color(0xFF262A34))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Cabecera: Presencia LD2410 + Próxima Alarma
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (state.isPresenceDetected) Color(0xFF1B5E20) else Color(0xFF2A2D36),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (state.isPresenceDetected) "PRESENCIA ON" else "SIN PRESENCIA",
                                color = if (state.isPresenceDetected) Color(0xFFA5D6A7) else Color(0xFFB0BEC5),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = null,
                                tint = if (state.nextAlarmFormatted != null) Color(0xFF81C784) else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = state.nextAlarmFormatted ?: "Sin alarmas",
                                color = Color(0xFFCFD8DC),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Fila 1: Temperatura interior, exterior y humedad
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortraitMetricBlock(
                            title = "TEMP. INT.",
                            value = String.format(Locale.getDefault(), "%.1f °C", state.temperature),
                            valueColor = accentBlue,
                            modifier = Modifier.weight(1f)
                        )
                        PortraitMetricBlock(
                            title = "HUMEDAD",
                            value = String.format(Locale.getDefault(), "%.0f %%", state.humidity),
                            valueColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        PortraitMetricBlock(
                            title = "EXTERIOR",
                            value = String.format(Locale.getDefault(), "%.1f °C", state.extTemperature),
                            valueColor = Color(0xFFFFD54F),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = Color(0xFF262A34), thickness = 1.dp)

                    // Fila 2: Presión + Batería y Relé del cargador
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PRESIÓN",
                                color = Color(0xFF9E9E9E),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "%.0f hPa", state.pressure),
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isPhoneCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                                contentDescription = null,
                                tint = if (state.phoneBatteryLevel <= 20) Color(0xFFEF5350) else Color(0xFF81C784),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.phoneBatteryLevel}%",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (state.isRelayOn) "Relé ON" else "Relé OFF",
                                color = if (state.isRelayOn) Color(0xFF81C784) else Color.Gray,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = state.isRelayOn,
                                onCheckedChange = onToggleRelay
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortraitMetricBlock(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFF9E9E9E),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun SelectableAnalogClockPortrait(
    calendar: Calendar,
    style: ClockStyle,
    onStyleChange: (ClockStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) { onStyleChange(style.next()) },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (style) {
                ClockStyle.MODERNO -> drawPortraitModern(calendar)
                ClockStyle.CLASICO -> drawPortraitClassic(calendar)
                ClockStyle.NOCTURNO -> drawPortraitNight(calendar)
            }
        }
        Text(
            text = style.displayName.uppercase(),
            color = Color(0xFF545B6A),
            fontSize = 9.sp,
            letterSpacing = 1.4.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        )
    }
}

private fun DrawScope.drawPortraitModern(calendar: Calendar) {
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
    drawPortraitHands(calendar, center, radius, Color.White, Color(0xFF4FC3F7), Color(0xFFFF5252), false)
}

private fun DrawScope.drawPortraitClassic(calendar: Calendar) {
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
    drawPortraitHands(calendar, center, radius, Color(0xFFECEFF1), Color(0xFFECEFF1), Color(0xFFE53935), true)
}

private fun DrawScope.drawPortraitNight(calendar: Calendar) {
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
    drawPortraitHands(calendar, center, radius, lume, lume, Color(0xFFFFB74D), false)
}

private fun DrawScope.drawPortraitHands(
    calendar: Calendar,
    center: Offset,
    radius: Float,
    hourColor: Color,
    minuteColor: Color,
    secondColor: Color,
    lollipop: Boolean
) {
    val h = calendar.get(Calendar.HOUR)
    val m = calendar.get(Calendar.MINUTE)
    val s = calendar.get(Calendar.SECOND)

    val hAngle = Math.toRadians(((h + m / 60f) * 30f - 90f).toDouble())
    drawLine(
        color = hourColor,
        start = center,
        end = Offset(center.x + cos(hAngle).toFloat() * (radius * 0.48f), center.y + sin(hAngle).toFloat() * (radius * 0.48f)),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )

    val mAngle = Math.toRadians(((m + s / 60f) * 6f - 90f).toDouble())
    drawLine(
        color = minuteColor,
        start = center,
        end = Offset(center.x + cos(mAngle).toFloat() * (radius * 0.72f), center.y + sin(mAngle).toFloat() * (radius * 0.72f)),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    val sAngle = Math.toRadians((s * 6f - 90f).toDouble())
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