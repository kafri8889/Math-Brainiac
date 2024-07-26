package com.anafthdev.mathbrainiac.foundation.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController

/**
 * Shared view model, digunakan untuk berbagi state dalam scope navigation graph ([androidx.navigation.compose.navigation])
 */

/**
 * Digunakan untuk mendapatkan instance dari [VM]
 */
@Composable
inline fun <reified VM: ViewModel> NavBackStackEntry.sharedHiltViewModel(
    navController: NavHostController
): VM {
    val navGraphRoute = destination.parent?.route ?: return hiltViewModel()
    val parentEntry = remember(this) {
        navController.getBackStackEntry(navGraphRoute)
    }

    return hiltViewModel(parentEntry)
}
