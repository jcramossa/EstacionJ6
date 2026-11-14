package com.example.estacionj6.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.estacionj6.data.model.HubScreen
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.*

class VoiceAssistantManager(private val context: Context) : TextToSpeech.OnInitListener {

    private val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
    private var tts: TextToSpeech? = TextToSpeech(context, this)

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking

    private val _transcript = MutableStateFlow("")
    val transcript: StateFlow<String> = _transcript

    private var modelName = "gemini-1.5-flash-latest"
    private var generativeModel = GenerativeModel(
        modelName = modelName,
        apiKey = "AIzaSyB3LPEmn_4dyOri0-o-TJkz9U7IlhWK8UY"
    )

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("es", "ES")
        }
    }

    fun speak(text: String) {
        Log.e("SH_LOG", "Hub dice: $text")
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun stopSpeaking() {
        tts?.stop()
    }

    fun startListening(onResult: (String) -> Unit) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { _isListening.value = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { _isListening.value = false }
            override fun onError(error: Int) { _isListening.value = false }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                _transcript.value = text
                onResult(text)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                matches?.firstOrNull()?.let { _transcript.value = it }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speechRecognizer.startListening(intent)
    }

    fun processIntent(text: String, onCommand: (AssistantCommand) -> Unit) {
        if (text.isEmpty()) return
        _isThinking.value = true
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.e("SH_LOG", "Pidiendo a $modelName: $text")
                val prompt = """
                    Responde SOLO un JSON con este formato exacto:
                    {
                      "response": "texto breve de confirmación en español",
                      "action": "ALARM_SET" | "MUSIC_PLAY" | "MUSIC_STOP" | "RELAY_ON" | "RELAY_OFF" | "RADIO_PLAY" | "YOUTUBE_PLAY" | "PLEX_PLAY" | "SHOW_CLOCK" | "SHOW_WEATHER" | "SHOW_MUSIC" | "SHOW_ALARMS",
                      "hour": 8,
                      "minute": 30,
                      "label": "mensaje recordatorio o etiqueta",
                      "isReminder": false,
                      "repeatDays": [2,3,4,5,6],
                      "specificDate": "2026-11-20",
                      "query": "búsqueda",
                      "season": 1,
                      "episode": 5
                    }
                    REGLAS DE ALARMA Y RECORDATORIO (ALARM_SET):
                    - Si el usuario dice "recordatorio" o "recuérdame": isReminder=true y pon el motivo en "label".
                    - Si dice día y mes (ej. "el 15 de marzo", "el 4 de abril"): calcula "specificDate" en formato "YYYY-MM-DD". Si el mes es menor al actual (estamos a finales de 2026), asume el año que corresponda.
                    - Si dice "días de la semana", "de lunes a viernes" o "entre semana": pon "repeatDays" como [2,3,4,5,6] (en Calendar de Java: 2=Lunes, 3=Martes, 4=Miércoles, 5=Jueves, 6=Viernes).
                    - Si dice "los fines de semana": repeatDays=[1,7] (1=Domingo, 7=Sábado).
                    - Si dice "todos los días": repeatDays=[1,2,3,4,5,6,7].
                    - Si dice un día concreto recurrente (ej. "todos los martes"): repeatDays=[3] (Domingo=1, Lunes=2, Martes=3, Miércoles=4, Jueves=5, Viernes=6, Sábado=7).
                    - Si no menciona día: se asume para hoy/mañana sin repeatDays ni specificDate.
                    
                    OTRAS REGLAS:
                    - PLEX_PLAY si pide "ver", "película" o "serie" de Plex.
                    - SHOW_WEATHER si pide el tiempo/clima.
                    - SHOW_CLOCK si pide volver al reloj.
                    - SHOW_MUSIC si pide ver la música o reproductor.
                    - SHOW_ALARMS si pide ver alarmas.
                    
                    Frase: "$text"
                """.trimIndent()

                val result = generativeModel.generateContent(prompt)
                val fullText = result.text ?: ""
                Log.e("SH_LOG", "Respuesta IA: $fullText")

                val startIndex = fullText.indexOf("{")
                val endIndex = fullText.lastIndexOf("}")
                
                if (startIndex != -1 && endIndex != -1) {
                    val json = JSONObject(fullText.substring(startIndex, endIndex + 1))
                    val action = json.optString("action", "NONE").uppercase()
                    val spoken = json.optString("response", "Hecho")
                    
                    speak(spoken)
                    
                    when (action) {
                        "ALARM_SET" -> {
                            val h = try { json.get("hour").toString().toInt() } catch(e: Exception) { -1 }
                            val m = try { json.get("minute").toString().toInt() } catch(e: Exception) { 0 }
                            val label = json.optString("label", "").ifEmpty { null }
                            val isRem = json.optBoolean("isReminder", false)
                            val specificDate = json.optString("specificDate", "").ifEmpty { null }
                            val repeatDays = if (json.has("repeatDays")) {
                                val arr = json.optJSONArray("repeatDays")
                                if (arr != null) {
                                    (0 until arr.length()).map { arr.getInt(it) }
                                } else null
                            } else null

                            if (h in 0..23) onCommand(AssistantCommand.AlarmSet(h, m, repeatDays, specificDate, label, isRem))
                        }
                        "MUSIC_PLAY" -> onCommand(AssistantCommand.MusicPlay(json.optString("query", text)))
                        "RADIO_PLAY" -> onCommand(AssistantCommand.RadioPlay(json.optString("query", text)))
                        "YOUTUBE_PLAY" -> onCommand(AssistantCommand.YouTubePlay(json.optString("query", text)))
                        "PLEX_PLAY" -> {
                            val q = json.optString("query", text)
                            val s = json.optInt("season", -1).takeIf { it != -1 }
                            val e = json.optInt("episode", -1).takeIf { it != -1 }
                            onCommand(AssistantCommand.PlexPlay(q, s, e))
                        }
                        "MUSIC_STOP" -> onCommand(AssistantCommand.MusicStop)
                        "RELAY_ON" -> onCommand(AssistantCommand.RelayOn)
                        "RELAY_OFF" -> onCommand(AssistantCommand.RelayOff)
                        "SHOW_CLOCK" -> onCommand(AssistantCommand.Navigate(HubScreen.CLOCK))
                        "SHOW_WEATHER" -> onCommand(AssistantCommand.Navigate(HubScreen.WEATHER))
                        "SHOW_MUSIC" -> onCommand(AssistantCommand.Navigate(HubScreen.MUSIC))
                        "SHOW_ALARMS" -> onCommand(AssistantCommand.Navigate(HubScreen.ALARMS_SETTINGS))
                        else -> onCommand(AssistantCommand.None)
                    }
                } else {
                    throw Exception("No JSON")
                }
            } catch (e: Exception) {
                Log.e("SH_LOG", "IA falló (${e.message}). Usando cerebro de emergencia.")
                val upper = text.uppercase()
                
                when {
                    upper.contains("TIEMPO") || upper.contains("CLIMA") || upper.contains("METEORO") -> {
                        speak("Mostrando el tiempo")
                        onCommand(AssistantCommand.Navigate(HubScreen.WEATHER))
                    }
                    upper.contains("RELOJ") || upper.contains("INICIO") || upper.contains("PANTALLA PRINCIPAL") -> {
                        speak("Volviendo al reloj")
                        onCommand(AssistantCommand.Navigate(HubScreen.CLOCK))
                    }
                    (upper.contains("VER ALARMA") || upper.contains("VER RECORDATORIO") || upper.contains("MIS ALARMAS")) -> {
                        speak("Mostrando alarmas")
                        onCommand(AssistantCommand.Navigate(HubScreen.ALARMS_SETTINGS))
                    }
                    upper.contains("ALARMA") || upper.contains("RECUÉRDAME") -> {
                        // Detección de repetición o días de la semana
                        var repeatDays: List<Int>? = null
                        if (upper.contains("TODOS LOS DÍAS") || upper.contains("CADA DÍA")) {
                            repeatDays = listOf(1, 2, 3, 4, 5, 6, 7)
                        } else if (upper.contains("DÍAS DE LA SEMANA") || upper.contains("DIAS DE LA SEMANA") || upper.contains("LUNES A VIERNES") || upper.contains("ENTRE SEMANA")) {
                            repeatDays = listOf(2, 3, 4, 5, 6)
                        } else if (upper.contains("FIN DE SEMANA") || upper.contains("FINES DE SEMANA")) {
                            repeatDays = listOf(1, 7)
                        } else if (upper.contains("LUNES")) repeatDays = listOf(2)
                        else if (upper.contains("MARTES")) repeatDays = listOf(3)
                        else if (upper.contains("MIÉRCOLES") || upper.contains("MIERCOLES")) repeatDays = listOf(4)
                        else if (upper.contains("JUEVES")) repeatDays = listOf(5)
                        else if (upper.contains("VIERNES")) repeatDays = listOf(6)
                        else if (upper.contains("SÁBADO") || upper.contains("SABADO")) repeatDays = listOf(7)
                        else if (upper.contains("DOMINGO")) repeatDays = listOf(1)

                        // Detección de fecha específica (día y mes)
                        var specificDate: String? = null
                        val monthsMap = mapOf(
                            "ENERO" to 1, "FEBRERO" to 2, "MARZO" to 3, "ABRIL" to 4, "MAYO" to 5, "JUNIO" to 6,
                            "JULIO" to 7, "AGOSTO" to 8, "SEPTIEMBRE" to 9, "OCTUBRE" to 10, "NOVIEMBRE" to 11, "DICIEMBRE" to 12
                        )
                        monthsMap.forEach { (mesNombre, mesNum) ->
                            if (upper.contains(mesNombre)) {
                                val matchDay = "(\\d{1,2})\\s*(?:DE)?\\s*$mesNombre".toRegex().find(upper)
                                    ?: "$mesNombre\\s*(\\d{1,2})".toRegex().find(upper)
                                val day = matchDay?.groupValues?.get(1)?.toIntOrNull()
                                if (day != null) {
                                    val now = Calendar.getInstance()
                                    var year = now.get(Calendar.YEAR)
                                    val currentMonth = now.get(Calendar.MONTH) + 1
                                    if (mesNum < currentMonth || (mesNum == currentMonth && day < now.get(Calendar.DAY_OF_MONTH))) {
                                        year += 1
                                    }
                                    specificDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, mesNum, day)
                                }
                            }
                        }

                        // Extractor de números en palabras (Básico)
                        val wordMap = mapOf(
                            "CERO" to 0, "UNA" to 1, "UNO" to 1, "DOS" to 2, "TRES" to 3, "CUATRO" to 4, "CINCO" to 5,
                            "SEIS" to 6, "SIETE" to 7, "OCHO" to 8, "NUEVE" to 9, "DIEZ" to 10, "ONCE" to 11, "DOCE" to 12,
                            "TRECE" to 13, "CATORCE" to 14, "QUINCE" to 15, "DIECISÉIS" to 16, "DIECISIETE" to 17,
                            "DIECIOCHO" to 18, "DIECINUEVE" to 19, "VEINTE" to 20, "TREINTA" to 30, "CUARENTA" to 40, "CINCUENTA" to 50
                        )
                        
                        val numbers = "\\d+".toRegex().findAll(text).map { it.value.toInt() }.toMutableList()
                        if (numbers.isEmpty()) {
                            val words = text.uppercase().split(" ")
                            var hour = -1
                            var minute = 0
                            words.forEachIndexed { i, word ->
                                wordMap[word]?.let { valNum ->
                                    if (hour == -1) hour = valNum
                                    else if (words.getOrNull(i-1) == "Y" || words.getOrNull(i-1) == "CON") minute += valNum
                                    else if (minute == 0) minute = valNum
                                }
                            }
                            if (hour != -1) { numbers.add(hour); numbers.add(minute) }
                        }

                        val h = numbers.getOrNull(0) ?: 8
                        val m = numbers.getOrNull(1) ?: 0
                        val isRem = upper.contains("RECUÉRDAME") || upper.contains("RECORDATORIO")
                        val cleanLabel = if (isRem) {
                            text.replace("(?i)recuérdame|recordatorio|a las|en|para".toRegex(), "").trim()
                        } else null
                        
                        val confirmation = if (isRem) {
                            "Recordatorio programado a las $h y $m"
                        } else if (repeatDays != null) {
                            "Alarma para días de la semana a las $h y $m"
                        } else if (specificDate != null) {
                            "Alarma para el $specificDate a las $h y $m"
                        } else {
                            "Alarma configurada a las $h y $m"
                        }
                        speak(confirmation)
                        onCommand(AssistantCommand.AlarmSet(h, m, repeatDays, specificDate, cleanLabel, isRem))
                    }
                    upper.contains("RADIO") || upper.contains("EMISORA") -> {
                        val q = text.lowercase().replace("pon la radio", "").replace("pon la emisora", "").replace("radio ", "").trim()
                        speak("Buscando emisora $q")
                        onCommand(AssistantCommand.RadioPlay(q))
                    }
                    upper.contains("QUITAR") || upper.contains("PARAR") || upper.contains("DETENER") || upper.contains("SILENCIO") || upper.contains("PARA LA") -> {
                        speak("Vale, me callo")
                        onCommand(AssistantCommand.MusicStop)
                    }
                    upper.contains("MÚSICA") || upper.contains("PON") -> {
                        val q = text.lowercase().replace("pon ", "").replace("música ", "").trim()
                        if (upper.contains("VIDEO") || upper.contains("YOUTUBE")) {
                            speak("Buscando vídeo de $q")
                            onCommand(AssistantCommand.YouTubePlay(q))
                        } else if (upper.contains("PLEX") || upper.contains("PELÍCULA") || upper.contains("SERIE")) {
                            // Intento extraer temporada y episodio del texto
                            val numbers = "\\d+".toRegex().findAll(text).map { it.value.toInt() }.toList()
                            val s = if (upper.contains("TEMPORADA")) numbers.firstOrNull() else null
                            val e = if (upper.contains("CAPÍTULO") || upper.contains("EPISODIO")) numbers.lastOrNull() else null
                            
                            val q = text.lowercase()
                                .replace("pon ", "")
                                .replace("ver ", "")
                                .replace(" en plex", "")
                                .replace("temporada \\d+".toRegex(), "")
                                .replace("capítulo \\d+".toRegex(), "")
                                .trim()
                                
                            speak("Buscando $q en Plex")
                            onCommand(AssistantCommand.PlexPlay(q, s, e))
                        } else {
                            speak("Buscando $q")
                            onCommand(AssistantCommand.MusicPlay(q))
                        }
                    }
                    upper.contains("ENCIENDE") -> { speak("Encendido"); onCommand(AssistantCommand.RelayOn) }
                    upper.contains("APAGA") -> { speak("Apagado"); onCommand(AssistantCommand.RelayOff) }
                }
            } finally {
                _isThinking.value = false
            }
        }
    }

    fun release() {
        speechRecognizer.destroy()
        tts?.stop()
        tts?.shutdown()
    }

    sealed class AssistantCommand {
        data class Navigate(val screen: HubScreen) : AssistantCommand()
        data class MusicPlay(val query: String) : AssistantCommand()
        data class RadioPlay(val query: String) : AssistantCommand()
        data class YouTubePlay(val query: String) : AssistantCommand()
        data class PlexPlay(val query: String, val season: Int? = null, val episode: Int? = null) : AssistantCommand()
        object MusicStop : AssistantCommand()
        object RelayOn : AssistantCommand()
        object RelayOff : AssistantCommand()
        data class AlarmSet(
            val hour: Int, val minute: Int, 
            val repeatDays: List<Int>? = null,
            val specificDate: String? = null,
            val label: String? = null,
            val isReminder: Boolean = false
        ) : AssistantCommand()
        object None : AssistantCommand()
    }
}
