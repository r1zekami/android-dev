package dev.android.lab03.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.android.lab03.ui.screens.FavoritesScreen
import dev.android.lab03.ui.screens.HomeScreen
import dev.android.lab03.ui.screens.product.ProductRoute

private fun NavHostController.safePopBackStack() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        popBackStack()
    }
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Home) {
        composable<Home> {
            HomeScreen(
                onProduct = { nav.navigate(ProductDetails(it)) },
                onFavorites = { nav.navigate(Favorites) }
            )
        }
        composable<Favorites> {
            FavoritesScreen(onBack = { nav.safePopBackStack() })
        }
        composable<ProductDetails> {
            ProductRoute(onBack = { nav.safePopBackStack() })
        }
    }
}
