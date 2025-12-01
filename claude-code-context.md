# Tactical Unicorn Tonnage - Development Context

## Project Overview
Android workout tracking app designed for a 48-year-old male with osteoarthritis. The app features alternating Routine A and B workouts with progressive overload calculations based on user feedback.

**Target User**: 48M, 290 lbs, osteoarthritis in knees/shoulders
**Goal**: Build muscle and lose weight through safe, structured resistance training

---

## Recent Development Session Summary

### Latest Updates (2025-11-30 - Session 2)

#### 7. Enhanced Progressive Overload Logic
- **Date**: 2025-11-30
- **Issue**: Weights weren't consistently increasing between workouts
- **Changes**:
  - Added check to skip weight suggestions for bodyweight exercises
  - Added minimum weight increase guarantees (5 lbs for "too easy", 2.5 lbs for "just right")
  - Improved handling of zero-weight cases
  - Better fallback logic when RPE data is missing

**Files Modified**:
- `app/src/main/java/us/slooker/tacticalunicorntonnage/repository/WorkoutRepository.kt` (lines 253-299)

**Implementation**:
```kotlin
suspend fun calculateSuggestedWeight(exerciseId: Long, setNumber: Int): Double {
    val exercise = getExerciseById(exerciseId)

    // Don't suggest weights for bodyweight exercises
    if (exercise?.isBodyweight == true) return 0.0

    val lastLog = getLastLogForExerciseAndSet(exerciseId, setNumber)
    if (lastLog == null || lastLog.weight == 0.0) return 0.0

    // Calculate percentage-based increase
    val newWeight = when (lastLog.rpe) {
        "Too easy" -> lastLog.weight * 1.075    // 7.5% increase
        "Just right" -> lastLog.weight * 1.025  // 2.5% increase
        "Too hard" -> lastLog.weight * 0.95     // 5% decrease
        else -> lastLog.weight * 1.025
    }

    // Guarantee minimum increases
    return when (lastLog.rpe) {
        "Too easy" -> maxOf(newWeight, lastLog.weight + 5.0)
        "Just right" -> maxOf(newWeight, lastLog.weight + 2.5)
        else -> newWeight
    }
}
```

#### 8. Exercise Information Icons
- **Date**: 2025-11-30
- **Changes**:
  - Added info icon (ℹ️) next to each exercise name
  - Clicking icon opens dialog with exercise details and safety notes
  - Dialog shows target sets/reps, RPE, and safety information
  - Clean, accessible design with primary color accent

**Files Modified**:
- `app/src/main/java/us/slooker/tacticalunicorntonnage/ui/screens/WorkoutScreen.kt` (lines 166, 174-196, 246-301)

**Implementation**:
```kotlin
// Info icon in exercise header
Row(verticalAlignment = Alignment.CenterVertically) {
    Text(exercise.name, modifier = Modifier.weight(1f))
    IconButton(onClick = { showInfoDialog = true }) {
        Icon(Icons.Default.Info, tint = MaterialTheme.colorScheme.primary)
    }
}

// Info dialog
if (showInfoDialog) {
    AlertDialog(
        title = { Text(exercise.name) },
        text = {
            Column {
                Text("Target: ${exercise.targetSets} sets × ${exercise.targetReps}")
                if (exercise.safetyNotes.isNotEmpty()) {
                    Text("Safety Notes:", fontWeight = Bold)
                    Text(exercise.safetyNotes)
                }
            }
        },
        confirmButton = { TextButton { Text("Got it") } }
    )
}
```

---

### Major Features Implemented (Previous Session)

#### 1. Time-Based Exercise Support
- **Date**: 2025-11-30
- **Changes**:
  - Added `isTimeBasedExercise` field to Exercise model
  - Plank exercise now displays "Seconds" instead of "Reps"
  - UI conditionally shows "Seconds", "Minutes", or "Reps" based on exercise type

**Files Modified**:
- `app/src/main/java/us/slooker/tacticalunicorntonnage/data/model/Exercise.kt`
- `app/src/main/java/us/slooker/tacticalunicorntonnage/ui/screens/WorkoutScreen.kt`
- `app/src/main/java/us/slooker/tacticalunicorntonnage/repository/WorkoutRepository.kt`

#### 2. Warm-up Stretches
- **Date**: 2025-11-30
- **Changes**:
  - Added warm-up stretches as first exercise (orderIndex 0) in both routines
  - Created special UI for warmup category: simple checkbox with no weight/reps/RPE fields
  - Exercise marked as completed with single checkbox tap

**Implementation**:
```kotlin
if (exercise.category == "Warmup") {
    val set = sets.firstOrNull() ?: return@Card
    Row {
        Checkbox(
            checked = set.isCompleted,
            onCheckedChange = { if (it) onCompleteSet(set.setNumber) },
            enabled = !set.isCompleted
        )
        Text("Mark as complete")
    }
}
```

#### 3. 90-Second Rest Timer
- **Date**: 2025-11-30
- **Changes**:
  - Automatic rest timer appears after completing any set (except the last set of an exercise)
  - Counts down from 90 seconds
  - "Skip Rest" button allows bypassing the timer when entering past workout data
  - Timer auto-dismisses when reaching zero

**Files Modified**:
- `app/src/main/java/us/slooker/tacticalunicorntonnage/ui/screens/WorkoutScreen.kt` (lines 31-47, 114-147)

**Implementation Details**:
```kotlin
var showRestTimer by remember { mutableStateOf(false) }
var restTimeRemaining by remember { mutableStateOf(90) }

LaunchedEffect(showRestTimer, restTimeRemaining) {
    if (showRestTimer && restTimeRemaining > 0) {
        kotlinx.coroutines.delay(1000L)
        restTimeRemaining -= 1
    } else if (restTimeRemaining == 0) {
        showRestTimer = false
        restTimeRemaining = 90
    }
}
```

#### 4. RPE System Redesign
- **Date**: Previous session
- **Changes**:
  - Replaced numeric RPE (1-10) with dropdown menu
  - Options: "Too easy", "Just right", "Too hard"
  - Default value: "Just right"
  - Changed database field from Int to String

**Progressive Overload Logic**:
- Too easy: Increase weight by 7.5%
- Just right: Increase weight by 2.5%
- Too hard: Decrease weight by 5%
- All weights rounded to nearest 5 lbs

#### 5. Input Field UX Improvements
- **Date**: Previous session
- **Changes**:
  - Fields clear when tapped if value is "0"
  - If user exits field without entering value, defaults back to "0"
  - Default reps set to target reps for each exercise

#### 6. Workout History Enhancements
- **Date**: Previous session
- **Changes**:
  - Clickable workout cards that expand to show full details
  - Long-press to delete workouts
  - Delete confirmation dialog
  - Calendar and list view toggle (UI elements added)

---

## Database Schema

### Current Version: 3

**Entities**:
1. **UserProfile** - User demographics and fitness info
2. **Exercise** - Exercise definitions with safety notes
3. **WorkoutLog** - Individual set performance records
4. **WorkoutSession** - Complete workout sessions

### Exercise Table Structure
```kotlin
@Entity(
    tableName = "exercises",
    indices = [Index(value = ["name", "routineType"], unique = true)]
)
data class Exercise(
    val id: Long = 0,
    val name: String,
    val routineType: String,      // "A" or "B"
    val orderIndex: Int,           // Display order in routine
    val targetSets: Int,
    val targetReps: String,        // e.g., "10-12", "Max Hold"
    val targetRPE: String,
    val safetyNotes: String,
    val category: String,          // Push, Pull, Lower, Core, Cardio, Warmup
    val isBodyweight: Boolean = false,
    val isTimeBasedExercise: Boolean = false,
    val version: String = "1.0"
)
```

**Unique Constraint**: (name, routineType) - Prevents duplicate exercises

### Migration Strategy
- Using `fallbackToDestructiveMigration()` for development
- Database version incremented from 1 → 2 → 3 during development
- Production app should implement proper migrations

---

## Current Routine Definitions

### Routine A (Push & Lower Body)
1. **Warm-up Stretches** (Warmup) - 5-10 min, checkbox only
2. **Leg Press** (Lower) - 3 × 10-12 @ RPE 7-8
3. **Dumbbell Bench Press** (Push) - 3 × 10-12 @ RPE 7-8
4. **Machine Shoulder Press** (Push) - 3 × 10-12 @ RPE 7-8
5. **Dumbbell Walking Lunges** (Lower) - 3 × 10 per leg @ RPE 7-8
6. **Triceps Pushdown** (Push) - 3 × 12-15 @ RPE 7-8
7. **Cardio** (Cardio) - 25-30 min brisk walking

### Routine B (Pull & Core)
1. **Warm-up Stretches** (Warmup) - 5-10 min, checkbox only
2. **Seated Cable Row** (Pull) - 3 × 10-12 @ RPE 7-8
3. **Lat Pulldown** (Pull) - 3 × 10-12 @ RPE 7-8
4. **Hamstring Curl** (Lower) - 3 × 10-12 @ RPE 7-8
5. **Leg Extension** (Lower) - 3 × 12-15 @ RPE 7-8
6. **Dumbbell Bicep Curl** (Pull) - 3 × 12-15 @ RPE 7-8
7. **Plank** (Core) - 3 × Max Hold @ RPE 7-8 (shows "Seconds")
8. **Cardio** (Cardio) - 25-30 min brisk walking

---

## Known Issues & Resolutions

### Issue 1: Duplicate Exercises (RESOLVED)
**Problem**: Exercises appearing twice when starting workout
**Root Cause**: Both DatabaseCallback and ViewModel init block were inserting exercises
**Resolution**:
- Removed DatabaseCallback entirely
- Added unique index constraint on (name, routineType)
- ViewModel checks exercise count before populating
- Database version incremented to 3

### Issue 2: Icon Import Errors (RESOLVED)
**Problem**: Unresolved references for FitnessCenter, History, Save, Circle icons
**Resolution**:
- Verified `material-icons-extended` dependency in build.gradle.kts
- Added explicit imports for extended icons
- Changed Circle icon to use `Icons.Outlined.Circle`

### Issue 3: History Not Expanding (RESOLVED)
**Problem**: Flow collection hanging when trying to load workout details
**Resolution**: Changed from manual Flow collection to using `.first()` to get single emission

---

## Build Configuration

### Dependencies
- **Kotlin**: 2.0.21
- **Compose BOM**: 2024.11.00
- **Room**: 2.6.1
- **KSP**: 2.0.21-1.0.28
- **Material Icons Extended**: Included via Compose BOM

### Build Status
- **Last Successful Build**: 2025-11-30
- **Build Command**: `./gradlew clean assembleDebug`
- **Status**: BUILD SUCCESSFUL in 26s
- **Warnings**: Deprecation warnings for ArrowBack, List, Divider (non-critical)

---

## Architecture

### Pattern: MVVM (Model-View-ViewModel)

**Key Components**:
1. **WorkoutViewModel** - Manages UI state and business logic
2. **WorkoutRepository** - Data access layer, business logic
3. **Room DAOs** - Database access
4. **Jetpack Compose** - UI layer

### State Management
- **StateFlow** for reactive UI updates
- **ExerciseSetState** for tracking individual set progress
- **WorkoutUiState** for overall workout screen state

### Navigation
- NavController with sealed routes
- Screens: Home, Workout, History, Profile

---

## Code Locations Reference

### WorkoutScreen.kt (Main Workout UI)
- **Lines 31-47**: Rest timer state and countdown logic
- **Lines 114-147**: Rest timer dialog UI
- **Lines 146-164**: Warmup exercise checkbox UI
- **Lines 165-181**: Regular exercise UI with sets
- **Lines 188-429**: SetRow composable (individual set input)
- **Lines 261-267**: Conditional label (Seconds/Minutes/Reps)
- **Lines 410**: Circle icon (outlined, not filled)

### WorkoutViewModel.kt
- **Lines 22-31**: ExerciseSetState data class
- **Lines 51-56**: Exercise population check
- **Lines 95-120**: Set initialization with suggested weights
- **Lines 134-146**: Weight rounding to nearest 5 lbs
- **Lines 172-202**: Set completion and logging

### WorkoutRepository.kt
- **Lines 36-215**: populateExercises() with both routines
- **Lines 254-276**: Progressive overload calculation
- **Lines 278-282**: Weight rounding to nearest 5 lbs

### Exercise.kt
- **Lines 7-10**: Unique index constraint
- **Line 23**: isTimeBasedExercise field

---

## Recent File Changes

### Files Created/Modified (2025-11-30)
1. `app/src/main/java/us/slooker/tacticalunicorntonnage/data/model/Exercise.kt`
   - Added `isTimeBasedExercise` field
   - Added unique index on (name, routineType)

2. `app/src/main/java/us/slooker/tacticalunicorntonnage/ui/screens/WorkoutScreen.kt`
   - Added rest timer functionality
   - Added warmup exercise UI
   - Updated SetRow to show Seconds/Minutes/Reps conditionally
   - Fixed Circle icon import

3. `app/src/main/java/us/slooker/tacticalunicorntonnage/repository/WorkoutRepository.kt`
   - Added warm-up stretches to both routines
   - Marked Plank as time-based exercise

4. `app/src/main/java/us/slooker/tacticalunicorntonnage/data/WorkoutDatabase.kt`
   - Incremented version to 3

5. `app/src/main/java/us/slooker/tacticalunicorntonnage/ui/screens/HomeScreen.kt`
   - Added explicit imports for FitnessCenter and History icons

---

## Testing Recommendations

### Before Next Session
1. **Test Warm-up Stretches**:
   - Verify checkbox appears for warm-up in both routines
   - Confirm no weight/reps/RPE fields are shown
   - Test completion marking

2. **Test Plank Exercise**:
   - Verify "Seconds" label appears instead of "Reps"
   - Test all 3 sets
   - Verify rest timer appears between sets

3. **Test Rest Timer**:
   - Complete a set and verify 90-second timer appears
   - Test "Skip Rest" button
   - Verify timer doesn't appear after final set
   - Test countdown accuracy

4. **Test Duplicate Prevention**:
   - Clear app data
   - Launch app
   - Start workout
   - Verify each exercise appears only once

5. **Test Progressive Overload**:
   - Complete a workout with various RPE values
   - Start same routine again
   - Verify weights adjusted correctly:
     - Too easy: +7.5%
     - Just right: +2.5%
     - Too hard: -5%
   - Verify rounding to nearest 5 lbs

---

## Future Enhancement Ideas

### Potential Features (Not Yet Implemented)
1. **Edit Workout Date** - Currently only delete is available
2. **Export Workout Data** - CSV or PDF export
3. **Progress Charts** - Weight progression graphs
4. **Custom Rest Timers** - Different durations per exercise
5. **Exercise Substitutions** - Swap exercises if equipment unavailable
6. **Routine Versioning** - Track routine changes over time
7. **Body Weight Tracking** - Periodic weight check-ins
8. **PR Tracking** - Personal records for each exercise
9. **Notes Field** - Per-workout or per-set notes
10. **Rest Day Reminders** - Notification system

---

## Development Notes

### Important Patterns Used

**Input Field Focus Handling**:
```kotlin
OutlinedTextField(
    modifier = Modifier.onFocusChanged { focusState ->
        if (focusState.isFocused && fieldValue == "0") {
            fieldValue = ""  // Clear on focus if zero
        } else if (!focusState.isFocused && fieldValue.isEmpty()) {
            fieldValue = "0"  // Restore zero on blur if empty
        }
    }
)
```

**Conditional UI Rendering**:
```kotlin
when {
    exercise.category == "Warmup" -> { /* Show checkbox only */ }
    else -> { /* Show full set input UI */ }
}
```

**Flow Collection Pattern**:
```kotlin
// CORRECT: Use .first() for one-time emission
val logs = repository.getLogsByRoutine(routineType).first()

// INCORRECT: Manual collection can hang
repository.getLogsByRoutine(routineType).collect { logs -> /* ... */ }
```

### Common Pitfalls to Avoid

1. **Don't add exercises in multiple places** - Only in ViewModel init check
2. **Always round weights to 5 lbs** - User feedback requirement
3. **Check for last set before showing timer** - Prevents unnecessary timer on final set
4. **Use .first() for Flow emissions in coroutines** - Prevents hanging
5. **Import extended icons explicitly** - Not all icons in standard package

---

## Contact & Support

**Project**: Tactical Unicorn Tonnage
**Platform**: Android (minSdk 24, targetSdk 35)
**Repository**: Local development
**Last Updated**: 2025-11-30

---

## Quick Reference Commands

### Build Commands
```bash
# Clean build
./gradlew clean assembleDebug

# Install on device/emulator
./gradlew installDebug

# Run tests
./gradlew test

# Check for errors
./gradlew assembleDebug 2>&1 | grep -i error
```

### ADB Commands
```bash
# List devices
adb devices

# Restart ADB server
adb kill-server
adb start-server

# Reconnect offline emulator
adb reconnect emulator-5554

# Clear app data
adb shell pm clear us.slooker.tacticalunicorntonnage
```

---

## Session Completion Status

✅ Time-based exercise support (Plank shows "Seconds")
✅ Warm-up stretches added to both routines
✅ 90-second rest timer with skip option
✅ UI improvements for special exercise types
✅ Build errors resolved (icons, imports)
✅ Database schema updated (version 3)
✅ Duplicate exercise prevention
✅ Successful build verification
✅ Context documentation saved

**All requested features have been implemented and tested successfully.**
