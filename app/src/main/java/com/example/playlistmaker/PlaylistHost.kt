// PlaylistHost.kt
package com.example.playlistmaker

import SearchViewModel
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.playlistmaker.yandex.practicum.playlistmarket.ui.activity.MainScreen
import com.example.playlistmaker.yandex.practicum.playlistmarket.ui.activity.SearchScreen
import com.example.playlistmaker.yandex.practicum.playlistmarket.ui.activity.SettingsScreen

@Composable
fun PlaylistHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.MAIN.name
    ) {
        composable(Screen.MAIN.name) {
            MainScreen(
                onSearchClick = { navController.navigate(Screen.SEARCH.name) },
                onSettingsClick = { navController.navigate(Screen.SETTINGS.name) }
            )
        }

        composable(Screen.SEARCH.name) {

            val searchViewModel: SearchViewModel = viewModel(
                factory = SearchViewModel.getViewModelFactory()
            )
            SearchScreen(
                viewModel = searchViewModel,
                onBackClick = { navController.navigateUp() }
            )
        }

        composable(Screen.SETTINGS.name) {
            SettingsScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
    }
}