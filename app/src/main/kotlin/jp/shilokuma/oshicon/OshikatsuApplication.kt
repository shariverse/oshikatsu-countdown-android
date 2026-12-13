package jp.shilokuma.oshicon

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import jp.shilokuma.oshicon.feature.reminder.ReminderSync
import jp.shilokuma.oshicon.feature.widget.WidgetDataSync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Inject

@HiltAndroidApp
class OshikatsuApplication : Application() {
    @Inject
    lateinit var widgetDataSync: WidgetDataSync

    @Inject
    lateinit var reminderSync: ReminderSync

    /** プロセスが動いている間ずっと続ける処理（ウィジェットの描き直し・通知の予約し直し）。 */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        widgetDataSync.start(applicationScope)
        reminderSync.start(applicationScope)
    }
}
