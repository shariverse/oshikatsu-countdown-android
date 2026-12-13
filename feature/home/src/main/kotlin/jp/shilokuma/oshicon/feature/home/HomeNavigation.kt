package jp.shilokuma.oshicon.feature.home

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import jp.shilokuma.oshicon.navigation.HomeRoute

/** ホームのタブの最初の画面を登録する。 */
fun EntryProviderScope<NavKey>.homeEntry(onNavigationEvent: (HomeNavigationEvent) -> Unit) {
    entry<HomeRoute> {
        HomeScreen(onNavigationEvent = onNavigationEvent)
    }
}
