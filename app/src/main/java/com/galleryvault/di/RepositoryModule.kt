package com.galleryvault.di

import com.galleryvault.data.repository.FavoriteRepositoryImpl
import com.galleryvault.data.repository.MediaRepositoryImpl
import com.galleryvault.data.repository.SecurityRepositoryImpl
import com.galleryvault.data.repository.SettingsRepositoryImpl
import com.galleryvault.data.repository.TrashRepositoryImpl
import com.galleryvault.domain.repository.FavoriteRepository
import com.galleryvault.domain.repository.MediaRepository
import com.galleryvault.domain.repository.SecurityRepository
import com.galleryvault.domain.repository.SettingsRepository
import com.galleryvault.domain.repository.TrashRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMediaRepository(
        mediaRepositoryImpl: MediaRepositoryImpl
    ): MediaRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(
        favoriteRepositoryImpl: FavoriteRepositoryImpl
    ): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindTrashRepository(
        trashRepositoryImpl: TrashRepositoryImpl
    ): TrashRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindSecurityRepository(
        securityRepositoryImpl: SecurityRepositoryImpl
    ): SecurityRepository
}
