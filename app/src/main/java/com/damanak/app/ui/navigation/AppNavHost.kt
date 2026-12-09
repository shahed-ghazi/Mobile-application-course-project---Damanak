package com.damanak.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.damanak.app.ui.addedit.AddEditWarrantyRoute
import com.damanak.app.ui.auth.PasswordResetRoute
import com.damanak.app.ui.auth.SignInRoute
import com.damanak.app.ui.auth.SignUpRoute
import com.damanak.app.ui.care.CareScheduleRoute
import com.damanak.app.ui.detail.WarrantyDetailRoute
import com.damanak.app.ui.home.HomeRoute
import com.damanak.app.ui.maintenance.MaintenanceLogRoute
import com.damanak.app.ui.onboarding.OnboardingRoute
import com.damanak.app.ui.profile.EditProfileScreen
import com.damanak.app.ui.profile.ProfileScreen
import com.damanak.app.ui.splash.SplashRoute
import com.damanak.app.ui.transfer.TransferRoute
import com.damanak.app.ui.search.SearchRoute
import com.damanak.app.ui.notifications.NotificationsRoute

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    // Temporary user info until the data layer (Firebase) is connected
    var userName by rememberSaveable { mutableStateOf("اسم المستخدم") }
    var userEmail by rememberSaveable { mutableStateOf("user@example.com") }

    // After sign in / sign up: go to Home and remove the auth screens from the back stack
    val goHome: () -> Unit = {
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.AUTH) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashRoute(
                onFinished = { loggedIn ->
                    navController.navigate(if (loggedIn) Routes.HOME else Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingRoute(
                onFinishOnboarding = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        // Auth: Sign in (start of the auth flow)
        composable(Routes.AUTH) {
            SignInRoute(
                onSignInSuccess = goHome,
                onNavigateToSignUp = { navController.navigate(Routes.SIGN_UP) },
                onNavigateToForgotPassword = { navController.navigate(Routes.RESET_PASSWORD) }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpRoute(
                onSignUpSuccess = goHome,
                onNavigateToSignIn = { navController.popBackStack() }
            )
        }

        composable(Routes.RESET_PASSWORD) {
            PasswordResetRoute(
                onResetSent = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeRoute(
                onAddClick = { navController.navigate(Routes.ADD_EDIT) },
                onWarrantyClick = { warranty ->
                    navController.navigate(Routes.detail(warranty.id))
                },
                onTabClick = { tab ->
                    when (tab) {
                        1 -> navController.navigate(Routes.SEARCH)
                        2 -> navController.navigate(Routes.NOTIFICATIONS)
                        3 -> navController.navigate(Routes.PROFILE)
                    }
                }
            )
        }

        composable(Routes.ADD_EDIT) {
            AddEditWarrantyRoute(
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Routes.DETAIL) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            WarrantyDetailRoute(
                productId = productId,
                onNavigateHome = { navController.popBackStack(Routes.HOME, inclusive = false) },
                onOpenMaintenanceLog = { navController.navigate(Routes.maintenanceLog(productId)) },
                onOpenCareSchedule = { navController.navigate(Routes.careSchedule(productId)) },
                onOpenTransfer = { navController.navigate(Routes.transfer(productId)) }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                name = userName,
                email = userEmail,
                onEdit = { navController.navigate(Routes.EDIT_PROFILE) },
                onReset = { navController.navigate(Routes.RESET_PASSWORD) }
            )
        }

        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                name = userName,
                email = userEmail,
                onBack = { navController.popBackStack() },
                onSave = { newName, newEmail ->
                    userName = newName
                    userEmail = newEmail
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsRoute(
                onOpenWarranty = { id -> navController.navigate(Routes.detail(id.toString())) },
                onTabClick = { tab ->
                    when (tab) {
                        0 -> navController.popBackStack(Routes.HOME, inclusive = false)
                        1 -> navController.navigate(Routes.SEARCH) { launchSingleTop = true }
                        3 -> navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                    }
                }
            )
        }

        composable(Routes.SEARCH) {
            SearchRoute(
                onOpenWarranty = { id -> navController.navigate(Routes.detail(id)) },
                onTabClick = { tab -> when (tab) {
                    0 -> navController.popBackStack(Routes.HOME, inclusive = false)
                    2 -> navController.navigate(Routes.NOTIFICATIONS) { launchSingleTop = true }
                    3 -> navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                } })
        }

        composable(Routes.MAINTENANCE_LOG) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            MaintenanceLogRoute(
                productId = productId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TRANSFER) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            TransferRoute(
                productId = productId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CARE_SCHEDULE) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            CareScheduleRoute(
                productId = productId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}