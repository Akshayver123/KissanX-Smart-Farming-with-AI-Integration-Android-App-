package com.kissanx.smartfarming.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.kissanx.smartfarming.KissanXApplication
import com.kissanx.smartfarming.databinding.FragmentDashboardBinding
import com.kissanx.smartfarming.ui.adapters.CropAdapter
import com.kissanx.smartfarming.ui.adapters.RecommendationAdapter

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var cropAdapter: CropAdapter
    private lateinit var recommendationAdapter: RecommendationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        
        val application = requireActivity().application as KissanXApplication
        val viewModelFactory = DashboardViewModelFactory(
            application.farmerRepository,
            application.cropRepository,
            application.weatherRepository,
            application.aiRecommendationRepository
        )
        dashboardViewModel = ViewModelProvider(this, viewModelFactory)[DashboardViewModel::class.java]
        
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerViews()
        observeViewModel()
        setupClickListeners()
        
        // Load dashboard data
        dashboardViewModel.loadDashboardData(1L) // Assuming farmer ID 1 for demo
    }
    
    private fun setupRecyclerViews() {
        // Setup crops RecyclerView
        cropAdapter = CropAdapter { crop ->
            // Handle crop item click
        }
        binding.rvRecentCrops.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = cropAdapter
        }
        
        // Setup recommendations RecyclerView
        recommendationAdapter = RecommendationAdapter { recommendation ->
            // Handle recommendation item click
        }
        binding.rvRecommendations.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recommendationAdapter
        }
    }
    
    private fun observeViewModel() {
        dashboardViewModel.farmer.observe(viewLifecycleOwner) { farmer ->
            farmer?.let {
                binding.tvWelcomeMessage.text = "Welcome back, ${it.name}!"
                binding.tvFarmLocation.text = it.farmLocation
            }
        }
        
        dashboardViewModel.recentCrops.observe(viewLifecycleOwner) { crops ->
            cropAdapter.submitList(crops.take(3)) // Show only 3 recent crops
        }
        
        dashboardViewModel.recommendations.observe(viewLifecycleOwner) { recommendations ->
            recommendationAdapter.submitList(recommendations.take(3)) // Show only 3 recommendations
            binding.tvRecommendationsCount.text = recommendations.size.toString()
        }
        
        dashboardViewModel.activeCropsCount.observe(viewLifecycleOwner) { count ->
            binding.tvActiveCropsCount.text = count.toString()
        }
        
        dashboardViewModel.currentWeather.observe(viewLifecycleOwner) { weather ->
            weather?.let {
                binding.tvTemperature.text = "${it.temperature.toInt()}°C"
                binding.tvWeatherDescription.text = it.weatherDescription
                binding.tvHumidity.text = "${it.humidity.toInt()}%"
                binding.tvWindSpeed.text = "${it.windSpeed.toInt()} km/h"
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.tvViewAllCrops.setOnClickListener {
            // Navigate to crops fragment
        }
        
        binding.tvViewAllRecommendations.setOnClickListener {
            // Navigate to recommendations fragment
        }
        
        binding.cardWeather.setOnClickListener {
            // Navigate to weather fragment
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
