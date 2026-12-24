package com.dailycheckin.android.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dailycheckin.android.data.repository.AuthRepository
import com.dailycheckin.android.data.repository.AuthUser
import com.dailycheckin.android.ui.screens.backlog.BacklogScreen
import com.dailycheckin.android.ui.screens.board.TodayBoardScreen
import com.dailycheckin.android.ui.screens.calendar.CalendarScreen
import com.dailycheckin.android.ui.screens.checkin.MorningCheckInScreen
import com.dailycheckin.android.ui.screens.checkout.EveningCheckOutScreen
import com.dailycheckin.android.ui.screens.login.LoginScreen
import com.dailycheckin.android.ui.screens.reports.ReportsScreen
import com.dailycheckin.android.ui.theme.BrandIndigo
import com.dailycheckin.android.ui.theme.CrispSnow
import com.dailycheckin.android.ui.theme.DeepSlateCanvas
import com.dailycheckin.android.ui.theme.IndigoBright
import com.dailycheckin.android.ui.theme.MidnightSurface
import com.dailycheckin.android.ui.theme.MutedSlate
import com.dailycheckin.android.ui.theme.PureWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

sealed interface AuthGateState {
    data object Loading : AuthGateState
    data object Unauthenticated : AuthGateState
    data class Authenticated(val user: AuthUser) : AuthGateState
}

@HiltViewModel
class AppRootViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    val authState: StateFlow<AuthGateState> = authRepository.currentUserFlow
        .map { user ->
            if (user == null) AuthGateState.Unauthenticated else AuthGateState.Authenticated(user)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthGateState.Loading
        )
}

enum class MainDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    BOARD("board", "Board", Icons.Filled.Checklist),
    BACKLOG("backlog", "Backlog", Icons.AutoMirrored.Filled.ViewList),
    CALENDAR("calendar", "Calendar", Icons.Filled.CalendarMonth),
    REPORTS("reports", "Reports", Icons.Filled.BarChart)
}

@Composable
fun DailyCheckInRoot(
    rootViewModel: AppRootViewModel = hiltViewModel()
) {
    val authState by rootViewModel.authState.collectAsStateWithLifecycle()

    when (authState) {
        AuthGateState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = IndigoBright)
            }
        }
        AuthGateState.Unauthenticated -> {
            LoginScreen()
        }
        is AuthGateState.Authenticated -> {
            MainAppShell()
        }
    }
}

private const val ROUTE_MORNING_CHECK_IN = "ritual/check-in"
private const val ROUTE_EVENING_CHECK_OUT = "ritual/check-out"

@Composable
private fun MainAppShell() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = MainDestination.entries.any { it.route == currentRoute }
    var activeBoardDate by rememberSaveable {
        mutableStateOf(LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_LOCAL_DATE))
    }
    var boardRefreshTrigger by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = DeepSlateCanvas,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MidnightSurface,
                    tonalElevation = 0.dp
                ) {
                    MainDestination.entries.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PureWhite,
                                selectedTextColor = CrispSnow,
                                indicatorColor = BrandIndigo,
                                unselectedIconColor = MutedSlate,
                                unselectedTextColor = MutedSlate
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainDestination.BOARD.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(MainDestination.BOARD.route) {
                TodayBoardScreen(
                    selectedDate = activeBoardDate,
                    refreshTrigger = boardRefreshTrigger,
                    onSelectDate = { activeBoardDate = it },
                    onStartCheckIn = { navController.navigate(ROUTE_MORNING_CHECK_IN) },
                    onStartCheckOut = { navController.navigate(ROUTE_EVENING_CHECK_OUT) }
                )
            }
            composable(MainDestination.BACKLOG.route) {
                BacklogScreen(
                    selectedDate = activeBoardDate,
                    onBoardMutated = { boardRefreshTrigger++ }
                )
            }
            composable(ROUTE_MORNING_CHECK_IN) {
                MorningCheckInScreen(
                    onClose = { navController.popBackStack() },
                    onCompleted = {
                        boardRefreshTrigger++
                        navController.popBackStack()
                    }
                )
            }
            composable(ROUTE_EVENING_CHECK_OUT) {
                EveningCheckOutScreen(
                    onClose = { navController.popBackStack() },
                    onCompleted = {
                        boardRefreshTrigger++
                        navController.popBackStack()
                    }
                )
            }
            composable(MainDestination.CALENDAR.route) {
                CalendarScreen(
                    onLoadDateOnBoard = { isoDate ->
                        activeBoardDate = isoDate
                        navController.navigate(MainDestination.BOARD.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(MainDestination.REPORTS.route) {
                ReportsScreen()
            }
        }
    }
}
