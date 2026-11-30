package com.example.estacionj6.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.estacionj6.data.model.ClockStyle
import com.example.estacionj6.data.model.HubScreen
import com.example.estacionj6.data.model.HubUiState
import java.util.Locale

@Composable
fun PortraitHubDashboard(
    state: HubUiState,
    onNavigate: (HubScreen) -> Unit,
    onUserInteraction: () -> Unit,
    onToggleRelay: (Boolean) -> Unit,
    onVoiceMicClick: () -> Unit,
    onToggleMusic: () -> Unit,
    onConfiguringAlarm: (Boolean) -> Unit,
    onAddAlarm: (hour: Int, minute: Int, repeatDays: List<Int>?, specificDate: String?, label: String?, isReminder: Boolean, isSilent: Boolean, soundUri: String?, soundTitle: String?) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onToggleAlarm: (String, Boolean) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF08080A))
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onUserInteraction() })
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Banner de error si existe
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

            // Contenido dinámico según la pestaña activa
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = state.currentScreen,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                    label = "PortraitScreenAnimation"
                ) { screen ->
                    when (screen) {
                        HubScreen.CLOCK -> PortraitClockView(
                            state = state,
                            onToggleRelay = onToggleRelay
                        )
                        HubScreen.WEATHER -> PortraitWeatherView(state = state)
                        HubScreen.MUSIC -> PortraitMusicView(
                            state = state,
                            onToggleMusic = onToggleMusic
                        )
                        HubScreen.ALARMS_SETTINGS -> PortraitAlarmsView(
                            state = state,
                            onToggleRelay = onToggleRelay,
                            onConfiguringAlarm = onConfiguringAlarm,
                            onAddAlarm = onAddAlarm,
                            onDeleteAlarm = onDeleteAlarm,
                            onToggleAlarm = onToggleAlarm
                        )
                        HubScreen.SETTINGS -> SettingsScreenView(
                            selectedStyle = state.clockStyle,
                            onSelectClockStyle = onSelectClockStyle
                        )
                    }
                }
            }

            // Barra de navegación inferior fija
            PortraitBottomNavBar(
                currentScreen = state.currentScreen,
                onScreenSelected = { screen -> onNavigate(screen) }

            )
        }

        // Botón flotante de micrófono sobre la esquina inferior derecha (encima de la barra)
        FloatingActionButton(
            onClick = onVoiceMicClick,
            containerColor = if (state.isListening) Color.Red else Color(0xFF1E88E5),
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 78.dp)
                .size(48.dp)
        ) {
            Icon(
                imageVector = if (state.isListening) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = "Asistente de Voz",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ==============================================================================
// 1. BARRA DE NAVEGACIÓN LATERAL COMPACTA
// ==============================================================================
@Composable
fun PortraitBottomNavBar(
    currentScreen: HubScreen,
    onScreenSelected: (HubScreen) -> Unit
) {
    Surface(
        color = Color(0xFF101010),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIconItem(
                icon = Icons.Default.AccessTime,
                label = "Reloj",
                isSelected = currentScreen == HubScreen.CLOCK,
                onClick = { onScreenSelected(HubScreen.CLOCK) }
            )
            NavIconItem(
                icon = Icons.Default.WbSunny,
                label = "Tiempo",
                isSelected = currentScreen == HubScreen.WEATHER,
                onClick = { onScreenSelected(HubScreen.WEATHER) }
            )
            NavIconItem(
                icon = Icons.Default.MusicNote,
                label = "Música",
                isSelected = currentScreen == HubScreen.MUSIC,
                onClick = { onScreenSelected(HubScreen.MUSIC) }
            )
            NavIconItem(
                icon = Icons.Default.Alarm,
                label = "Alarmas",
                isSelected = currentScreen == HubScreen.ALARMS_SETTINGS,
                onClick = { onScreenSelected(HubScreen.ALARMS_SETTINGS) }
            )
            NavIconItem(
                icon = Icons.Default.Settings,
                label = "Ajustes",
                isSelected = currentScreen == HubScreen.SETTINGS,
                onClick = { onScreenSelected(HubScreen.SETTINGS) }
            )
        }
    }
}

@Composable
fun PortraitMetricItem(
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

// ==============================================================================
// 1. VERTICAL - RELOJ + CARD DE MÉTRICAS
// ==============================================================================
@Composable
fun PortraitClockView(
    state: HubUiState,
    onToggleRelay: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            AnalogClockView(
                hour = state.clockHour,
                minute = state.clockMinute,
                second = state.clockSecond,
                style = state.clockStyle,
                modifier = Modifier
                    .fillMaxHeight(0.88f)
                    .aspectRatio(1f)
            )
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF16181D)),
            border = BorderStroke(1.dp, Color(0xFF262A34))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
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
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortraitMetricItem(
                        title = "TEMP. INT.",
                        value = String.format(Locale.getDefault(), "%.1f °C", state.temperature),
                        valueColor = Color(0xFF4FC3F7),
                        modifier = Modifier.weight(1f)
                    )
                    PortraitMetricItem(
                        title = "HUMEDAD",
                        value = String.format(Locale.getDefault(), "%.0f %%", state.humidity),
                        valueColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    PortraitMetricItem(
                        title = "EXTERIOR",
                        value = String.format(Locale.getDefault(), "%.1f °C", state.extTemperature),
                        valueColor = Color(0xFFFFD54F),
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = Color(0xFF262A34), thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "PRESIÓN", color = Color(0xFF9E9E9E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(Locale.getDefault(), "%.0f hPa", state.pressure),
                            color = Color.White,
                            fontSize = 20.sp,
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
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = state.isRelayOn, onCheckedChange = onToggleRelay)
                    }
                }
            }
        }
    }
}



// ==============================================================================
// 2. VERTICAL - CLIMA EXTERIOR E INTERIOR APILADOS
// ==============================================================================
@Composable
fun PortraitWeatherView(state: HubUiState) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bloque Exterior
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .weight(1.1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFFFCA28), modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = state.weatherLocationName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${String.format(Locale.getDefault(), "%.1f", state.extTemperature)}°",
                        color = Color.White,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = state.weatherDescription,
                        color = Color(0xFFFFD54F),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Sensación", color = Color.Gray, fontSize = 12.sp)
                        Text(text = "${String.format(Locale.getDefault(), "%.1f", state.extApparentTemp)} °C", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "Viento", color = Color.Gray, fontSize = 12.sp)
                        Text(text = "${String.format(Locale.getDefault(), "%.0f", state.windSpeed)} km/h", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "Lluvia", color = Color.Gray, fontSize = 12.sp)
                        Text(text = "${String.format(Locale.getDefault(), "%.1f", state.precipitation)} mm", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bloque Interior (ESP32)
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .weight(0.9f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF42A5F5), modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Habitación", color = Color(0xFF42A5F5), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "${String.format(Locale.getDefault(), "%.1f", state.temperature)} °C",
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "HUMEDAD", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${String.format(Locale.getDefault(), "%.1f", state.humidity)} %", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "PRESIÓN", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${String.format(Locale.getDefault(), "%.0f", state.pressure)} hPa", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 3. VERTICAL - MÚSICA Y RADIO
// ==============================================================================
@Composable
fun PortraitMusicView(
    state: HubUiState,
    onToggleMusic: () -> Unit
) {
    Surface(
        color = Color(0xFF161616),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFF262626)),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            if (state.musicCoverUrl != null) {
                AsyncImage(
                    model = state.musicCoverUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(180.dp)
                        .background(Color.DarkGray, RoundedCornerShape(20.dp))
                )
            } else {
                Surface(
                    color = Color(0xFF222222),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.size(180.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isRadioActive) Icons.Default.Radio else Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.isRadioActive) {
                    Surface(
                        color = Color(0xFFE53935),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(text = " EN DIRECTO ", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = if (state.isRadioActive) (state.radioName ?: "Radio") else (state.musicTitle ?: "Sin reproducción"),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (state.isRadioActive) "Emisora Online" else (state.musicArtist ?: "Pide música o radio por voz"),
                    color = Color(0xFFB0BEC5),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            IconButton(
                onClick = onToggleMusic,
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.White, CircleShape)
            ) {
                if (state.isMusicLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(36.dp), color = Color.Black, strokeWidth = 3.dp)
                } else {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Reproducir o pausar",
                        tint = Color.Black,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
    }
}

// ==============================================================================
// 4. VERTICAL - ALARMAS Y CONTROL DE BATERÍA
// ==============================================================================
@Composable
fun PortraitAlarmsView(
    state: HubUiState,
    onToggleRelay: (Boolean) -> Unit,
    onConfiguringAlarm: (Boolean) -> Unit,
    onAddAlarm: (hour: Int, minute: Int, repeatDays: List<Int>?, specificDate: String?, label: String?, isReminder: Boolean, isSilent: Boolean, soundUri: String?, soundTitle: String?) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onToggleAlarm: (String, Boolean) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(showAddDialog) {
        onConfiguringAlarm(showAddDialog)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Lista de Alarmas (parte superior)
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .weight(1.4f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Alarmas", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF1E88E5), CircleShape)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir", tint = Color.White)
                    }
                }

                if (state.alarms.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Sin alarmas configuradas.\nPulsa '+' para añadir una.",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.alarms.forEach { alarm ->
                            AlarmRowItem(alarm = alarm, onDelete = onDeleteAlarm, onToggle = onToggleAlarm)
                        }
                    }
                }
            }
        }

        // Tarjeta compacta de Batería y Relé (parte inferior)
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (state.isPhoneCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                        contentDescription = null,
                        tint = if (state.phoneBatteryLevel <= 20) Color.Red else Color(0xFF81C784),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "Batería J6: ${state.phoneBatteryLevel}%", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (state.isRelayOn) "Cargador ON" else "Cargador OFF",
                            color = if (state.isRelayOn) Color(0xFF81C784) else Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
                Switch(checked = state.isRelayOn, onCheckedChange = onToggleRelay)
            }
        }
    }

    if (showAddDialog) {
        AddAlarmOrReminderDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { h, m, repeat, date, msg, isRem, isSilent, soundUri, soundTitle ->
                onAddAlarm(h, m, repeat, date, msg, isRem, isSilent, soundUri, soundTitle)
                showAddDialog = false
            }
        )
    }
}