import com.android.build.api.dsl.ApplicationExtension
import jp.shilokuma.oshicon.buildlogic.OshikatsuBuildConfig
import jp.shilokuma.oshicon.buildlogic.configureAndroid
import jp.shilokuma.oshicon.buildlogic.libs
import jp.shilokuma.oshicon.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** アプリ本体（app）の設定。common を内部で適用し、Compose を有効にする。 */
class ApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("android-application"))
            pluginManager.apply(libs.pluginId("kotlin-compose"))
            pluginManager.apply(libs.pluginId("oshikatsu-common"))

            extensions.configure<ApplicationExtension> {
                configureAndroid(this)
                defaultConfig {
                    applicationId = "jp.shilokuma.oshicon"
                    targetSdk = OshikatsuBuildConfig.TARGET_SDK
                    versionCode = 1
                    versionName = "1.0"
                }
                buildFeatures.compose = true
            }
        }
    }
}
