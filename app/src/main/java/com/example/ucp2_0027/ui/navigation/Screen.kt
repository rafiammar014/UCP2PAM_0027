package com.example.ucp2_0027.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Catalog : Screen("catalog")
    data object Detail : Screen("detail/{hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        fun createRoute(hewanId: Int): String = "detail/$hewanId"
    }
    data object Form : Screen("form?hewanId={hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        const val DEFAULT_HEWAN_ID = -1
        fun createRoute(hewanId: Int = DEFAULT_HEWAN_ID): String = "form?hewanId=$hewanId"
    }
}
