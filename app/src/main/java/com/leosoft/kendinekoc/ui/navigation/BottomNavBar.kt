package com.leosoft.kendinekoc.ui.navigation

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        NavDestination.Dashboard,
        NavDestination.Record,
        NavDestination.Pomodoro,
        NavDestination.Homework,
        NavDestination.Counter
    )
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = { androidx.compose.material3.Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title, fontSize = 10.sp) }
            )
        }
    }
}
