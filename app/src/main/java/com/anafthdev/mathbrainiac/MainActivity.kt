package com.anafthdev.mathbrainiac

import android.annotation.SuppressLint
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.anafthdev.mathbrainiac.data.Destination
import com.anafthdev.mathbrainiac.feature.game.game.GameScreen
import com.anafthdev.mathbrainiac.feature.game.game_overview.GameOverviewScreen
import com.anafthdev.mathbrainiac.feature.game.game_result.GameResultScreen
import com.anafthdev.mathbrainiac.feature.home.HomeScreen
import com.anafthdev.mathbrainiac.feature.home.HomeViewModel
import com.anafthdev.mathbrainiac.feature.leaderboard.LeaderboardScreen
import com.anafthdev.mathbrainiac.feature.leaderboard.LeaderboardViewModel
import com.anafthdev.mathbrainiac.feature.settings.SettingScreen
import com.anafthdev.mathbrainiac.feature.settings.SettingViewModel
import com.anafthdev.mathbrainiac.feature.shop.ShopScreen
import com.anafthdev.mathbrainiac.foundation.base.sharedHiltViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.extension.fadeMarquee
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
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

        installSplashScreen()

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

@SuppressLint("UnrememberedGetBackStackEntry")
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
                                    LocalConfiguration.current
                                    LocalContext.current

                                    Text(
                                        maxLines = 1,
                                        textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis,
                                        text = when (route) {
                                            navBarRoute[0] -> stringResource(R.string.home)
                                            navBarRoute[1] -> stringResource(R.string.leaderboard)
                                            navBarRoute[2] -> stringResource(R.string.settings)
                                            else -> "Invalid route"
                                        },
                                        modifier = Modifier
                                            .fadeMarquee(edgeWidth = 0.dp)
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
                        navController.navigate(Destination.GameNav.GameOverview(category)) {
                            launchSingleTop = true
                        }
                    },
                    onShopClick = {
                        navController.navigate(Destination.Shop) {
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

            navigation<Destination.GameNav>(
                startDestination = Destination.GameNav.GameOverview::class
            ) {
                composable<Destination.GameNav.GameOverview>(
                    typeMap = mapOf(
                        typeOf<GameCategory>() to NavType.EnumType(GameCategory::class.java)
                    )
                ) { backEntry ->
                    GameOverviewScreen(
                        viewModel = hiltViewModel(backEntry),
                        gameSessionViewModel = backEntry.sharedHiltViewModel(navController),
                        onNavigationIconClicked = navController::popBackStack,
                        onStartClicked = {
                            navController.navigate(Destination.GameNav.Game) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable<Destination.GameNav.Game> { backEntry ->
                    GameScreen(
                        viewModel = hiltViewModel(backEntry),
                        gameSessionViewModel = backEntry.sharedHiltViewModel(navController),
                        onNavigationIconClicked = {
                            navController.popBackStack<Destination.Home>(false)
                        },
                        onGameFinished = { isNewHighScore, isGameValid ->
                            navController.navigate(
                                Destination.GameNav.GameResult(
                                    isNewHighScore = isNewHighScore,
                                    isGameValid = isGameValid
                                )
                            )
                        }
                    )
                }

                composable<Destination.GameNav.GameResult> { backEntry ->
                    GameResultScreen(
                        viewModel = hiltViewModel(backEntry),
                        gameSessionViewModel = backEntry.sharedHiltViewModel(navController),
                        onPlayAgainClick = { gameCategory ->
                            navController.navigate(Destination.GameNav.GameOverview(gameCategory)) {
                                popUpTo(Destination.Home)
                            }
                        },
                        onHomeClick = {
                            navController.popBackStack<Destination.Home>(false)
                        }
                    )
                }

                composable<Destination.Shop> { backEntry ->
                    ShopScreen(
                        viewModel = hiltViewModel(backEntry),
                        onNavigationIconClicked = navController::popBackStack
                    )
                }
            }
        }
    }
}

private val navBarRoute = persistentListOf(
    Destination.Home::class.qualifiedName ?: "",
    Destination.Leaderboard::class.qualifiedName ?: "",
    Destination.Settings::class.qualifiedName ?: ""
).toImmutableList()
