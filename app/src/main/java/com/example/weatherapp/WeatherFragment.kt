package com.example.weatherapp

import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.weatherapp.databinding.FragmentWeatherBinding
import com.example.weatherapp.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class WeatherFragment : Fragment(R.layout.fragment_weather) {

    private var _binding: FragmentWeatherBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentWeatherBinding.bind(view)

        // 1. Initial Load (London as default)
        fetchWeather(51.5074, -0.1278, "London")

        // 2. Search Button Click Logic
        binding.btnSearch.setOnClickListener {
            val cityInput = binding.etCitySearch.text.toString().trim()
            if (cityInput.isNotEmpty()) {
                getCoordinatesFromCity(cityInput)
            } else {
                Toast.makeText(context, "Please enter a city name", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Refresh Button Logic
        binding.btnRefresh.setOnClickListener {
            val currentCity = binding.tvCityName.text.toString()
            getCoordinatesFromCity(currentCity)
        }
    }

    private fun getCoordinatesFromCity(cityName: String) {
        val geocoder = Geocoder(requireContext(), Locale.getDefault())

        try {
            // Geocoding can be slow, so we check for results
            val addresses = geocoder.getFromLocationName(cityName, 1)

            if (!addresses.isNullOrEmpty()) {
                val lat = addresses[0].latitude
                val lon = addresses[0].longitude

                // Update UI and Fetch Weather
                binding.tvCityName.text = cityName.replaceFirstChar { it.uppercase() }
                fetchWeather(lat, lon, cityName)
            } else {
                Toast.makeText(requireContext(), "City not found!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Geocoder Error: Check Internet", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchWeather(lat: Double, lon: Double, cityName: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // If API returns WeatherResponse directly:
                val weatherData = RetrofitInstance.api.getWeather(lat, lon)

                // Update UI directly
                binding.tvTemp.text = "${weatherData.current_weather.temperature}°C"
                binding.ivWeatherIcon.load("https://openweathermap.org/themes/openweathermap/assets/img/landing/icon-1.png")

            } catch (e: Exception) {
                binding.tvTemp.text = "Error"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}