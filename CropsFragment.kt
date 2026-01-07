package com.kissanx.smartfarming.ui.crops

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.kissanx.smartfarming.KissanXApplication
import com.kissanx.smartfarming.databinding.FragmentCropsBinding
import com.kissanx.smartfarming.ui.adapters.CropAdapter

class CropsFragment : Fragment() {

    private var _binding: FragmentCropsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var cropsViewModel: CropsViewModel
    private lateinit var cropAdapter: CropAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCropsBinding.inflate(inflater, container, false)
        
        val application = requireActivity().application as KissanXApplication
        val viewModelFactory = CropsViewModelFactory(application.cropRepository)
        cropsViewModel = ViewModelProvider(this, viewModelFactory)[CropsViewModel::class.java]
        
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        observeViewModel()
        setupClickListeners()
        
        // Load crops data
        cropsViewModel.loadCrops(1L) // Assuming farmer ID 1 for demo
    }
    
    private fun setupRecyclerView() {
        cropAdapter = CropAdapter { crop ->
            // Handle crop item click - navigate to crop detail
        }
        
        binding.rvCrops.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = cropAdapter
        }
    }
    
    private fun observeViewModel() {
        cropsViewModel.crops.observe(viewLifecycleOwner) { crops ->
            cropAdapter.submitList(crops)
            
            // Update statistics
            binding.tvTotalCrops.text = crops.size.toString()
            binding.tvActiveCrops.text = crops.count { it.currentStage != "harvested" }.toString()
            binding.tvHarvestedCrops.text = crops.count { it.currentStage == "harvested" }.toString()
            
            // Show/hide empty state
            if (crops.isEmpty()) {
                binding.rvCrops.visibility = View.GONE
                binding.layoutEmptyState.visibility = View.VISIBLE
            } else {
                binding.rvCrops.visibility = View.VISIBLE
                binding.layoutEmptyState.visibility = View.GONE
            }
        }
        
        cropsViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            // Handle loading state
        }
    }
    
    private fun setupClickListeners() {
        binding.btnAddFirstCrop.setOnClickListener {
            // Navigate to add crop screen
        }
        
        binding.btnFilter.setOnClickListener {
            // Show filter dialog
        }
        
        // Search functionality
        binding.etSearchCrops.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                s?.toString()?.let { cropsViewModel.searchCrops(it) }
            }
            
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
