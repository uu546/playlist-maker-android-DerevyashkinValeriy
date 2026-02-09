package com.example.myapplication.ui.playlists

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
    var selectedTrack: Track? = null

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
                modifier = Modifier,
                playlistsViewModel = playlistsViewModel,
                addNewPlaylist = { navController.navigate(Screen.NewPlaylist.name) },
                navigateToPlaylist = {},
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
    }
}