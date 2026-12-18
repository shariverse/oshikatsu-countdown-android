package jp.shilokuma.oshicon.data.impl.repository

import jp.shilokuma.oshicon.data.definition.model.Oshi
import jp.shilokuma.oshicon.data.definition.repository.OshiRepository
import jp.shilokuma.oshicon.data.impl.mapping.toEntity
import jp.shilokuma.oshicon.data.impl.mapping.toModel
import jp.shilokuma.oshicon.local.OshiLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

internal class OshiRepositoryImpl @Inject constructor(
    private val localDataSource: OshiLocalDataSource,
) : OshiRepository {
    override val oshis: Flow<List<Oshi>> =
        localDataSource.oshis.map { entities -> entities.map { oshi -> oshi.toModel() } }

    override suspend fun readOshis(): List<Oshi> = localDataSource.readOshis().map { oshi -> oshi.toModel() }

    override suspend fun save(oshi: Oshi) {
        localDataSource.upsertOshi(oshi.toEntity())
    }

    override suspend fun delete(id: UUID) {
        localDataSource.deleteOshi(id)
    }
}
