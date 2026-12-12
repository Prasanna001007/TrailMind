package com.example.trailmind.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Uses the brand colors (TrailBlue, TrailBlueDark, TrailBlueMid, TrailBlueFaint)
// already defined in HomeScreen.kt, which is in the same package.

// ─────────────────────────────────────────────
// DATA: one step of the guided wizard.
// Steps map to the dataset columns: destination, duration,
// traveller type, month, nationality, accommodation, transport.
// ─────────────────────────────────────────────
data class WizardStep(
    val stepNumber: Int,
    val question: String,
    val hint: String,
    val icon: ImageVector,
    val options: List<String>
)

val wizardSteps = listOf(
    WizardStep(
        1, "Where in Nepal do you want to go?", "Pick your destination", Icons.Default.Place,
        listOf(
            "Pokhara", "Everest Base Camp", "Chitwan", "Annapurna Circuit",
            "Lumbini", "Mustang", "Langtang", "Kathmandu Valley"
        )
    ),
    WizardStep(
        2, "How many days is your trip?", "Select a duration", Icons.Default.CalendarMonth,
        listOf("1-3 days", "4-7 days", "8-14 days", "15+ days")
    ),
    WizardStep(
        3, "Are you travelling solo or in a group?", "Select your traveller type", Icons.Default.People,
        listOf("Solo", "Group")
    ),
    WizardStep(
        4, "Which month are you travelling?", "Month affects weather and pricing", Icons.Default.WbSunny,
        listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
    ),
    WizardStep(
        5, "What is your nationality?", "Affects permit fees and pricing", Icons.Default.Public,
        listOf("Domestic (Nepali)", "SAARC", "Foreign")
    ),
    WizardStep(
        6, "What accommodation do you prefer?", "Affects your budget estimate", Icons.Default.Hotel,
        listOf("Budget", "Standard", "Luxury")
    ),
    WizardStep(
        7, "How will you travel?", "Primary mode of transport", Icons.Default.DirectionsBus,
        listOf("Public Bus", "Flight", "Private Vehicle", "Mixed")
    )
)

// ─────────────────────────────────────────────
// ENTRY POINT: decides which of the three screens to show.
// null = mode selection, "chat" = chat mode, "wizard" = guided mode
// ─────────────────────────────────────────────
@Composable
fun PlanTripScreen(
    onBack: () -> Unit,
    onItineraryGenerated: () -> Unit = {}
) {
    var selectedMode by remember { mutableStateOf<String?>(null) }

    when (selectedMode) {
        null -> PlanTripModeSelection(
            onBack = onBack,
            onChatSelected = { selectedMode = "chat" },
            onWizardSelected = { selectedMode = "wizard" }
        )
        "chat" -> ChatPlanScreen(
            onBack = { selectedMode = null },
            onItineraryGenerated = onItineraryGenerated
        )
        "wizard" -> WizardPlanScreen(
            onBack = { selectedMode = null },
            onItineraryGenerated = onItineraryGenerated
        )
    }
}

// ─────────────────────────────────────────────
// SCREEN 1: choose between chat mode and wizard mode
// ─────────────────────────────────────────────
@Composable
fun PlanTripModeSelection(
    onBack: () -> Unit,
    onChatSelected: () -> Unit,
    onWizardSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(TrailBlueMid, TrailBlue, TrailBlueDark)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Plan My Trip", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text("How would you", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("like to plan?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Choose the way that works best for you",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ModeCard(
                icon = Icons.Default.Chat,
                title = "Tell us your plan",
                description = "Type naturally, just like talking to someone.\n\"I have 5 days, love trekking, budget NPR 15,000\"",
                tag = "Recommended",
                tagColor = Color(0xFF27AE60),
                onClick = onChatSelected
            )
            ModeCard(
                icon = Icons.Default.Assignment,
                title = "Fill in the details",
                description = "Answer simple step-by-step questions about destination, budget and preferences.",
                tag = "Structured",
                tagColor = TrailBlueMid,
                onClick = onWizardSelected
            )
        }
    }
}

@Composable
fun ModeCard(
    icon: ImageVector,
    title: String,
    description: String,
    tag: String,
    tagColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(TrailBlueFaint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = TrailBlue, modifier = Modifier.size(28.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(tagColor.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(tag, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tagColor)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, fontSize = 12.sp, color = Color(0xFF666666), lineHeight = 18.sp)
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFCCCCCC),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────
// SCREEN 2: chat mode. The user types a free-form message.
// TODO: send userMessage to the FastAPI backend, which will parse it
// and run the budget and route models.
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatPlanScreen(
    onBack: () -> Unit,
    onItineraryGenerated: () -> Unit
) {
    var userMessage by remember { mutableStateOf("") }

    val suggestions = listOf(
        "I have 5 days and NPR 15,000, love trekking",
        "Solo trip to Pokhara for 3 days, budget traveller",
        "Group of 4, Chitwan safari, mid-range hotels",
        "7-day Annapurna Circuit, foreign tourist"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TrailBlue, TrailBlueDark)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Tell us your plan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        "Type naturally and we'll handle the rest",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Just describe your trip",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A2E)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Include your budget, number of days, where you want to go, group size and what you enjoy. We will generate an itinerary with route and cost breakdown.",
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Quick examples", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF555555))
            Spacer(modifier = Modifier.height(8.dp))

            // Tapping a suggestion copies it into the text box
            suggestions.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { userMessage = suggestion },
                            label = { Text(suggestion, fontSize = 11.sp, maxLines = 2) },
                            modifier = Modifier.weight(1f),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = TrailBlueFaint,
                                labelColor = TrailBlue
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Your plan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF555555))
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = userMessage,
                onValueChange = { userMessage = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                placeholder = {
                    Text(
                        "e.g. I have 7 days and a budget of NPR 20,000. I love trekking and cultural sites. Travelling solo in October...",
                        fontSize = 13.sp,
                        color = Color(0xFFAAAAAA),
                        lineHeight = 20.sp
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TrailBlue,
                    unfocusedBorderColor = Color(0xFFDDDDDD),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // TODO: send userMessage to the FastAPI backend
                    onItineraryGenerated()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = userMessage.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrailBlue,
                    disabledContainerColor = Color(0xFFCCCCCC)
                )
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate My Itinerary", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}

// ─────────────────────────────────────────────
// SCREEN 3: wizard mode. One question per screen with a progress bar.
// Answers are stored in a map: step index -> selected option.
// TODO: send the answers to the budget and route endpoints.
// ─────────────────────────────────────────────
@Composable
fun WizardPlanScreen(
    onBack: () -> Unit,
    onItineraryGenerated: () -> Unit
) {
    var currentStep by remember { mutableStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, String>() }

    val step = wizardSteps[currentStep]
    val progress = (currentStep + 1).toFloat() / wizardSteps.size.toFloat()
    val isLastStep = currentStep == wizardSteps.size - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TrailBlue, TrailBlueDark)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (currentStep > 0) currentStep-- else onBack() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Step ${currentStep + 1} of ${wizardSteps.size}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Text("Fill in the details", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(TrailBlueFaint),
                contentAlignment = Alignment.Center
            ) {
                Icon(step.icon, contentDescription = null, tint = TrailBlue, modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                step.question,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A2E),
                lineHeight = 30.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(step.hint, fontSize = 13.sp, color = Color(0xFF888888))

            Spacer(modifier = Modifier.height(24.dp))

            step.options.forEach { option ->
                val isSelected = answers[currentStep] == option

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { answers[currentStep] = option },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) TrailBlue else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            option,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) Color.White else Color(0xFF333333)
                        )
                        if (isSelected) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (isLastStep) {
                        // TODO: pass the answers map to the budget and route endpoints
                        onItineraryGenerated()
                    } else {
                        currentStep++
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = answers[currentStep] != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrailBlue,
                    disabledContainerColor = Color(0xFFCCCCCC)
                )
            ) {
                Text(
                    if (isLastStep) "Generate My Itinerary" else "Next",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                if (!isLastStep) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}