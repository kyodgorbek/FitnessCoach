package com.yodgorbek.fitnesscoach.feature_nutrition.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import com.yodgorbek.fitnesscoach.domain.model.MacroGoal
import com.yodgorbek.fitnesscoach.domain.model.MealLog
import com.yodgorbek.fitnesscoach.feature_nutrition.viewmodel.NutritionIntent
import com.yodgorbek.fitnesscoach.feature_nutrition.viewmodel.NutritionViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(viewModel: NutritionViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    var mealInput by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onIntent(NutritionIntent.ClearError)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nutrition AI Coach") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // 🏷️ Macro Overlord Card
            MacroProgressCard(state.dailyMeals, state.macroGoal)

            // 🎙️ AI Input Section
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha=0.3f))
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Describe what you ate", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mealInput,
                            onValueChange = { mealInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("e.g., Two scrambled eggs and a banana") },
                            shape = MaterialTheme.shapes.medium
                        )

                        // 🎙️ Whisper Activation Button (Pulsing Animation)
                        Box(contentAlignment = Alignment.Center) {
                            val infiniteTransition = rememberInfiniteTransition(label = "recordingPulse")
                            val scale by infiniteTransition.animateFloat(
                                initialValue = 1f,
                                targetValue = if (state.isRecording) 1.4f else 1f,
                                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                                label = "scale"
                            )

                            FloatingActionButton(
                                onClick = { 
                                    if (state.isRecording) {
                                        viewModel.stopRecording()
                                    } else {
                                        // Standard text-logging fallthrough
                                        if (mealInput.isNotBlank() && !state.isProcessing) {
                                            viewModel.onIntent(NutritionIntent.LogMeal(mealInput))
                                            mealInput = ""
                                        } else {
                                            viewModel.startRecording()
                                        }
                                    }
                                },
                                containerColor = if (state.isRecording) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(56.dp)
                                    .graphicsLayer {
                                        scaleX = if (state.isRecording) scale else 1f
                                        scaleY = if (state.isRecording) scale else 1f
                                    },
                                shape = CircleShape
                            ) {
                                Icon(
                                    if (state.isProcessing) Icons.Default.Sync 
                                    else if (state.isRecording) Icons.Default.Stop 
                                    else Icons.Default.Mic, 
                                    null
                                )
                            }
                        }
                    }
                }
            }

            // 🥘 Meal Timeline
            Text("Today's Timeline", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(state.dailyMeals) { meal ->
                    MealRow(meal)
                }

                if (state.dailyMeals.isEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Restaurant, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.3f))
                            Text("No meals logged yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MacroProgressCard(meals: List<MealLog>, goals: MacroGoal) {
    val consumedCals = meals.sumOf { it.calories }
    val consumedProt = meals.sumOf { it.protein }
    val consumedCarbs = meals.sumOf { it.carbs }
    val consumedFats = meals.sumOf { it.fats }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(Modifier.padding(24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Daily Calories", style = MaterialTheme.typography.labelMedium)
                    Text("$consumedCals / ${goals.calorieGoal}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                }
                MacroRing(progress = consumedCals.toFloat() / goals.calorieGoal, color = MaterialTheme.colorScheme.primary)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MacroStatSmall("Protein", consumedProt, goals.proteinGoal, Color(0xFFFF5252), Modifier.weight(1f))
                MacroStatSmall("Carbs", consumedCarbs, goals.carbGoal, Color(0xFF448AFF), Modifier.weight(1f))
                MacroStatSmall("Fats", consumedFats, goals.fatGoal, Color(0xFFFFD740), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MacroRing(progress: Float, color: Color) {
    val animatedProgress by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), animationSpec = tween(1500, easing = FastOutSlowInEasing), label = "MacroRingAnimation")
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(60.dp)) {
            drawArc(color.copy(alpha = 0.1f), 0f, 360f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
            drawArc(color, -90f, 360f * animatedProgress, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
        }
        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MacroStatSmall(label: String, current: Int, goal: Int, color: Color, modifier: Modifier) {
    val progress = (current.toFloat() / goal).coerceIn(0f, 1f)
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).padding(vertical = 2.dp),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
        Text("$current / ${goal}g", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun MealRow(meal: MealLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Fastfood, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(meal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${meal.calories} kcal • P: ${meal.protein}g • C: ${meal.carbs}g • F: ${meal.fats}g", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
