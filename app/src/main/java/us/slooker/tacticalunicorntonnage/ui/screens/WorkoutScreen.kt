package us.slooker.tacticalunicorntonnage.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import us.slooker.tacticalunicorntonnage.data.model.Exercise
import us.slooker.tacticalunicorntonnage.viewmodel.ExerciseSetState
import us.slooker.tacticalunicorntonnage.viewmodel.WorkoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    routineType: String,
    onWorkoutComplete: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val exerciseSets by viewModel.currentExerciseSets.collectAsState()
    var showRestTimer by remember { mutableStateOf(false) }
    var restTimeRemaining by remember { mutableStateOf(90) }

    LaunchedEffect(routineType) {
        viewModel.loadRoutineExercises(routineType)
    }

    // Rest timer countdown
    LaunchedEffect(showRestTimer, restTimeRemaining) {
        if (showRestTimer && restTimeRemaining > 0) {
            kotlinx.coroutines.delay(1000L)
            restTimeRemaining -= 1
        } else if (restTimeRemaining == 0) {
            showRestTimer = false
            restTimeRemaining = 90
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Routine $routineType Workout") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.completeWorkout()
                            onWorkoutComplete()
                        }
                    ) {
                        Text("Complete")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(uiState.exercises) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    sets = exerciseSets[exercise.id] ?: emptyList(),
                    onWeightChange = { setNumber, weight ->
                        viewModel.updateSetWeight(exercise.id, setNumber, weight)
                    },
                    onRepsChange = { setNumber, reps ->
                        viewModel.updateSetReps(exercise.id, setNumber, reps)
                    },
                    onRPEChange = { setNumber, rpe ->
                        viewModel.updateSetRPE(exercise.id, setNumber, rpe)
                    },
                    onCompleteSet = { setNumber ->
                        viewModel.completeSet(exercise.id, setNumber)
                        // Show rest timer after completing a set
                        val sets = exerciseSets[exercise.id] ?: emptyList()
                        val isLastSet = setNumber >= sets.size
                        if (!isLastSet) {
                            showRestTimer = true
                            restTimeRemaining = 90
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Rest timer dialog
    if (showRestTimer) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Rest Period") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formatTime(restTimeRemaining),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rest before next set",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestTimer = false
                        restTimeRemaining = 90
                    }
                ) {
                    Text("Skip Rest")
                }
            }
        )
    }
}

fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%d:%02d".format(mins, secs)
}

@Composable
fun ExerciseCard(
    exercise: Exercise,
    sets: List<ExerciseSetState>,
    onWeightChange: (Int, Double) -> Unit,
    onRepsChange: (Int, Int) -> Unit,
    onRPEChange: (Int, String) -> Unit,
    onCompleteSet: (Int) -> Unit
) {
    var showInfoDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Exercise header with info icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showInfoDialog = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Exercise information",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Target: ${exercise.targetSets} sets × ${exercise.targetReps} reps @ RPE ${exercise.targetRPE}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sets
            if (exercise.category == "Warmup") {
                // Simplified UI for warmup - just a checkbox
                val set = sets.firstOrNull() ?: return@Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = set.isCompleted,
                        onCheckedChange = { if (it) onCompleteSet(set.setNumber) },
                        enabled = !set.isCompleted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (set.isCompleted) "Completed" else "Mark as complete",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                sets.forEach { set ->
                    SetRow(
                        setNumber = set.setNumber,
                        set = set,
                        isBodyweight = exercise.isBodyweight,
                        isCardio = exercise.category == "Cardio",
                        isTimeBased = exercise.isTimeBasedExercise,
                        onWeightChange = { weight -> onWeightChange(set.setNumber, weight) },
                        onRepsChange = { reps -> onRepsChange(set.setNumber, reps) },
                        onRPEChange = { rpe -> onRPEChange(set.setNumber, rpe) },
                        onComplete = { onCompleteSet(set.setNumber) }
                    )
                    if (set.setNumber < sets.size) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    // Info dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(exercise.name)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Target: ${exercise.targetSets} sets × ${exercise.targetReps} reps",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (exercise.targetRPE != "N/A") {
                        Text(
                            text = "RPE: ${exercise.targetRPE}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (exercise.safetyNotes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Safety Notes:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = exercise.safetyNotes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetRow(
    setNumber: Int,
    set: ExerciseSetState,
    isBodyweight: Boolean,
    isCardio: Boolean = false,
    isTimeBased: Boolean = false,
    onWeightChange: (Double) -> Unit,
    onRepsChange: (Int) -> Unit,
    onRPEChange: (String) -> Unit,
    onComplete: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Set $setNumber",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(60.dp)
            )

            if (!isBodyweight) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Weight (lbs)",
                        style = MaterialTheme.typography.labelSmall
                    )
                    var weightText by remember { mutableStateOf(set.weight.toInt().toString()) }

                    OutlinedTextField(
                        value = weightText,
                        onValueChange = {
                            weightText = it
                            val weight = it.toDoubleOrNull() ?: 0.0
                            onWeightChange(weight)
                        },
                        modifier = Modifier
                            .width(100.dp)
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    if (weightText == "0") {
                                        weightText = ""
                                    }
                                } else if (!focusState.isFocused && weightText.isEmpty()) {
                                    weightText = "0"
                                    onWeightChange(0.0)
                                }
                            },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = !set.isCompleted
                    )
                    if (set.suggestedWeight > 0) {
                        Text(
                            text = "Suggested: ${set.suggestedWeight.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = when {
                        isTimeBased -> "Seconds"
                        isCardio -> "Minutes"
                        else -> "Reps"
                    },
                    style = MaterialTheme.typography.labelSmall
                )
                var repsText by remember { mutableStateOf(set.reps.toString()) }

                OutlinedTextField(
                    value = repsText,
                    onValueChange = {
                        repsText = it
                        val reps = it.toIntOrNull() ?: 0
                        onRepsChange(reps)
                    },
                    modifier = Modifier
                        .width(80.dp)
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                if (repsText == "0") {
                                    repsText = ""
                                }
                            } else if (!focusState.isFocused && repsText.isEmpty()) {
                                repsText = "0"
                                onRepsChange(0)
                            }
                        },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = !set.isCompleted
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Difficulty",
                    style = MaterialTheme.typography.labelSmall
                )
                var expanded by remember { mutableStateOf(false) }
                val rpeOptions = listOf("Too easy", "Just right", "Too hard")

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded && !set.isCompleted },
                    modifier = Modifier.width(110.dp)
                ) {
                    OutlinedTextField(
                        value = set.rpe,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .width(110.dp),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        enabled = !set.isCompleted,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        rpeOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, style = MaterialTheme.typography.bodySmall) },
                                onClick = {
                                    onRPEChange(option)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onComplete,
                enabled = !set.isCompleted && set.reps > 0
            ) {
                Icon(
                    if (set.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = if (set.isCompleted) "Completed" else "Mark complete",
                    tint = if (set.isCompleted)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (set.isCompleted) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "✓ Set completed",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 60.dp)
            )
        }
    }
}
