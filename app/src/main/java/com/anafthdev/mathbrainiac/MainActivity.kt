package com.anafthdev.mathbrainiac

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.anafthdev.mathbrainiac.data.Destination
import com.anafthdev.mathbrainiac.feature.game.GameScreen
import com.anafthdev.mathbrainiac.feature.game.GameViewModel
import com.anafthdev.mathbrainiac.feature.game_overview.GameOverviewScreen
import com.anafthdev.mathbrainiac.feature.game_overview.GameOverviewViewModel
import com.anafthdev.mathbrainiac.feature.game_result.GameResultScreen
import com.anafthdev.mathbrainiac.feature.game_result.GameResultViewModel
import com.anafthdev.mathbrainiac.feature.home.HomeScreen
import com.anafthdev.mathbrainiac.feature.home.HomeViewModel
import com.anafthdev.mathbrainiac.feature.leaderboard.LeaderboardScreen
import com.anafthdev.mathbrainiac.feature.leaderboard.LeaderboardViewModel
import com.anafthdev.mathbrainiac.feature.settings.SettingScreen
import com.anafthdev.mathbrainiac.feature.settings.SettingViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import kotlin.reflect.typeOf

@AndroidEntryPoint
class MainActivity: ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)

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
    Timber.i("current route: ${navBackStackEntry?.destination?.route}")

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
                                    if (route != navBackStackEntry?.destination?.route) {
                                        navController.navigate(route) {
                                            popUpTo(Destination.Home)

                                            launchSingleTop = true
                                        }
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
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(512)
                )
            },
            exitTransition = { fadeOut(targetAlpha = 1f) },
            popEnterTransition = { fadeIn(initialAlpha = 1f) },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(512)
                )
            },
            modifier = Modifier
                .padding(scaffoldPadding)
        ) {
            composable<Destination.Home> { backEntry ->
                HomeScreen(
                    viewModel = hiltViewModel<HomeViewModel>(backEntry),
                    onCategoryClicked = { category ->
                        navController.navigate(Destination.GameOverview(category)) {
                            launchSingleTop = true
                        }
                    }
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

            composable<Destination.GameOverview>(
                typeMap = mapOf(
                    typeOf<GameCategory>() to NavType.EnumType(GameCategory::class.java)
                )
            ) { backEntry ->
                GameOverviewScreen(
                    viewModel = hiltViewModel<GameOverviewViewModel>(backEntry),
                    onNavigationIconClicked = navController::popBackStack,
                    onStartClicked = { difficulty, category ->
                        navController.navigate(
                            Destination.Game(category, difficulty)
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<Destination.Game>(
                typeMap = mapOf(
                    typeOf<GameCategory>() to NavType.EnumType(GameCategory::class.java),
                    typeOf<GameDifficulty>() to NavType.EnumType(GameDifficulty::class.java)
                )
            ) { backEntry ->
                GameScreen(
                    viewModel = hiltViewModel<GameViewModel>(backEntry),
                    onNavigationIconClicked = {
                        navController.popBackStack<Destination.Home>(false)
                    },
                    onGameFinished = { gameDifficulty, gameCategory, isNewHighScore, questionCount, correctAnswerCount, score, xp ->
                        navController.navigate(
                            Destination.GameResult(
                                gameCategory = gameCategory,
                                gameDifficulty = gameDifficulty,
                                correctAnswerCount = correctAnswerCount,
                                isNewHighScore = isNewHighScore,
                                questionCount = questionCount,
                                score = score,
                                xp = xp
                            )
                        ) {
                            popUpTo(Destination.Home)
                        }
                    }
                )
            }

            composable<Destination.GameResult>(
                typeMap = mapOf(
                    typeOf<GameCategory>() to NavType.EnumType(GameCategory::class.java),
                    typeOf<GameDifficulty>() to NavType.EnumType(GameDifficulty::class.java)
                )
            ) { backEntry ->
                GameResultScreen(
                    viewModel = hiltViewModel<GameResultViewModel>(backEntry),
                    onPlayAgainClick = { category, difficulty ->
                        navController.navigate(
                            route = Destination.Game(
                                gameCategory = category,
                                gameDifficulty = difficulty
                            )
                        ) {
                            popUpTo(Destination.Home)
                        }
                    },
                    onHomeClick = {
                        navController.popBackStack<Destination.Home>(false)
                    }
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
