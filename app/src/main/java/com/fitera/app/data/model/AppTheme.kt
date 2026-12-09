package com.fitera.app.data.model

/**
 * Uygulama teması. DataStore'da saklanıp profile senkronlanacağı için `ui/theme`'de değil
 * `data/model`'de yaşar (decisions.md → Tema). Sistem temasını takip etme seçeneği yoktur.
 */
enum class AppTheme(val isDark: Boolean) {
    ONYX(true),
    GRAFIT(true),
    ADACAYI(true),
    KUM(false),
    ;

    companion object {
        val Default = ONYX
    }
}
