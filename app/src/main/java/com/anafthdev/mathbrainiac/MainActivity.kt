package com.anafthdev.mathbrainiac

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.anafthdev.home.HomeScreen
import com.anafthdev.home.HomeViewModel
import com.anafthdev.leaderboard.LeaderboardScreen
import com.anafthdev.leaderboard.LeaderboardViewModel
import com.anafthdev.setting.SettingScreen
import com.anafthdev.setting.SettingViewModel
import com.anafthdev.ui.theme.MathBrainiacTheme
import com.anafthdev.ui.theme.MbTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity: ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MathBrainiacTheme(
                darkTheme = false,
                dynamicColor = false,
                useSystemFont = viewModel.settingPreference.useSystemFontEnabled
            ) {
                MathBrainiac()
            }
        }
    }

}

@Composable
private fun MathBrainiac() {

    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    Scaffold(
        bottomBar = {
            if (navBackStackEntry?.destination?.route in navBarRoute) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(MbTheme.colorScheme.primary)
                    )

                    NavigationBar(
                        containerColor = Color.Transparent,
                        contentColor = MbTheme.colorScheme.textLight
                    ) {
                        for (route in navBarRoute) {
                            NavigationBarItem(
                                selected = navBackStackEntry?.destination?.route == route,
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MbTheme.colorScheme.primary
                                ),
                                label = {
                                    Text(
                                        when (route) {
                                            navBarRoute[0] -> stringResource(R.string.home)
                                            navBarRoute[1] -> stringResource(R.string.leaderboard)
                                            navBarRoute[2] -> stringResource(R.string.settings)
                                            else -> "Invalid route"
                                        }
                                    )
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(
                                            when (route) {
                                                navBarRoute[0] -> R.drawable.ic_home
                                                navBarRoute[1] -> R.drawable.ic_leaderboard
                                                navBarRoute[2] -> R.drawable.ic_setting
                                                else -> R.drawable.ic_launcher_foreground
                                            }
                                        ),
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    navController.navigate(route) {
                                        popUpTo(Destination.Home)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { scaffoldPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Home,
            modifier = Modifier
                .padding(scaffoldPadding)
        ) {
            composable<Destination.Home> { backEntry ->
                HomeScreen(
                    viewModel = hiltViewModel<HomeViewModel>(backEntry)
                )
            }

            composable<Destination.Leaderboard> { backEntry ->
                LeaderboardScreen(
                    viewModel = hiltViewModel<LeaderboardViewModel>(backEntry)
                )
            }

            composable<Destination.Settings> { backEntry ->
                SettingScreen(
                    viewModel = hiltViewModel<SettingViewModel>(backEntry)
                )
            }
        }
    }
}

private val navBarRoute = listOf(
    Destination.Home::class.qualifiedName ?: "",
    Destination.Leaderboard::class.qualifiedName ?: "",
    Destination.Settings::class.qualifiedName ?: ""
)
