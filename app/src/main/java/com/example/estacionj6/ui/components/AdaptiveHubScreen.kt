package com.example.estacionj6.ui.components

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.media3.common.Player
import com.example.estacionj6.data.model.HubScreen
import com.example.estacionj6.data.model.HubUiState

@Composable
fun AdaptiveHubScreen(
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
    player: Player
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLandscape) {
            SmartHubDashboard(
                state = state,
                onNavigate = onNavigate,
                onUserInteraction = onUserInteraction,
                onToggleRelay = onToggleRelay,
                onManualWake = onManualWake,
                onVoiceMicClick = onVoiceMicClick,
                onToggleMusic = onToggleMusic,
                onConfiguringAlarm = onConfiguringAlarm,
                onAddAlarm = onAddAlarm,
                onDeleteAlarm = onDeleteAlarm,
                onToggleAlarm = onToggleAlarm,
                onDismissAlarm = onDismissAlarm,
                player = player
            )
        } else {
            PortraitHubDashboard(
                state = state,
                onToggleRelay = onToggleRelay,
                onUserInteraction = onUserInteraction
            )

            // Mantener el velo de atenuación AMOLED también en vertical
            val dimAlpha by animateFloatAsState(
                targetValue = if (state.isDimmed) 0.98f else 0f,
                animationSpec = tween(durationMillis = 600),
                label = "portraitDimAlpha"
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

            // Mantener la alarma disparada visible aunque el J6 esté en vertical
            if (state.isAlarmFiring) {
                AlarmFiringOverlay(
                    message = state.firingAlarmLabel,
                    onDismiss = onDismissAlarm
                )
            }
        }
    }
}