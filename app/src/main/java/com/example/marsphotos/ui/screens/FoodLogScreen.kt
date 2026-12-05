package com.example.marsphotos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.marsphotos.model.FoodItem
import com.example.marsphotos.model.MealEntry
import com.example.marsphotos.model.MealType
import com.example.marsphotos.model.NutriPantryUiState
import com.example.marsphotos.ui.theme.*

@Composable
fun FoodLogScreen(
    uiState: NutriPantryUiState,
    onOpenAddMealDialog: (MealType) -> Unit,
    onCloseAddMealDialog: () -> Unit,
    onAddMeal: (FoodItem, Int) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SageBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Food Log", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                    IconButton(onClick = {}, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.background(LightSageAccent, RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Calander", style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(onClick = {}, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.KeyboardArrowRight, contentDescription = null) }
                }
            }
        }

        Text("Today • ${uiState.selectedDate}", style = MaterialTheme.typography.bodyLarge, color = TextSecondaryGray)

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Type a food name...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardBackground,
                unfocusedContainerColor = CardBackground,
                focusedBorderColor = BorderLight,
                unfocusedBorderColor = BorderLight
            )
        )

        // Calories Eaten Today Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CALORIES EATEN TODAY", style = MaterialTheme.typography.labelSmall, color = TextSecondaryGray)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${uiState.totalCaloriesEaten}", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    Text(" / ${uiState.macroTargets.calorieTarget} kcal", color = TextSecondaryGray)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MacroSummaryValue("${uiState.totalProteinGrams}g", "Protein", MacroProteinTeal)
                    MacroSummaryValue("${uiState.totalCarbsGrams}g", "Carbs", MacroCarbsYellow)
                    MacroSummaryValue("${uiState.totalFatGrams}g", "Fat", MacroFatRed)
                    MacroSummaryValue("${uiState.caloriesLeft}", "Kcal Left", TextPrimaryDark)
                }

                LinearProgressIndicator(
                    progress = (uiState.totalCaloriesEaten.toFloat() / uiState.macroTargets.calorieTarget).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = Color(0xFF2E5A35),
                    trackColor = BorderLight
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(MealType.values()) { mealType ->
                val entriesForMeal = uiState.mealEntries.filter { it.mealType == mealType }
                MealCategoryCard(
                    mealType = mealType,
                    entries = entriesForMeal,
                    onAddClicked = { onOpenAddMealDialog(mealType) },
                    onDeleteEntry = onDeleteMeal
                )
            }
        }
    }

    if (uiState.isAddMealDialogOpen) {
        AddMealDialog(
            availableFoods = uiState.availableFoods,
            mealType = uiState.selectedMealTypeForAdd,
            onDismiss = onCloseAddMealDialog,
            onConfirmAdd = onAddMeal
        )
    }
}

@Composable
fun MacroSummaryValue(value: String, label: String, color: Color) {
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondaryGray)
    }
}

@Composable
fun MealCategoryCard(mealType: MealType, entries: List<MealEntry>, onAddClicked: () -> Unit, onDeleteEntry: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(mealType.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Button(
                    onClick = onAddClicked,
                    colors = ButtonDefaults.buttonColors(containerColor = LightSageAccent, contentColor = TextPrimaryDark),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (entries.isEmpty()) {
                Text("No food logged yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryGray, modifier = Modifier.padding(vertical = 8.dp))
            } else {
                entries.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row {
                                Text(entry.foodItem.name, fontWeight = FontWeight.Bold)
                                Text(" • ${entry.quantityGrams}g", color = TextSecondaryGray)
                            }
                            Text(
                                "${entry.timeString} • Protein ${entry.proteinGrams}g • Carbs ${entry.carbsGrams}g • Fat ${entry.fatGrams}g",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryGray
                            )
                        }

                        Row {
                            IconButton(onClick = {}, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            IconButton(onClick = { onDeleteEntry(entry.id) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddMealDialog(availableFoods: List<FoodItem>, mealType: MealType, onDismiss: () -> Unit, onConfirmAdd: (FoodItem, Int) -> Unit) {
    var selectedFood by remember { mutableStateOf(availableFoods.firstOrNull()) }
    var quantityText by remember { mutableStateOf("50") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to ${mealType.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select Food:")
                availableFoods.forEach { food ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = (selectedFood?.id == food.id), onClick = { selectedFood = food })
                        Text("${food.name} (${food.calories} kcal/100g)")
                    }
                }
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text("Quantity (grams)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val qty = quantityText.toIntOrNull() ?: 50
                selectedFood?.let { onConfirmAdd(it, qty) }
            }) { Text("Add Entry") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}