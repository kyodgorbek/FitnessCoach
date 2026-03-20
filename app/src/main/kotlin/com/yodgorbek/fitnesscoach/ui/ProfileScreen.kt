package com.yodgorbek.fitnesscoach.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yodgorbek.fitnesscoach.core.ui.theme.AuraType
import com.yodgorbek.fitnesscoach.core.ui.theme.ThemeViewModel
import com.yodgorbek.fitnesscoach.domain.model.Achievement
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    val themeViewModel: ThemeViewModel = koinViewModel(
        viewModelStoreOwner = LocalContext.current as ComponentActivity
    )
    val currentAura by themeViewModel.currentAura.collectAsState()
    val isDark by themeViewModel.isDarkMode.collectAsState()
    var selectedAchievement by remember { mutableStateOf<Achievement?>(null) }

    // 🏆 Mock Achievements (In a real app, these come from a repository)
    val achievements = listOf(
        Achievement("Early Bird", "Logged a workout before 6 AM", Icons.Default.WbSunny, true, 1f),
        Achievement("Century Club", "Log 100 meals with AI", Icons.Default.Restaurant, false, 0.45f),
        Achievement("Iron Man", "Complete a 7-day workout streak", Icons.Default.FlashOn, true, 1f),
        Achievement("Weight Wizard", "Log weight for 30 consecutive days", Icons.Default.MonitorWeight, false, 0.2f),
        Achievement("Chatterbox", "Ask AI Coach 50 questions", Icons.Default.Chat, true, 1f),
        Achievement("Macro Master", "Hit all macro goals for 3 days", Icons.Default.Toll, false, 0.66f)
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile & Aura Settings") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                // 🏷️ Aura Selector Section
                AuraSelectorCard(currentAura, isDark, 
                    onAuraSelect = { themeViewModel.updateAura(it) },
                    onThemeToggle = { themeViewModel.toggleDarkMode(it) }
                )
            }

            item {
                Text("Gamified Milestones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Text("Earn badges by staying consistent with your AI coach.",
                     style = MaterialTheme.typography.bodySmall,
                     color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
            }

            // 🏅 Achievement Grid
            item {
                Box(Modifier.height(400.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(achievements) { achievement ->
                            AchievementItem(achievement) { selectedAchievement = achievement }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }

        if (selectedAchievement != null) {
            AchievementDetailDialog(selectedAchievement!!) { selectedAchievement = null }
        }
    }
}

@Composable
fun AuraSelectorCard(
    currentAura: AuraType, 
    isDark: Boolean,
    onAuraSelect: (AuraType) -> Unit,
    onThemeToggle: (Boolean) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
    ) {
        Column(Modifier.padding(24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Select Performance Aura", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                // 🌓 Night/Day Toggle - Simplified Interaction
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (isDark) Icons.Default.Nightlight else Icons.Default.LightMode, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = isDark, 
                        onCheckedChange = { 
                            onThemeToggle(it)
                        }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                AuraOption("Electric", Color(0xFF448AFF), currentAura == AuraType.ELECTRIC_BLUE) { onAuraSelect(AuraType.ELECTRIC_BLUE) }
                AuraOption("Zen", Color(0xFF00E676), currentAura == AuraType.ZEN_GREEN) { onAuraSelect(AuraType.ZEN_GREEN) }
                AuraOption("Onyx", Color(0xFF212121), currentAura == AuraType.PURE_BLACK) { onAuraSelect(AuraType.PURE_BLACK) }
            }
        }
    }
}

@Composable
fun AuraOption(label: String, color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(color)
                .border(if (isSelected) 4.dp else 0.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable { onClick() }
        )
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun AchievementDetailDialog(achievement: Achievement, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(achievement.icon, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary) },
        title = { Text(achievement.title, fontWeight = FontWeight.Bold) },
        text = { 
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(achievement.description, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                if (!achievement.isUnlocked) {
                    Spacer(Modifier.height(16.dp))
                    Text("Progress: ${(achievement.progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    LinearProgressIndicator(
                        progress = achievement.progress,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha=0.1f)
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Awesome") } }
    )
}

@Composable
fun AchievementItem(achievement: Achievement, onClick: () -> Unit) {
    val alpha = if (achievement.isUnlocked) 1f else 0.3f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(80.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Icon(
                achievement.icon,
                null,
                Modifier.size(32.dp),
                tint = if (achievement.isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )

            if (!achievement.isUnlocked) {
                CircularProgressIndicator(
                    progress = achievement.progress,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    strokeCap = StrokeCap.Round,
                    trackColor = Color.Transparent
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(achievement.title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
