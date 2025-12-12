package com.galleryvault.data.repository

import com.galleryvault.data.local.datastore.SettingsDataStore
import com.galleryvault.domain.model.DarkMode
import com.galleryvault.domain.model.Settings
import com.galleryvault.domain.model.SortOrder
import com.galleryvault.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : SettingsRepository {

    override fun getSettings(): Flow<Settings> {
        return settingsDataStore.settings
    }

    override suspend fun updateTrashFolderUri(uri: String?) {
        settingsDataStore.updateTrashFolderUri(uri)
    }

    override suspend fun updateTrashAutoCleanup(enabled: Boolean) {
        settingsDataStore.updateTrashAutoCleanup(enabled)
    }

    override suspend fun updateTrashCleanupDays(days: Int) {
        settingsDataStore.updateTrashCleanupDays(days)
    }

    override suspend fun updateGridColumnCount(count: Int) {
        settingsDataStore.updateGridColumnCount(count)
    }

    override suspend fun updateShowMediaInfo(show: Boolean) {
        settingsDataStore.updateShowMediaInfo(show)
    }

    override suspend fun updateDarkMode(mode: DarkMode) {
        settingsDataStore.updateDarkMode(mode)
    }

    override suspend fun updateSortOrder(order: SortOrder) {
        settingsDataStore.updateSortOrder(order)
    }

    override suspend fun updateBiometricEnabled(enabled: Boolean) {
        settingsDataStore.updateBiometricEnabled(enabled)
    }
}
