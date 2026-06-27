package com.example.noteshare.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.noteshare.core.storage.TokenStorage
import com.example.noteshare.ui.theme.Amarelo
import com.example.noteshare.ui.theme.FundoPrincipal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class RootViewModel @Inject constructor(
    tokenStorage: TokenStorage
) : ViewModel() {
    val isLoggedIn: StateFlow<Boolean?> = tokenStorage.tokenFlow
        .map { !it.isNullOrBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

@Composable
fun RootNavGraph(viewModel: RootViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    val loggedIn = isLoggedIn
    if (loggedIn == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoPrincipal),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Amarelo)
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = if (loggedIn) Graphs.APP else Graphs.AUTH,
        route = Graphs.ROOT
    ) {
        authNavGraph(navController)
        appNavGraph(navController)
    }

    LaunchedEffect(loggedIn) {
        val currentRoute = navController.currentDestination?.route
        if (loggedIn) {
            val inAuth = currentRoute == null
                    || currentRoute == Routes.LOGIN
                    || currentRoute == Routes.REGISTER
                    || currentRoute == Routes.FORGOT
            if (inAuth) {
                navController.navigate(Graphs.APP) {
                    popUpTo(Graphs.AUTH) { inclusive = true }
                }
            }
        } else {
            if (currentRoute != null && currentRoute != Routes.LOGIN) {
                navController.navigate(Graphs.AUTH) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }
}
