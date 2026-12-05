package com.example.marsphotos.ui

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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marsphotos.model.MealEntry
import com.example.marsphotos.model.MealType
import com.example.marsphotos.model.NutriUiState
import com.example.marsphotos.ui.theme.*
import com.example.marsphotos.ui.viewmodel.NutriPantryViewModel

@Composable
fun MarsPhotosApp() {
    MarsPhotosTheme {
        val viewModel: NutriPantryViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsState()
        var selectedTab by remember { mutableStateOf(0) }

        Scaffold(
            containerColor = SageBackground,
            bottomBar = {
                NavigationBar(containerColor = CardBackground) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Log") },
                        label = { Text("Food Log") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = {
                            Box {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Stock Up")
                                if (uiState.lowStockItems.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(MacroFatRed)
                                            .align(Alignment.TopEnd),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${uiState.lowStockItems.size}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        },
                        label = { Text("Stock Up Alerts") }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (selectedTab == 0) {
                    FoodLogAndSummaryTab(
                        uiState = uiState,
                        onOpenAdd = { mealType -> viewModel.openAddDialog(mealType) },
                        onDelete = { id -> viewModel.deleteEntry(id) }
                    )
                } else {
                    StockUpAlertsTab(
                        uiState = uiState,
                        onRestock = { name, grams -> viewModel.restockPantryItem(name, grams) }
                    )
                }
            }

            if (uiState.isAddDialogOpen) {
                AddMealDialog(
                    mealType = uiState.activeAddMealType,
                    onDismiss = { viewModel.closeAddDialog() },
                    onConfirm = { name, grams, cal, p, c, f ->
                        viewModel.logFood(name, grams, cal, p, c, f)
                    }
                )
            }
        }
    }
}

@Composable
fun FoodLogAndSummaryTab(
    uiState: NutriUiState,
    onOpenAdd: (MealType) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Food Log", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
            Text("Today • ${uiState.selectedDate}", color = TextSecondaryGray)
        }

        // Calories Eaten Today Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CALORIES EATEN TODAY", style = MaterialTheme.typography.labelSmall, color = TextSecondaryGray)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${uiState.totalCalories}", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    Text(" / ${uiState.calorieGoal} kcal", color = TextSecondaryGray)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MacroText("${uiState.totalProtein}g", "Protein", MacroProteinTeal)
                    MacroText("${uiState.totalCarbs}g", "Carbs", MacroCarbsYellow)
                    MacroText("${uiState.totalFat}g", "Fat", MacroFatRed)
                    MacroText("${uiState.caloriesLeft}", "Kcal Left", TextPrimaryDark)
                }

                LinearProgressIndicator(
                    progress = (uiState.totalCalories.toFloat() / uiState.calorieGoal).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = MacroProteinTeal,
                    trackColor = BorderLight
                )
            }
        }

        // Stock Up Alert Banner
        if (uiState.lowStockItems.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFF856404))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hey! You logged food and ${uiState.lowStockItems.size} items are running low. Stock up soon!",
                        color = Color(0xFF856404),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Meal Category List
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(MealType.values()) { mealType ->
                val entries = uiState.mealEntries.filter { it.mealType == mealType }
                MealCard(mealType = mealType, entries = entries, onAdd = { onOpenAdd(mealType) }, onDelete = onDelete)
            }
        }
    }
}

@Composable
fun StockUpAlertsTab(
    uiState: NutriUiState,
    onRestock: (String, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Stock Up Alerts", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        Text("Logging food automatically updates stock levels below:", color = TextSecondaryGray)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(uiState.pantryItems) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isLowStock) Color(0xFFFFEBEE) else CardBackground
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Stock: ${item.currentQtyGrams}g",
                                color = if (item.isLowStock) MacroFatRed else TextSecondaryGray
                            )
                        }

                        if (item.isLowStock) {
                            Button(
                                onClick = { onRestock(item.name, 500) },
                                colors = ButtonDefaults.buttonColors(containerColor = MacroFatRed)
                            ) {
                                Text("Stock Up (+500g)")
                            }
                        } else {
                            Text("In Stock", color = MacroProteinTeal, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MacroText(value: String, label: String, color: Color) {
    Column {
        Text(value, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondaryGray)
    }
}

@Composable
fun MealCard(mealType: MealType, entries: List<MealEntry>, onAdd: () -> Unit, onDelete: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(mealType.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                IconButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Add") }
            }

            if (entries.isEmpty()) {
                Text("No entries logged.", color = TextSecondaryGray, style = MaterialTheme.typography.bodySmall)
            } else {
                entries.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${entry.foodName} (${entry.quantityGrams}g)", fontWeight = FontWeight.Bold)
                            Text("${entry.calories} kcal • P:${entry.protein}g C:${entry.carbs}g F:${entry.fat}g", style = MaterialTheme.typography.labelSmall, color = TextSecondaryGray)
                        }
                        IconButton(onClick = { onDelete(entry.id) }) {
                            Icon(Icons.Default.Close, contentDescription = "Delete", tint = TextSecondaryGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddMealDialog(mealType: MealType, onDismiss: () -> Unit, onConfirm: (String, Int, Int, Int, Int, Int) -> Unit) {
    var foodName by remember { mutableStateOf("Oats") }
    var gramsText by remember { mutableStateOf("50") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Food to ${mealType.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = foodName, onValueChange = { foodName = it }, label = { Text("Food Name") })
                OutlinedTextField(value = gramsText, onValueChange = { gramsText = it }, label = { Text("Quantity (g)") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val g = gramsText.toIntOrNull() ?: 50
                onConfirm(foodName, g, 389, 10, 54, 7)
            }) { Text("Log Food") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}