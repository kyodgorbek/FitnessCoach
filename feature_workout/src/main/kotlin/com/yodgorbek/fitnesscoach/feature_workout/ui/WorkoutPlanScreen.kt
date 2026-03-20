package com.yodgorbek.fitnesscoach.feature_workout.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import com.yodgorbek.fitnesscoach.domain.model.*
import com.yodgorbek.fitnesscoach.feature_workout.viewmodel.WorkoutIntent
import com.yodgorbek.fitnesscoach.feature_workout.viewmodel.WorkoutViewModel
import org.koin.androidx.compose.koinViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlanScreen(viewModel: WorkoutViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    var showAddManualDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Performance Training") })
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Manual Button
                SmallFloatingActionButton(
                    onClick = { showAddManualDialog = true },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(Icons.Default.Add, null)
                }
                // AI Button
                ExtendedFloatingActionButton(
                    onClick = { viewModel.onIntent(WorkoutIntent.GeneratePlan()) },
                    icon    = { Icon(Icons.Default.AutoAwesome, null) },
                    text    = { Text("AI Generator") }
                )
            }
        }
    ) { padding ->
        // Handle dialog visibility
        if (showAddManualDialog) {
            AddManualPlanDialog(
                onDismiss = { showAddManualDialog = false },
                onSave = { plan ->
                    viewModel.onIntent(WorkoutIntent.SavePlan(plan))
                    showAddManualDialog = false
                }
            )
        }

        if (state.isGenerating) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text("AI Coach is designing your routine…",
                         style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else if (state.plans.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FitnessCenter, null, Modifier.size(64.dp),
                         tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    Spacer(Modifier.height(12.dp))
                    Text("Start your fitness journey", style = MaterialTheme.typography.titleMedium)
                    Text("Generate with AI or create a custom plan",
                         style = MaterialTheme.typography.bodySmall,
                         color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            val activePlans = state.plans.filter { !it.isCompleted }
            if (activePlans.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.DoneAll, null, Modifier.size(64.dp),
                             tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("All caught up!", style = MaterialTheme.typography.titleMedium)
                        Text("You've completed all your active plans.",
                             style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(
                    modifier       = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(activePlans, key = { it.id }) { plan ->
                        WorkoutPlanCard(
                            plan       = plan,
                            onComplete = { viewModel.onIntent(WorkoutIntent.MarkCompleted(plan.id)) },
                            onClick    = { viewModel.onIntent(WorkoutIntent.SelectPlan(plan)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddManualPlanDialog(onDismiss: () -> Unit, onSave: (WorkoutPlan) -> Unit) {
    var title by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Plan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Plan Title (e.g., Push Day)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("This will create a starter template that you can follow on your progress tracking.",
                     style = MaterialTheme.typography.bodySmall,
                     color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            WorkoutPlan(
                                id = UUID.randomUUID().toString(),
                                title = title,
                                days = listOf(
                                    WorkoutDay("Session 1", "General Training", listOf(
                                        Exercise("Full Body Routine", 3, "12", "60s")
                                    ))
                                )
                            )
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WorkoutPlanCard(
    plan: WorkoutPlan,
    onComplete: () -> Unit,
    onClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ElevatedCard(
        onClick  = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth(),
        shape    = MaterialTheme.shapes.extraLarge
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FitnessCenter, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(plan.title, style = MaterialTheme.typography.titleLarge)
                    Text("${plan.days.size} sessions recorded",
                         style = MaterialTheme.typography.bodySmall,
                         color  = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(Modifier.padding(top = 16.dp)) {
                    plan.days.forEach { day -> WorkoutDayItem(day) }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onComplete, 
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Icon(Icons.Default.CheckCircle, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Log as Finished")
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutDayItem(day: WorkoutDay) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text("${day.day} • ${day.focus}",
             style = MaterialTheme.typography.labelLarge,
             color = MaterialTheme.colorScheme.primary)
        day.exercises.forEach { ex ->
            Row(Modifier.padding(start = 12.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(4.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(ex.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text("${ex.sets} × ${ex.reps}",
                     style = MaterialTheme.typography.bodySmall,
                     color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 4.dp), 
                         thickness = 0.5.dp, 
                         color = MaterialTheme.colorScheme.outlineVariant)
    }
}
