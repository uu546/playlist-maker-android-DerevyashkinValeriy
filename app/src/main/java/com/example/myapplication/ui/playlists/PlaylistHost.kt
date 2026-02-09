package com.example.myapplication.ui.playlists

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.myapplication.domain.models.Track
import com.example.myapplication.ui.MainScreen
import com.example.myapplication.ui.Screen
import com.example.myapplication.ui.SearchScreen
import com.example.myapplication.ui.SearchViewModel
import com.example.myapplication.ui.SettingsScreen
import com.example.myapplication.ui.favorites.FavoritesScreen
import com.example.myapplication.ui.player.TrackDetailsScreen

@Composable
fun PlaylistHost(
    navController: NavHostController,
    searchViewModel: SearchViewModel,
    onShareApp: () -> Unit,
    onContactSupport: () -> Unit,
    onOpenAgreement: () -> Unit
) {
    val playlistsViewModel: PlaylistsViewModel = viewModel()
    var selectedTrack by remember { mutableStateOf<Track?>(null) }

    NavHost(
        navController = navController,
        startDestination = Screen.Main.name
    ) {
        composable(Screen.Main.name) {
            MainScreen(
                onSearchClick = { navController.navigate(Screen.Search.name) },
                onSettingsClick = { navController.navigate(Screen.Settings.name) },
                onPlaylistsClick = { navController.navigate(Screen.Playlists.name) },
                onFavoritesClick = { navController.navigate(Screen.Favorites.name) }
            )
        }

        composable(Screen.Search.name) {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                viewModel = searchViewModel,
                onTrackClick = { track ->
                    selectedTrack = track
                    navController.navigate(Screen.TrackDetails.name)
                }
            )
        }

        composable(Screen.Settings.name) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onShareClick = onShareApp,
                onSupportClick = onContactSupport,
                onAgreementClick = onOpenAgreement
            )
        }

        composable(Screen.Playlists.name) {
            PlaylistsScreen(
                modifier = androidx.compose.ui.Modifier,
                playlistsViewModel = playlistsViewModel,
                addNewPlaylist = { navController.navigate(Screen.NewPlaylist.name) },
                navigateToPlaylist = { playlistId ->
                    navController.navigate("playlist_details/$playlistId")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.NewPlaylist.name) {
            NewPlaylistScreen(
                viewModel = playlistsViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Favorites.name) {
            FavoritesScreen(
                viewModel = playlistsViewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    selectedTrack = track
                    navController.navigate(Screen.TrackDetails.name)
                }
            )
        }

        composable(Screen.TrackDetails.name) {
            selectedTrack?.let { track ->
                TrackDetailsScreen(
                    track = track,
                    viewModel = playlistsViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = "playlist_details/{playlistId}",
            arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L
            PlaylistScreen(
                playlistId = playlistId,
                viewModel = playlistsViewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    selectedTrack = track
                    navController.navigate(Screen.TrackDetails.name)
                }
            )
        }
    }
}