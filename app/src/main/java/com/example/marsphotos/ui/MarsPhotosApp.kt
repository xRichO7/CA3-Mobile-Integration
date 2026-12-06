package com.example.marsphotos.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.marsphotos.model.PantryItem
import com.example.marsphotos.ui.theme.*
import com.example.marsphotos.ui.viewmodel.NutriPantryViewModel

@Composable
fun MarsPhotosApp() {
    MarsPhotosTheme {
        val viewModel: NutriPantryViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsState()
        var selectedTab by remember { mutableStateOf(0) }


        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth > 600.dp

            Scaffold(
                containerColor = SageBackground,
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(containerColor = CardBackground) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.DateRange, contentDescription = "Meal Prep Log") },
                                label = { Text("Meal Prep Log") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = {
                                    Box {
                                        Icon(Icons.Default.ShoppingCart, contentDescription = "Home Pantry")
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
                                label = { Text("Home Pantry") }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    if (isWideScreen) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.weight(1f)) {
                                FoodLogAndSummaryTab(
                                    uiState = uiState,
                                    onOpenAdd = { mealType -> viewModel.openAddDialog(mealType) },
                                    onDelete = { id -> viewModel.deleteEntry(id) }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                StockUpAlertsTab(
                                    uiState = uiState,
                                    onRestock = { name, grams -> viewModel.restockPantryItem(name, grams) }
                                )
                            }
                        }
                    } else {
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
                }

                if (uiState.isAddDialogOpen) {
                    AddMealDialog(
                        mealType = uiState.activeAddMealType,
                        pantryItems = uiState.pantryItems,
                        onDismiss = { viewModel.closeAddDialog() },
                        onConfirm = { name, grams, cal, p, c, f ->
                            viewModel.logFood(name, grams, cal, p, c, f)
                        }
                    )
                }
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Smart Pantry & Meal Prep", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
            Text("Log meals to auto-deduct home ingredients • ${uiState.selectedDate}", color = TextSecondaryGray, style = MaterialTheme.typography.bodySmall)
        }

        // Daily Meal Prep Nutrition Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("MEAL PREP MACROS LOGGED TODAY", style = MaterialTheme.typography.labelSmall, color = TextSecondaryGray)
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

        // Low Stock Alert Banner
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
                        text = "Low Stock Alert: ${uiState.lowStockItems.joinToString { it.name }} running low for meal prep!",
                        color = Color(0xFF856404),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Home Pantry Inventory", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        Text("Automatically subtracted when you log meals. Keep stock above thresholds for meal prep:", color = TextSecondaryGray, style = MaterialTheme.typography.bodySmall)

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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "At Home: ${item.currentQtyGrams}g (Alert below ${item.minQtyThresholdGrams}g)",
                                color = if (item.isLowStock) MacroFatRed else TextSecondaryGray,
                                style = MaterialTheme.typography.bodySmall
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
                            Text("Ready to Prep", color = MacroProteinTeal, fontWeight = FontWeight.Bold)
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
    var expanded by remember { mutableStateOf(true) }

    //Spring expand/collapse animation
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(mealType.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand or Collapse"
                    )
                }
                IconButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Log Meal") }
            }

            if (expanded) {
                if (entries.isEmpty()) {
                    Text("No meal prep logged yet.", color = TextSecondaryGray, style = MaterialTheme.typography.bodySmall)
                } else {
                    entries.forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${entry.foodName} (${entry.quantityGrams}g)", fontWeight = FontWeight.Bold)
                                Text(
                                    "${entry.calories} kcal • P:${entry.protein}g C:${entry.carbs}g F:${entry.fat}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondaryGray
                                )
                            }
                            IconButton(onClick = { onDelete(entry.id) }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextSecondaryGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealDialog(
    mealType: MealType,
    pantryItems: List<PantryItem>,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Int, Int, Int, Int) -> Unit
) {
    var foodName by remember { mutableStateOf("Chicken Breast") }
    var gramsText by remember { mutableStateOf("250") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Meal to ${mealType.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select from Home Pantry or type below:", style = MaterialTheme.typography.labelMedium, color = TextSecondaryGray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(pantryItems) { item ->
                        FilterChip(
                            selected = foodName.equals(item.name, ignoreCase = true),
                            onClick = { foodName = item.name },
                            label = { Text("${item.name} (${item.currentQtyGrams}g)") }
                        )
                    }
                }
                OutlinedTextField(value = foodName, onValueChange = { foodName = it }, label = { Text("Ingredient Name") })
                OutlinedTextField(value = gramsText, onValueChange = { gramsText = it }, label = { Text("Quantity Used (g)") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val g = gramsText.toIntOrNull() ?: 100

                val (cal, p, c, f) = when (foodName.trim().lowercase()) {
                    "oats" -> listOf(389, 13, 66, 7)
                    "eggs" -> listOf(155, 13, 1, 11)
                    "milk" -> listOf(42, 3, 5, 1)
                    else -> listOf(165, 31, 0, 4) // Chicken Breast default
                }
                onConfirm(foodName, g, cal, p, c, f)
            }) { Text("Log & Deduct Stock") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}