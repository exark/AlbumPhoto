package com.galleryvault.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.galleryvault.domain.model.DarkMode
import com.galleryvault.domain.model.Settings
import com.galleryvault.domain.model.SortOrder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val TRASH_FOLDER_URI = stringPreferencesKey("trash_folder_uri")
        val TRASH_AUTO_CLEANUP = booleanPreferencesKey("trash_auto_cleanup")
        val TRASH_CLEANUP_DAYS = intPreferencesKey("trash_cleanup_days")
        val GRID_COLUMN_COUNT = intPreferencesKey("grid_column_count")
        val SHOW_MEDIA_INFO = booleanPreferencesKey("show_media_info")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    }

    val settings: Flow<Settings> = context.dataStore.data.map { preferences ->
        Settings(
            trashFolderUri = preferences[PreferencesKeys.TRASH_FOLDER_URI],
            trashAutoCleanupEnabled = preferences[PreferencesKeys.TRASH_AUTO_CLEANUP] ?: true,
            trashCleanupDays = preferences[PreferencesKeys.TRASH_CLEANUP_DAYS] ?: 30,
            gridColumnCount = preferences[PreferencesKeys.GRID_COLUMN_COUNT] ?: 3,
            showMediaInfo = preferences[PreferencesKeys.SHOW_MEDIA_INFO] ?: true,
            darkMode = preferences[PreferencesKeys.DARK_MODE]?.let { 
                DarkMode.valueOf(it) 
            } ?: DarkMode.SYSTEM,
            sortOrder = preferences[PreferencesKeys.SORT_ORDER]?.let { 
                SortOrder.valueOf(it) 
            } ?: SortOrder.DATE_DESC,
            biometricEnabled = preferences[PreferencesKeys.BIOMETRIC_ENABLED] ?: true
        )
    }

    suspend fun updateTrashFolderUri(uri: String?) {
        context.dataStore.edit { preferences ->
            if (uri != null) {
                preferences[PreferencesKeys.TRASH_FOLDER_URI] = uri
            } else {
                preferences.remove(PreferencesKeys.TRASH_FOLDER_URI)
            }
        }
    }

    suspend fun updateTrashAutoCleanup(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TRASH_AUTO_CLEANUP] = enabled
        }
    }

    suspend fun updateTrashCleanupDays(days: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TRASH_CLEANUP_DAYS] = days
        }
    }

    suspend fun updateGridColumnCount(count: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GRID_COLUMN_COUNT] = count
        }
    }

    suspend fun updateShowMediaInfo(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_MEDIA_INFO] = show
        }
    }

    suspend fun updateDarkMode(mode: DarkMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE] = mode.name
        }
    }

    suspend fun updateSortOrder(order: SortOrder) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SORT_ORDER] = order.name
        }
    }

    suspend fun updateBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.BIOMETRIC_ENABLED] = enabled
        }
    }

    fun getTrashFolderUri(): Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.TRASH_FOLDER_URI]
    }
}
