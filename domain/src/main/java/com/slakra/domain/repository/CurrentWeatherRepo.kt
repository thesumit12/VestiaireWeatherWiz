package com.slakra.domain.repository

import com.slakra.common.ResultState
import com.slakra.domain.entity.CurrentWeatherEntity
import kotlinx.coroutines.flow.Flow

/**
 * Interface to provide current weather business logic
 */
interface CurrentWeatherRepo {

    fun getCurrentWeather(): Flow<ResultState<CurrentWeatherEntity>>
}