package com.example.marsphotos.data

import com.example.marsphotos.model.FoodItem
import com.example.marsphotos.model.GroceryItem
import com.example.marsphotos.model.MealEntry
import com.example.marsphotos.model.MealType
import com.example.marsphotos.model.PantryItem

object PantryRepository {

    val sampleFoods = listOf(
        FoodItem("1", "Oats", calories = 389, proteinGrams = 10, carbsGrams = 54, fatGrams = 7, servingSizeGrams = 100),
        FoodItem("2", "Chicken Breast", calories = 165, proteinGrams = 31, carbsGrams = 0, fatGrams = 4, servingSizeGrams = 100),
        FoodItem("3", "Eggs", calories = 155, proteinGrams = 13, carbsGrams = 1, fatGrams = 11, servingSizeGrams = 100),
        FoodItem("4", "Brown Rice", calories = 111, proteinGrams = 3, carbsGrams = 23, fatGrams = 1, servingSizeGrams = 100),
        FoodItem("5", "Whole Milk", calories = 61, proteinGrams = 3, carbsGrams = 5, fatGrams = 3, servingSizeGrams = 100),
        FoodItem("6", "Avocado", calories = 160, proteinGrams = 2, carbsGrams = 9, fatGrams = 15, servingSizeGrams = 100)
    )

    // Sample logs matching Mockup #1 & #2
    val initialMealEntries = listOf(
        MealEntry("m1", MealType.BREAKFAST, sampleFoods[0], quantityGrams = 50, timeString = "7:30 AM"),
        MealEntry("m2", MealType.LUNCH, sampleFoods[1], quantityGrams = 250, timeString = "1:00 PM"),
        MealEntry("m3", MealType.LUNCH, sampleFoods[3], quantityGrams = 300, timeString = "1:00 PM"),
        MealEntry("m4", MealType.SNACK, sampleFoods[5], quantityGrams = 150, timeString = "4:30 PM")
    )

    val initialPantry = listOf(
        PantryItem("p1", "Oats", currentQtyGrams = 450, minQtyThresholdGrams = 200),
        PantryItem("p2", "Chicken Breast", currentQtyGrams = 150, minQtyThresholdGrams = 300), // Low stock
        PantryItem("p3", "Eggs", currentQtyGrams = 600, minQtyThresholdGrams = 200),
        PantryItem("p4", "Brown Rice", currentQtyGrams = 1000, minQtyThresholdGrams = 300),
        PantryItem("p5", "Whole Milk", currentQtyGrams = 100, minQtyThresholdGrams = 250) // Low stock
    )

    val initialGroceryList = listOf(
        GroceryItem("g1", "Chicken Breast", qtyNeeded = 500),
        GroceryItem("g2", "Whole Milk", qtyNeeded = 1000)
    )
}