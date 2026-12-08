package com.example.ucp2pam_0122.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object AddHewan : Screen("hewan/add")

    data object Detail : Screen("hewan/detail/{hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        fun createRoute(hewanId: Int): String = "hewan/detail/$hewanId"
    }

    data object EditHewan : Screen("hewan/edit/{hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        fun createRoute(hewanId: Int): String = "hewan/edit/$hewanId"
    }
}
