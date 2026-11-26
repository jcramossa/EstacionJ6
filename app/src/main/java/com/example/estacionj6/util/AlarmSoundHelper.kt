package com.example.estacionj6.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log

data class AlarmSound(
    val title: String,
    val uri: String
)

object AlarmSoundHelper {

    fun getAvailableAlarmSounds(context: Context): List<AlarmSound> {
        val sounds = mutableListOf<AlarmSound>()

        // 1. Añadir el sonido de alarma predeterminado del sistema como primera opción
        val defaultAlarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

        if (defaultAlarmUri != null) {
            val ringtone = RingtoneManager.getRingtone(context, defaultAlarmUri)
            val title = ringtone?.getTitle(context) ?: "Alarma predeterminada"
            sounds.add(AlarmSound(title = "Predeterminado ($title)", uri = defaultAlarmUri.toString()))
        }

        // 2. Consultar tonos de alarma del sistema
        try {
            val ringtoneManager = RingtoneManager(context).apply {
                setType(RingtoneManager.TYPE_ALARM or RingtoneManager.TYPE_NOTIFICATION or RingtoneManager.TYPE_RINGTONE)
            }
            val cursor = ringtoneManager.cursor
            while (cursor != null && cursor.moveToNext()) {
                val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
                val uri = ringtoneManager.getRingtoneUri(cursor.position)?.toString()
                if (!title.isNullOrBlank() && !uri.isNullOrBlank()) {
                    sounds.add(AlarmSound(title = title, uri = uri))
                }
            }
        } catch (e: Exception) {
            Log.e("AlarmSoundHelper", "Error al obtener sonidos del sistema", e)
        }

        if (sounds.isEmpty()) {
            sounds.add(AlarmSound("Sonido básico", "default"))
        }

        return sounds.distinctBy { it.title }
    }

    fun playPreview(context: Context, soundUri: String?): Ringtone? {
        return try {
            val uri = if (!soundUri.isNullOrEmpty() && soundUri != "default") {
                Uri.parse(soundUri)
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            }
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.play()
            ringtone
        } catch (e: Exception) {
            Log.e("AlarmSoundHelper", "Error en previsualización de sonido", e)
            null
        }
    }

    fun startAlarmSound(context: Context, soundUri: String?): MediaPlayer? {
        return try {
            val uri = if (!soundUri.isNullOrEmpty() && soundUri != "default") {
                Uri.parse(soundUri)
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            }
            MediaPlayer().apply {
                setDataSource(context, uri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            Log.e("AlarmSoundHelper", "Error iniciando sonido en bucle con MediaPlayer", e)
            null
        }
    }

    fun stopAlarmSound(mediaPlayer: MediaPlayer?) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
    }
}
