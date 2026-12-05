package com.example.marsphotos.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.marsphotos.data.PantryRepository
import com.example.marsphotos.model.FoodItem
import com.example.marsphotos.model.GroceryItem
import com.example.marsphotos.model.MealEntry
import com.example.marsphotos.model.MealType
import com.example.marsphotos.model.NutriPantryUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class NutriPantryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        NutriPantryUiState(
            mealEntries = PantryRepository.initialMealEntries,
            pantryItems = PantryRepository.initialPantry,
            groceryItems = PantryRepository.initialGroceryList,
            availableFoods = PantryRepository.sampleFoods
        )
    )
    val uiState: StateFlow<NutriPantryUiState> = _uiState.asStateFlow()

    fun openAddMealDialog(mealType: MealType) {
        _uiState.update {
            it.copy(
                isAddMealDialogOpen = true,
                selectedMealTypeForAdd = mealType
            )
        }
    }

    fun closeAddMealDialog() {
        _uiState.update { it.copy(isAddMealDialogOpen = false) }
    }

    fun addMealEntry(foodItem: FoodItem, quantityGrams: Int) {
        val currentState = _uiState.value
        val newEntry = MealEntry(
            id = UUID.randomUUID().toString(),
            mealType = currentState.selectedMealTypeForAdd,
            foodItem = foodItem,
            quantityGrams = quantityGrams,
            timeString = "8:00 AM",
            dateString = currentState.selectedDate
        )

        // Auto-deduct quantity from Pantry stock
        val updatedPantry = currentState.pantryItems.map { pantryItem ->
            if (pantryItem.name.equals(foodItem.name, ignoreCase = true)) {
                val newQty = (pantryItem.currentQtyGrams - quantityGrams).coerceAtLeast(0)
                pantryItem.copy(currentQtyGrams = newQty)
            } else {
                pantryItem
            }
        }

        // Auto-add to grocery list if stock falls below minimum
        val updatedGrocery = currentState.groceryItems.toMutableList()
        updatedPantry.filter { it.isLowStock }.forEach { lowStockItem ->
            if (updatedGrocery.none { it.name.equals(lowStockItem.name, ignoreCase = true) }) {
                updatedGrocery.add(
                    GroceryItem(
                        id = UUID.randomUUID().toString(),
                        name = lowStockItem.name,
                        qtyNeeded = 500
                    )
                )
            }
        }

        _uiState.update {
            it.copy(
                mealEntries = it.mealEntries + newEntry,
                pantryItems = updatedPantry,
                groceryItems = updatedGrocery,
                isAddMealDialogOpen = false
            )
        }
    }

    fun deleteMealEntry(entryId: String) {
        val currentState = _uiState.value
        val entryToDelete = currentState.mealEntries.find { it.id == entryId } ?: return

        // Restore pantry quantity when entry is deleted
        val updatedPantry = currentState.pantryItems.map { pantryItem ->
            if (pantryItem.name.equals(entryToDelete.foodItem.name, ignoreCase = true)) {
                pantryItem.copy(currentQtyGrams = pantryItem.currentQtyGrams + entryToDelete.quantityGrams)
            } else {
                pantryItem
            }
        }

        _uiState.update {
            it.copy(
                mealEntries = it.mealEntries.filter { entry -> entry.id != entryId },
                pantryItems = updatedPantry
            )
        }
    }

    fun toggleGroceryItem(groceryId: String) {
        val currentState = _uiState.value
        val groceryItem = currentState.groceryItems.find { it.id == groceryId } ?: return
        val newIsBought = !groceryItem.isBought

        // Replenish pantry stock if marked as bought
        val updatedPantry = if (newIsBought) {
            currentState.pantryItems.map { item ->
                if (item.name.equals(groceryItem.name, ignoreCase = true)) {
                    item.copy(currentQtyGrams = item.currentQtyGrams + groceryItem.qtyNeeded)
                } else {
                    item
                }
            }
        } else {
            currentState.pantryItems
        }

        val updatedGrocery = currentState.groceryItems.map { item ->
            if (item.id == groceryId) item.copy(isBought = newIsBought) else item
        }

        _uiState.update {
            it.copy(
                groceryItems = updatedGrocery,
                pantryItems = updatedPantry
            )
        }
    }
}