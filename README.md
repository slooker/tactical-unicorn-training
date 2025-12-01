# Tactical Unicorn Tonnage

A comprehensive Android workout tracking application designed for individuals with osteoarthritis and joint limitations. Built with Jetpack Compose and modern Android architecture.

## Features

### 🏋️ Workout Management
- **Two Alternating Routines**: Routine A (Push & Lower Body) and Routine B (Pull & Core)
- **Pre-loaded Exercises**: All exercises from the workout plan pre-configured with safety notes
- **Progressive Overload**: Automatic weight suggestions based on previous performance and RPE

### 📊 Tracking & Progress
- **RPE-Based System**: Rate of Perceived Exertion (1-10 scale) for intelligent weight progression
- **Set-by-Set Tracking**: Track weight, reps, and RPE for each set
- **Workout History**: View all completed workout sessions
- **Session Duration**: Automatically tracks workout duration

### 👤 User Profile
- Age, weight, fitness level tracking
- Medical conditions and fitness goals
- Weeks on current routine counter
- Profile management screen

### 🎯 Safety Features
- Joint safety warnings for each exercise
- RPE-based weight recommendations to prevent overexertion
- Visual safety reminders throughout the app

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material Design 3
- **Database**: Room (SQLite)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Navigation**: Jetpack Navigation Compose
- **Async**: Kotlin Coroutines & Flow

## Project Structure

```
app/src/main/java/us/slooker/tacticalunicorntonnage/
├── data/
│   ├── dao/                    # Database Access Objects
│   ├── model/                  # Entity classes
│   └── WorkoutDatabase.kt      # Room database configuration
├── repository/
│   └── WorkoutRepository.kt    # Data layer abstraction
├── viewmodel/
│   └── WorkoutViewModel.kt     # UI state management
├── ui/
│   ├── navigation/             # Navigation setup
│   ├── screens/                # UI screens (Home, Workout, History, Profile)
│   ├── components/             # Reusable UI components
│   └── theme/                  # Material theme configuration
└── MainActivity.kt             # Entry point
```

## Key Components

### Database Entities
- **UserProfile**: User information and progress tracking
- **Exercise**: Exercise definitions with safety notes
- **WorkoutLog**: Individual set logs with weight, reps, and RPE
- **WorkoutSession**: Workout session metadata

### Screens
1. **HomeScreen**: Dashboard with next workout, quick actions, and safety reminders
2. **WorkoutScreen**: Active workout interface with set-by-set tracking
3. **HistoryScreen**: List of completed workout sessions
4. **ProfileScreen**: User profile management and routine regeneration info

### Progressive Overload Logic
The app automatically suggests weights based on your last performance:
- **RPE ≤ 6**: Too easy → Increase weight by 7.5%
- **RPE 7-8**: Perfect → Small increase of 2.5%
- **RPE ≥ 9**: Too hard → Decrease weight by 5%

Weights are rounded to the nearest 2.5 lbs for practical plate loading.

## Getting Started

1. Open the project in Android Studio
2. Sync Gradle dependencies
3. Run the app on an emulator or physical device (API 24+)
4. On first launch:
   - The database will automatically populate with Routine A and B exercises
   - Set up your profile in the Profile screen
   - Start your first workout from the Home screen

## Workout Routines

### Routine A: Push & Lower Body
- Leg Press
- Dumbbell Bench Press
- Machine Shoulder Press
- Dumbbell Walking Lunges
- Triceps Pushdown
- Cardio (25-30 min)

### Routine B: Pull & Core
- Seated Cable Row
- Lat Pulldown
- Hamstring Curl
- Leg Extension
- Dumbbell Bicep Curl
- Plank
- Cardio (25-30 min)

## Future Enhancements

- [ ] Routine regeneration feature (v2.0 routines with advanced exercises)
- [ ] Progress charts and analytics
- [ ] Exercise video demonstrations
- [ ] Custom exercise creation
- [ ] Workout notes and comments
- [ ] Export workout data
- [ ] Rest timer between sets
- [ ] Dark mode toggle

## Requirements

- Android API 24+ (Android 7.0 Nougat)
- Compile SDK: 35
- Target SDK: 35

## Build

```bash
./gradlew assembleDebug
```

## License

This project is created for personal use.

---

**Note**: This app is designed with safety in mind for individuals with osteoarthritis. Always consult with a healthcare provider before starting any new exercise program.
