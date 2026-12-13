package jp.shilokuma.oshicon.data.impl.repository

import jp.shilokuma.oshicon.data.definition.model.OshiEvent
import jp.shilokuma.oshicon.data.definition.repository.EventRepository
import jp.shilokuma.oshicon.data.impl.mapping.toEntity
import jp.shilokuma.oshicon.data.impl.mapping.toModel
import jp.shilokuma.oshicon.local.EventLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

internal class EventRepositoryImpl @Inject constructor(
    private val localDataSource: EventLocalDataSource,
) : EventRepository {
    override val events: Flow<List<OshiEvent>> =
        localDataSource.events.map { entities -> entities.map { it.toModel() } }

    override suspend fun readEvents(): List<OshiEvent> = localDataSource.readEvents().map { it.toModel() }

    override suspend fun save(event: OshiEvent) {
        localDataSource.upsertEvent(event.toEntity())
    }

    override suspend fun delete(id: UUID) {
        localDataSource.deleteEvent(id)
    }

    override suspend fun setPinned(
        id: UUID,
        pinned: Boolean,
    ) {
        localDataSource.setPinned(id, pinned)
    }
}
