package org.umn.projekutssemester5.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = "home",
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    REPORTS(
        route = "reports",
        title = "Reports",
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description
    ),
    PLUS(
        route = "plus",
        title = "Report",
        selectedIcon = Icons.Filled.Add,
        unselectedIcon = Icons.Filled.Add
    ),
    ADOPT(
        route = "adopt",
        title = "Adopt",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    PROFILE(
        route = "profile",
        title = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    );

    companion object {
        fun fromRoute(route: String?): AppDestination {
            if (route == null) return ADOPT
            return when {
                route.startsWith("home") -> HOME
                route.startsWith("reports") -> REPORTS
                route.startsWith("plus") -> PLUS
                route.startsWith("adopt") -> ADOPT
                route.startsWith("profile") -> PROFILE
                else -> ADOPT
            }
        }
    }
}
