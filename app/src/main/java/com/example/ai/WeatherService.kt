package com.example.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class WeatherSnapshot(
    val tempCelsius: String = "--",
    val condition: String = "Tap to load",
    val cityLabel: String = "Local",
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetchCurrentWeather(
        latitude: Double = 22.5726,
        longitude: Double = 88.3639,
        cityLabel: String = "Kolkata"
    ): WeatherSnapshot = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,weather_code&timezone=auto"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext WeatherSnapshot(
                        tempCelsius = "--",
                        condition = "Offline",
                        cityLabel = cityLabel,
                        error = "HTTP ${response.code}"
                    )
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val current = json.getJSONObject("current")
                val temp = current.getDouble("temperature_2m").toInt()
                val code = current.optInt("weather_code", 0)
                WeatherSnapshot(
                    tempCelsius = "${temp}°",
                    condition = weatherCodeToLabel(code),
                    cityLabel = cityLabel
                )
            }
        } catch (e: Exception) {
            WeatherSnapshot(
                tempCelsius = "--",
                condition = "Offline",
                cityLabel = cityLabel,
                error = e.localizedMessage
            )
        }
    }

    private fun weatherCodeToLabel(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2, 3 -> "Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67 -> "Showers"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain"
        95, 96, 99 -> "Storm"
        else -> "Mild"
    }
}
