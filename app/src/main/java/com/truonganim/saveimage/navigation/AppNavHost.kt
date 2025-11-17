package com.truonganim.saveimage.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.truonganim.saveimage.ui.home.HomeScreen
import com.truonganim.saveimage.ui.home.HomeViewModel
import com.truonganim.saveimage.ui.saveimage.SaveImageScreen
import com.truonganim.saveimage.ui.saveimage.SaveImageViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = NavRoute.Home.route,
        modifier = modifier
    ) {
        composable(route = NavRoute.Home.route) {
            val homeViewModel: HomeViewModel = viewModel()
            HomeScreen(
                viewModel = homeViewModel,
                onOpenSaveImage = {
                    navController.navigate(NavRoute.SaveImage.route)
                }
            )
        }
        composable(route = NavRoute.SaveImage.route) {
            val saveImageViewModel: SaveImageViewModel = viewModel()
            SaveImageScreen(
                viewModel = saveImageViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

