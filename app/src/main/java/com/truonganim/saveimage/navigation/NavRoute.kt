package com.truonganim.saveimage.navigation

sealed class NavRoute(val route: String) {
    data object Home : NavRoute("home")
    data object SaveImage : NavRoute("save_image")
}

