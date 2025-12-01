package us.slooker.tacticalunicorntonnage.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import us.slooker.tacticalunicorntonnage.ui.screens.*
import us.slooker.tacticalunicorntonnage.viewmodel.WorkoutViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Workout : Screen("workout/{routineType}") {
        fun createRoute(routineType: String) = "workout/$routineType"
    }
    object History : Screen("history")
    object Profile : Screen("profile")
}

@Composable
fun WorkoutNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: WorkoutViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onStartWorkout = { routineType ->
                    navController.navigate(Screen.Workout.createRoute(routineType))
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.Workout.route) { backStackEntry ->
            val routineType = backStackEntry.arguments?.getString("routineType") ?: "A"
            WorkoutScreen(
                viewModel = viewModel,
                routineType = routineType,
                onWorkoutComplete = {
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
