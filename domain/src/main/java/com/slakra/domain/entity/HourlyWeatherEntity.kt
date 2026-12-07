package com.slakra.domain.entity

/**
 * Data class to hold hourly weather data
 */
data class HourlyWeatherEntity(val timestamp: Long, val temp: String, val weatherEntity: WeatherEntity)
