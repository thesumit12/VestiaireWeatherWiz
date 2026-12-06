package com.slakra.data.repository

import com.slakra.common.utils.CoroutineContextProvider
import com.slakra.data.BuildConfig
import com.slakra.data.local.CurrentWeatherDao
import com.slakra.data.local.DailyWeatherDao
import com.slakra.data.local.HourlyWeatherDao
import com.slakra.data.mapper.remote.CurrentWeatherMapper
import com.slakra.data.mapper.remote.DailyWeatherMapper
import com.slakra.data.mapper.remote.HourlyWeatherMapper
import com.slakra.data.remote.model.CurrentWeatherRemoteModel
import com.slakra.data.remote.model.DailyWeatherRemoteModel
import com.slakra.data.remote.model.HourlyWeatherRemoteModel
import com.slakra.data.remote.model.TemperatureRemoteModel
import kotlin.math.abs
import kotlin.math.roundToInt
import com.slakra.data.remote.WeatherService
import com.slakra.common.ResultState
import com.slakra.domain.repository.GetWeatherRequest
import com.slakra.domain.repository.WeatherRepo
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import retrofit2.Response

/**
 * Implementation of [WeatherRepo] to get weather details from server
 * and process weather data
 * @author sumitlakra
 * @date 06/04/2021
 */
class WeatherRepoImpl(
    private val remote: WeatherService,
    private val currentWeatherDao: CurrentWeatherDao,
    private val dailyWeatherDao: DailyWeatherDao,
    private val hourlyWeatherDao: HourlyWeatherDao,
    private val currentWeatherMapper: CurrentWeatherMapper,
    private val dailyWeatherMapper: DailyWeatherMapper,
    private val hourlyWeatherMapper: HourlyWeatherMapper,
    private val contextProvider: CoroutineContextProvider
) : WeatherRepo {

    override suspend fun getWeatherDetails(request: GetWeatherRequest): ResultState<Boolean> =
        withContext(contextProvider.IO) {
            try {
                val (lat, lon) = request
                val units = request.units
                val key = BuildConfig.API_KEY
                val current = remote.getCurrentWeather(lat, lon, units, key)
                if (!current.isSuccessful) return@withContext httpError(current)
                val conditions = current.body()?.takeIf { it.weather.isNotEmpty() }
                    ?: return@withContext ResultState.InvalidData

                val forecast = remote.getForecast(lat, lon, units, key)
                if (!forecast.isSuccessful) return@withContext httpError(forecast)
                val timeline = forecast.body() ?: return@withContext ResultState.InvalidData
                val slots = timeline.list.distinctBy { it.timestamp }.sortedBy { it.timestamp }
                if (slots.isEmpty() || slots.any { it.weather.isEmpty() }) {
                    return@withContext ResultState.InvalidData
                }

                val currentModel = currentWeatherMapper.map(CurrentWeatherRemoteModel(
                    timeStamp = conditions.timestamp,
                    sunrise = conditions.sys.sunrise,
                    sunset = conditions.sys.sunset,
                    temp = conditions.main.temp,
                    feels_like = conditions.main.feelsLike,
                    pressure = conditions.main.pressure,
                    humidity = conditions.main.humidity,
                    uvIndex = "—",
                    wind_speed = conditions.wind.speed,
                    weatherModelList = conditions.weather,
                    visibility = conditions.visibility ?: "—",
                    dew_point = null
                ))
                val offset = timeline.city.offsetSeconds
                val dailyModels = slots.groupBy { (it.timestamp + offset) / 86_400L }
                    .values.take(5).map { day ->
                        val midday = day.minBy { abs((it.timestamp + offset) % 86_400L - 43_200) }
                        dailyWeatherMapper.map(DailyWeatherRemoteModel(
                            timeStamp = midday.timestamp,
                            weatherModelList = midday.weather,
                            temperatureModel = TemperatureRemoteModel(
                                day.minOf { it.main.temp }.roundToInt().toString(),
                                day.maxOf { it.main.temp }.roundToInt().toString()
                            ),
                            pressure = midday.main.pressure,
                            humidity = midday.main.humidity,
                            uvIndex = "—",
                            wind_speed = midday.wind.speed.toString()
                        ))
                    }
                val hourlyModels = slots.map {
                    hourlyWeatherMapper.map(HourlyWeatherRemoteModel(it.timestamp, it.main.temp, it.weather))
                }

                currentWeatherDao.insertEntityWithReplaceStrategy(currentModel)
                dailyWeatherDao.clearTable()
                dailyWeatherDao.insertAll(dailyModels)
                hourlyWeatherDao.clearTable()
                hourlyWeatherDao.insertAll(hourlyModels)
                ResultState.Success(true)
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                ResultState.NetworkException(ex.localizedMessage ?: "Unable to update weather")
            }
        }

    private fun httpError(response: Response<*>): ResultState<Boolean> =
        when (response.code()) {
            401 -> ResultState.Error("OpenWeather rejected the API key. Check that your OpenWeather API key is active.")
            403 -> ResultState.HttpErrors.ResourceForbidden(response.message())
            404 -> ResultState.HttpErrors.ResourceNotFound(response.message())
            500 -> ResultState.HttpErrors.InternalServerError(response.message())
            502 -> ResultState.HttpErrors.BadGateWay(response.message())
            301 -> ResultState.HttpErrors.ResourceRemoved(response.message())
            302 -> ResultState.HttpErrors.RemovedResourceFound(response.message())
            else -> ResultState.Error(response.message())
        }
}
