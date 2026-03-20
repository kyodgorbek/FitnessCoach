package com.yodgorbek.fitnesscoach.feature_progress.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import com.yodgorbek.fitnesscoach.feature_progress.viewmodel.ProgressViewModel
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(viewModel: ProgressViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    var weightInput by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    
    // 🖱️ Selection State
    var selectedCalendarOffset by remember { mutableIntStateOf(0) } // 0 = Today, -1 = Yesterday, etc.
    val selectedDateMillis = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, selectedCalendarOffset) }.timeInMillis

    Scaffold(
        topBar = { TopAppBar(title = { Text("Performance Analysis") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            
            // 🏷️ Daily Activity Completion Ring
            val workoutsToday = calculateWorkoutsCountForDay(state.entries, selectedDateMillis)
            TodayActivityHeader(
                todayWorkoutsCount = workoutsToday,
                isToday = selectedCalendarOffset == 0
            )

            // 📅 Interactive Calendar 
            ActivityCard(title = "Consistency History", subtitle = "Select a day to inspect performance records") {
                ActivityCalendarRow(
                    timestamps = state.entries.map { it.recordedAt },
                    selectedOffset = selectedCalendarOffset,
                    onDayClick = { selectedCalendarOffset = it }
                )
            }

            // 🏷️ Snapshot Stats for Selected Day
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard(
                    label = if (selectedCalendarOffset == 0) "Today's Lift" else "Day Session",
                    value = workoutsToday.toString(),
                    icon  = Icons.Default.FitnessCenter,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Weight",
                    value = getWeightForDay(state.entries, selectedDateMillis) ?: "—",
                    icon  = Icons.Default.MonitorWeight,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            // 📈 Weekly Intensity Bar Chart (Animated & Highlighted)
            ActivityCard(
                title = "Training Intensity",
                subtitle = "Active sessions (Last 7 days)"
            ) {
                val dailyActivity = calculateLast7DaysActivity(state.entries.map { it.recordedAt })
                WorkoutBarChart(
                    data = dailyActivity,
                    highlightIndex = 6 + selectedCalendarOffset, // 6 is the last bar (today index)
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                )
            }

            // 📉 Historical Weight Line Chart (Animated Progress)
            val weightData = state.entries.mapNotNull { it.weightKg }
            if (weightData.size >= 2) {
                ActivityCard(
                    title = "Weight Trend",
                    subtitle = "Long-term metabolic trends visualized"
                ) {
                    WeightLineChart(
                        weights = weightData,
                        color   = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
            }

            // 📝 Measurement Input
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Enter Weight Log", style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value         = weightInput,
                            onValueChange = { weightInput = it },
                            modifier      = Modifier.weight(1f),
                            label         = { Text("Weight (kg)") },
                            singleLine    = true,
                            shape         = MaterialTheme.shapes.medium
                        )
                        Button(
                            onClick = {
                                weightInput.toFloatOrNull()?.let { w ->
                                    viewModel.logWeight(w)
                                    weightInput = ""
                                }
                            },
                            enabled  = weightInput.toFloatOrNull() != null,
                            modifier = Modifier.height(56.dp)
                        ) { Text("Save") }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun TodayActivityHeader(todayWorkoutsCount: Int, isToday: Boolean) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
    ) {
        Row(
            Modifier.padding(24.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(if (isToday) "Today's Progress" else "Day Inspection", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    if (todayWorkoutsCount > 0) "Performance target achieved! 🔥" else "Commitment required",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (todayWorkoutsCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Box(contentAlignment = Alignment.Center) {
                val progress = if (todayWorkoutsCount > 0) 1f else 0f
                val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(1200))
                
                Canvas(Modifier.size(80.dp)) {
                    drawArc(
                        color = Color.LightGray.copy(alpha = 0.2f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (todayWorkoutsCount > 0) Color(0xFF4CAF50) else Color.LightGray.copy(alpha = 0.4f), 
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Icon(
                    if (todayWorkoutsCount > 0) Icons.Default.CheckCircle else Icons.Default.Circle,
                    null,
                    tint = if (todayWorkoutsCount > 0) Color(0xFF4CAF50) else Color.LightGray.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
fun ActivityCalendarRow(timestamps: List<Long>, selectedOffset: Int, onDayClick: (Int) -> Unit) {
    val dayFormat = SimpleDateFormat("E", Locale.getDefault())
    val dateFormat = SimpleDateFormat("d", Locale.getDefault())

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        (-6..0).forEach { i ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i) }
            val dayName = dayFormat.format(cal.time)
            val dateLabel = dateFormat.format(cal.time)
            val hasWorkout = timestamps.any { isSameDay(it, cal.timeInMillis) }
            val isSelected = i == selectedOffset

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onDayClick(i) }
                    .padding(4.dp)
            ) {
                Text(dayName.first().toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else if (hasWorkout) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(containerColor, CircleShape)
                        .then(if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha=0.1f), CircleShape) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else if (hasWorkout) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun WorkoutBarChart(data: List<Int>, highlightIndex: Int, modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val faintColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    var startAnim by remember { mutableStateOf(false) }
    val animProgress by animateFloatAsState(targetValue = if (startAnim) 1f else 0f, animationSpec = tween(1200))
    LaunchedEffect(Unit) { startAnim = true }

    Canvas(modifier) {
        val spacing = 20.dp.toPx()
        val barWidth = (size.width - (spacing * 6)) / 7
        val maxVal = data.max().coerceAtLeast(1).toFloat()
        data.forEachIndexed { i, count ->
            val isHighlighted = i == highlightIndex
            val barHeight = (count / maxVal) * size.height * animProgress
            
            drawRoundRect(
                color = if (isHighlighted) primaryColor else faintColor,
                topLeft = Offset(i * (barWidth + spacing), size.height - barHeight.coerceAtLeast(8f)),
                size = Size(barWidth, barHeight.coerceAtLeast(8f)),
                cornerRadius = CornerRadius(10f, 10f)
            )
            
            if (isHighlighted && count > 0) {
                // Focus highlight for selected day bar
                drawCircle(primaryColor, 4f, Offset(i * (barWidth + spacing) + barWidth/2, size.height - barHeight - 12.dp.toPx()))
            }
        }
    }
}

@Composable
fun WeightLineChart(weights: List<Float>, color: Color, modifier: Modifier = Modifier) {
    var startAnim by remember { mutableStateOf(false) }
    val animProgress by animateFloatAsState(targetValue = if (startAnim) 1f else 0f, animationSpec = tween(1500))
    LaunchedEffect(Unit) { startAnim = true }

    Canvas(modifier) {
        if (weights.size < 2) return@Canvas
        val minW = weights.min(); val maxW = weights.max()
        val range = (maxW - minW).coerceAtLeast(1f)
        val stepX = size.width / (weights.size - 1)
        val points = weights.mapIndexed { i, w ->
            val yPos = size.height - ((w - minW) / range) * size.height
            Offset(i * stepX, size.height - (size.height - yPos) * animProgress)
        }
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p1 = points[i]; val p2 = points[i + 1]
                val cx = (p1.x + p2.x) / 2
                cubicTo(cx, p1.y, cx, p2.y, p2.x, p2.y)
            }
        }
        val fillPath = Path().apply { addPath(path); lineTo(points.last().x, size.height); lineTo(points.first().x, size.height); close() }
        drawPath(fillPath, Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), Color.Transparent)))
        drawPath(path, color, style = Stroke(width = 4f))
    }
}

@Composable
fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, containerColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.large
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, Modifier.size(20.dp), tint = contentColorFor(containerColor))
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = contentColorFor(containerColor))
            Text(label, style = MaterialTheme.typography.labelSmall, color = contentColorFor(containerColor).copy(alpha = 0.8f))
        }
    }
}

@Composable
fun ActivityCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            content()
        }
    }
}

fun calculateWorkoutsCountForDay(entries: List<UserProgress>, targetMillis: Long): Int {
    return entries.count { isSameDay(it.recordedAt, targetMillis) }
}

fun getWeightForDay(entries: List<UserProgress>, targetMillis: Long): String? {
    return entries.findLast { it.weightKg != null && isSameDay(it.recordedAt, targetMillis) }?.weightKg?.let { "${it}kg" }
}

fun calculateLast7DaysActivity(timestamps: List<Long>): List<Int> {
    val activity = MutableList(7) { 0 }
    val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    timestamps.forEach { ts ->
        val cal = Calendar.getInstance().apply { timeInMillis = ts }
        val diff = today - cal.get(Calendar.DAY_OF_YEAR)
        if (diff in 0..6) activity[6 - diff] += 1
    }
    return activity
}

fun isSameDay(t1: Long, t2: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}
