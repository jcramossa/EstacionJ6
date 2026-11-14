# Nodo 5: Asistente de Voz y Procesamiento de Lenguaje Natural (IA)

Este documento detalla la arquitectura de control por voz del Smart Hub implementada en [`VoiceAssistantManager.kt`](file:///home/jcramossa/AndroidStudioProjects/EstacionJ6/app/src/main/java/com/example/estacionj6/util/VoiceAssistantManager.kt). El sistema cuenta con una arquitectura de doble motor: inferencia neuronal en la nube con **Gemini 1.5 Flash** y un **cerebro de emergencia offline** basado en heurística y expresiones regulares.

---

## 1. Flujo de Trabajo Multimodal de Voz

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant UI as SmartHubDashboard (FAB Mic)
    participant VAM as VoiceAssistantManager
    participant STT as Android SpeechRecognizer
    participant Gemini as Google Gemini 1.5 Flash
    participant Fallback as Cerebro de Emergencia (Regex/NLP)
    participant TTS as Android TextToSpeech
    participant VM as MainViewModel

    Usuario->>UI: Pulsa botón de Micrófono o comando
    UI->>VAM: startListening()
    VAM->>STT: Iniciar captura de audio (es-ES)
    VAM->>VM: isListening = true (Ducking de música a 20%)
    
    Usuario->>STT: Habla ("Pon la película Inception en Plex")
    STT-->>VAM: onResults(transcript: "Pon la película Inception en Plex")
    VAM->>VM: isListening = false, transcript actualizado
    
    VAM->>VAM: processIntent(transcript)
    VAM->>VM: isThinking = true

    alt Conexión disponible y Gemini responde
        VAM->>Gemini: Prompt estructurado solicitando JSON estricto
        Gemini-->>VAM: JSON con action: "PLEX_PLAY", query: "Inception"
    else Fallo de Red o Error en JSON
        VAM->>Fallback: Parser léxico offline por palabras clave y regex
        Fallback-->>VAM: Comando extraído heurísticamente
    end

    VAM->>TTS: speak("Buscando Inception en Plex")
    VAM->>VM: onCommand(AssistantCommand.PlexPlay(...))
    VAM->>VM: isThinking = false
    VM->>VM: Ejecuta acción en hardware o multimedia
```

---

## 2. Reconocimiento y Síntesis de Voz Nativas

### 2.1. Speech-to-Text (STT)
- Utiliza la clase nativa `android.speech.SpeechRecognizer`.
- Configurado con `RecognizerIntent.LANGUAGE_MODEL_FREE_FORM` y localización `es-ES`.
- Implementa `RecognitionListener`:
  - `onReadyForSpeech`: Notifica inicio de captura (`_isListening = true`).
  - `onPartialResults`: Proporciona transcripción en tiempo real mientras el usuario continúa hablando.
  - `onResults`: Extrae la cadena de texto más probable y la entrega a la cadena de procesamiento.

### 2.2. Text-to-Speech (TTS)
- Implementa `TextToSpeech.OnInitListener` fijando el idioma a `Locale("es", "ES")`.
- Responde por voz al usuario con confirmaciones auditivas amigables (`speak(text)` con `TextToSpeech.QUEUE_FLUSH`).

---

## 3. Inferencia Semántica con Gemini 1.5 Flash

Para interpretar órdenes complejas en lenguaje natural sin requerir comandos rígidos, la aplicación utiliza el SDK oficial de Google AI:
- **Modelo**: `gemini-1.5-flash-latest` (optimizado para baja latencia).
- **Prompting de Salida Estructurada**: Se fuerza al modelo a responder exclusivamente un objeto JSON parseable:

```text
Responde SOLO un JSON: {
  "response": "texto de confirmación",
  "action": "ALARM_SET" | "MUSIC_PLAY" | "MUSIC_STOP" | "RELAY_ON" | "RELAY_OFF" | "RADIO_PLAY" | "YOUTUBE_PLAY" | "PLEX_PLAY" | "SHOW_CLOCK" | "SHOW_WEATHER" | "SHOW_MUSIC" | "SHOW_ALARMS",
  "hour": 8,
  "minute": 30,
  "label": "..",
  "isReminder": false,
  "repeatDays": [2,3,4,5,6],
  "specificDate": "2026-11-20",
  "query": "búsqueda",
  "season": 1,
  "episode": 5
}
```

### 3.1. Extracción de Parámetros de Alarmas y Recordatorios
- **Diferenciación Alarma vs Recordatorio**:
  - `isReminder = false`: Alarma clásica (sonido y pantalla completa de sirena animada).
  - `isReminder = true`: Recordatorio con mensaje vocal asociado (`label`), locutado mediante Text-to-Speech cuando se activa.
- **Fecha Específica (`specificDate`)**: Soporta frases como *"Alarma a las 10 y 15 el 24 de diciembre"* $\rightarrow$ calcula `"YYYY-MM-DD"`.
- **Días de la Semana (`repeatDays`)**: Soporta frases como *"Alarma a las 7 y media días de la semana"* $\rightarrow$ genera la lista `[2, 3, 4, 5, 6]` (Lunes a Viernes).

---

## 4. El Cerebro de Emergencia (Motor Offline)

Si la conexión a Internet falla, la cuota de la API de Gemini se agota o la respuesta de la IA no contiene un JSON válido, el bloque `catch` activa un **motor heurístico de emergencia**:

### 4.1. Diccionario de Números y Parseo de Fechas/Días
Mapea números en palabras, meses en español (`ENERO`..`DICIEMBRE`) y días de la semana (`LUNES`..`DOMINGO`, `ENTRE SEMANA`, `FIN DE SEMANA`) para interpretar alarmas de forma autónoma sin conexión.

### 4.2. Despacho Heurístico por Reglas
1. **Alarmas y Recordatorios**:
   Detecta `"ALARMA"` o `"RECUÉRDAME"`.
2. **Radio**:
   Detecta `"RADIO"` o `"EMISORA"`. Limpia conectores habituales (*"pon la radio"*, *"pon la emisora"*) y envía el nombre limpio a Radio-Browser.
3. **Detener Reproducción**:
   Detecta `"QUITAR"`, `"PARAR"`, `"DETENER"`, `"SILENCIO"` o `"PARA LA"`.
4. **Música, Plex y YouTube**:
   Detecta `"MÚSICA"` o `"PON"`. Aplica reglas de desambiguación:
   - Si incluye `"VIDEO"` o `"YOUTUBE"` $\rightarrow$ Comando YouTube.
   - Si incluye `"PLEX"`, `"PELÍCULA"` o `"SERIE"` $\rightarrow$ Extrae con expresiones regulares `temporada \d+` y `capítulo \d+`, despachando a Plex.
   - En cualquier otro caso $\rightarrow$ Despacha a Navidrome.
5. **Relé Domótico**:
   Detecta `"ENCIENDE"` $\rightarrow$ `RelayOn`; `"APAGA"` $\rightarrow$ `RelayOff`.

---

## 5. Jerarquía de Comandos (`AssistantCommand`)

Los comandos resultantes se encapsulan en una jerarquía tipada segura mediante una `sealed class`:

```kotlin
sealed class AssistantCommand {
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
```
Esto permite al `MainViewModel` consumir cada intención con un bloque `when` exhaustivo y sin riesgo de excepciones de tipo en tiempo de ejecución.
