package com.leosoft.kendinekoc.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Book
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavDestination(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : NavDestination("dashboard", "Ana Sayfa", Icons.Default.Home)
    data object Record : NavDestination("record", "Kayıt", Icons.Default.Book)
    data object Pomodoro : NavDestination("pomodoro", "Pomodoro", Icons.Default.Timer)
    data object Counter : NavDestination("counter", "Sayaç", Icons.Default.HourglassBottom)
    data object Homework : NavDestination("homework", "Ödevlerim", Icons.Default.Book)
}
