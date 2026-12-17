package com.fitera.app.ui.navigation

import kotlinx.serialization.Serializable

// Tip güvenli rotalar (decisions.md → Navigasyon). Ekran composable'ı `<Screen>Route` adını
// taşıdığı için rota nesneleri `<Screen>Destination` / `<Feature>Graph` adını alır.

/** Açılış, tanıtım ve kayıt ekranlarının grafiği. */
@Serializable
data object AuthGraph

@Serializable
data object SplashDestination

@Serializable
data object IntroDestination

@Serializable
data object RegisterDestination

@Serializable
data object LoginDestination

@Serializable
data object ForgotPasswordDestination
