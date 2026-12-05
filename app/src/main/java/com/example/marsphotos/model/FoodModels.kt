package com.example.marsphotos.model

enum class MealType(val displayName: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snacks")
}

data class FoodItem(
    val id: String,
    val name: String,
    val calories: Int, // per serving
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val servingSizeGrams: Int = 100
)

data class MealEntry(
    val id: String,
    val mealType: MealType,
    val foodItem: FoodItem,
    val quantityGrams: Int,
    val timeString: String,
    val dateString: String = "Friday, 25 October 2026"
) {
    val calories: Int get() = (foodItem.calories * quantityGrams) / foodItem.servingSizeGrams
    val proteinGrams: Int get() = (foodItem.proteinGrams * quantityGrams) / foodItem.servingSizeGrams
    val carbsGrams: Int get() = (foodItem.carbsGrams * quantityGrams) / foodItem.servingSizeGrams
    val fatGrams: Int get() = (foodItem.fatGrams * quantityGrams) / foodItem.servingSizeGrams
}

data class PantryItem(
    val id: String,
    val name: String,
    val currentQtyGrams: Int,
    val minQtyThresholdGrams: Int = 200,
    val unit: String = "g"
) {
    val isLowStock: Boolean get() = currentQtyGrams <= minQtyThresholdGrams
}

data class GroceryItem(
    val id: String,
    val name: String,
    val qtyNeeded: Int,
    val unit: String = "g",
    val isBought: Boolean = false
)

data class MacroTargets(
    val calorieTarget: Int = 2200,
    val proteinTargetGrams: Int = 200,
    val carbsTargetGrams: Int = 500,
    val fatTargetGrams: Int = 76
)

data class NutriPantryUiState(
    val userName: String = "Conor",
    val selectedDate: String = "Friday, 25 October 2026",
    val mealEntries: List<MealEntry> = emptyList(),
    val pantryItems: List<PantryItem> = emptyList(),
    val groceryItems: List<GroceryItem> = emptyList(),
    val availableFoods: List<FoodItem> = emptyList(),
    val macroTargets: MacroTargets = MacroTargets(),
    val isAddMealDialogOpen: Boolean = false,
    val selectedMealTypeForAdd: MealType = MealType.BREAKFAST,
    val searchQuery: String = ""
) {
    val totalCaloriesEaten: Int get() = mealEntries.sumOf { it.calories }
    val totalProteinGrams: Int get() = mealEntries.sumOf { it.proteinGrams }
    val totalCarbsGrams: Int get() = mealEntries.sumOf { it.carbsGrams }
    val totalFatGrams: Int get() = mealEntries.sumOf { it.fatGrams }
    val caloriesLeft: Int get() = (macroTargets.calorieTarget - totalCaloriesEaten).coerceAtLeast(0)
}