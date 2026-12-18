package jp.shilokuma.oshicon.data.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jp.shilokuma.oshicon.data.definition.repository.EventRepository
import jp.shilokuma.oshicon.data.definition.repository.OshiRepository
import jp.shilokuma.oshicon.data.definition.repository.PhotoRepository
import jp.shilokuma.oshicon.data.definition.repository.UserSettingsRepository
import jp.shilokuma.oshicon.data.impl.repository.EventRepositoryImpl
import jp.shilokuma.oshicon.data.impl.repository.OshiRepositoryImpl
import jp.shilokuma.oshicon.data.impl.repository.PhotoRepositoryImpl
import jp.shilokuma.oshicon.data.impl.repository.UserSettingsRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    internal abstract fun bindsOshiRepository(oshiRepository: OshiRepositoryImpl): OshiRepository

    @Binds
    internal abstract fun bindsEventRepository(eventRepository: EventRepositoryImpl): EventRepository

    @Binds
    internal abstract fun bindsPhotoRepository(photoRepository: PhotoRepositoryImpl): PhotoRepository

    @Binds
    internal abstract fun bindsUserSettingsRepository(userSettingsRepository: UserSettingsRepositoryImpl): UserSettingsRepository
}
