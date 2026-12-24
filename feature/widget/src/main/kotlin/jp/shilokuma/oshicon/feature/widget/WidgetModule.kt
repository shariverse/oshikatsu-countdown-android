package jp.shilokuma.oshicon.feature.widget

import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jp.shilokuma.oshicon.data.definition.repository.EventRepository
import jp.shilokuma.oshicon.data.definition.repository.OshiRepository
import jp.shilokuma.oshicon.domain.countdown.BuildEventScheduleUseCase
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
abstract class WidgetModule {
    @Binds
    internal abstract fun bindsWidgetEventSelectionStore(store: GlanceWidgetEventSelectionStore): WidgetEventSelectionStore
}

/** Glance のウィジェットは Hilt が作らないので、使うものはここから受け取る。 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun eventRepository(): EventRepository

    fun oshiRepository(): OshiRepository

    fun buildEventSchedule(): BuildEventScheduleUseCase

    fun clock(): Clock
}
