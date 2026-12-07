package com.slakra.domain.entity

/**
 * Data class to hold daily weather data
 */
data class DailyWeatherEntity(
    val timeStamp: Long, val weatherCode: Int,
    val minTemp: String, val maxTemp: String,
    val pressure: String, val humidity: String, val windSpeed: String,
    val uvIndex: String
)
