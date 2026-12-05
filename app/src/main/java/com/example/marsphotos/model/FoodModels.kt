package com.example.marsphotos.model

enum class MealType(val displayName: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snacks")
}

data class MealEntry(
    val id: String,
    val mealType: MealType,
    val foodName: String,
    val quantityGrams: Int,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val time: String = "8:00 AM"
)

data class PantryItem(
    val name: String,
    val currentQtyGrams: Int,
    val minQtyThresholdGrams: Int = 200
) {
    val isLowStock: Boolean get() = currentQtyGrams <= minQtyThresholdGrams
}

data class NutriUiState(
    val selectedDate: String = "Friday, 25 Oct 2026",
    val calorieGoal: Int = 2200,
    val proteinGoal: Int = 200,
    val carbsGoal: Int = 500,
    val fatGoal: Int = 76,
    val mealEntries: List<MealEntry> = listOf(
        MealEntry("1", MealType.BREAKFAST, "Oats", 50, 195, 5, 27, 3, "7:30 AM"),
        MealEntry("2", MealType.LUNCH, "Chicken Breast", 200, 330, 62, 0, 8, "1:00 PM")
    ),
    val pantryItems: List<PantryItem> = listOf(
        PantryItem("Oats", 180, 200), // Low stock alert!
        PantryItem("Chicken Breast", 400, 300),
        PantryItem("Eggs", 600, 200),
        PantryItem("Milk", 150, 250)  // Low stock alert!
    ),
    val isAddDialogOpen: Boolean = false,
    val activeAddMealType: MealType = MealType.BREAKFAST
) {
    val totalCalories: Int get() = mealEntries.sumOf { it.calories }
    val totalProtein: Int get() = mealEntries.sumOf { it.protein }
    val totalCarbs: Int get() = mealEntries.sumOf { it.carbs }
    val totalFat: Int get() = mealEntries.sumOf { it.fat }
    val caloriesLeft: Int get() = (calorieGoal - totalCalories).coerceAtLeast(0)
    val lowStockItems: List<PantryItem> get() = pantryItems.filter { it.isLowStock }
}