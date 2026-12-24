package com.fitera.app.data.settings

import com.fitera.app.data.local.preferences.PreferencesDataSource
import com.fitera.app.data.mapper.toAppTheme
import com.fitera.app.data.mapper.toStorageKey
import com.fitera.app.data.model.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val preferences: PreferencesDataSource,
) : SettingsRepository {

    override val appTheme: Flow<AppTheme> = preferences.appTheme.map { it.toAppTheme() }

    override suspend fun setAppTheme(theme: AppTheme): Result<Unit> = try {
        preferences.setAppTheme(theme.toStorageKey())
        Result.success(Unit)
    } catch (error: IOException) {
        Result.failure(error)
    }
}
