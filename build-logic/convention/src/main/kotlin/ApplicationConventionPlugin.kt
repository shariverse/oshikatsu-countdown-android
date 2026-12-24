import com.android.build.api.dsl.ApplicationExtension
import jp.shilokuma.oshicon.buildlogic.OshikatsuBuildConfig
import jp.shilokuma.oshicon.buildlogic.configureAndroid
import jp.shilokuma.oshicon.buildlogic.libs
import jp.shilokuma.oshicon.buildlogic.pluginId
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * アプリ本体（app）の設定。common を内部で適用し、Compose を有効にする。
 *
 * Play に自動で上げるビルド（`.github/workflows/upload.yml`）は、versionCode と release の署名の鍵を環境変数で渡す。
 * versionCode は Play にある AAB の一番大きい番号 + 1 をワークフローが決めるので、手で上げた分があっても続きから上がる。
 * 渡さない手元のビルドは versionCode が [LOCAL_VERSION_CODE] で、release は Android Studio で署名する。
 */
class ApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("android-application"))
            pluginManager.apply(libs.pluginId("kotlin-compose"))
            pluginManager.apply(libs.pluginId("oshikatsu-common"))

            val releaseVersionCode = providers.environmentVariable(VERSION_CODE_ENV).orNull
            val releaseSigning = releaseSigningOf(this)

            extensions.configure<ApplicationExtension> {
                configureAndroid(this)
                defaultConfig {
                    applicationId = "jp.shilokuma.oshicon"
                    targetSdk = OshikatsuBuildConfig.TARGET_SDK
                    versionCode = releaseVersionCode?.let(::parseVersionCode) ?: LOCAL_VERSION_CODE
                    versionName = "1.0"
                }
                buildFeatures.compose = true

                if (releaseSigning != null) {
                    val releaseSigningConfig = signingConfigs.create("release") {
                        storeFile = file(releaseSigning.keystorePath)
                        storePassword = releaseSigning.keystorePassword
                        keyAlias = releaseSigning.keyAlias
                        keyPassword = releaseSigning.keyPassword
                    }
                    buildTypes.getByName("release").signingConfig = releaseSigningConfig
                }
            }
        }
    }

    private class ReleaseSigning(
        val keystorePath: String,
        val keystorePassword: String,
        val keyAlias: String,
        val keyPassword: String,
    )

    /** 鍵のファイルが渡されたときだけ署名する。渡したのに残りが欠けていたら、署名しない AAB を作らずに止める。 */
    private fun releaseSigningOf(project: Project): ReleaseSigning? {
        val keystorePath = project.providers.environmentVariable(KEYSTORE_PATH_ENV).orNull
        if (keystorePath.isNullOrEmpty()) return null

        return ReleaseSigning(
            keystorePath = keystorePath,
            keystorePassword = requiredEnvironmentVariable(project, KEYSTORE_PASSWORD_ENV),
            keyAlias = requiredEnvironmentVariable(project, KEY_ALIAS_ENV),
            keyPassword = requiredEnvironmentVariable(project, KEY_PASSWORD_ENV),
        )
    }

    private fun requiredEnvironmentVariable(
        project: Project,
        name: String,
    ): String {
        val value = project.providers.environmentVariable(name).orNull
        if (value.isNullOrEmpty()) {
            throw GradleException("$KEYSTORE_PATH_ENV を渡したときは $name も渡してください")
        }
        return value
    }

    private fun parseVersionCode(value: String): Int {
        val versionCode = value.toIntOrNull()
        if (versionCode == null || versionCode < 1) {
            throw GradleException("$VERSION_CODE_ENV は 1 以上の整数にしてください: $value")
        }
        return versionCode
    }

    private companion object {
        /** 手元のビルドの versionCode。Play Console から手で上げるときは、Play にある一番大きい番号より大きくする */
        const val LOCAL_VERSION_CODE = 2
        const val VERSION_CODE_ENV = "OSHIKATSU_VERSION_CODE"
        const val KEYSTORE_PATH_ENV = "OSHIKATSU_UPLOAD_KEYSTORE_PATH"
        const val KEYSTORE_PASSWORD_ENV = "OSHIKATSU_UPLOAD_KEYSTORE_PASSWORD"
        const val KEY_ALIAS_ENV = "OSHIKATSU_UPLOAD_KEY_ALIAS"
        const val KEY_PASSWORD_ENV = "OSHIKATSU_UPLOAD_KEY_PASSWORD"
    }
}
