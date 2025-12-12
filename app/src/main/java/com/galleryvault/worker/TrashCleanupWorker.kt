package com.galleryvault.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.galleryvault.domain.repository.SettingsRepository
import com.galleryvault.domain.repository.TrashRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class TrashCleanupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val trashRepository: TrashRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val settings = settingsRepository.getSettings().first()
            
            if (!settings.trashAutoCleanupEnabled) {
                return Result.success()
            }

            if (!trashRepository.hasTrashFolder()) {
                return Result.success()
            }

            val deletedCount = trashRepository.cleanupExpiredItems(settings.trashCleanupDays)
            
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "trash_cleanup_worker"
    }
}
