package jp.shilokuma.oshicon.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jp.shilokuma.oshicon.BuildConfig
import jp.shilokuma.oshicon.feature.settings.AppVersionName

/** 設定に出すアプリのバージョン。feature は BuildConfig を持たないので app から渡す。 */
@Module
@InstallIn(SingletonComponent::class)
object AppVersionModule {
    @Provides
    @AppVersionName
    fun providesAppVersionName(): String = BuildConfig.VERSION_NAME
}
