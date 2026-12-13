package jp.shilokuma.oshicon.feature.eventeditor

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import jp.shilokuma.oshicon.navigation.EventEditorRoute

/** 予定の追加・編集を登録する。 */
fun EntryProviderScope<NavKey>.eventEditorEntry(onNavigationEvent: (EventEditorNavigationEvent) -> Unit) {
    entry<EventEditorRoute> { route ->
        EventEditorScreen(
            eventId = route.eventId,
            onboarding = route.onboarding,
            onNavigationEvent = onNavigationEvent,
        )
    }
}
