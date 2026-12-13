import com.android.build.api.dsl.LibraryExtension
import jp.shilokuma.oshicon.buildlogic.configureAndroid
import jp.shilokuma.oshicon.buildlogic.libs
import jp.shilokuma.oshicon.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Android ライブラリのモジュールの設定。common を内部で適用する。各モジュールは namespace だけを書く。 */
class LibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("android-library"))
            pluginManager.apply(libs.pluginId("oshikatsu-common"))

            extensions.configure<LibraryExtension> {
                configureAndroid(this)
            }
        }
    }
}
