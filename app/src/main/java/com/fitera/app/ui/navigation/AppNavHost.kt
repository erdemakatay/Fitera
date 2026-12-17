package com.fitera.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

/**
 * Uygulamanın kök NavHost'u. Navigasyon lambdaları yalnızca burada bağlanır;
 * Route'lar `NavController` görmez. Grafikler yalnızca ekranı yazılmış hedeflerle kurulur.
 */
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
    }
}

/**
 * Kayıt ↔ giriş arası geçiş. Hedef yığında varsa ona geri dönülür (form durumu korunur); yoksa üstüne açılır
 * (geri, bulunulan forma döner). Her form yığında en fazla bir kez bulunur; gidip gelmek yığını büyütmez.
 */
private fun <T : Any> NavHostController.navigateBetweenAuthForms(destination: T) {
    if (popBackStack(destination, inclusive = false)) return
    navigate(destination) { launchSingleTop = true }
}
