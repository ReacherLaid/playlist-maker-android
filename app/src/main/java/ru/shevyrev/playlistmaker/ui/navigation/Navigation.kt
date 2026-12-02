package ru.shevyrev.playlistmaker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.shevyrev.playlistmaker.domain.Track
import ru.shevyrev.playlistmaker.ui.activity.NewPlaylistScreen
import ru.shevyrev.playlistmaker.ui.activity.FavoritesScreen
import ru.shevyrev.playlistmaker.ui.activity.PlaylistDetailsScreen
import ru.shevyrev.playlistmaker.ui.activity.PlaylistMakerScreen
import ru.shevyrev.playlistmaker.ui.activity.PlaylistsScreen
import ru.shevyrev.playlistmaker.ui.activity.SearchScreen
import ru.shevyrev.playlistmaker.ui.activity.SettingsScreen
import ru.shevyrev.playlistmaker.ui.activity.TrackDetailsScreen
import ru.shevyrev.playlistmaker.ui.view_model.FavoritesViewModel
import ru.shevyrev.playlistmaker.ui.view_model.NewPlaylistViewModel
import ru.shevyrev.playlistmaker.ui.view_model.PlaylistDetailsViewModel
import ru.shevyrev.playlistmaker.ui.view_model.PlaylistsViewModel
import ru.shevyrev.playlistmaker.ui.view_model.SearchViewModel
import ru.shevyrev.playlistmaker.ui.view_model.TrackDetailsViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Search : Screen("search")
    object Settings : Screen("settings")
    object Playlists : Screen("playlists")
    object Favorites : Screen("favorites")
    object CreatePlaylist : Screen("create_playlist")
    object TrackDetails : Screen("track_details")
    object PlaylistDetails : Screen("playlist/{id}")
}


@Composable
fun PlaylistHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            PlaylistMakerScreen(
                onSearchClick = { navController.navigate(Screen.Search.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onPlaylistsClick = { navController.navigate(Screen.Playlists.route) },
                onFavoritesClick = { navController.navigate(Screen.Favorites.route) }
            )
        }

        composable(Screen.Search.route) {
            val searchViewModel: SearchViewModel = koinViewModel()

            SearchScreen(
                viewModel = searchViewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("track", track)

                    navController.navigate(Screen.TrackDetails.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Playlists.route) {
            val viewModel: PlaylistsViewModel = koinViewModel()

            PlaylistsScreen(
                playlistsViewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onCreatePlaylistClick = { navController.navigate(Screen.CreatePlaylist.route) },
                navigateToPlaylist = { id -> navController.navigate("playlist/$id") }
            )
        }

        composable(
            route = Screen.PlaylistDetails.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("id") ?: 0L

            val viewModel: PlaylistDetailsViewModel = koinViewModel(
                parameters = { parametersOf(playlistId) }
            )

            PlaylistDetailsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("track", track)
                    navController.navigate(Screen.TrackDetails.route)
                }
            )
        }

        composable(Screen.Favorites.route) {
            val viewModel: FavoritesViewModel = koinViewModel()

            FavoritesScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("track", track)
                    navController.navigate(Screen.TrackDetails.route)
                }
            )
        }

        composable(Screen.CreatePlaylist.route) { backStackEntry ->
            val newPlaylistViewModel: NewPlaylistViewModel = koinViewModel()

            NewPlaylistScreen(
                viewModel = newPlaylistViewModel,
                onBackClick = { navController.popBackStack() },
                onSaveClick = { name, desc, coverUri ->
                    newPlaylistViewModel.createNewPlaylist(name, desc, coverUri)
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.TrackDetails.route) { backStackEntry ->
            val track = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<Track>("track")


            val viewModel: TrackDetailsViewModel = koinViewModel(
                parameters = { parametersOf(track) }
            )

            TrackDetailsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
