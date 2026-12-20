package kz.kbtu.tableview.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kz.kbtu.tableview.domain.repository.AuthRepository
import kz.kbtu.tableview.presentation.auth.LoginRoute
import kz.kbtu.tableview.presentation.bookings.BookingsRoute
import kz.kbtu.tableview.presentation.detail.DetailRoute
import kz.kbtu.tableview.presentation.home.HomeRoute
import org.koin.compose.koinInject

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val BOOKINGS = "bookings"

    const val ARG_VENUE_ID = "venueId"
    const val DETAIL = "detail/{$ARG_VENUE_ID}"

    fun detail(venueId: Int) = "detail/$venueId"
}

@Composable
fun TableViewNavHost(
    navController: NavHostController = rememberNavController(),
    authRepository: AuthRepository = koinInject(),
) {
    val startDestination = if (authRepository.currentUserId != null) Routes.HOME else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginRoute(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            HomeRoute(
                onVenueClick = { venueId -> navController.navigate(Routes.detail(venueId)) },
                onBookingsClick = { navController.navigate(Routes.BOOKINGS) },
                onSignOutClick = {
                    authRepository.signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
            )
        }

        // The id travels in the route ("detail/7"); we read it here and hand it to DetailRoute.
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_VENUE_ID) { type = NavType.IntType }),
        ) { backStackEntry ->
            val venueId = checkNotNull(backStackEntry.arguments?.getInt(Routes.ARG_VENUE_ID)) {
                "Missing navigation argument ${Routes.ARG_VENUE_ID}"
            }
            DetailRoute(
                venueId = venueId,
                onBack = { navController.popBackStack() },
                onBooked = {
                    // Replace the detail screen with "My bookings"; Back from there returns to Home.
                    navController.navigate(Routes.BOOKINGS) {
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }

        composable(Routes.BOOKINGS) {
            BookingsRoute(onBack = { navController.popBackStack() })
        }
    }
}
