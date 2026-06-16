package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.CardSlate
import com.example.ui.theme.CharcoalGray
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LaserCyan
import com.example.ui.theme.RoyalViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val equipmentList by viewModel.equipmentList.collectAsState()
    val routinesList by viewModel.routinesList.collectAsState()
    val logsList by viewModel.logsList.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isTrainerResponding by viewModel.isTrainerResponding.collectAsState()
    val isWorkoutGenerating by viewModel.isWorkoutGenerating.collectAsState()
    val workoutGenerationFeedback by viewModel.workoutGenerationFeedback.collectAsState()
    val activeRoutine by viewModel.activeRoutine.collectAsState()
    val activeSeconds by viewModel.activeWorkoutSeconds.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    // Dialog state controllers for on-demand utility screens
    var showMyGymDialog by remember { mutableStateOf(false) }
    var showLogsDialog by remember { mutableStateOf(false) }
    var showGlobalAskDialog by remember { mutableStateOf(false) }
    var globalAskInput by remember { mutableStateOf("") }

    // Active Focus Workout Screen
    activeRoutine?.let { routine ->
        PerformWorkoutScreen(
            routine = routine,
            elapsedSeconds = activeSeconds,
            onIncrementTimer = { viewModel.incrementTimer() },
            onCancelWorkout = { viewModel.abandonWorkout() },
            onCompleteWorkout = { notes -> viewModel.finishWorkout(notes) },
            onAskTrainerAboutExercise = { exerciseName ->
                // Automatically switches to Chat tab and issues instruction query
                selectedTab = 4
                viewModel.sendChatMessage("What is the correct form and elite target tips for $exerciseName? Let me know how to execute safely.")
                viewModel.abandonWorkout()
            },
            modifier = modifier
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "FITFORCE PRO",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ElectricLime)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "v2 PEX",
                                fontSize = 8.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                },
                actions = {
                    // Logs History Action Button
                    IconButton(onClick = { showLogsDialog = true }) {
                        Icon(imageVector = Icons.Default.History, contentDescription = "Logs History Tracker", tint = LaserCyan)
                    }
                    // Gear Setup Action Button
                    IconButton(onClick = { showMyGymDialog = true }) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "My Gym Hardware Setup", tint = ElectricLime)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("app_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // 5 Tabs Layout
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home Adaptive Dashboard") },
                    label = { Text("Home", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_home")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(imageVector = Icons.Default.FitnessCenter, contentDescription = "Perform Training") },
                    label = { Text("Train", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_workouts")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(imageVector = Icons.Default.Fastfood, contentDescription = "Nutrition Fuel") },
                    label = { Text("Fuel", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_fuel")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(imageVector = Icons.Default.Leaderboard, contentDescription = "Biometric Blueprint") },
                    label = { Text("Progress", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_progress")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(imageVector = Icons.Default.SupportAgent, contentDescription = "Active Coach") },
                    label = { Text("Coach", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_coach")
                )
            }
        },
        floatingActionButton = {
            // GLOBAL PERSISTENT AI CHAT BUTTON "Ask Coach"
            FloatingActionButton(
                onClick = { showGlobalAskDialog = true },
                containerColor = ElectricLime,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Ask Coach Assistant")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ask Coach", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    viewModel = viewModel,
                    onTabSelect = { tabIdx -> selectedTab = tabIdx }
                )
                1 -> WorkoutsScreen(
                    routines = routinesList,
                    isGenerating = isWorkoutGenerating,
                    generationFeedback = workoutGenerationFeedback,
                    onGenerate = { focusDesc -> viewModel.generateRoutine(focusDesc) },
                    onStartWorkout = { routine -> viewModel.startWorkout(routine) },
                    onDeleteWorkout = { routine -> viewModel.deleteRoutine(routine) },
                    onClearFeedback = { viewModel.clearGenerationFeedback() }
                )
                2 -> FuelScreen(
                    viewModel = viewModel
                )
                3 -> ProgressScreen(
                    viewModel = viewModel,
                    onTabSelect = { tabIdx -> selectedTab = tabIdx }
                )
                4 -> TrainerChatScreen(
                    viewModel = viewModel
                )
            }
        }
    }

    // "My Gym" Equipment Setup Dialog Section
    if (showMyGymDialog) {
        AlertDialog(
            onDismissRequest = { showMyGymDialog = false },
            title = {
                Text(
                    "Available Hardware Profile",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Box(modifier = Modifier.height(350.dp)) {
                    EquipmentScreen(
                        equipmentList = equipmentList,
                        onToggle = { item -> viewModel.toggleEquipment(item) },
                        onSaveEdit = { item, w, notes -> viewModel.submitNewEquipmentWeight(item, w, notes) }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showMyGymDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Color.Black)
                ) {
                    Text("Close Setup", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardSlate
        )
    }

    // "Logs Tracker" Dialogue Sheet Section
    if (showLogsDialog) {
        AlertDialog(
            onDismissRequest = { showLogsDialog = false },
            title = {
                Text(
                    "Historic Workout Logs",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Box(modifier = Modifier.height(350.dp)) {
                    HistoryScreen(
                        logs = logsList
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLogsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCyan, contentColor = Color.Black)
                ) {
                    Text("Dismiss", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardSlate
        )
    }

    // Global AI Ask Question Dialog Overlay
    if (showGlobalAskDialog) {
        AlertDialog(
            onDismissRequest = { showGlobalAskDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = ElectricLime, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ask Coach Apex Anything", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        "Submit a direct query about form correction, exercises, diet, or progressive load recommendations from home.",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = globalAskInput,
                        onValueChange = { globalAskInput = it },
                        placeholder = { Text("What are best targets using 10kg dumbbells?", fontSize = 12.sp) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = ElectricLime,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (globalAskInput.isNotBlank()) {
                            viewModel.sendChatMessage(globalAskInput)
                            globalAskInput = ""
                            showGlobalAskDialog = false
                            selectedTab = 4 // Switch strictly to chat list display!
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Color.Black)
                ) {
                    Text("Submit Query", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGlobalAskDialog = false }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                }
            },
            containerColor = CardSlate
        )
    }
}
