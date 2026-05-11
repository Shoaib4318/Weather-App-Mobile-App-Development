package com.example.weatherapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.weatherapp.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Fetch initial weather for a default city
        fetchWeatherData("Lahore")

        // Search logic implementation
        binding.ivSearch.setOnClickListener {
            val cityName = binding.etCityName.text.toString().trim()
            if (cityName.isNotEmpty()) {
                fetchWeatherData(cityName)
            } else {
                Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchWeatherData(cityName: String) {
        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .build()
            .create(ApiInterface::class.java)

        // Request weather data in metric units (Celsius)
        val response = retrofit.getWeatherData(cityName, "061e59c897879acd3c39359b73a2f2c0", "metric")
        
        response.enqueue(object : Callback<weatherApp> {
            override fun onResponse(call: Call<weatherApp>, response: Response<weatherApp>) {
                val responseBody = response.body()
                if (response.isSuccessful && responseBody != null) {
                    updateUI(responseBody)
                } else {
                    Toast.makeText(this@MainActivity, "City not found", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<weatherApp>, t: Throwable) {
                Log.e("MainActivity", "onFailure: ${t.message}")
                Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(data: weatherApp) {
        val condition = data.weather.firstOrNull()?.main ?: "unknown"
        
        // Main headers
        binding.cityName.text = data.name
        binding.temp.text = getString(R.string.temp_format, data.main.temp.toInt())
        binding.weather.text = condition
        binding.maxTemp.text = getString(R.string.max_temp_format, data.main.temp_max.toInt())
        binding.minTemp.text = getString(R.string.min_temp_format, data.main.temp_min.toInt())
        
        // Detailed metrics grid
        binding.humidity.text = getString(R.string.humidity_value, data.main.humidity)
        binding.windSpeed.text = getString(R.string.wind_speed_value, data.wind.speed)
        binding.sunRise.text = formatTime(data.sys.sunrise.toLong())
        binding.sunSet.text = formatTime(data.sys.sunset.toLong())
        binding.seaLevel.text = getString(R.string.pressure_value, data.main.pressure)
        binding.visibility.text = getString(R.string.visibility_value, data.visibility / 1000)
        
        // Date and Day
        binding.date.text = getCurrentDayAndDate()
        
        // Wisely change background based on condition
        changeBackground(condition)
    }

    private fun changeBackground(condition: String) {
        when (condition) {
            "Clear", "Sunny", "Clear sky" -> {
                binding.main.setBackgroundResource(R.drawable.bg_sunny)
            }
            "Clouds", "Partly Clouds", "Overcast", "Mist", "Fog", "Haze" -> {
                binding.main.setBackgroundResource(R.drawable.bg_cloudy)
            }
            "Rain", "Drizzle", "Showers", "Thunderstorm" -> {
                binding.main.setBackgroundResource(R.drawable.bg_rainy)
            }
            "Snow" -> {
                binding.main.setBackgroundResource(R.drawable.bg_snow)
            }
            else -> {
                binding.main.setBackgroundResource(R.drawable.details_background)
            }
        }
    }

    private fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp * 1000))
    }

    private fun getCurrentDayAndDate(): String {
        val sdf = SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault())
        return sdf.format(Date())
    }
}
