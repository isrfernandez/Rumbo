package app.rumbo.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.rumbo.ui.home.HomeScreen
import app.rumbo.ui.onboarding.OnboardingScreen
import app.rumbo.ui.progress.ProgressScreen
import app.rumbo.ui.rewards.RewardsScreen
import app.rumbo.ui.settings.SettingsScreen
import app.rumbo.ui.voice.VoiceScreen

@Composable
fun RumboRoot(viewModel: RootViewModel = hiltViewModel()) {
    val gate by viewModel.gate.collectAsStateWithLifecycle()
    Crossfade(targetState = gate, label = "gate") { state ->
        when (state) {
            RootGate.Loading -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            RootGate.Onboarding -> OnboardingScreen()
            RootGate.Ready -> MainScaffold()
        }
    }
}

@Composable
private fun MainScaffold(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == null || currentRoute in Destination.withBottomBar

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Cada pantalla gestiona sus propios márgenes de sistema (la de voz pinta bajo la barra de estado).
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                RumboBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { navController.navigateToTab(it) },
                    onMicClick = { navController.navigate(Destination.Voice.route) },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Home.route,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            composable(Destination.Home.route) {
                HomeScreen()
            }
            composable(Destination.Progress.route) { ProgressScreen() }
            composable(Destination.Rewards.route) { RewardsScreen() }
            composable(Destination.Settings.route) {
                SettingsScreen(onEditGoal = { navController.navigate(Destination.Goal.route) })
            }
            composable(
                route = Destination.Goal.route,
                enterTransition = { slideInVertically { it } + fadeIn() },
                exitTransition = { slideOutVertically { it } + fadeOut() },
            ) {
                OnboardingScreen(onFinished = { navController.popBackStack() })
            }
            composable(
                route = Destination.Voice.route,
                enterTransition = { slideInVertically { it } + fadeIn() },
                exitTransition = { slideOutVertically { it } + fadeOut() },
            ) {
                VoiceScreen(onClose = { navController.popBackStack() })
            }
        }
    }
}

private fun NavHostController.navigateToTab(destination: Destination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
