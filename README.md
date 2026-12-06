# VestiaireWeatherWiz

An Android app that shows current conditions and a five-day weather forecast for Paris. The forecast comes in three-hour intervals. The app builds daily summaries from those samples, so daily highs and lows are estimates. The free endpoints do not supply UV index or dew point.

## Setup

1. Get an API key from the [OpenWeather free plan](https://openweathermap.org/price#free).
2. Open the project in Android Studio and use JDK 17 or newer with Android SDK 37.
3. Add `OPENWEATHER_API_KEY=your_key_here` to the root `local.properties` file, without quotes, or set `OPENWEATHER_API_KEY` in your environment. Keep the key out of Git.
4. Run the `app` configuration or build and test from the command line:

   ```sh
   ./gradlew assembleDebug testDebugUnitTest
   ```

The app calls OpenWeather's [Current Weather API](https://openweathermap.org/api/current) and [5 Day / 3 Hour Forecast API](https://openweathermap.org/api/forecast5). It uses Kotlin coroutines and Flow, Retrofit, Koin, and Room to cache weather for offline use.

## Screenshots

These screenshots show an earlier version of the UI.

<img src="screenshots/home_day.png" height="400" alt="Weather screen in daylight"/> <img src="screenshots/home_night.png" height="400" alt="Weather screen at night"/> <img src="screenshots/7_days.png" height="400" alt="Forecast screen"/> <img src="screenshots/error.png" height="400" alt="Weather error screen"/>
