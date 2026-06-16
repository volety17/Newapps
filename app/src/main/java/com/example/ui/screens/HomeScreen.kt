package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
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

@Composable
fun HomeScreen(
    viewModel: GymViewModel,
    onTabSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val timeOfDay by viewModel.activeTimeOfDay.collectAsState()
    val loggedWeight by viewModel.loggedWeight.collectAsState()
    val missionWorkout by viewModel.missionWorkout.collectAsState()
    val missionSteps by viewModel.missionSteps.collectAsState()
    val missionProtein by viewModel.missionProtein.collectAsState()
    val missionWater by viewModel.missionWater.collectAsState()
    val stepCount by viewModel.stepCount.collectAsState()
    val waterIntake by viewModel.waterIntakeMl.collectAsState()
    val mealLogs by viewModel.mealLogs.collectAsState()
    val blueprint by viewModel.blueprint.collectAsState()
    val currentMood by viewModel.currentMood.collectAsState()

    var showWeightDialog by remember { mutableStateOf(false) }
    var weightInput by remember { mutableStateOf(loggedWeight.toString()) }

    // Aggregate statistics
    val totalCaloriesConsumed = mealLogs.sumOf { it.calories }
    val totalProteinConsumed = mealLogs.sumOf { it.protein }
    val totalCarbsConsumed = mealLogs.sumOf { it.carbs }
    val totalFatsConsumed = mealLogs.sumOf { it.fats }

    val caloriesRemaining = (blueprint.dailyCalorieTarget - totalCaloriesConsumed).coerceAtLeast(0)
    val proteinRemaining = (blueprint.proteinTarget - totalProteinConsumed).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Elite Header with Time Shift Controls
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "FitForce Pro",
                            fontSize = 13.sp,
                            color = ElectricLime,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Good ${timeOfDay} Sai",
                            fontSize = 28.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Streak Indicator
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔥", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "12 Days",
                                fontSize = 12.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Time shift simulation controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Morning", "Afternoon", "Evening").forEach { t ->
                        val active = timeOfDay == t
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (active) ElectricLime else Color.White.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.updateTimeOfDay(t) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = t,
                                color = if (active) ElectricLime else Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // COACH INTELLIGENCE LAYER MESSAGE
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF2C2C35)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ElectricLime.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubble,
                            contentDescription = "Coach Voice",
                            tint = ElectricLime,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Coach",
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ElectricLime)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    "AI COACH",
                                    fontSize = 8.sp,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val coachMessage = when (timeOfDay) {
                            "Morning" -> "Bhai, today isn't about motivation. It's about showing up. Take that first sip of water, pull down that resistance band, and let's go!"
                            "Afternoon" -> "You have $proteinRemaining g protein left to conquer. If you feel hungry now, it's because your breakfast was lean. Fuel up with clean paneer or tofu!"
                            else -> "10k steps + intense routine + high protein in one day? That's elite. Recovery score is 92%. Get to bed early, bhai."
                        }
                        Text(
                            text = coachMessage,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // ADAPTIVE MISSION BOARD
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.3.dp, Color(0xFF2C223C)), // subtle premium gradient glow feel
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Mission",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        val totalMissions = 4
                        val completedCount = (if (missionWorkout) 1 else 0) +
                                (if (missionSteps) 1 else 0) +
                                (if (missionProtein) 1 else 0) +
                                (if (missionWater) 1 else 0)
                        
                        Text(
                            text = "$completedCount/$totalMissions Complete",
                            fontSize = 12.sp,
                            color = if (completedCount == 4) ActiveGreen else LaserCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mission Checklists
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MissionRow(
                            title = "Complete 30m Workout",
                            description = "Keep up muscle contractile density",
                            isCompleted = missionWorkout,
                            onToggle = { viewModel.toggleMissionWorkout() }
                        )
                        MissionRow(
                            title = "Hit 10,000 Steps Tracker",
                            description = "Current: $stepCount / 10000",
                            isCompleted = missionSteps,
                            onToggle = { viewModel.toggleMissionSteps() }
                        )
                        MissionRow(
                            title = "Hit Daily Protein Target",
                            description = "Current: $totalProteinConsumed g / ${blueprint.proteinTarget}g",
                            isCompleted = missionProtein,
                            onToggle = { viewModel.toggleMissionProtein() }
                        )
                        MissionRow(
                            title = "Reach 3L Hydration",
                            description = "Current: $waterIntake ml / 3000ml",
                            isCompleted = missionWater,
                            onToggle = { viewModel.toggleMissionWater() }
                        )
                    }
                }
            }
        }

        // REAL-TIME MACROS WIDGET
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFF2C2C35)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Fuel Integration",
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("CALORIES CONSUMED", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                            Text("$totalCaloriesConsumed kcal", fontSize = 22.sp, color = Color.White, fontWeight = FontWeight.Black)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("BUDGET REMAINING", fontSize = 10.sp, color = ElectricLime)
                            Text("$caloriesRemaining kcal", fontSize = 22.sp, color = ElectricLime, fontWeight = FontWeight.Black)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mini Progress Lines
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MacroBar(name = "Protein", current = totalProteinConsumed, target = blueprint.proteinTarget, color = ElectricLime)
                        MacroBar(name = "Carbs", current = totalCarbsConsumed, target = blueprint.carbsTarget, color = LaserCyan)
                        MacroBar(name = "Fats", current = totalFatsConsumed, target = blueprint.fatsTarget, color = RoyalViolet)
                    }
                }
            }
        }

        // STATS AND COOP GRID
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Weight Widget
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showWeightDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF22222A)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("WEIGHT", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                            Icon(Icons.Default.Scale, null, tint = LaserCyan, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("$loggedWeight kg", fontSize = 22.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Tap to update", fontSize = 10.sp, color = LaserCyan)
                    }
                }

                // Sleep Widget
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF22222A)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SLEEP SCORE", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                            Icon(Icons.Default.Bedtime, null, tint = RoyalViolet, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("88 / 100", fontSize = 22.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("7.8h resting", fontSize = 10.sp, color = RoyalViolet)
                    }
                }
            }
        }

        // QUICK COUNTER OPERATIONS (Reduce Friction)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF2C2C35)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Instant Tracking Controls",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Quick Water + 250ml
                        Button(
                            onClick = { viewModel.incrementWater(250) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.LocalDrink, contentDescription = null, tint = LaserCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Water +250ml", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Quick Water + 500ml
                        Button(
                            onClick = { viewModel.incrementWater(500) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.LocalDrink, contentDescription = null, tint = LaserCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Water +500ml", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Steps +1500
                        Button(
                            onClick = { viewModel.addSteps(1500) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = ElectricLime, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Walk +1500", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // SMART CONTEXT QUICK ACTIONS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Smart Action Hub",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        icon = Icons.Default.CameraAlt,
                        label = "Analyze Form",
                        color = ElectricLime,
                        onClick = { onTabSelect(4) } // Coach Tab
                    )
                    QuickActionButton(
                        icon = Icons.Default.Fastfood,
                        label = "Log Meals",
                        color = LaserCyan,
                        onClick = { onTabSelect(2) } // Fuel Tab
                    )
                    QuickActionButton(
                        icon = Icons.Default.TrendingUp,
                        label = "Blueprint",
                        color = RoyalViolet,
                        onClick = { onTabSelect(3) } // Progress Tab
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Weight Update Dialog
    if (showWeightDialog) {
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("Log Current Weight", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Weight (kg)") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = ElectricLime,
                        focusedBorderColor = ElectricLime
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = weightInput.toFloatOrNull() ?: loggedWeight
                        viewModel.updateWeight(parsed)
                        showWeightDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Color.Black)
                ) {
                    Text("Save Weight", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                }
            },
            containerColor = CharcoalGray
        )
    }
}

@Composable
fun MissionRow(
    title: String,
    description: String,
    isCompleted: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.02f))
            .clickable { onToggle() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    if (isCompleted) ActiveGreen.copy(alpha = 0.2f)
                    else Color.White.copy(alpha = 0.05f)
                )
                .border(
                    width = 1.5.dp,
                    color = if (isCompleted) ActiveGreen else Color.White.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = ActiveGreen,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = if (isCompleted) Color.White.copy(alpha = 0.6f) else Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
fun MacroBar(
    name: String,
    current: Int,
    target: Int,
    color: Color
) {
    val progress = if (target > 0) (current.toFloat() / target).coerceIn(0f, 1f) else 0f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(name, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
            Text("$current g / $target g", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun RowScope.QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(CharcoalGray)
            .border(1.dp, color.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
