package com.fitera.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.fitera.app.ui.auth.forgotpassword.ForgotPasswordRoute
import com.fitera.app.ui.auth.intro.IntroRoute
import com.fitera.app.ui.auth.login.LoginRoute
import com.fitera.app.ui.auth.register.RegisterRoute
import com.fitera.app.ui.auth.splash.SplashRoute
import com.fitera.app.ui.components.OnboardingEnterEasing
import com.fitera.app.ui.components.OnboardingEnterMillis
import com.fitera.app.ui.onboarding.aboutyou.AboutYouRoute
import com.fitera.app.ui.onboarding.goal.GoalRoute
import com.fitera.app.ui.onboarding.limitations.LimitationsRoute
import com.fitera.app.ui.onboarding.schedule.ScheduleRoute
import com.fitera.app.ui.onboarding.theme.ThemeRoute

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = AuthGraph,
        modifier = modifier,
    ) {
        navigation<AuthGraph>(startDestination = SplashDestination) {
            composable<SplashDestination> {
                SplashRoute(
                    onNavigateToIntro = { navController.navigate(IntroDestination) },
                )
            }
            composable<IntroDestination> {
                IntroRoute(
                    onNavigateToRegister = { navController.navigate(RegisterDestination) },
                )
            }
            composable<RegisterDestination> {
                RegisterRoute(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToLogin = { navController.navigateBetweenAuthForms(LoginDestination) },
                    onNavigateToOnboarding = {
                        navController.navigate(OnboardingGraph) {
                            popUpTo(AuthGraph) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable<LoginDestination> {
                LoginRoute(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToRegister = { navController.navigateBetweenAuthForms(RegisterDestination) },
                    onNavigateToForgotPassword = {
                        navController.navigate(ForgotPasswordDestination) { launchSingleTop = true }
                    },
                )
            }
            composable<ForgotPasswordDestination> {
                ForgotPasswordRoute(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToLogin = { navController.navigateBetweenAuthForms(LoginDestination) },
                )
            }
        }
        navigation<OnboardingGraph>(
            startDestination = AboutYouDestination,
            enterTransition = { fadeIn(tween(OnboardingEnterMillis, easing = OnboardingEnterEasing)) },
            exitTransition = { ExitTransition.KeepUntilTransitionsFinished },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { fadeOut(tween(OnboardingEnterMillis, easing = OnboardingEnterEasing)) },
        ) {
            composable<AboutYouDestination> { entry ->
                AboutYouRoute(
                    onNavigateToGoal = { navController.navigateFrom(entry) { navigate(GoalDestination) } },
                )
            }
            composable<GoalDestination> { entry ->
                GoalRoute(
                    onNavigateBack = { navController.navigateFrom(entry) { popBackStack() } },
                    onNavigateToSchedule = { navController.navigateFrom(entry) { navigate(ScheduleDestination) } },
                )
            }
            composable<ScheduleDestination> { entry ->
                ScheduleRoute(
                    onNavigateBack = { navController.navigateFrom(entry) { popBackStack() } },
                    onNavigateToLimitations = { navController.navigateFrom(entry) { navigate(LimitationsDestination) } },
                )
            }
            composable<LimitationsDestination> { entry ->
                LimitationsRoute(
                    onNavigateBack = { navController.navigateFrom(entry) { popBackStack() } },
                    onNavigateToTheme = { navController.navigateFrom(entry) { navigate(ThemeDestination) } },
                )
            }
            composable<ThemeDestination> { entry ->
                ThemeRoute(
                    onNavigateBack = { navController.navigateFrom(entry) { popBackStack() } },
                    // TODO(Navigasyon): ana ekran yazılınca oraya gider, ilk kurulum yığından çıkar.
                    onNavigateToMain = {},
                )
            }
        }
    }
}

private fun NavHostController.navigateFrom(entry: NavBackStackEntry, navigate: NavHostController.() -> Unit) {
    if (currentBackStackEntry?.id == entry.id) navigate()
}

private fun <T : Any> NavHostController.navigateBetweenAuthForms(destination: T) {
    if (popBackStack(destination, inclusive = false)) return
    navigate(destination) { launchSingleTop = true }
}
