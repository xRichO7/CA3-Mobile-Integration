package com.example.marsphotos.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.marsphotos.model.MealEntry
import com.example.marsphotos.model.MealType
import com.example.marsphotos.model.NutriUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class NutriPantryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NutriUiState())
    val uiState: StateFlow<NutriUiState> = _uiState.asStateFlow()

    fun openAddDialog(mealType: MealType) {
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

        // Automatically deduct quantity from pantry stock
        val updatedPantry = currentState.pantryItems.map { pantry ->
            if (pantry.name.equals(name, ignoreCase = true)) {
                pantry.copy(currentQtyGrams = (pantry.currentQtyGrams - grams).coerceAtLeast(0))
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