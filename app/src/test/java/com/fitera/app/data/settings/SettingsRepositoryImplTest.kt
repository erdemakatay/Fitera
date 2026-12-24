package com.fitera.app.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.fitera.app.data.local.preferences.PreferencesDataSource
import com.fitera.app.data.model.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

private const val FileName = "ayarlar.preferences_pb"

class SettingsRepositoryImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `kayıtlı tema yokken varsayılan tema gelir`() = runTest {
        withPreferences(newFile()) { preferences ->
            assertEquals(AppTheme.Default, SettingsRepositoryImpl(preferences).appTheme.first())
        }
    }

    @Test
    fun `seçilen tema uygulama yeniden açılınca da gelir`() = runTest {
        AppTheme.entries.forEach { theme ->
            val file = newFile()
            withPreferences(file) { SettingsRepositoryImpl(it).setAppTheme(theme) }

            withPreferences(file) { assertEquals(theme, SettingsRepositoryImpl(it).appTheme.first()) }
        }
    }

    @Test
    fun `temalar enum adından bağımsız sabit anahtarlarla saklanır`() = runTest {
        val keys = AppTheme.entries.associateWith { theme ->
            withPreferences(newFile()) { preferences ->
                SettingsRepositoryImpl(preferences).setAppTheme(theme)
                preferences.appTheme.first()
            }
        }

        assertEquals(
            mapOf(
                AppTheme.ONYX to "onyx",
                AppTheme.GRAFIT to "grafit",
                AppTheme.ADACAYI to "adacayi",
                AppTheme.KUM to "kum",
            ),
            keys,
        )
    }

    @Test
    fun `tanınmayan kayıt varsayılan temaya düşer`() = runTest {
        withPreferences(newFile()) { preferences ->
            preferences.setAppTheme("mor")

            assertEquals(AppTheme.Default, SettingsRepositoryImpl(preferences).appTheme.first())
        }
    }

    @Test
    fun `tema yazılamazsa hata döner ve eski tema kalır`() = runTest {
        val blockedFile = File(folder.newFile(), FileName)

        withPreferences(blockedFile) { preferences ->
            val repository = SettingsRepositoryImpl(preferences)

            assertTrue(repository.setAppTheme(AppTheme.KUM).isFailure)
            assertEquals(AppTheme.Default, repository.appTheme.first())
        }
    }

    private fun newFile() = File(folder.newFolder(), FileName)

    private suspend fun <T> withPreferences(file: File, block: suspend (PreferencesDataSource) -> T): T {
        val job = Job()
        val dataStore = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        return try {
            block(PreferencesDataSource(dataStore))
        } finally {
            job.cancelAndJoin()
        }
    }
}
