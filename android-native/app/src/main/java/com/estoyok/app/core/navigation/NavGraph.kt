package com.estoyok.app.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.estoyok.app.features.auth.presentation.AuthViewModel
import com.estoyok.app.features.auth.presentation.login.LoginScreen
import com.estoyok.app.features.auth.presentation.register.RegisterScreen
import com.estoyok.app.features.auth.presentation.verify.VerifyEmailScreen
import com.estoyok.app.features.tracking.presentation.FamiliaScreen
import com.estoyok.app.features.tracking.presentation.MapaScreen
import com.estoyok.app.features.tracking.presentation.VehiculoScreen
import com.estoyok.app.features.tracking.presentation.PremiumScreen
import com.estoyok.app.features.wellbeing.presentation.AjustesScreen
import com.estoyok.app.features.wellbeing.presentation.PanelScreen
import com.estoyok.app.features.wellbeing.presentation.DisclaimerMandatoryDialog
import com.estoyok.app.features.auth.presentation.onboarding.OnboardingScreen
import com.estoyok.app.features.auth.presentation.onboarding.OnboardingContactStep
import com.estoyok.app.features.tracking.presentation.WelcomeSoftPaywallDialog
import com.estoyok.app.features.wellbeing.presentation.components.ConfettiCelebrationOverlay
import kotlinx.coroutines.delay

@Composable
fun MainScreen(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel(),
    deepLinkUrl: String? = null,
    onDeepLinkHandled: () -> Unit = {}
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val isDisclaimerAccepted by authViewModel.isDisclaimerAccepted.collectAsState()
    val isOnboardingCompleted by authViewModel.isOnboardingCompleted.collectAsState()
    val isWelcomePaywallShown by authViewModel.isWelcomePaywallShown.collectAsState()
    var isOnboardingContactStepActive by remember { mutableStateOf(false) }
    val showMandatoryDisclaimer = isAuthenticated && (isDisclaimerAccepted == false)
    val showOnboarding = isAuthenticated && (isDisclaimerAccepted == true) && (isOnboardingCompleted == false)
    val showWelcomePaywall = isAuthenticated && (isDisclaimerAccepted == true) && (isOnboardingCompleted == true) && (isWelcomePaywallShown == false)
    val isDisclaimerPending = (isDisclaimerAccepted != true || isOnboardingCompleted != true)
    
    val items = listOf(
        Screen.Mapa,
        Screen.Vehiculo,
        Screen.EstoyOk,
        Screen.Premium
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Check if bottom bar should be visible (only for authenticated, main tab screens and when not in onboarding)
    val showBottomBar = isAuthenticated && !showOnboarding && currentRoute != Screen.Onboarding.route &&
            (items.any { it.route == currentRoute } || currentRoute == Screen.Ajustes.route || currentRoute == Screen.Familia.route)

    // Deep link navigation logic
    LaunchedEffect(deepLinkUrl, isAuthenticated) {
        if (isAuthenticated && !deepLinkUrl.isNullOrEmpty()) {
            val targetRoute = when {
                deepLinkUrl == "screen://Mapa" -> Screen.Mapa.route
                deepLinkUrl == "screen://Panel" -> Screen.EstoyOk.route
                deepLinkUrl == "screen://Ajustes" -> Screen.Ajustes.route
                deepLinkUrl == "screen://Vehiculo" -> Screen.Mapa.route
                deepLinkUrl == "screen://Premium" -> Screen.Premium.route
                else -> Screen.Premium.route
            }
            navController.navigate(targetRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = false
                }
                launchSingleTop = true
            }
            onDeepLinkHandled()
        }
    }

    // Redirect logic: whenever auth state changes, enforce correct routes
    LaunchedEffect(isAuthenticated) {
        if (!isAuthenticated) {
            // If logged out and not already on auth screens, route to Login
            val isAuthScreen = currentRoute == Screen.Login.route || 
                               currentRoute == Screen.Register.route || 
                               currentRoute?.startsWith("verify_email") == true
            if (!isAuthScreen) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            // If authenticated and on login/register/verify-email, route to Panel (EstoyOk)
            val isAuthScreen = currentRoute == null ||
                               currentRoute == Screen.Login.route || 
                               currentRoute == Screen.Register.route || 
                               currentRoute.startsWith("verify_email")
            if (isAuthScreen && deepLinkUrl.isNullOrEmpty()) {
                navController.navigate(Screen.EstoyOk.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Login.route, // Default starting point is Login
                modifier = Modifier
            ) {
                // Auth Screens
                composable(Screen.Login.route) {
                    LoginScreen(
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        },
                        onLoginSuccess = {
                            // Managed by LaunchedEffect observing isAuthenticated
                        }
                    )
                }
                
                composable(Screen.Register.route) {
                    RegisterScreen(
                        onNavigateToLogin = {
                            navController.popBackStack()
                        },
                        onRegisterSuccess = { email ->
                            navController.navigate(Screen.VerifyEmail.createRoute(email))
                        }
                    )
                }
                
                composable(Screen.VerifyEmail.route) {
                    VerifyEmailScreen(
                        onVerificationSuccess = {
                            // Managed by LaunchedEffect observing isAuthenticated
                        }
                    )
                }

                // Main Screens
                composable(Screen.EstoyOk.route) {
                    PanelScreen(
                        onNavigateToSettings = {
                            navController.navigate(Screen.Ajustes.route)
                        },
                        onNavigateToMap = {
                            navController.navigate(Screen.Mapa.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
                composable(Screen.Mapa.route) { 
                    MapaScreen(
                        navController = navController,
                        isDisclaimerPending = isDisclaimerPending
                    ) 
                }
                composable(Screen.Vehiculo.route) { VehiculoScreen(navController = navController) }
                composable(Screen.Familia.route) { FamiliaScreen() }
                composable(Screen.Premium.route) { PremiumScreen() }
                composable(Screen.Ajustes.route) { AjustesScreen(navController = navController) }
                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onFinish = {
                            authViewModel.completeOnboarding()
                            navController.popBackStack()
                        }
                    )
                }
            }

            val isSubScreen = currentRoute == Screen.Ajustes.route || currentRoute == Screen.Familia.route
            val showTopIconButton = isAuthenticated && isSubScreen

            if (showTopIconButton) {
                IconButton(
                    onClick = {
                        if (currentRoute == Screen.Ajustes.route) {
                            navController.navigate(Screen.EstoyOk.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        } else if (currentRoute == Screen.Familia.route) {
                            navController.navigate(Screen.Mapa.route) {
                                popUpTo(Screen.Mapa.route) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                                restoreState = false
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, top = 8.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (isSubScreen) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Settings,
                        contentDescription = if (isSubScreen) "Volver" else "Ajustes"
                    )
                }
            }

            // Mandatory Onboarding Disclaimer for freshly registered or unaccepted users
            if (showMandatoryDisclaimer) {
                DisclaimerMandatoryDialog(
                    onAccept = { authViewModel.acceptDisclaimer() }
                )
            } else if (showOnboarding) {
                if (isOnboardingContactStepActive) {
                    // Contact capture step immediately following onboarding walkthrough
                    OnboardingContactStep(
                        onContactSaved = { contactName ->
                            isOnboardingContactStepActive = false
                            authViewModel.completeOnboarding()
                        },
                        onSkip = {
                            isOnboardingContactStepActive = false
                            authViewModel.completeOnboarding()
                        },
                        onSaveContactApi = { name, phone, email, rel, onSuccess, onError ->
                            authViewModel.saveOnboardingContact(name, phone, email, rel, onSuccess, onError)
                        }
                    )
                } else {
                    // First-time Onboarding Walkthrough for freshly registered users
                    OnboardingScreen(
                        onFinish = {
                            isOnboardingContactStepActive = true
                        }
                    )
                }
            } else if (showWelcomePaywall) {
                // Soft Paywall Post-Onboarding (7 days free trial)
                WelcomeSoftPaywallDialog(
                    contactName = authViewModel.savedOnboardingContactName,
                    onDismiss = { authViewModel.completeWelcomePaywall() }
                )
            }
        }
    }
}
