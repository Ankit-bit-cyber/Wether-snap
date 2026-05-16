package com.example.weathersnap.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weathersnap.domain.model.WeatherSnapshot
import com.example.weathersnap.presentation.screens.CameraScreen
import com.example.weathersnap.presentation.screens.CreateReportScreen
import com.example.weathersnap.presentation.screens.SavedReportsScreen
import com.example.weathersnap.presentation.screens.WeatherScreen
import com.example.weathersnap.presentation.viewmodel.CreateReportViewModel
import com.example.weathersnap.presentation.viewmodel.SavedReportsViewModel
import com.example.weathersnap.presentation.viewmodel.WeatherViewModel

sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object CreateReport : Screen("create_report")
    object Camera : Screen("camera")
    object SavedReports : Screen("saved_reports")
}

@Composable
fun WeatherSnapNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Weather.route) {

        composable(Screen.Weather.route) {
            val viewModel: WeatherViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            WeatherScreen(
                state = state,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onCitySelected = viewModel::onCitySelected,
                onCreateReport = {
                    navController.navigate(Screen.CreateReport.route)
                },
                onViewReports = {
                    navController.navigate(Screen.SavedReports.route)
                }
            )
        }

        composable(Screen.CreateReport.route) { backStackEntry ->
            val viewModel: CreateReportViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()

            // Inject the snapshot from the weather screen's shared ViewModel
            val weatherEntry = navController.getBackStackEntry(Screen.Weather.route)
            val weatherViewModel: WeatherViewModel = hiltViewModel(weatherEntry)
            val weatherState by weatherViewModel.state.collectAsStateWithLifecycle()
            weatherState.weatherSnapshot?.let { snapshot ->
                viewModel.initWithSnapshot(snapshot)
            }

            // Receive captured image path from camera correctly via state
            val capturedPath by backStackEntry.savedStateHandle.getStateFlow<String?>("captured_image_path", null).collectAsStateWithLifecycle()
            LaunchedEffect(capturedPath) {
                if (capturedPath != null) {
                    viewModel.onImageCaptured(capturedPath!!)
                    backStackEntry.savedStateHandle.remove<String>("captured_image_path")
                }
            }

            CreateReportScreen(
                state = state,
                onNotesChanged = viewModel::onNotesChanged,
                onCapturePhoto = {
                    navController.navigate(Screen.Camera.route)
                },
                onSaveReport = viewModel::saveReport,
                onSaveSuccess = {
                    viewModel.resetSaveSuccess()
                    navController.navigate(Screen.SavedReports.route) {
                        popUpTo(Screen.Weather.route)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Camera.route) {
            CameraScreen(
                onImageCaptured = { imagePath ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("captured_image_path", imagePath)
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() }
            )
        }

        composable(Screen.SavedReports.route) {
            val viewModel: SavedReportsViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            SavedReportsScreen(
                state = state,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
