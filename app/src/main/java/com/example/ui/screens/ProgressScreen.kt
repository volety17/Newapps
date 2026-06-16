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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GymViewModel
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.CharcoalGray
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LaserCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WarningOrange

@Composable
fun ProgressScreen(
    viewModel: GymViewModel,
    onTabSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val blueprint by viewModel.blueprint.collectAsState()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress Header
        item {
            Column {
                Text(
                    "BIOMETRIC METRICS & ROBUST PREDICTIONS",
                    fontSize = 11.sp,
                    color = RoyalViolet,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "Elite Analytics",
                    fontSize = 28.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // COHN'S INTEGRATE PREDICTION DECK
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFF23232C)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(ElectricLime.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.TrendingUp, null, tint = ElectricLime, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "AI Predictive Health Deck",
                            fontSize = 16.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "Our neural algorithms forecast your progress and energy states continuously, updating target values.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    PredictionRow(
                        title = "Protein Pace Forecast",
                        forecast = "Expected to finish day at 88g (Deficit of 52g protein)",
                        recommendation = "Add a standard 40g Whey shake or 150g baked Paneer block by PM.",
                        color = WarningOrange
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.05f))

                    PredictionRow(
                        title = "Fatigue & Contractility Index",
                        forecast = "Knee/Lumbar kinetic fatigue registered at 42%",
                        recommendation = "Sufficient power for Barbell presses. Limit Back Squats to 3 sets today.",
                        color = LaserCyan
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.05f))

                    PredictionRow(
                        title = "Adherence & Consistency Score",
                        forecast = "Predicted at 94% on Week 4",
                        recommendation = "You have bypassed mid-week inertia 2 weeks in a row. Elite focus!",
                        color = ActiveGreen
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.05f))

                    PredictionRow(
                        title = "Weight Forecast Model",
                        forecast = "Expected dry weight: 70.8kg on Week 4",
                        recommendation = "Projected 1.2kg fat loss based on logging active breakfast metrics.",
                        color = RoyalViolet
                    )
                }
            }
        }

        // BLUEPRINT CONTAINER
        if (!onboardingCompleted) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, ElectricLime.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151515)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = ElectricLime,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Transformation Blueprint Locked",
                            fontSize = 16.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Complete the conversational onboarding with Coach to generate your personalized 90-day training timeline and calorie targets.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onTabSelect(4) }, // Coach Tab (which triggers Onboarding!)
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Formulate Blueprint Now", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        } else {
            // UNLOCKED PREMIUM BLUEPRINT
            item {
                Text(
                    "Your Transformation Blueprint",
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, LaserCyan.copy(alpha = 0.3f)),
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
                                "Locked Target: ${blueprint.goals}",
                                fontSize = 14.sp,
                                color = LaserCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ActiveGreen.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("ACTIVE", fontSize = 10.sp, color = ActiveGreen, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Stats Summary Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BlueprintStat(label = "Calorie Target", value = "${blueprint.dailyCalorieTarget}", weight = 1f)
                            BlueprintStat(label = "Protein Split", value = "${blueprint.proteinTarget}g", weight = 1f)
                            BlueprintStat(label = "90d Growth Est.", value = "1.5 kg", weight = 1.2f)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Text Analysis blocks
                        Text("BIOMECHANICS ANALYSIS", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = blueprint.bodyAnalysis,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("HABIT ALIGNMENT INJUNCTIONS", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        blueprint.habitPriorities.forEach { priority ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.TurnedInNot, null, tint = LaserCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(priority, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("90-DAY TRANSFORMATION TIMELINE", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        blueprint.roadmap90Days.forEachIndexed { idx, stage ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(RoyalViolet),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${idx + 1}", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stage,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.resetOnboarding() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Recalculate Onboarding Blueprint", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "FitForce Pro v2 Elite Premium Suite • Multi-Frequency Biomechanics Analysis Engine",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.3f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PredictionRow(
    title: String,
    forecast: String,
    recommendation: String,
    color: Color
) {
    Column {
        Text(
            title,
            fontSize = 14.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = forecast,
                fontSize = 12.sp,
                color = color,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "↳ Recommendation: $recommendation",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.6f),
            lineHeight = 15.sp
        )
    }
}

@Composable
fun RowScope.BlueprintStat(
    label: String,
    value: String,
    weight: Float
) {
    Card(
        modifier = Modifier.weight(weight),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        colors = CardDefaults.cardColors(containerColor = CharcoalGray)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 9.sp, color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 16.sp, color = ElectricLime, fontWeight = FontWeight.Bold)
        }
    }
}
