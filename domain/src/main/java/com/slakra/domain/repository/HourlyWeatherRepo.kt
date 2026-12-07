package com.slakra.domain.repository

import com.slakra.domain.entity.HourlyWeatherEntity
import kotlinx.coroutines.flow.Flow

/**
 * Interface to provide hourly weather business logic
 */
interface HourlyWeatherRepo {

    fun getHourlyWeatherDetails(param: Long): Flow<List<HourlyWeatherEntity>>
}