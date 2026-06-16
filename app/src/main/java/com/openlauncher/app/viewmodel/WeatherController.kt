package com.openlauncher.app.viewmodel

import com.openlauncher.app.data.WeatherApi
import com.openlauncher.app.model.WeatherState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class WeatherController(
    private val scope: CoroutineScope
) {
    private val _weather = MutableStateFlow<WeatherState?>(null)
    val weather: StateFlow<WeatherState?> = _weather

    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError: StateFlow<String?> = _weatherError

    private var weatherJob: Job? = null

    @Suppress("UNUSED_PARAMETER")
    fun fetchWeather(lat: Double, lon: Double, metric: Boolean) {
        weatherJob?.cancel()
        weatherJob = scope.launch {
            try {
                // State stores Celsius; widgets handle display-unit conversion.
                val resp = WeatherApi.service.getForecast(lat, lon, temperatureUnit = "celsius")
                resp.currentWeather?.let { cw ->
                    _weather.value = WeatherState(
                        temperatureCelsius = cw.temperature,
                        weatherCode = cw.weathercode,
                        windspeedKmh = cw.windspeed,
                        isDay = cw.isDay == 1
                    )
                }
                _weatherError.value = null
            } catch (e: Exception) {
                _weatherError.value = e.message
            }
        }
    }
}
