package jp.shilokuma.oshicon.data.impl.repository

import jp.shilokuma.oshicon.data.definition.repository.PhotoRepository
import jp.shilokuma.oshicon.local.PhotoLocalDataSource
import javax.inject.Inject

internal class PhotoRepositoryImpl
@Inject
constructor(
    private val photoLocalDataSource: PhotoLocalDataSource,
) : PhotoRepository {
    override suspend fun import(sourceUri: String): String? = photoLocalDataSource.import(sourceUri)

    override suspend fun delete(path: String) {
        photoLocalDataSource.delete(path)
    }
}
