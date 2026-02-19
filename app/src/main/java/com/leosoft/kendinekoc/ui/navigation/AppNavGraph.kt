package com.leosoft.kendinekoc.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.leosoft.kendinekoc.ads.AdMobConfig
import com.leosoft.kendinekoc.ads.AdMobLargeBanner
import com.leosoft.kendinekoc.ads.InterstitialAdController
import com.leosoft.kendinekoc.ads.findActivity
import com.leosoft.kendinekoc.ui.screens.DashboardScreen
import com.leosoft.kendinekoc.ui.screens.HomeworkScreen
import com.leosoft.kendinekoc.ui.screens.PomodoroScreen
import com.leosoft.kendinekoc.ui.screens.RecordScreen
import com.leosoft.kendinekoc.ui.screens.CounterScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val interstitialAdController = remember {
        InterstitialAdController(
            context,
            AdMobConfig.INTERSTITIAL_AD_UNIT_ID
        )
    }
    var showTitle by remember { mutableStateOf(false) }
    var menuClickCount by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        showTitle = true
        interstitialAdController.load()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                title = {
                    AnimatedVisibility(
                        visible = showTitle,
                        enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn()
                    ) {
                        Text(
                            "Kendine Koç",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AdMobLargeBanner(
                    adUnitId = AdMobConfig.BANNER_AD_UNIT_ID,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(3.dp))
                BottomNavBar(currentRoute = currentRoute) { route ->
                    menuClickCount += 1
                    val shouldShowInterstitial = menuClickCount % 5 == 0
                    val navigateToRoute = {
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    if (shouldShowInterstitial) {
                        val activity = context.findActivity()
                        if (activity != null) {
                            interstitialAdController.show(activity, navigateToRoute)
                        } else {
                            navigateToRoute()
                        }
                    } else {
                        navigateToRoute()
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = NavDestination.Dashboard.route,
            modifier = Modifier
        ) {
            composable(NavDestination.Dashboard.route) { DashboardScreen(padding) }
            composable(NavDestination.Record.route) { RecordScreen(padding) }
            composable(NavDestination.Pomodoro.route) { PomodoroScreen(padding) }
            composable(NavDestination.Homework.route) { HomeworkScreen(padding) }
            composable(NavDestination.Counter.route) { CounterScreen(padding) }
        }
    }
}
