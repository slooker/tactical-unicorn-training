package us.slooker.tacticalunicorntonnage.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import us.slooker.tacticalunicorntonnage.viewmodel.WorkoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val profile = uiState.userProfile

    var age by remember { mutableStateOf(profile?.age?.toString() ?: "48") }
    var weight by remember { mutableStateOf(profile?.currentWeight?.toString() ?: "290") }
    var fitnessLevel by remember { mutableStateOf(profile?.fitnessLevel ?: "Intermediate") }
    var conditions by remember { mutableStateOf(profile?.conditions ?: "Osteoarthritis (Knees/Shoulders)") }
    var goals by remember { mutableStateOf(profile?.goals ?: "Build Muscle & Lose Weight") }
    var expanded by remember { mutableStateOf(false) }

    val fitnessLevels = listOf("Beginner", "Intermediate", "Advanced")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val ageInt = age.toIntOrNull() ?: 48
                            val weightDouble = weight.toDoubleOrNull() ?: 290.0
                            viewModel.createOrUpdateProfile(
                                age = ageInt,
                                weight = weightDouble,
                                fitnessLevel = fitnessLevel,
                                conditions = conditions,
                                goals = goals
                            )
                            onBack()
                        }
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "User Profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Current Weight (lbs)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = fitnessLevel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fitness Level") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    fitnessLevels.forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level) },
                            onClick = {
                                fitnessLevel = level
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = conditions,
                onValueChange = { conditions = it },
                label = { Text("Medical Conditions") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = goals,
                onValueChange = { goals = it },
                label = { Text("Fitness Goals") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Routine Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Weeks on current routine: ${profile?.weeksOnCurrentRoutine ?: 0}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Completed workouts: ${uiState.completedSessions.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "About Routine Regeneration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "After 8-12 weeks on the same routine, consider regenerating your workout plan to:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• Introduce more complex movements\n• Adjust rep/set schemes\n• Add intensity techniques\n• Progress cardio challenges",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Button(
                onClick = { /* TODO: Implement routine regeneration */ },
                modifier = Modifier.fillMaxWidth(),
                enabled = false
            ) {
                Text("Regenerate Routine (Coming Soon)")
            }
        }
    }
}
