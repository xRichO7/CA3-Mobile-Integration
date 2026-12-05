package com.example.marsphotos.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.marsphotos.model.NutriPantryUiState
import com.example.marsphotos.ui.theme.*

@Composable
fun DashboardScreen(
    uiState: NutriPantryUiState,
    onNavigateToLog: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SageBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Today • ${uiState.selectedDate}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryGray
            )
            Text(
                text = "Good morning, ${uiState.userName}.",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimaryDark
            )
        }

        // 3 Macro Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroMetricCard(
                modifier = Modifier.weight(1f),
                title = "Protein",
                currentGrams = uiState.totalProteinGrams,
                targetGrams = uiState.macroTargets.proteinTargetGrams,
                dotColor = MacroProteinTeal
            )
            MacroMetricCard(
                modifier = Modifier.weight(1f),
                title = "Carbs",
                currentGrams = uiState.totalCarbsGrams,
                targetGrams = uiState.macroTargets.carbsTargetGrams,
                dotColor = MacroCarbsYellow
            )
            MacroMetricCard(
                modifier = Modifier.weight(1f),
                title = "Fats",
                currentGrams = uiState.totalFatGrams,
                targetGrams = uiState.macroTargets.fatTargetGrams,
                dotColor = MacroFatRed
            )
        }

        // Donut Chart & Progress Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val proteinProgress = (uiState.totalProteinGrams.toFloat() / uiState.macroTargets.proteinTargetGrams).coerceIn(0f, 1f)
                    val carbsProgress = (uiState.totalCarbsGrams.toFloat() / uiState.macroTargets.carbsTargetGrams).coerceIn(0f, 1f)
                    val fatProgress = (uiState.totalFatGrams.toFloat() / uiState.macroTargets.fatTargetGrams).coerceIn(0f, 1f)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 24.dp.toPx()
                        drawArc(color = BorderLight, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = strokeWidth))
                        drawArc(color = MacroProteinTeal, startAngle = -90f, sweepAngle = 120f * proteinProgress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                        drawArc(color = MacroCarbsYellow, startAngle = 35f, sweepAngle = 120f * carbsProgress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                        drawArc(color = MacroFatRed, startAngle = 160f, sweepAngle = 120f * fatProgress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MacroProgressRow("Today's Calories", "${uiState.totalCaloriesEaten}/${uiState.macroTargets.calorieTarget}", uiState.totalCaloriesEaten.toFloat() / uiState.macroTargets.calorieTarget, TextPrimaryDark)
                    MacroProgressRow("Protein", "${uiState.totalProteinGrams}/${uiState.macroTargets.proteinTargetGrams}g", uiState.totalProteinGrams.toFloat() / uiState.macroTargets.proteinTargetGrams, MacroProteinTeal)
                    MacroProgressRow("Carbs", "${uiState.totalCarbsGrams}/${uiState.macroTargets.carbsTargetGrams}g", uiState.totalCarbsGrams.toFloat() / uiState.macroTargets.carbsTargetGrams, MacroCarbsYellow)
                    MacroProgressRow("Fats", "${uiState.totalFatGrams}/${uiState.macroTargets.fatTargetGrams}g", uiState.totalFatGrams.toFloat() / uiState.macroTargets.fatTargetGrams, MacroFatRed)
                }
            }
        }

        // Recent Log Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                TextButton(onClick = onNavigateToLog) {
                    Text("Daily Log", color = TextSecondaryGray)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TextSecondaryGray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun MacroMetricCard(modifier: Modifier = Modifier, title: String, currentGrams: Int, targetGrams: Int, dotColor: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.bodySmall, color = TextSecondaryGray)
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = "$currentGrams", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                Text(text = "g", style = MaterialTheme.typography.bodySmall, color = TextSecondaryGray)
            }
            LinearProgressIndicator(
                progress = (currentGrams.toFloat() / targetGrams).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = dotColor,
                trackColor = BorderLight
            )
            Text("of ${targetGrams}g", style = MaterialTheme.typography.labelSmall, color = TextSecondaryGray)
        }
    }
}

@Composable
fun MacroProgressRow(title: String, valueText: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            Text(valueText, style = MaterialTheme.typography.bodyMedium, color = TextSecondaryGray)
        }
        LinearProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = color,
            trackColor = BorderLight
        )
    }
}