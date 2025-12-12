package com.galleryvault.worker

import android.content.Context
import androidx.startup.Initializer
import androidx.work.WorkManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class WorkManagerInitializer : Initializer<WorkManagerScheduler> {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WorkManagerInitializerEntryPoint {
        fun workManagerScheduler(): WorkManagerScheduler
    }

    override fun create(context: Context): WorkManagerScheduler {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WorkManagerInitializerEntryPoint::class.java
        )
        
        val scheduler = entryPoint.workManagerScheduler()
        scheduler.scheduleTrashCleanup()
        
        return scheduler
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}
