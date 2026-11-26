# Documentación Técnica: Estación J6 (Smart Hub Kiosk)

Bienvenido a la documentación técnica oficial de la aplicación **EstacionJ6**, una solución integral diseñada para convertir un smartphone Android (Samsung Galaxy J6) en un panel de control domótico y multimedia de pared siempre encendido (24/7).

Toda la documentación detallada está organizada de forma modular en este directorio:

---

## 📑 Índice de Módulos y Documentos

| Módulo | Documento | Descripción Temática |
| :---: | :--- | :--- |
| **00** | [**Mapa Mental Global**](./00_MAPA_MENTAL.md) | Diagrama conceptual general en Mermaid y mapa jerárquico de nodos de la app. |
| **01** | [**Arquitectura Base y Modo Kiosk**](./01_ARQUITECTURA_Y_KIOSK.html) | Inmersión total de pantalla, flags Always-On, trampas anti-minimización (`onUserLeaveHint`, bloqueo `onBackPressed`) y ciclo de vida de la Activity. |
| **02** | [**Gestión de Estado y ViewModel**](./02_GESTION_ESTADO_Y_VIEWMODEL.html) | Patrón UDF, modelo inmutable `HubUiState`, bucle de reloj (1s), sondeo de sensores (5s), ducking de audio y despertar manual táctil. |
| **03** | [**Domótica IoT, Sensores y Batería**](./03_DOMOTICA_IOT_Y_BATERIA.html) | Integración REST con microcontrolador ESP32 (ESPHome .13), telemetría AHT20/BMP280, radar mmWave LD2410 y algoritmo de protección de batería (histéresis 20%-80%). |
| **04** | [**Multimedia, Audio y Streaming**](./04_MULTIMEDIA_STREAMING.html) | Jetpack Media3 (ExoPlayer), streaming privado con Navidrome (Subsonic API MD5/Salt), sintonización Radio-Browser, catálogo Plex y YouTube. |
| **05** | [**Asistente de Voz e Inteligencia Artificial**](./05_ASISTENTE_VOZ_E_IA.html) | Pipeline multimodal: SpeechRecognizer (STT) + TextToSpeech (TTS) + Google Gemini 1.5 Flash (JSON estructurado) con cerebro de emergencia offline heurístico. |
| **06** | [**Meteorología y Geolocalización**](./06_METEOROLOGIA_Y_GEOLOCALIZACION.html) | Detección de coordenadas por GPS/Red móvil, geocodificación inversa con Geocoder y conexión a Open-Meteo REST API con mapeo de códigos WMO. |
| **07** | [**Interfaz Gráfica Jetpack Compose**](./07_INTERFAZ_UI_JETPACK_COMPOSE.html) | Cuadrícula horizontal optimizada para pantalla apaisada, cards modulares, overlays reactivos (atenuación inteligente, alarma pulsante de emergencia y transcripción). |
| **08** | [**Evaluación Crítica y Plan de Mejoras**](./08_EVALUACION_CRITICA_Y_MEJORAS.html) | Auditoría de seguridad (claves y tokens hardcodeados), prevención de quemado de panel Super AMOLED (Pixel Shifting), migración a Hilt y persistencia con Room. |

---

## 🧭 Mapa Mental Rápido

```mermaid
flowchart TD
    App["Estación J6 (Smart Hub)"]
    
    App --> Kiosk["1. Kiosk & Sistema<br/>(Pantalla completa, Anti-escape)"]
    App --> VM["2. Estado & ViewModel<br/>(HubUiState, Loops concurrentes)"]
    App --> IoT["3. IoT & Batería<br/>(ESP32, LD2410, Carga 20-80%)"]
    App --> Media["4. Streaming Multimedia<br/>(ExoPlayer, Navidrome, Plex, Radio)"]
    App --> AI["5. Voz & Gemini IA<br/>(STT/TTS, JSON parsing, Fallback)"]
    App --> Weather["6. Clima & Geoposición<br/>(Open-Meteo, Geocoder, WMO)"]
    App --> UI["7. Interfaz Compose<br/>(Layout apaisado, Overlays, Animaciones)"]
    App --> Audit["8. Seguridad & Mejoras<br/>(Auditoría, AMOLED Burn-In, Hilt)"]
```

---

## 🛠️ Stack Tecnológico Utilizado

- **Lenguaje**: Kotlin 2.0+
- **Interfaz Declarativa**: Jetpack Compose (BOM 2024.02.00) + Material 3
- **Reproducción Audiovisual**: Jetpack Media3 (ExoPlayer 1.2.1)
- **Networking**: Retrofit 2.9.0 + OkHttp 4.12.0 con Logging Interceptor
- **Inteligencia Artificial**: Google AI Client SDK (Gemini 1.5 Flash)
- **Procesamiento de Imágenes**: Coil Compose 2.6.0
- **Serialización**: Gson 2.9.0
- **Servicios Externos**: ESPHome REST API, Open-Meteo API, Radio-Browser API, Navidrome Subsonic API, Plex Media Server API.
