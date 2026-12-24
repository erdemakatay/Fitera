package com.fitera.app.data.settings

import com.fitera.app.data.model.AppTheme
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    val appTheme: Flow<AppTheme>

    suspend fun setAppTheme(theme: AppTheme): Result<Unit>
}
