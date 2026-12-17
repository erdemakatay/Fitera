package com.fitera.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.fitera.app.ui.auth.intro.IntroRoute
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
                    // TODO(Navigasyon): Giriş ekranı tasarımda yok (decisions.md F/3); yazılınca bağlanır.
                    onNavigateToLogin = {},
                )
            }
        }
    }
}
