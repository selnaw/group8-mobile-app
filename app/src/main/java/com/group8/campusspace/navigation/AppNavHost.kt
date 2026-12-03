package com.group8.campusspace.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.ui.detail.RoomDetailScreen
import com.group8.campusspace.ui.heatmap.HeatmapScreen
import com.group8.campusspace.ui.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val HEATMAP = "heatmap"
    const val ROOM_DETAIL = "room/{roomId}"

    fun roomDetail(roomId: String): String = "room/$roomId"
}

private const val ARG_ROOM_ID = "roomId"

@Composable
fun AppNavHost(
    repository: RoomRepository,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                repository = repository,
                onRoomClick = { roomId ->
                    navController.navigate(Routes.roomDetail(roomId))
                },
                onOpenHeatmap = {
                    navController.navigate(Routes.HEATMAP)
                }
            )
        }

        composable(Routes.HEATMAP) {
            HeatmapScreen(
                repository = repository,
                onRoomClick = { roomId ->
                    navController.navigate(Routes.roomDetail(roomId))
                }
            )
        }

        composable(
            route = Routes.ROOM_DETAIL,
            arguments = listOf(navArgument(ARG_ROOM_ID) { type = NavType.StringType })
        ) { entry ->
            RoomDetailScreen(
                repository = repository,
                roomId = entry.arguments?.getString(ARG_ROOM_ID).orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
