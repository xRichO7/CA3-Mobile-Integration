package com.example.marsphotos.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.marsphotos.model.MealEntry
import com.example.marsphotos.model.MealType
import com.example.marsphotos.model.NutriUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

private const val TAG = "SmartPantry"

class NutriPantryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NutriUiState())
    val uiState: StateFlow<NutriUiState> = _uiState.asStateFlow()

    fun openAddDialog(mealType: MealType) {
        Log.d(TAG, "Opening Add Meal dialog for ${mealType.displayName}")
        _uiState.update { it.copy(isAddDialogOpen = true, activeAddMealType = mealType) }
    }

    fun closeAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = false) }
    }

    fun logFood(name: String, grams: Int, calories: Int, protein: Int, carbs: Int, fat: Int) {
        val currentState = _uiState.value
        val newEntry = MealEntry(
            id = UUID.randomUUID().toString(),
            mealType = currentState.activeAddMealType,
            foodName = name,
            quantityGrams = grams,
            calories = (calories * grams) / 100,
            protein = (protein * grams) / 100,
            carbs = (carbs * grams) / 100,
            fat = (fat * grams) / 100
        )
        Log.d(TAG, "Logged meal: ${newEntry.foodName} (${grams}g, ${newEntry.calories} kcal)")

        // Automatically deduct quantity from pantry stock
        val updatedPantry = currentState.pantryItems.map { pantry ->
            if (pantry.name.equals(name, ignoreCase = true)) {
                val remaining = (pantry.currentQtyGrams - grams).coerceAtLeast(0)
                Log.d(TAG, "Pantry deducted: ${pantry.name} now has ${remaining}g left")
                if (remaining <= pantry.minQtyThresholdGrams) {
                    Log.w(TAG, "LOW STOCK ALERT: ${pantry.name} dropped to ${remaining}g!")
                }
                pantry.copy(currentQtyGrams = remaining)
            } else {
                pantry
            }
        }

        _uiState.update {
            it.copy(
                mealEntries = it.mealEntries + newEntry,
                pantryItems = updatedPantry,
                isAddDialogOpen = false
            )
        }
    }

    fun deleteEntry(entryId: String) {
        val currentState = _uiState.value
        val entry = currentState.mealEntries.find { it.id == entryId } ?: return
        Log.d(TAG, "Deleted entry: ${entry.foodName} -> restored ${entry.quantityGrams}g to pantry")

        val updatedPantry = currentState.pantryItems.map { pantry ->
            if (pantry.name.equals(entry.foodName, ignoreCase = true)) {
                pantry.copy(currentQtyGrams = pantry.currentQtyGrams + entry.quantityGrams)
            } else {
                pantry
            }
        }

        _uiState.update {
            it.copy(
                mealEntries = it.mealEntries.filter { e -> e.id != entryId },
                pantryItems = updatedPantry
            )
        }
    }

    fun restockPantryItem(name: String, addGrams: Int) {
        Log.d(TAG, "Restocked pantry item: $name (+${addGrams}g)")
        _uiState.update { state ->
            val updated = state.pantryItems.map { item ->
                if (item.name.equals(name, ignoreCase = true)) {
                    item.copy(currentQtyGrams = item.currentQtyGrams + addGrams)
                } else item
            }
            state.copy(pantryItems = updated)
        }
    }
}