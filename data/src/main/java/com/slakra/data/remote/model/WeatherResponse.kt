package com.slakra.data.remote.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val city: ForecastCity,
    val list: List<ForecastEntry>
)

data class ForecastCity(
    @SerializedName("timezone") val offsetSeconds: Int
)

data class ForecastEntry(
    @SerializedName("dt") val timestamp: Long,
    val main: WeatherMeasurements,
    val wind: WeatherWind,
    val weather: List<WeatherModel>
)

data class CurrentWeatherResponse(
    @SerializedName("dt") val timestamp: Long,
    val main: WeatherMeasurements,
    val sys: WeatherSun,
    val wind: WeatherWind,
    val weather: List<WeatherModel>,
    val visibility: String?
)

data class WeatherMeasurements(
    val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    val pressure: String,
    val humidity: String
)

data class WeatherWind(val speed: Double)

data class WeatherSun(val sunrise: Long, val sunset: Long)
