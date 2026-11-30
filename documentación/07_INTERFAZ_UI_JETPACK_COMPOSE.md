# Nodo 7: Interfaz Gráfica con Jetpack Compose (Smart Display Glanceable)

Este documento analiza la construcción de la interfaz visual en Jetpack Compose implementada en [`LandScapeHubDashboard.kt`](file:///home/jcramossa/AndroidStudioProjects/EstacionJ6/app/src/main/java/com/example/estacionj6/ui/components/SmartHubDashboard.kt). La interfaz ha sido diseñada para optimizar la legibilidad a distancia (1 a 2 metros) sobre el panel de 5,6 pulgadas del dispositivo Samsung Galaxy J6 en posición apaisada (*Landscape*).

---

## 1. Arquitectura de Pantallas Dedicadas (*Glanceable Screens*)

Para resolver el problema de sobrecarga y falta de legibilidad de la vista única anterior, la interfaz se divide en **4 pantallas especializadas** con tipografía extra grande, accesibles mediante iconos táctiles en barra lateral y comandos de voz:

```mermaid
flowchart LR
    subgraph Navigation["Barra de Navegación Lateral (76dp)"]
        N1["⏰ Reloj (CLOCK)"]
        N2["⛅ Tiempo (WEATHER)"]
        N3["🎵 Música (MUSIC)"]
        N4["🔔 Alarmas (ALARMS_SETTINGS)"]
    end

    subgraph Views["Pantallas Especializadas (Transición Suave)"]
        V1["ClockScreenView:<br/>Hora 118sp, Próxima Alarma, Píldora Ambiental"]
        V2["WeatherScreenView:<br/>Exterior 58sp + Interior Habitación 38sp"]
        V3["MusicScreenView:<br/>Carátula 130dp, Play Gigante 72dp"]
        V4["AlarmsSettingsScreenView:<br/>Horas 24sp, Control de Batería y Relé"]
    end

    N1 --> V1
    N2 --> V2
    N3 --> V3
    N4 --> V4
```

---

## 2. Detalle de Pantallas Especializadas

### 2.1. Pantalla 1: Reloj & Despertador (`ClockScreenView` - Home)
- **Hora Gigante**: Tipografía de `118.sp` con peso `FontWeight.ExtraBold` y espaciado comprimido (`letterSpacing = -4.sp`), optimizada para lectura nocturna inmediata a 2 metros sin esfuerzo visual.
- **Fecha Completa**: Texto de `22.sp` en tono gris claro contrastado (`#B0BEC5`).
- **Badge Destacado de Próxima Alarma**: Píldora visual en verde oscuro con borde verde suave que indica la alarma o recordatorio inminente (ej. `⏰ Alarma: Mañana 07:30 (Trabajo)` o `Sin alarmas activadas`).
- **Píldora Ambiental Mínima**: Resumen condensado con temperatura de la habitación (`🏠 21.5 °C`), temperatura exterior (`⛅ 18.2 °C`) y porcentaje de batería del teléfono.

### 2.2. Pantalla 2: Tiempo & Clima (`WeatherScreenView`)
Estructurada en dos tarjetas simétricas amplias:
1. **Exterior (Open-Meteo)**:
   - Nombre de localidad (`20.sp`).
   - Temperatura exterior gigante (`58.sp`) con descripción climática y emoji.
   - Datos secundarios en fuentes de `15.sp`: Sensación térmica, velocidad/rumbo del viento y precipitación acumulada en milímetros.
2. **Interior de la Habitación (ESP32 - AHT20/BMP280)**:
   - Temperatura interior prominente (`38.sp`).
   - Humedad relativa (`20.sp`) y presión barométrica (`20.sp`).

### 2.3. Pantalla 3: Música & Radio (`MusicScreenView`)
- **Carátula Ampliada**: Imagen de `130x130 dp` procesada con Coil (`AsyncImage`) con esquinas redondeadas, o icono de radio/música si no hay carátula disponible.
- **Insignia "EN DIRECTO"**: Etiqueta roja destacada cuando se sintoniza una emisora de Radio-Browser.
- **Tipografía**: Título en `24.sp` negrita y artista/emisora en `17.sp`.
- **Botón de Transporte Gigante**: Pulsador circular de `72.dp` blanco de alto contraste con icono de `42.dp`, fácilmente operable al despertar.

### 2.4. Pantalla 4: Alarmas, Batería & Relé (`AlarmsSettingsScreenView`)
- **Columna de Alarmas**: Lista con scroll vertical independiente. Cada elemento muestra la hora en `24.sp`, interruptor táctil generoso y botón de eliminación rápida.
- **Columna de Batería & Cargador**:
  - Porcentaje de batería en `32.sp` con icono adaptativo (verde/rojo).
  - Interruptor manual del Relé del ESP32 con estado en tiempo real.
  - Explicación de la regla de protección activa (carga automática $\le 20\%$ y corte $\ge 80\%$).

---

## 3. Navegación Táctil, por Voz y Temporizador de Auto-Retorno

1. **Navegación Táctil**: Barra lateral fija izquierda (`LandScapeLeftNavBar`) de `76.dp` con botones táctiles de `52.dp` y fondo azul en el tab activo.
2. **Navegación por Voz**:
   - Órdenes como *"Pon el tiempo"*, *"Muestra el clima"* $\rightarrow$ navegan a `WEATHER`.
   - *"Pon la radio..."*, *"Pon música..."* $\rightarrow$ navegan a `MUSIC`.
   - *"Volver al reloj"*, *"Pon la hora"* $\rightarrow$ navegan a `CLOCK`.
   - *"Ver alarmas"* o crear una alarma $\rightarrow$ navega a `ALARMS_SETTINGS`.
3. **Auto-Retorno al Reloj**: Si el usuario navega a otra pantalla (por ejemplo, a consultar el tiempo) y transcurren **60 segundos sin interacción táctil**, la app regresa suavemente a la pantalla principal `CLOCK` (a menos que la música esté reproduciéndose activamente en la pantalla `MUSIC`).

---

## 4. Protección de Pantalla AMOLED y Despertar Táctil

Para prevenir el desgaste y quemado (*burn-in*) del panel Super AMOLED del Galaxy J6:
1. **Temporizador de Inactividad (20 segundos)**: Si pasan 20 segundos sin interacción en pantalla, el sistema activa `isDimmed = true` y despliega una capa negra al **98% de opacidad** con una transición de 600 ms.
2. **Doble Toque para Despertar**: Al hacer doble toque sobre la pantalla atenuada (o pulsar un toque), `manualWake()` desactiva la atenuación de inmediato y reinicia el contador de inactividad.
3. **Despertar por Voz**: Al pulsar el micrófono del asistente o sonar una alarma, la pantalla se despierta automáticamente para mostrar el asistente o la alerta de alarma.
4. **Retorno al Reloj**: Al atenuarse, la vista se asegura de situarse en `CLOCK` para que, cuando el usuario la despierte, vea directamente la hora y el estado general.
