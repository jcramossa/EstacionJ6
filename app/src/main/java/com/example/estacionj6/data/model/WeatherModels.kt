package com.example.estacionj6.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("current") val current: CurrentWeather?
)

data class CurrentWeather(
    @SerializedName("temperature_2m") val temperature: Float,
    @SerializedName("relative_humidity_2m") val humidity: Float,
    @SerializedName("surface_pressure") val pressure: Float? = null,
    @SerializedName("apparent_temperature") val apparentTemperature: Float? = null,
    @SerializedName("wind_speed_10m") val windSpeed: Float? = null,
    @SerializedName("wind_direction_10m") val windDirection: Float? = null,
    @SerializedName("weather_code") val weatherCode: Int? = null,
    @SerializedName("uv_index") val uvIndex: Float? = null,
    @SerializedName("precipitation") val precipitation: Float? = null,
    @SerializedName("cloud_cover") val cloudCover: Float? = null
)
