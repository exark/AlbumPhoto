package com.galleryvault.di

import android.content.Context
import androidx.room.Room
import com.galleryvault.core.dispatchers.DefaultDispatcherProvider
import com.galleryvault.core.dispatchers.DispatcherProvider
import com.galleryvault.data.local.dao.FavoriteDao
import com.galleryvault.data.local.dao.TrashDao
import com.galleryvault.data.local.database.GalleryDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider {
        return DefaultDispatcherProvider()
    }

    @Provides
    @Singleton
    fun provideGalleryDatabase(
        @ApplicationContext context: Context
    ): GalleryDatabase {
        return Room.databaseBuilder(
            context,
            GalleryDatabase::class.java,
            GalleryDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideFavoriteDao(database: GalleryDatabase): FavoriteDao {
        return database.favoriteDao()
    }

    @Provides
    @Singleton
    fun provideTrashDao(database: GalleryDatabase): TrashDao {
        return database.trashDao()
    }
}
