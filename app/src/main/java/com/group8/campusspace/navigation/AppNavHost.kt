package com.group8.campusspace.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.ui.canteen.CanteenScreen
import com.group8.campusspace.ui.canteen.StoreDetailScreen
import com.group8.campusspace.ui.home.HomeScreen
import com.group8.campusspace.ui.laundry.LaundryScreen
import com.group8.campusspace.ui.my.MyScreen

object Routes {
    const val HOME = "home"
    const val CANTEEN = "canteen"
    const val LAUNDRY = "laundry"
    const val MY = "my"
    const val STORE_DETAIL = "canteen/store/{storeId}"

    fun storeDetail(storeId: String): String = "canteen/store/$storeId"
}

private const val ARG_STORE_ID = "storeId"

@Composable
fun AppNavHost(
    repository: CampusRepository,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(260)) { it / 14 }
        },
        exitTransition = { fadeOut(animationSpec = tween(150)) },
        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
        popExitTransition = {
            fadeOut(animationSpec = tween(150)) +
                slideOutHorizontally(animationSpec = tween(260)) { it / 14 }
        }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                repository = repository,
                onOpenCanteen = { navController.navigate(Routes.CANTEEN) },
                onOpenLaundry = { navController.navigate(Routes.LAUNDRY) },
                onOpenMy = { navController.navigate(Routes.MY) }
            )
        }

        composable(Routes.CANTEEN) {
            CanteenScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onOpenMy = { navController.navigate(Routes.MY) },
                onStoreClick = { storeId -> navController.navigate(Routes.storeDetail(storeId)) }
            )
        }

        composable(
            route = Routes.STORE_DETAIL,
            arguments = listOf(navArgument(ARG_STORE_ID) { type = NavType.StringType })
        ) { entry ->
            StoreDetailScreen(
                repository = repository,
                storeId = entry.arguments?.getString(ARG_STORE_ID).orEmpty(),
                onBack = { navController.popBackStack() },
                onOpenMy = { navController.navigate(Routes.MY) }
            )
        }

        composable(Routes.LAUNDRY) {
            LaundryScreen(
                repository = repository,
                onBack = { navController.popBackStack() },
                onOpenMy = { navController.navigate(Routes.MY) }
            )
        }

        composable(Routes.MY) {
            MyScreen(
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
