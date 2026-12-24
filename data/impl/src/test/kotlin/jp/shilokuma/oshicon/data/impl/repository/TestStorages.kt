package jp.shilokuma.oshicon.data.impl.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import jp.shilokuma.oshicon.local.EventLocalDataSource
import jp.shilokuma.oshicon.local.OshiLocalDataSource
import jp.shilokuma.oshicon.local.database.OshikatsuDatabase

/** メモリの上の Room と、それを読み書きする推し・予定の DataSource。Robolectric の上で作る。 */
internal class TestStorages {
    val database: OshikatsuDatabase = Room
        .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), OshikatsuDatabase::class.java)
        .build()
    val oshiDataSource = OshiLocalDataSource(database.oshiDao())
    val eventDataSource = EventLocalDataSource(database.eventDao())
}
