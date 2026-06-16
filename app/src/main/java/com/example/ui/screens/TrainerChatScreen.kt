package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ChatMessage
import com.example.ui.GymViewModel
import com.example.ui.theme.ActiveGreen
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LaserCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WarningOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainerChatScreen(
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isResponding by viewModel.isTrainerResponding.collectAsState()
    
    // Onboarding values
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    val onboardingStep by viewModel.onboardingStep.collectAsState()
    val onboardingSelections by viewModel.onboardingSelections.collectAsState()
    val blueprint by viewModel.blueprint.collectAsState()

    // Form checker simulator values
    val formExercise by viewModel.selectedFormExercise.collectAsState()
    val formStatus by viewModel.formAnalysisStatus.collectAsState()
    val formScore by viewModel.formAnalysisScore.collectAsState()
    val formCues by viewModel.formAnalysisCues.collectAsState()

    var showFormChecker by remember { mutableStateOf(false) }

    if (!onboardingCompleted) {
        // CONVERSATIONAL SETUP ENGINE
        ConversationalOnboardingFlow(
            onboardingStep = onboardingStep,
            onboardingSelections = onboardingSelections,
            blueprint = blueprint,
            onSubmitAnswer = { k, v -> viewModel.submitOnboardingAnswer(k, v) },
            onAdvance = { viewModel.advanceOnboardingStep() },
            onBack = { viewModel.goBackOnboardingStep() },
            onComplete = { viewModel.completeOnboarding() },
            modifier = modifier
        )
    } else {
        // STANDARD CHAT & FORM ASSESSMENT ENGINE
        var textInput by remember { mutableStateOf("") }
        val listState = rememberLazyListState()

        val quickQuestions = listOf(
            "Give me form cues for squats",
            "Alternative for overhead press?",
            "How to use resistance bands?",
            "Best high-protein breakfast list?"
        )

        LaunchedEffect(chatHistory.size, isResponding) {
            if (chatHistory.isNotEmpty()) {
                listState.animateScrollToItem(chatHistory.size - 1)
            }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp)
        ) {
            // Coach Header with Dynamic Form Checker Toggle Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ElectricLime.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubble,
                            contentDescription = null,
                            tint = ElectricLime,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Coach",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ElectricLime)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "ELITE",
                                    fontSize = 8.sp,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Text(
                            text = "Sitting beside you every step",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }

                // AI Form Check Toggle Button
                Button(
                    onClick = { showFormChecker = !showFormChecker },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showFormChecker) RoyalViolet else Color.White.copy(alpha = 0.05f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = if (showFormChecker) Color.White else LaserCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "AI Form Check",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // COLLAPSIBLE CAMERA BIOMECHANICS SIMULATOR
            AnimatedVisibility(
                visible = showFormChecker,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, RoyalViolet.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111015))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Live Posture Form Checker",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            IconButton(onClick = { viewModel.resetFormAnalysis() }) {
                                Icon(Icons.Default.Refresh, "Reset", tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Exercise selector row
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            maxItemsInEachRow = 4
                        ) {
                            listOf("Squat", "Deadlift", "Bicep Curl", "Chest Press").forEach { ex ->
                                val selected = formExercise == ex
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) LaserCyan.copy(alpha = 0.15f)
                                            else Color.White.copy(alpha = 0.03f)
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) LaserCyan else Color.White.copy(alpha = 0.1f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.setFormExercise(ex) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(ex, fontSize = 11.sp, color = if (selected) LaserCyan else Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // CAMERA SIMULATOR BOX
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black)
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            when (formStatus) {
                                "Not Started" -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.CameraAlt, null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(32.dp))
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Camera Feed Sandboxed", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                                        Text("Press analyze beneath to submit form", fontSize = 10.sp, color = Color.White.copy(alpha = 0.3f))
                                    }
                                }
                                "Recording" -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = WarningOrange, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("RECORDING BIOMECHANICS VECTORS...", fontSize = 11.sp, color = WarningOrange, fontWeight = FontWeight.Bold)
                                        Text("Maintain joint alignments clear to frame space", fontSize = 9.sp, color = Color.White.copy(alpha = 0.4f))
                                    }
                                }
                                "Analyzing" -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = LaserCyan, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("EXTRACTING SKELETAL JOINTS & TORSO PATH...", fontSize = 11.sp, color = LaserCyan, fontWeight = FontWeight.Bold)
                                        Text("Comparing to elite kinetic models...", fontSize = 9.sp, color = Color.White.copy(alpha = 0.4f))
                                    }
                                }
                                "Completed" -> {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("BIOMECHANICS REPORT COMPILED", fontSize = 10.sp, color = ActiveGreen, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "$formScore / 100 Score",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (formScore >= 85) ActiveGreen else ElectricLime
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Coach assessment added to conversation below.",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }

                        if (formStatus == "Not Started" || formStatus == "Completed") {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.triggerFormAnalysis() },
                                colors = ButtonDefaults.buttonColors(containerColor = LaserCyan, contentColor = Color.Black),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                              ) {
                                Text("Trigger Biometric Form Analysis", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (formCues.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("BIOMETRIC DEVIATION FEEDBACK:", fontSize = 10.sp, color = LaserCyan, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            formCues.forEach { cue ->
                                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                                    Text("⚠", color = WarningOrange, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(cue, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }

            // CHAT HISTORY LIST
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 4.dp)
            ) {
                items(chatHistory) { msg ->
                    ChatBubble(message = msg)
                }

                if (isResponding) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                                color = ElectricLime
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Coach is considering your setup...",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick Question Chips Row
            ScrollableTabRow(
                selectedTabIndex = 0,
                edgePadding = 0.dp,
                indicator = {},
                divider = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                quickQuestions.forEach { question ->
                    Tab(
                        selected = false,
                        onClick = { viewModel.sendChatMessage(question) },
                        text = {
                            Text(
                                text = question,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LaserCyan
                            )
                        },
                        modifier = Modifier
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(LaserCyan.copy(alpha = 0.08f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Text input panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            "Type to converse or ask Coach...",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ElectricLime,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_text_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendChatMessage(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (textInput.isNotBlank()) ElectricLime
                            else Color.White.copy(alpha = 0.05f)
                        )
                        .testTag("send_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (textInput.isNotBlank()) Color.Black else Color.White.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationalOnboardingFlow(
    onboardingStep: Int,
    onboardingSelections: Map<String, String>,
    blueprint: com.example.ui.TransformationBlueprint,
    onSubmitAnswer: (String, String) -> Unit,
    onAdvance: () -> Unit,
    onBack: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.2.dp, ElectricLime.copy(alpha = 0.2f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Header with Progress Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "CONVERSATIONAL SETUP",
                        fontSize = 11.sp,
                        color = ElectricLime,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "Step ${onboardingStep + 1} of 5",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Visual step line indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0..4) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        i < onboardingStep -> ActiveGreen
                                        i == onboardingStep -> ElectricLime
                                        else -> Color.White.copy(alpha = 0.1f)
                                    }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // COACH INTERACTION SPEECH BOX
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ElectricLime.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤖", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Coach", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        val speechText = when (onboardingStep) {
                            0 -> "Hello champion! I am Coach. Let's optimize your home training properly. First, what is your age, gender, and current weight?"
                            1 -> "Excellent. Now tell me about your exercise experience level and what gear you are working with."
                            2 -> "Got it, bhai. What major objective are you locking in? Lean growth, athletic fat loss, or condition framing?"
                            3 -> "Pristine alignment. And what is your biggest psychological block? We will build your consistency around this."
                            else -> "Incredible details. I have analyzed your traits and formulated the Elite 90-Day Transformation Blueprint!"
                        }
                        Text(
                            text = speechText,
                            fontSize = 15.sp,
                            color = Color.White,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // CHIP OPTIONS FOR EACH STEP
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (onboardingStep) {
                        0 -> {
                            val opts = listOf("24 Male (72kg)", "30 Female (62kg)", "19 Male (60kg)", "28 Female (78kg)")
                            val currentSel = onboardingSelections["age_gender"] ?: ""
                            opts.forEach { opt ->
                                OptionChip(opt = opt, selected = currentSel == opt, onClick = { onSubmitAnswer("age_gender", opt) })
                            }
                        }
                        1 -> {
                            val opts = listOf("Beginner: Barbell + Bands", "Intermediate: Dumbbells + Barbell", "Total Novice: Bodyweight")
                            val currentSel = onboardingSelections["experience"] ?: ""
                            opts.forEach { opt ->
                                OptionChip(opt = opt, selected = currentSel == opt, onClick = { onSubmitAnswer("experience", opt) })
                            }
                        }
                        2 -> {
                            val opts = listOf("Lean Hypertrophy Muscle Gain", "Athletic Fat Mitigation", "Joint Mobility & Capacity")
                            val currentSel = onboardingSelections["goals"] ?: ""
                            opts.forEach { opt ->
                                OptionChip(opt = opt, selected = currentSel == opt, onClick = { onSubmitAnswer("goals", opt) })
                            }
                        }
                        3 -> {
                            val opts = listOf("Mid-week exhaustion & fatigue", "Late-night sugar cravings", "Bhai, raw direct accountability!")
                            val currentSel = onboardingSelections["motivation"] ?: ""
                            opts.forEach { opt ->
                                OptionChip(opt = opt, selected = currentSel == opt, onClick = { onSubmitAnswer("motivation", opt) })
                            }
                        }
                        4 -> {
                            // Transformation Blueprint Preview Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.02f))
                                    .border(1.dp, ActiveGreen.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, null, tint = ActiveGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("BLUEPRINT ESTIMATE GENERATED", fontSize = 11.sp, color = ActiveGreen, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("🎯 Goal: ${blueprint.goals}", fontSize = 13.sp, color = Color.White)
                                    Text("⚖ Daily Calories: ${blueprint.dailyCalorieTarget} kcal", fontSize = 13.sp, color = Color.White)
                                    Text("💪 Protein: ${blueprint.proteinTarget}g", fontSize = 13.sp, color = ElectricLime, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Predicted 90d Growth potential is logged on progress panel.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // ACTION NAVIGATION FOOTER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onboardingStep > 0) {
                        TextButton(onClick = onBack) {
                            Text("Back", color = Color.White.copy(alpha = 0.6f))
                        }
                    } else {
                        Spacer(modifier = Modifier.width(60.dp))
                    }

                    if (onboardingStep < 4) {
                        val stepKey = when (onboardingStep) {
                            0 -> "age_gender"
                            1 -> "experience"
                            2 -> "goals"
                            else -> "motivation"
                        }
                        val hasSelected = onboardingSelections.containsKey(stepKey)
                        Button(
                            onClick = onAdvance,
                            enabled = hasSelected,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricLime,
                                disabledContainerColor = Color.White.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Continue",
                                color = if (hasSelected) Color.Black else Color.White.copy(alpha = 0.4f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = onComplete,
                            colors = ButtonDefaults.buttonColors(containerColor = ActiveGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Formulate Active Coaching", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OptionChip(
    opt: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) ElectricLime.copy(alpha = 0.15f)
                else Color.White.copy(alpha = 0.02f)
            )
            .border(
                1.3.dp,
                if (selected) ElectricLime else Color.White.copy(alpha = 0.06f),
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(
                    if (selected) ElectricLime
                    else Color.White.copy(alpha = 0.1f)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(12.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = opt,
            fontSize = 14.sp,
            color = if (selected) ElectricLime else Color.White,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.sender == "user"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(ElectricLime.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🤖", fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 2.dp,
                bottomEnd = if (isUser) 2.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = if (isUser) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.04f)),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = cleanMarkdown(message.message),
                    fontSize = 14.sp,
                    color = Color.White,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

fun cleanMarkdown(text: String): String {
    return text.replace("**", "")
}
