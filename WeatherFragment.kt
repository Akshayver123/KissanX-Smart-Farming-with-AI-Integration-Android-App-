package com.kissanx.smartfarming.ui.weather

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.kissanx.smartfarming.KissanXApplication
import com.kissanx.smartfarming.R
import com.kissanx.smartfarming.databinding.FragmentWeatherBinding
import com.kissanx.smartfarming.ui.adapters.DailyWeatherAdapter
import com.kissanx.smartfarming.ui.adapters.HourlyWeatherAdapter

class WeatherFragment : Fragment() {

    private var _binding: FragmentWeatherBinding? = null
    private val binding get() = _binding!!

    private lateinit var weatherViewModel: WeatherViewModel
    private lateinit var hourlyWeatherAdapter: HourlyWeatherAdapter
    private lateinit var dailyWeatherAdapter: DailyWeatherAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeatherBinding.inflate(inflater, container, false)

        val application = requireActivity().application as KissanXApplication
        val viewModelFactory = WeatherViewModelFactory(
            application.weatherRepository,
            application.aiRecommendationRepository
        )
        weatherViewModel = ViewModelProvider(this, viewModelFactory)[WeatherViewModel::class.java]

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        observeViewModel()
        requestLocationAndLoadWeather()
    }

    private fun setupRecyclerViews() {
        hourlyWeatherAdapter = HourlyWeatherAdapter()
        binding.rvHourlyForecast.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = hourlyWeatherAdapter
        }

        dailyWeatherAdapter = DailyWeatherAdapter()
        binding.rvDailyForecast.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = dailyWeatherAdapter
        }
    }

    private fun observeViewModel() {
        weatherViewModel.currentWeather.observe(viewLifecycleOwner) { weather ->
            weather?.let {
                binding.apply {
                    tvLocation.text = it.location
                    tvCurrentTemperature.text = "${it.temperature.toInt()}°C"
                    tvWeatherCondition.text = it.weatherDescription
                    tvFeelsLike.text = "Feels like ${(it.temperature + 2).toInt()}°C"
                    tvHumidityValue.text = "${it.humidity.toInt()}%"
                    tvWindValue.text = "${it.windSpeed.toInt()} km/h"
                    tvPressureValue.text = "${it.pressure.toInt()} hPa"
                    tvVisibilityValue.text = "${it.visibility.toInt()} km"
                }
                updateWeatherIcon(it.weatherCondition)
            }
        }

        weatherViewModel.hourlyForecast.observe(viewLifecycleOwner) { forecast ->
            hourlyWeatherAdapter.submitList(forecast.take(24))
        }

        weatherViewModel.dailyForecast.observe(viewLifecycleOwner) { forecast ->
            dailyWeatherAdapter.submitList(forecast.take(7))
        }

        weatherViewModel.farmingInsights.observe(viewLifecycleOwner) { insights ->
            binding.apply {
                tvIrrigationAdvice.text = insights.irrigationAdvice
                tvPlantingAdvice.text = insights.plantingAdvice
                tvPestAdvice.text = insights.pestAdvice
            }
        }

        weatherViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            // Show loading state if needed
        }

        weatherViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                // Handle error message
            }
        }
    }

    private fun requestLocationAndLoadWeather() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }
        getCurrentLocationAndLoadWeather()
    }

    private fun getCurrentLocationAndLoadWeather() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                weatherViewModel.loadWeatherData(location.latitude, location.longitude)
            } else {
                weatherViewModel.loadWeatherData(28.6139, 77.2090) // Default: Delhi
            }
        }.addOnFailureListener {
            weatherViewModel.loadWeatherData(28.6139, 77.2090)
        }
    }

    private fun updateWeatherIcon(condition: String) {
        val iconResource = when (condition.lowercase()) {
            "clear", "sunny" -> R.drawable.ic_sunny
            "clouds", "cloudy" -> R.drawable.ic_cloudy
            "rain", "drizzle" -> R.drawable.ic_rainy
            "thunderstorm" -> R.drawable.ic_thunderstorm
            "snow" -> R.drawable.ic_snowy
            "mist", "fog" -> R.drawable.ic_foggy
            else -> R.drawable.ic_partly_cloudy
        }
        binding.ivWeatherIcon.setImageResource(iconResource)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocationAndLoadWeather()
            } else {
                weatherViewModel.loadWeatherData(28.6139, 77.2090)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
