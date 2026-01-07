
package com.kissanx.smartfarming.ai

import com.kissanx.smartfarming.data.database.entities.AIRecommendation
import com.kissanx.smartfarming.data.database.entities.Crop
import com.kissanx.smartfarming.data.database.entities.WeatherData
import kotlin.random.Random

class AIRecommendationEngine {
    
    companion object {
        private const val HIGH_PRIORITY = "high"
        private const val MEDIUM_PRIORITY = "medium"
        private const val LOW_PRIORITY = "low"
        
        private const val IRRIGATION_TYPE = "irrigation"
        private const val FERTILIZER_TYPE = "fertilizer"
        private const val PESTICIDE_TYPE = "pesticide"
        private const val PLANTING_TYPE = "planting"
        private const val HARVESTING_TYPE = "harvesting"
    }
    
    fun generateRecommendations(
        farmerId: Long,
        crops: List<Crop>,
        weatherData: WeatherData?
    ): List<AIRecommendation> {
        val recommendations = mutableListOf<AIRecommendation>()
        
        // Weather-based recommendations
        weatherData?.let { weather ->
            recommendations.addAll(generateWeatherBasedRecommendations(farmerId, weather, crops))
        }
        
        // Crop-specific recommendations
        crops.forEach { crop ->
            recommendations.addAll(generateCropSpecificRecommendations(farmerId, crop, weatherData))
        }
        
        // Seasonal recommendations
        recommendations.addAll(generateSeasonalRecommendations(farmerId, crops))
        
        return recommendations.sortedByDescending { getPriorityWeight(it.priority) }
    }
    
    private fun generateWeatherBasedRecommendations(
        farmerId: Long,
        weather: WeatherData,
        crops: List<Crop>
    ): List<AIRecommendation> {
        val recommendations = mutableListOf<AIRecommendation>()
        
        // High temperature recommendations
        if (weather.temperature > 35) {
            recommendations.add(
                AIRecommendation(
                    farmerId = farmerId,
                    recommendationType = IRRIGATION_TYPE,
                    title = "Increase Irrigation Frequency",
                    description = "High temperature (${weather.temperature.toInt()}°C) detected. Increase watering frequency to prevent heat stress in crops.",
                    priority = HIGH_PRIORITY,
                    actionRequired = "Water crops 2-3 times daily during peak heat hours",
                    expectedBenefit = "Prevents crop wilting and maintains optimal growth",
                    confidence = 0.85,
                    dataSource = "weather"
                )
            )
        }
        
        // Low humidity recommendations
        if (weather.humidity < 40) {
            recommendations.add(
                AIRecommendation(
                    farmerId = farmerId,
                    recommendationType = IRRIGATION_TYPE,
                    title = "Combat Low Humidity",
                    description = "Low humidity (${weather.humidity.toInt()}%) may cause excessive water loss. Consider mulching and frequent irrigation.",
                    priority = MEDIUM_PRIORITY,
                    actionRequired = "Apply organic mulch and increase irrigation frequency",
                    expectedBenefit = "Reduces water evaporation and maintains soil moisture",
                    confidence = 0.78,
                    dataSource = "weather"
                )
            )
        }
        
        // High wind recommendations
        if (weather.windSpeed > 25) {
            recommendations.add(
                AIRecommendation(
                    farmerId = farmerId,
                    recommendationType = "protection",
                    title = "Wind Protection Needed",
                    description = "Strong winds (${weather.windSpeed.toInt()} km/h) may damage crops. Install windbreaks or support structures.",
                    priority = HIGH_PRIORITY,
                    actionRequired = "Install temporary windbreaks for vulnerable crops",
                    expectedBenefit = "Prevents physical damage and reduces water loss",
                    confidence = 0.82,
                    dataSource = "weather"
                )
            )
        }
        
        // Rain-based recommendations
        if (weather.rainfall > 50) {
            recommendations.add(
                AIRecommendation(
                    farmerId = farmerId,
                    recommendationType = "drainage",
                    title = "Improve Field Drainage",
                    description = "Heavy rainfall (${weather.rainfall} mm) detected. Ensure proper drainage to prevent waterlogging.",
                    priority = HIGH_PRIORITY,
                    actionRequired = "Check and clear drainage channels, avoid overwatering",
                    expectedBenefit = "Prevents root rot and fungal diseases",
                    confidence = 0.88,
                    dataSource = "weather"
                )
            )
        }
        
        return recommendations
    }
    
    private fun generateCropSpecificRecommendations(
        farmerId: Long,
        crop: Crop,
        weather: WeatherData?
    ): List<AIRecommendation> {
        val recommendations = mutableListOf<AIRecommendation>()
        
        // Growth stage recommendations
        when (crop.currentStage.lowercase()) {
            "seedling" -> {
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        cropId = crop.id,
                        recommendationType = FERTILIZER_TYPE,
                        title = "Seedling Nutrition",
                        description = "Your ${crop.cropName} seedlings need balanced nutrition for healthy growth.",
                        priority = MEDIUM_PRIORITY,
                        actionRequired = "Apply balanced NPK fertilizer (10:10:10) at 50kg per acre",
                        expectedBenefit = "Promotes strong root development and healthy growth",
                        confidence = 0.75,
                        dataSource = "crop_stage"
                    )
                )
            }
            
            "flowering" -> {
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        cropId = crop.id,
                        recommendationType = FERTILIZER_TYPE,
                        title = "Flowering Stage Nutrition",
                        description = "Your ${crop.cropName} is flowering. Boost phosphorus for better flower and fruit development.",
                        priority = HIGH_PRIORITY,
                        actionRequired = "Apply phosphorus-rich fertilizer and ensure adequate water supply",
                        expectedBenefit = "Increases flower production and fruit set",
                        confidence = 0.82,
                        dataSource = "crop_stage"
                    )
                )
            }
            
            "fruiting" -> {
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        cropId = crop.id,
                        recommendationType = IRRIGATION_TYPE,
                        title = "Fruiting Stage Care",
                        description = "Your ${crop.cropName} is in fruiting stage. Maintain consistent moisture for optimal fruit development.",
                        priority = HIGH_PRIORITY,
                        actionRequired = "Maintain consistent soil moisture, avoid water stress",
                        expectedBenefit = "Improves fruit size and quality",
                        confidence = 0.85,
                        dataSource = "crop_stage"
                    )
                )
            }
        }
        
        // Health-based recommendations
        when (crop.healthStatus.lowercase()) {
            "poor" -> {
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        cropId = crop.id,
                        recommendationType = PESTICIDE_TYPE,
                        title = "Urgent: Crop Health Intervention",
                        description = "Your ${crop.cropName} shows poor health. Immediate intervention required.",
                        priority = HIGH_PRIORITY,
                        actionRequired = "Inspect for pests/diseases, apply appropriate treatment",
                        expectedBenefit = "Prevents crop loss and improves plant health",
                        confidence = 0.90,
                        dataSource = "crop_health"
                    )
                )
            }
            
            "fair" -> {
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        cropId = crop.id,
                        recommendationType = FERTILIZER_TYPE,
                        title = "Improve Crop Health",
                        description = "Your ${crop.cropName} health is fair. Consider nutritional supplements.",
                        priority = MEDIUM_PRIORITY,
                        actionRequired = "Apply micronutrient spray and organic compost",
                        expectedBenefit = "Improves overall plant vigor and resistance",
                        confidence = 0.72,
                        dataSource = "crop_health"
                    )
                )
            }
        }
        
        // Harvest timing recommendations
        val currentTime = System.currentTimeMillis()
        val daysToHarvest = (crop.expectedHarvestDate - currentTime) / (24 * 60 * 60 * 1000)
        
        if (daysToHarvest <= 7 && daysToHarvest > 0) {
            recommendations.add(
                AIRecommendation(
                    farmerId = farmerId,
                    cropId = crop.id,
                    recommendationType = HARVESTING_TYPE,
                    title = "Prepare for Harvest",
                    description = "Your ${crop.cropName} is ready for harvest in ${daysToHarvest} days. Start preparation.",
                    priority = HIGH_PRIORITY,
                    actionRequired = "Arrange harvesting equipment and labor, check market prices",
                    expectedBenefit = "Ensures timely harvest and maximum yield",
                    confidence = 0.88,
                    dataSource = "crop_stage"
                )
            )
        }
        
        return recommendations
    }
    
    private fun generateSeasonalRecommendations(
        farmerId: Long,
        crops: List<Crop>
    ): List<AIRecommendation> {
        val recommendations = mutableListOf<AIRecommendation>()
        
        // Generate seasonal recommendations based on current month
        val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
        
        when (currentMonth) {
            in 2..4 -> { // Spring (March-May)
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        recommendationType = PLANTING_TYPE,
                        title = "Spring Planting Season",
                        description = "Spring is ideal for planting summer crops. Consider diversifying your crop portfolio.",
                        priority = MEDIUM_PRIORITY,
                        actionRequired = "Plan and plant summer vegetables and cash crops",
                        expectedBenefit = "Maximizes growing season and potential profits",
                        confidence = 0.70,
                        dataSource = "seasonal"
                    )
                )
            }
            
            in 5..8 -> { // Summer/Monsoon (June-September)
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        recommendationType = "pest_management",
                        title = "Monsoon Pest Management",
                        description = "Monsoon season increases pest and disease risk. Implement preventive measures.",
                        priority = HIGH_PRIORITY,
                        actionRequired = "Apply preventive fungicides and monitor for pest outbreaks",
                        expectedBenefit = "Prevents crop damage during vulnerable season",
                        confidence = 0.85,
                        dataSource = "seasonal"
                    )
                )
            }
            
            in 9..11 -> { // Post-monsoon (October-December)
                recommendations.add(
                    AIRecommendation(
                        farmerId = farmerId,
                        recommendationType = HARVESTING_TYPE,
                        title = "Post-Monsoon Harvest Planning",
                        description = "Plan harvest activities and prepare for winter crop planting.",
                        priority = MEDIUM_PRIORITY,
                        actionRequired = "Complete kharif harvest and prepare for rabi season",
                        expectedBenefit = "Ensures timely harvest and next season preparation",
                        confidence = 0.75,
                        dataSource = "seasonal"
                    )
                )
            }
        }
        
        return recommendations
    }
    
    private fun getPriorityWeight(priority: String): Int {
        return when (priority.lowercase()) {
            HIGH_PRIORITY -> 3
            MEDIUM_PRIORITY -> 2
            LOW_PRIORITY -> 1
            else -> 0
        }
    }
    
    fun generateMarketBasedRecommendations(
        farmerId: Long,
        crops: List<Crop>
    ): List<AIRecommendation> {
        val recommendations = mutableListOf<AIRecommendation>()
        
        // Simulate market price analysis
        crops.forEach { crop ->
            val marketTrend = Random.nextInt(1, 4) // 1: down, 2: stable, 3: up
            
            when (marketTrend) {
                3 -> { // Rising prices
                    recommendations.add(
                        AIRecommendation(
                            farmerId = farmerId,
                            cropId = crop.id,
                            recommendationType = "market_timing",
                            title = "Favorable Market Conditions",
                            description = "${crop.cropName} prices are trending upward. Consider holding harvest for better prices.",
                            priority = MEDIUM_PRIORITY,
                            actionRequired = "Monitor market prices and time harvest for maximum profit",
                            expectedBenefit = "Potential 15-20% increase in revenue",
                            confidence = 0.68,
                            dataSource = "market_price"
                        )
                    )
                }
                
                1 -> { // Falling prices
                    recommendations.add(
                        AIRecommendation(
                            farmerId = farmerId,
                            cropId = crop.id,
                            recommendationType = "market_timing",
                            title = "Market Price Alert",
                            description = "${crop.cropName} prices are declining. Consider early harvest or value addition.",
                            priority = HIGH_PRIORITY,
                            actionRequired = "Harvest early or explore value-added processing options",
                            expectedBenefit = "Minimizes losses from price decline",
                            confidence = 0.72,
                            dataSource = "market_price"
                        )
                    )
                }
            }
        }
        
        return recommendations
    }
}
