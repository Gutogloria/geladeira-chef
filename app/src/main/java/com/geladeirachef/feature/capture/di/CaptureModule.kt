package com.geladeirachef.feature.capture.di

import com.geladeirachef.feature.capture.data.CachePhotoStorage
import com.geladeirachef.feature.capture.domain.PhotoStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CaptureModule {
    @Binds
    abstract fun bindPhotoStorage(impl: CachePhotoStorage): PhotoStorage
}
