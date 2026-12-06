package com.slakra.data.repository

import com.slakra.common.utils.CoroutineContextProvider
import com.slakra.data.TestContextProvider
import com.slakra.data.TestCoroutineRule
import com.slakra.data.local.CurrentWeatherDao
import com.slakra.data.local.DailyWeatherDao
import com.slakra.data.local.HourlyWeatherDao
import com.slakra.data.mapper.remote.CurrentWeatherMapper
import com.slakra.data.mapper.remote.DailyWeatherMapper
import com.slakra.data.mapper.remote.HourlyWeatherMapper
import com.slakra.data.remote.WeatherService
import com.slakra.data.remote.model.*
import com.slakra.common.ResultState
import com.slakra.domain.repository.GetWeatherRequest
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@ExperimentalCoroutinesApi
class WeatherRepoImplTest {

    @get:Rule
    val testCoroutineRule = TestCoroutineRule()

    @Test
    fun when_getWeatherDetails_returns_success_test() {
        testCoroutineRule.runBlockingTest {
            val remote: WeatherService = mockk()
            val currentWeatherDao: CurrentWeatherDao = mockk()
            val dailyWeatherDao: DailyWeatherDao = mockk()
            val hourlyWeatherDao: HourlyWeatherDao = mockk()
            val currentWeatherMapper = CurrentWeatherMapper()
            val dailyWeatherMapper = DailyWeatherMapper()
            val hourlyWeatherMapper = HourlyWeatherMapper()
            val contextProvider: CoroutineContextProvider = TestContextProvider()

            val request = GetWeatherRequest("lat", "lon", "abc", "units")
            val measurements = WeatherMeasurements(20.0, 19.0, "1012", "65")
            val wind = WeatherWind(3.0)
            val weather = listOf(WeatherModel(800, "Clear", "clear sky"))
            val current = CurrentWeatherResponse(
                1L, measurements, WeatherSun(1L, 2L), wind, weather, "10000"
            )
            val forecast = WeatherResponse(ForecastCity(3600), listOf(
                ForecastEntry(79_200L, measurements, wind, weather),
                ForecastEntry(82_800L, measurements.copy(temp = 10.0), wind, weather),
                ForecastEntry(93_600L, measurements.copy(temp = 25.0), wind, weather)
            ))

            coEvery { remote.getCurrentWeather(any(), any(), any(), any()) } returns Response.success(current)
            coEvery { remote.getForecast(any(), any(), any(), any()) } returns Response.success(forecast)

            every { currentWeatherDao.insertEntityWithReplaceStrategy(any()) } returns 1L
            every { dailyWeatherDao.clearTable() } just runs
            every { hourlyWeatherDao.clearTable() } just runs
            every { dailyWeatherDao.insertAll(any()) } just runs
            every { hourlyWeatherDao.insertAll(any()) } just runs

            val repo = WeatherRepoImpl(
                remote,
                currentWeatherDao,
                dailyWeatherDao,
                hourlyWeatherDao,
                currentWeatherMapper,
                dailyWeatherMapper,
                hourlyWeatherMapper,
                contextProvider
            )

            var res = repo.getWeatherDetails(request)
            assert(res is ResultState.Success)

            verify(exactly = 1) { hourlyWeatherDao.insertAll(match { it.size == 3 }) }

            verify(exactly = 1) {
                dailyWeatherDao.insertAll(match {
                    it.size == 2 && it[1].temperature_model == TemperatureRemoteModel("10", "25")
                })
            }
            coEvery { remote.getForecast(any(), any(), any(), any()) } returns
                Response.success(WeatherResponse(ForecastCity(3600), emptyList()))

            res = repo.getWeatherDetails(request)
            assert(res is ResultState.InvalidData)
        }
    }

    @Test
    fun when_getWeatherDetails_returns_error_test() {
        testCoroutineRule.runBlockingTest {
            val remote: WeatherService = mockk()
            val currentWeatherDao: CurrentWeatherDao = mockk()
            val dailyWeatherDao: DailyWeatherDao = mockk()
            val hourlyWeatherDao: HourlyWeatherDao = mockk()
            val currentWeatherMapper = CurrentWeatherMapper()
            val dailyWeatherMapper = DailyWeatherMapper()
            val hourlyWeatherMapper = HourlyWeatherMapper()
            val contextProvider: CoroutineContextProvider = TestContextProvider()

            val request = GetWeatherRequest("lat", "lon", "abc", "units")

            val mockResponse: Response<CurrentWeatherResponse> = mockk()
            every { mockResponse.isSuccessful } returns false
            every { mockResponse.code() } returns 403
            every { mockResponse.message() } returns "forbidden"
            coEvery { remote.getCurrentWeather(any(), any(), any(), any()) } returns mockResponse

            val repo = WeatherRepoImpl(
                remote,
                currentWeatherDao,
                dailyWeatherDao,
                hourlyWeatherDao,
                currentWeatherMapper,
                dailyWeatherMapper,
                hourlyWeatherMapper,
                contextProvider
            )

            var res = repo.getWeatherDetails(request)
            assert(res is ResultState.HttpErrors.ResourceForbidden)

            every { mockResponse.code() } returns 404
            every { mockResponse.message() } returns "ResourceNotFound"
            res = repo.getWeatherDetails(request)
            assert(res is ResultState.HttpErrors.ResourceNotFound)
            var message = (res as ResultState.HttpErrors.ResourceNotFound).exceptionMsg
            assertEquals(message, "ResourceNotFound")

            every { mockResponse.code() } returns 500
            every { mockResponse.message() } returns "InternalServerError"
            res = repo.getWeatherDetails(request)
            assert(res is ResultState.HttpErrors.InternalServerError)
            message = (res as ResultState.HttpErrors.InternalServerError).exceptionMsg
            assertEquals(message, "InternalServerError")

            every { mockResponse.code() } returns 502
            every { mockResponse.message() } returns "BadGateWay"
            res = repo.getWeatherDetails(request)
            assert(res is ResultState.HttpErrors.BadGateWay)
            message = (res as ResultState.HttpErrors.BadGateWay).exceptionMsg
            assertEquals(message, "BadGateWay")

            every { mockResponse.code() } returns 301
            every { mockResponse.message() } returns "ResourceRemoved"
            res = repo.getWeatherDetails(request)
            assert(res is ResultState.HttpErrors.ResourceRemoved)
            message = (res as ResultState.HttpErrors.ResourceRemoved).exceptionMsg
            assertEquals(message, "ResourceRemoved")

            every { mockResponse.code() } returns 302
            every { mockResponse.message() } returns "RemovedResourceFound"
            res = repo.getWeatherDetails(request)
            assert(res is ResultState.HttpErrors.RemovedResourceFound)
            message = (res as ResultState.HttpErrors.RemovedResourceFound).exceptionMsg
            assertEquals(message, "RemovedResourceFound")
        }

    }
}