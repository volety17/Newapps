package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GymViewModel
import com.example.ui.MealLog
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.CharcoalGray
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LaserCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WarningOrange

@Composable
fun FuelScreen(
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val mealLogs by viewModel.mealLogs.collectAsState()
    val blueprint by viewModel.blueprint.collectAsState()

    var customMealInput by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf("Breakfast") }

    val calorieTarget = blueprint.dailyCalorieTarget
    val totalCalories = mealLogs.sumOf { it.calories }
    val totalProtein = mealLogs.sumOf { it.protein }
    val totalCarbs = mealLogs.sumOf { it.carbs }
    val totalFats = mealLogs.sumOf { it.fats }

    val caloriesRemaining = (calorieTarget - totalCalories).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Fuel Header
        item {
            Column {
                Text(
                    "INTEGRATED DIET & MICRO ELEMENTS",
                    fontSize = 11.sp,
                    color = LaserCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "Nutrition Kitchen",
                    fontSize = 28.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // CALORIES WHEEL/BAR CHART ROW
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BoxBorder(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "Calorie Status",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("CONSUMED", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
                            Text("$totalCalories", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Black)
                            Text("kcal", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        }

                        // Divider line
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(40.dp)
                                .background(Color.White.copy(alpha = 0.1f))
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TARGET BUDGET", fontSize = 10.sp, color = ElectricLime)
                            Text("$calorieTarget", fontSize = 24.sp, color = ElectricLime, fontWeight = FontWeight.Black)
                            Text("kcal", fontSize = 10.sp, color = ElectricLime.copy(alpha = 0.6f))
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(40.dp)
                                .background(Color.White.copy(alpha = 0.1f))
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("REMAINING", fontSize = 10.sp, color = LaserCyan)
                            Text("$caloriesRemaining", fontSize = 24.sp, color = LaserCyan, fontWeight = FontWeight.Black)
                            Text("kcal", fontSize = 10.sp, color = LaserCyan.copy(alpha = 0.6f))
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Progress budget bar
                    val percentage = (totalCalories.toFloat() / calorieTarget).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(percentage)
                                .clip(CircleShape)
                                .background(
                                    if (totalCalories > calorieTarget) WarningOrange
                                    else ElectricLime
                                )
                        )
                    }
                }
            }
        }

        // CONVERSATIONAL AI MEAL SEARCH INPUT (Reduce Friction)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BoxBorder(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "AI Conversational Food Logger",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Type what you ate (e.g. \"2 Paneer rotis\"). AI calculates proteins, carbs, and fats instantly.",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customMealInput,
                        onValueChange = { customMealInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        placeholder = { Text("Describe meal, size or voice notes...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Restaurant, null, tint = ElectricLime) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = ElectricLime,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Meal type selection chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Breakfast", "Lunch", "Dinner", "Snack").forEach { type ->
                            val selected = selectedMealType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) ElectricLime.copy(alpha = 0.15f)
                                        else Color.White.copy(alpha = 0.02f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) ElectricLime else Color.White.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedMealType = type }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    type,
                                    fontSize = 11.sp,
                                    color = if (selected) ElectricLime else Color.White,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (customMealInput.isNotBlank()) {
                                viewModel.addMealLog(customMealInput, selectedMealType)
                                customMealInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fast Log with AI Estimation", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // COACHS MICRO ELEMENT ALERT BOX
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF13111A))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = RoyalViolet, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "AI Biome Micronutrient Health Insights",
                            fontSize = 13.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    BulletPoint(text = "Include Lemon water/Vitamin C with your paneer to optimize non-heme iron absorption spaces.")
                    BulletPoint(text = "Sodium/Hydration ratio is high. Consume 500ml pure water with pink salt before your barbell session.")
                    BulletPoint(text = "Dietary Fiber is at 18g. Add oats or a raw cucumber to improve metabolic transit times.")
                }
            }
        }

        // LOGGED MEALS DIRECTORY LIST
        item {
            Text(
                "Logged Today",
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (mealLogs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No food logs tracked for today. Enter meals above to see macro allocations.",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(mealLogs) { log ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    colors = CardDefaults.cardColors(containerColor = CharcoalGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(LaserCyan.copy(alpha = 0.1f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        log.mealType.uppercase(),
                                        fontSize = 8.sp,
                                        color = LaserCyan,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = log.text,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MacroCounterTag(num = "${log.calories} kcal", label = "Energy")
                                MacroCounterTag(num = "${log.protein}g P", label = "Protein", highlight = true)
                                MacroCounterTag(num = "${log.carbs}g C", label = "Carbs")
                                MacroCounterTag(num = "${log.fats}g F", label = "Fat")
                            }
                        }

                        IconButton(onClick = { viewModel.deleteMealLog(log.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove Meal",
                                tint = WarningOrange.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun BulletPoint(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("•", color = LaserCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f),
            lineHeight = 15.sp
        )
    }
}

@Composable
fun MacroCounterTag(num: String, label: String, highlight: Boolean = false) {
    Text(
        text = "$num $label",
        fontSize = 10.sp,
        color = if (highlight) ElectricLime else Color.White.copy(alpha = 0.5f),
        fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal
    )
}

@Composable
fun BoxBorder() = BorderStroke(1.dp, Color(0xFF22222A))
