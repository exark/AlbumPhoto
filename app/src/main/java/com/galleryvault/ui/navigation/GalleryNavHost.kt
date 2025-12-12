package com.galleryvault.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.galleryvault.ui.screens.albumdetail.AlbumDetailScreen
import com.galleryvault.ui.screens.albums.AlbumsScreen
import com.galleryvault.ui.screens.favorites.FavoritesScreen
import com.galleryvault.ui.screens.lock.LockScreen
import com.galleryvault.ui.screens.settings.SettingsScreen
import com.galleryvault.ui.screens.timeline.TimelineScreen
import com.galleryvault.ui.screens.trash.TrashScreen
import com.galleryvault.ui.screens.viewer.ViewerScreen

@Composable
fun GalleryNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoute.Timeline,
        modifier = modifier
    ) {
        composable<NavRoute.Timeline> {
            TimelineScreen(
                onMediaClick = { mediaId ->
                    navController.navigate(NavRoute.Viewer(mediaId = mediaId))
                }
            )
        }

        composable<NavRoute.Albums> {
            AlbumsScreen(
                onAlbumClick = { album ->
                    if (album.isLocked) {
                        navController.navigate(
                            NavRoute.Lock(
                                albumId = album.id,
                                albumName = album.name
                            )
                        )
                    } else {
                        navController.navigate(
                            NavRoute.AlbumDetail(
                                albumId = album.id,
                                albumName = album.name
                            )
                        )
                    }
                }
            )
        }

        composable<NavRoute.Favorites> {
            FavoritesScreen(
                onMediaClick = { mediaId ->
                    navController.navigate(NavRoute.Viewer(mediaId = mediaId))
                }
            )
        }

        composable<NavRoute.Settings> {
            SettingsScreen(
                onNavigateToTrash = {
                    navController.navigate(NavRoute.Trash)
                }
            )
        }

        composable<NavRoute.Trash> {
            TrashScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<NavRoute.AlbumDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.AlbumDetail>()
            AlbumDetailScreen(
                albumId = route.albumId,
                albumName = route.albumName,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onMediaClick = { mediaId ->
                    navController.navigate(
                        NavRoute.Viewer(
                            mediaId = mediaId,
                            albumId = route.albumId
                        )
                    )
                }
            )
        }

        composable<NavRoute.Viewer> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.Viewer>()
            ViewerScreen(
                mediaId = route.mediaId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<NavRoute.Lock> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoute.Lock>()
            LockScreen(
                albumId = route.albumId,
                albumName = route.albumName,
                onUnlockSuccess = {
                    navController.popBackStack()
                    navController.navigate(
                        NavRoute.AlbumDetail(
                            albumId = route.albumId,
                            albumName = route.albumName
                        )
                    )
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
