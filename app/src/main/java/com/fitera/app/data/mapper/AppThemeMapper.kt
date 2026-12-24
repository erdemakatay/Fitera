package com.fitera.app.data.mapper

import com.fitera.app.data.model.AppTheme

fun AppTheme.toStorageKey(): String = when (this) {
    AppTheme.ONYX -> "onyx"
    AppTheme.GRAFIT -> "grafit"
    AppTheme.ADACAYI -> "adacayi"
    AppTheme.KUM -> "kum"
}

fun String?.toAppTheme(): AppTheme = AppTheme.entries.find { it.toStorageKey() == this } ?: AppTheme.Default
