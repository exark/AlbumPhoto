package com.galleryvault.domain.repository

import com.galleryvault.domain.model.DarkMode
import com.galleryvault.domain.model.Settings
import com.galleryvault.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getSettings(): Flow<Settings>
    
    suspend fun updateTrashFolderUri(uri: String?)
    
    suspend fun updateTrashAutoCleanup(enabled: Boolean)
    
    suspend fun updateTrashCleanupDays(days: Int)
    
    suspend fun updateGridColumnCount(count: Int)
    
    suspend fun updateShowMediaInfo(show: Boolean)
    
    suspend fun updateDarkMode(mode: DarkMode)
    
    suspend fun updateSortOrder(order: SortOrder)
    
    suspend fun updateBiometricEnabled(enabled: Boolean)
}
