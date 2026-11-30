package com.example.estacionj6.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.Arrangement
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.estacionj6.data.model.Alarm
import com.example.estacionj6.data.model.ClockStyle as DataModelClockStyle
import com.example.estacionj6.data.model.HubScreen
import com.example.estacionj6.data.model.HubUiState
import com.example.estacionj6.util.AlarmSound
import com.example.estacionj6.util.AlarmSoundHelper
import java.util.*

@Composable
fun LandScapeHubDashboard(
    state: HubUiState,
    onNavigate: (HubScreen) -> Unit = {},
    onUserInteraction: () -> Unit = {},
    onToggleRelay: (Boolean) -> Unit,
    onManualWake: () -> Unit,
    onVoiceMicClick: () -> Unit,
    onToggleMusic: () -> Unit,
    onConfiguringAlarm: (Boolean) -> Unit = {},
    onAddAlarm: (hour: Int, minute: Int, repeatDays: List<Int>?, specificDate: String?, label: String?, isReminder: Boolean, isSilent: Boolean, soundUri: String?, soundTitle: String?) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onDeleteAlarm: (String) -> Unit,
    onToggleAlarm: (String, Boolean) -> Unit,
    onDismissAlarm: () -> Unit,
    player: Player? = null,
    onSelectClockStyle: (DataModelClockStyle) -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onUserInteraction() },
                    onDoubleTap = { onManualWake() }
                )
            }
    ) {
        // Fondo radial elegante
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(colors = listOf(Color(0xFF141414), Color.Black), radius = 1200f))
        )

        // Banner superior si hay error de red/servicios
        state.error?.let { errorMsg ->
            Surface(
                color = Color.Red.copy(alpha = 0.9f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.WifiOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = errorMsg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Layout de Pantalla Completa: Barra Lateral Compacta (64dp) + Contenido Máximo
        Row(modifier = Modifier.fillMaxSize()) {
            LandScapeLeftNavBar(
                currentScreen = state.currentScreen,
                onScreenSelected = { screen ->
                    onUserInteraction()
                    onNavigate(screen)
                }
            )

            // Contenedor principal con paddings muy ajustados para llenar toda la pantalla
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = state.currentScreen,
                    transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
                    label = "HubScreenAnimation"
                ) { screen ->
                    when (screen) {
                        HubScreen.CLOCK -> ClockScreenView(state = state)
                        HubScreen.WEATHER -> WeatherScreenView(state = state)
                        HubScreen.MUSIC -> MusicScreenView(state = state, onToggleMusic = onToggleMusic)
                        HubScreen.ALARMS_SETTINGS -> AlarmsSettingsScreenView(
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
        }

        // Transcripción de voz emergente
        state.voiceTranscript?.let { text ->
            if (state.isListening || text.isNotEmpty()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = text,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Botón Flotante (FAB) de micrófono para asistente de voz
        FloatingActionButton(
            onClick = onVoiceMicClick,
            containerColor = if (state.isListening) Color.Red else Color(0xFF1E88E5),
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp)
                .size(54.dp)
        ) {
            Icon(
                imageVector = if (state.isListening) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = "Asistente de Voz",
                modifier = Modifier.size(28.dp)
            )
        }

        // Overlay de atenuación / apagado de pantalla AMOLED (98% negro absoluto)
        val dimAlpha by animateFloatAsState(
            targetValue = if (state.isDimmed) 0.98f else 0f,
            animationSpec = tween(durationMillis = 600),
            label = "dimAlpha"
        )
        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = dimAlpha }
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onUserInteraction() },
                            onDoubleTap = { onManualWake() }
                        )
                    }
            )
        }

        // Overlay a pantalla completa si la alarma está sonando
        if (state.isAlarmFiring) {
            AlarmFiringOverlay(
                message = state.firingAlarmLabel,
                onDismiss = onDismissAlarm
            )
        }
    }
}

// ==============================================================================
// 1. BARRA DE NAVEGACIÓN LATERAL COMPACTA
// ==============================================================================
@Composable
fun LandScapeLeftNavBar(
    currentScreen: HubScreen,
    onScreenSelected: (HubScreen) -> Unit
) {
    Surface(
        color = Color(0xFF101010),
        shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp),
        modifier = Modifier
            .fillMaxHeight()
            .width(66.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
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
fun NavIconItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                color = if (isSelected) Color(0xFF1E88E5) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color.White else Color.Gray,
            modifier = Modifier.size(26.dp)
        )
    }
}

// ==============================================================================
// 2. PANTALLA 1: RELOJ & DESPERTADOR (DISEÑO HORIZONTAL PANORÁMICO)
// ==============================================================================
@Composable
fun ClockScreenView(state: HubUiState) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // PANEL IZQUIERDO: HORA COLOSAL Y FECHA (Ocupa el ~58% del ancho)
        Column(
            modifier = Modifier
                .weight(1.4f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = state.currentTime,
                fontSize = 132.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = (-6).sp,
                lineHeight = 120.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = state.currentDate,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFCFD8DC),
                maxLines = 1
            )
        }

        // PANEL DERECHO: PRÓXIMA ALARMA Y AMBIENTE (Ocupa el ~42% del ancho)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Tarjeta de Próxima Alarma
            Surface(
                color = if (state.nextAlarmFormatted != null) Color(0xFF142416) else Color(0xFF181818),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (state.nextAlarmFormatted != null) Color(0xFF4CAF50).copy(alpha = 0.6f) else Color(0xFF2C2C2C)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        tint = if (state.nextAlarmFormatted != null) Color(0xFF81C784) else Color.Gray,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "PRÓXIMA ALARMA",
                            color = if (state.nextAlarmFormatted != null) Color(0xFF81C784) else Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = state.nextAlarmFormatted ?: "Sin alarmas activas",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Tarjeta de Ambiente & Batería
            Surface(
                color = Color(0xFF181818),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF2C2C2C)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Temperatura Habitación e Intemperie
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Interior
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF42A5F5), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${String.format(Locale.getDefault(), "%.1f", state.temperature)} °C",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Exterior
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFFCA28), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${String.format(Locale.getDefault(), "%.1f", state.extTemperature)} °C",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Batería del teléfono J6
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isPhoneCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                                contentDescription = null,
                                tint = if (state.phoneBatteryLevel <= 20) Color.Red else Color(0xFF81C784),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Batería ${state.phoneBatteryLevel}%",
                                color = Color(0xFFCFD8DC),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = if (state.isRelayOn) "Cargador ON" else "Cargador OFF",
                            color = if (state.isRelayOn) Color(0xFF81C784) else Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 3. PANTALLA 2: CLIMA & AMBIENTE (LLENADO TOTAL)
// ==============================================================================
@Composable
fun WeatherScreenView(state: HubUiState) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Bloque Exterior (Pronóstico Web)
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Cabecera: Localidad
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFFFCA28), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.weatherLocationName,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Temperatura Exterior Enorme y Estado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${String.format(Locale.getDefault(), "%.1f", state.extTemperature)}°",
                        color = Color.White,
                        fontSize = 66.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 66.sp
                    )
                    Text(
                        text = state.weatherDescription,
                        color = Color(0xFFFFD54F),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Fila de datos secundarios: Sensación, Viento, Lluvia
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Sensación", color = Color.Gray, fontSize = 12.sp)
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.1f", state.extApparentTemp)} °C",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(text = "Viento", color = Color.Gray, fontSize = 12.sp)
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.0f", state.windSpeed)} km/h ${state.windDirection}",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(text = "Lluvia", color = Color.Gray, fontSize = 12.sp)
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.1f", state.precipitation)} mm",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Bloque Interior (Habitación - Sensores AHT20 y BMP280 del ESP32)
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF42A5F5), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Habitación",
                        color = Color(0xFF42A5F5),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(text = "TEMPERATURA", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${String.format(Locale.getDefault(), "%.1f", state.temperature)} °C",
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 44.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "HUMEDAD", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.1f", state.humidity)} %",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(text = "PRESIÓN", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${String.format(Locale.getDefault(), "%.0f", state.pressure)} hPa",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 4. PANTALLA 3: MÚSICA & RADIO (ESPACIO OPTIMIZADO)
// ==============================================================================
@Composable
fun MusicScreenView(
    state: HubUiState,
    onToggleMusic: () -> Unit
) {
    Surface(
        color = Color(0xFF161616),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFF262626)),
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Carátula del Álbum o Icono de Radio
            if (state.musicCoverUrl != null) {
                AsyncImage(
                    model = state.musicCoverUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(145.dp)
                        .background(Color.DarkGray, RoundedCornerShape(18.dp))
                )
            } else {
                Surface(
                    color = Color(0xFF222222),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.size(145.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isRadioActive) Icons.Default.Radio else Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
            }

            // Datos de la Pista y Controles de Reproducción Grandes
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    if (state.isRadioActive) {
                        Surface(
                            color = Color(0xFFE53935),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = " EN DIRECTO ",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = if (state.isRadioActive) (state.radioName ?: "Radio") else (state.musicTitle ?: "Sin reproducción"),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (state.isRadioActive) "Emisora Online" else (state.musicArtist ?: "Pide música o radio por voz"),
                        color = Color(0xFFB0BEC5),
                        fontSize = 19.sp,
                        maxLines = 1
                    )
                }

                // Botón Play/Pausa Táctil Gigante
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .size(76.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        if (state.isMusicLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = Color.Black,
                                strokeWidth = 3.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Reproducir o pausar",
                                tint = Color.Black,
                                modifier = Modifier.size(46.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))
                    Text(
                        text = if (state.isPlaying) "Reproduciendo ahora" else "En pausa",
                        color = if (state.isPlaying) Color(0xFF81C784) else Color.Gray,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ==============================================================================
// 5. PANTALLA 4: ALARMAS & GESTIÓN DE BATERÍA/RELÉ
// ==============================================================================
@Composable
fun AlarmsSettingsScreenView(
    state: HubUiState,
    onToggleRelay: (Boolean) -> Unit,
    onConfiguringAlarm: (Boolean) -> Unit = {},
    onAddAlarm: (hour: Int, minute: Int, repeatDays: List<Int>?, specificDate: String?, label: String?, isReminder: Boolean, isSilent: Boolean, soundUri: String?, soundTitle: String?) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onToggleAlarm: (String, Boolean) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    // Notificar al ViewModel para suspender timers mientras el diálogo esté abierto
    LaunchedEffect(showAddDialog) {
        onConfiguringAlarm(showAddDialog)
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Columna Izquierda: Lista de Alarmas
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Alarmas y Recordatorios",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF1E88E5), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir manualmente",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (state.alarms.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay alarmas configuradas.\nPulsa el botón '+' o di:\n\"Alarma a las 8 y 30\"",
                            color = Color.Gray,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.alarms.forEach { alarm ->
                            AlarmRowItem(
                                alarm = alarm,
                                onDelete = onDeleteAlarm,
                                onToggle = onToggleAlarm
                            )
                        }
                    }
                }
            }
        }

        // Columna Derecha: Batería y Relé del Cargador
        Surface(
            color = Color(0xFF161616),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Batería y Cargador",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                // Nivel de Batería Grande
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (state.isPhoneCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                        contentDescription = null,
                        tint = if (state.phoneBatteryLevel <= 20) Color.Red else Color(0xFF81C784),
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${state.phoneBatteryLevel}%",
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (state.isPhoneCharging) "Cargando activamente" else "En batería",
                            color = Color(0xFFB0BEC5),
                            fontSize = 14.sp
                        )
                    }
                }

                // Switch Manual de Relé
                Surface(
                    color = Color(0xFF202020),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Cargador (Relé)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (state.isRelayOn) "Activado (ON)" else "Apagado (OFF)",
                                color = if (state.isRelayOn) Color(0xFF81C784) else Color.Gray,
                                fontSize = 13.sp
                            )
                        }

                        Switch(
                            checked = state.isRelayOn,
                            onCheckedChange = onToggleRelay,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF4CAF50),
                                checkedTrackColor = Color(0xFF4CAF50).copy(alpha = 0.5f)
                            )
                        )
                    }
                }

                Text(
                    text = "Protección automática: Carga al <=20% y corta al >=80% para alargar la batería del J6.",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                )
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

@Composable
fun AlarmRowItem(
    alarm: Alarm,
    onDelete: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit
) {
    Surface(
        color = Color(0xFF222222),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute),
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = if (alarm.isReminder) Color(0xFF1565C0) else Color(0xFF37474F),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (alarm.isReminder) " Recordatorio " else " Alarma ",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Días o fecha
                val scheduleText = when {
                    alarm.repeatDays != null -> {
                        val daysMap = mapOf(1 to "D", 2 to "L", 3 to "M", 4 to "X", 5 to "J", 6 to "V", 7 to "S")
                        "Días: " + alarm.repeatDays.joinToString(", ") { daysMap[it] ?: "" }
                    }
                    alarm.specificDate != null -> "Fecha: ${alarm.specificDate}"
                    else -> "Una vez"
                }
                Text(text = scheduleText, color = Color.Gray, fontSize = 12.sp)

                alarm.label?.let {
                    Text(text = it, color = Color(0xFF90CAF9), fontSize = 13.sp, maxLines = 1)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onDelete(alarm.id) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { onToggle(alarm.id, it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF1E88E5))
                )
            }
        }
    }
}

// ==============================================================================
// 6. OVERLAY DE ALARMA DISPARADA (PANTALLA COMPLETA)
// ==============================================================================
@Composable
fun AlarmFiringOverlay(message: String?, onDismiss: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "alarm")
    val color by infiniteTransition.animateColor(
        initialValue = Color.Red.copy(alpha = 0.7f),
        targetValue = Color.Black.copy(alpha = 0.95f),
        animationSpec = infiniteRepeatable(animation = tween(400), repeatMode = RepeatMode.Reverse),
        label = "alarmColor"
    )
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(400), repeatMode = RepeatMode.Reverse),
        label = "alarmScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(120.dp)
                    .scale(scale)
            )

            if (message != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Red),
                modifier = Modifier.size(220.dp, 75.dp),
                shape = RoundedCornerShape(38.dp)
            ) {
                Text(text = "DETENER", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

// ==============================================================================
// 7. DIÁLOGO PARA AÑADIR ALARMAS Y RECORDATORIOS MANUALMENTE
// ==============================================================================
@Composable
fun AddAlarmOrReminderDialog(
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int, repeatDays: List<Int>?, specificDate: String?, label: String?, isReminder: Boolean, isSilent: Boolean, soundUri: String?, soundTitle: String?) -> Unit
) {
    var isReminder by remember { mutableStateOf(false) }
    var hour by remember { mutableIntStateOf(8) }
    var minute by remember { mutableIntStateOf(0) }
    var labelText by remember { mutableStateOf("") }
    // repeatType: 0=Una vez, 1=L-V, 2=Todos los días, 3=Fecha específica
    var repeatType by remember { mutableIntStateOf(0) }
    // Fecha específica (para repeatType == 3)
    var specificDay by remember { mutableIntStateOf(1) }
    var specificMonth by remember { mutableIntStateOf(1) }
    // Sonido
    var isSilent by remember { mutableStateOf(false) }
    var selectedSound by remember { mutableStateOf<AlarmSound?>(null) }
    var showSoundPicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1E1E1E),
            border = BorderStroke(1.dp, Color(0xFF333333))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Cabecera: Título y Selector de Tipo (Alarma vs Recordatorio)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isReminder) "Nuevo Recordatorio" else "Nueva Alarma",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isReminder,
                            onClick = { isReminder = false },
                            label = { Text("⏰ Alarma", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF1E88E5),
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = isReminder,
                            onClick = { isReminder = true },
                            label = { Text("🔔 Recordatorio", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF1E88E5),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cuerpo: Dos columnas horizontales
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Columna Izquierda: Selector táctil de Hora y Minuto
                    Surface(
                        color = Color(0xFF141414),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF2C2C2C)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "HORA",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Horas
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(
                                        onClick = { hour = (hour + 1) % 24 },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir hora", tint = Color.White)
                                    }
                                    Text(
                                        text = String.format(Locale.getDefault(), "%02d", hour),
                                        color = Color.White,
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { hour = if (hour == 0) 23 else hour - 1 },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Bajar hora", tint = Color.White)
                                    }
                                }

                                Text(
                                    text = ":",
                                    color = Color.White,
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )

                                // Minutos
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(
                                        onClick = { minute = (minute + 5) % 60 },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir minuto", tint = Color.White)
                                    }
                                    Text(
                                        text = String.format(Locale.getDefault(), "%02d", minute),
                                        color = Color.White,
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { minute = if (minute < 5) 55 else minute - 5 },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Bajar minuto", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    // Columna Derecha: Frecuencia, Fecha, Sonido y Mensaje
                    Column(
                        modifier = Modifier.weight(1.3f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Repetición — fila 1
                        Column {
                            Text(text = "Cuándo", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                FilterChip(
                                    selected = repeatType == 0,
                                    onClick = { repeatType = 0 },
                                    label = { Text("Una vez", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = repeatType == 1,
                                    onClick = { repeatType = 1 },
                                    label = { Text("Lun-Vie", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = repeatType == 2,
                                    onClick = { repeatType = 2 },
                                    label = { Text("Todos", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = repeatType == 3,
                                    onClick = { repeatType = 3 },
                                    label = { Text("Fecha", fontSize = 10.sp) }
                                )
                            }
                        }

                        // Selector de Día y Mes (sólo visible cuando repeatType == 3)
                        if (repeatType == 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Día
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Día", color = Color.Gray, fontSize = 10.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { specificDay = if (specificDay <= 1) 31 else specificDay - 1 },
                                            modifier = Modifier.size(26.dp)
                                        ) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.White) }
                                        Text(
                                            text = "%02d".format(specificDay),
                                            color = Color.White,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = { specificDay = if (specificDay >= 31) 1 else specificDay + 1 },
                                            modifier = Modifier.size(26.dp)
                                        ) { Icon(Icons.Default.KeyboardArrowUp, null, tint = Color.White) }
                                    }
                                }
                                Text("/", color = Color.Gray, fontSize = 18.sp)
                                // Mes
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Mes", color = Color.Gray, fontSize = 10.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { specificMonth = if (specificMonth <= 1) 12 else specificMonth - 1 },
                                            modifier = Modifier.size(26.dp)
                                        ) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.White) }
                                        Text(
                                            text = "%02d".format(specificMonth),
                                            color = Color.White,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = { specificMonth = if (specificMonth >= 12) 1 else specificMonth + 1 },
                                            modifier = Modifier.size(26.dp)
                                        ) { Icon(Icons.Default.KeyboardArrowUp, null, tint = Color.White) }
                                    }
                                }
                            }
                        }

                        // Sonido / Silencio
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !isSilent,
                                onClick = { isSilent = false },
                                label = { Text("🔊 Con sonido", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF37474F),
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = isSilent,
                                onClick = {
                                    isSilent = true
                                    selectedSound = null
                                },
                                label = { Text("🔇 Silenciosa", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF37474F),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }

                        // Selector de tono (solo si no es silenciosa)
                        if (!isSilent) {
                            OutlinedButton(
                                onClick = { showSoundPicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFF1E88E5)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = Color(0xFF90CAF9),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = selectedSound?.title ?: "Elegir tono...",
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        // Mensaje / Etiqueta
                        OutlinedTextField(
                            value = labelText,
                            onValueChange = { labelText = it },
                            label = { Text(if (isReminder) "Mensaje del recordatorio *" else "Etiqueta (opcional)", fontSize = 11.sp) },
                            placeholder = { Text(if (isReminder) "Ej. Tomar medicación" else "Ej. Despertar", fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF1E88E5),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFF1E88E5),
                                unfocusedLabelColor = Color.Gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Fila Inferior: Botones Cancelar y Guardar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar", color = Color.Gray, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val year = Calendar.getInstance().get(Calendar.YEAR)
                            val repeatDays: List<Int>?
                            val specificDate: String?
                            when (repeatType) {
                                1 -> { repeatDays = listOf(2, 3, 4, 5, 6); specificDate = null }
                                2 -> { repeatDays = listOf(1, 2, 3, 4, 5, 6, 7); specificDate = null }
                                3 -> { repeatDays = null; specificDate = "%04d-%02d-%02d".format(year, specificMonth, specificDay) }
                                else -> { repeatDays = null; specificDate = null }
                            }
                            val msg = labelText.trim().ifEmpty { null }
                            onConfirm(hour, minute, repeatDays, specificDate, msg, isReminder, isSilent, selectedSound?.uri, selectedSound?.title)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                        enabled = !isReminder || labelText.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }

    // Selector de tono del móvil
    if (showSoundPicker) {
        SoundPickerDialog(
            onDismiss = { showSoundPicker = false },
            onSelect = { sound ->
                selectedSound = sound
                showSoundPicker = false
            }
        )
    }
}

// ==============================================================================
// 8. SELECTOR DE TONO DEL MÓVIL
// ==============================================================================
@Composable
fun SoundPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (AlarmSound) -> Unit
) {
    // La lista de sonidos se obtiene al abrir el diálogo
    val context = androidx.compose.ui.platform.LocalContext.current
    val sounds = remember { AlarmSoundHelper.getAvailableAlarmSounds(context) }
    var previewRingtone by remember { mutableStateOf<android.media.Ringtone?>(null) }

    // Liberar preview al cerrar
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { previewRingtone?.stop() }
    }

    Dialog(
        onDismissRequest = {
            previewRingtone?.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.80f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF1E1E1E),
            border = BorderStroke(1.dp, Color(0xFF333333))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Elegir tono",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    sounds.forEach { sound ->
                        Surface(
                            color = Color(0xFF262626),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sound.title,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                                Row {
                                    // Botón de preescucha
                                    IconButton(
                                        onClick = {
                                            previewRingtone?.stop()
                                            previewRingtone = AlarmSoundHelper.playPreview(context, sound.uri)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.PlayArrow,
                                            contentDescription = "Escuchar",
                                            tint = Color(0xFF90CAF9),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    // Botón de seleccionar
                                    IconButton(
                                        onClick = {
                                            previewRingtone?.stop()
                                            onSelect(sound)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Seleccionar",
                                            tint = Color(0xFF81C784),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        previewRingtone?.stop()
                        onDismiss()
                    }) {
                        Text("Cancelar", color = Color.Gray)
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 9. PANTALLA 6: AJUSTES
// ==============================================================================
@Composable
fun SettingsScreenView(
    selectedStyle: DataModelClockStyle,
    onSelectClockStyle: (DataModelClockStyle) -> Unit
){
    Surface(
        color = Color(0xFF161616),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFF262626)),
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ){
            Text(
                text = "Modelo de reloj analógico",
                color = Color(0xFFb0beb5),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row (
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DataModelClockStyle.entries.forEach { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = { onSelectClockStyle(style)},
                        label = { Text(style.displayName, fontSize = 13.sp)},
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1e88E5),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}
