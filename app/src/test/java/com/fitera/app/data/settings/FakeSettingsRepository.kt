package com.fitera.app.data.settings

import com.fitera.app.data.model.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

class FakeSettingsRepository(storedTheme: AppTheme? = AppTheme.Default) : SettingsRepository {

    val storedTheme = MutableStateFlow(storedTheme)

    var writeResult: Result<Unit> = Result.success(Unit)

    override val appTheme: Flow<AppTheme> = this.storedTheme.filterNotNull()

    override suspend fun setAppTheme(theme: AppTheme): Result<Unit> = writeResult.onSuccess { storedTheme.value = theme }
}
