package us.slooker.tacticalunicorntonnage.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import us.slooker.tacticalunicorntonnage.data.model.WorkoutLog
import us.slooker.tacticalunicorntonnage.data.model.WorkoutSession
import us.slooker.tacticalunicorntonnage.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    var isCalendarView by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workout History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { isCalendarView = !isCalendarView }) {
                        Icon(
                            if (isCalendarView) Icons.Default.List else Icons.Default.CalendarToday,
                            contentDescription = if (isCalendarView) "List View" else "Calendar View"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.completedSessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No workout history yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Complete your first workout to see it here",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            if (isCalendarView) {
                CalendarView(
                    sessions = uiState.completedSessions,
                    dateFormat = dateFormat,
                    viewModel = viewModel,
                    modifier = Modifier.padding(padding)
                )
            } else {
                ListView(
                    sessions = uiState.completedSessions,
                    dateFormat = dateFormat,
                    viewModel = viewModel,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun ListView(
    sessions: List<WorkoutSession>,
    dateFormat: SimpleDateFormat,
    viewModel: WorkoutViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Completed Workouts: ${sessions.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(sessions) { session ->
            WorkoutSessionCard(session, dateFormat, viewModel)
        }
    }
}

@Composable
fun CalendarView(
    sessions: List<WorkoutSession>,
    dateFormat: SimpleDateFormat,
    viewModel: WorkoutViewModel,
    modifier: Modifier = Modifier
) {
    // Group sessions by date
    val sessionsByDate = sessions.groupBy {
        val calendar = Calendar.getInstance().apply { timeInMillis = it.startTime }
        Triple(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Calendar View",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        sessionsByDate.forEach { (date, sessionsOnDate) ->
            item {
                val (year, month, day) = date
                val calendar = Calendar.getInstance().apply {
                    set(year, month, day)
                }
                val dateStr = dateFormat.format(calendar.time)

                Column {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    sessionsOnDate.forEach { session ->
                        WorkoutSessionCard(session, SimpleDateFormat("hh:mm a", Locale.getDefault()), viewModel)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WorkoutSessionCard(
    session: WorkoutSession,
    dateFormat: SimpleDateFormat,
    viewModel: WorkoutViewModel
) {
    var isExpanded by remember { mutableStateOf(false) }
    var workoutLogs by remember { mutableStateOf<List<WorkoutLog>>(emptyList()) }
    var showOptionsDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    isExpanded = !isExpanded
                    if (isExpanded && workoutLogs.isEmpty()) {
                        scope.launch {
                            workoutLogs = viewModel.getLogsForSession(session)
                        }
                    }
                },
                onLongClick = {
                    showOptionsDialog = true
                }
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Routine ${session.routineType}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateFormat.format(Date(session.startTime)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    session.endTime?.let { endTime ->
                        val duration = (endTime - session.startTime) / 1000 / 60
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Duration: $duration minutes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Icon(
                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand"
                )
            }

            if (session.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = session.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isExpanded && workoutLogs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Workout Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Group logs by exercise
                workoutLogs.groupBy { it.exerciseName }.forEach { (exerciseName, logs) ->
                    Text(
                        text = exerciseName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    logs.sortedBy { it.setNumber }.forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Set ${log.setNumber}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = if (log.weight > 0) "${log.weight.toInt()} lbs × ${log.reps} reps" else "${log.reps} reps",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = log.rpe,
                                style = MaterialTheme.typography.bodySmall,
                                color = when (log.rpe) {
                                    "Too easy" -> MaterialTheme.colorScheme.error
                                    "Too hard" -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    // Options Dialog
    if (showOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showOptionsDialog = false },
            title = { Text("Workout Options") },
            text = { Text("What would you like to do with this workout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showOptionsDialog = false
                        scope.launch {
                            viewModel.deleteWorkoutSession(session)
                        }
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOptionsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
