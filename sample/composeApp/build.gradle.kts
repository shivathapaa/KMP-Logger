import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.composeMultiplatform)
}

kotlin {
    jvm()

    // The sample has no tests. Its browser test tasks would still default to Karma, whose npm
    // dependency tree would then land in the yarn lock, so switch them off.
    js {
        browser {
            testTask { enabled = false }
        }
        binaries.executable()
    }

    wasmJs {
        browser {
            testTask { enabled = false }
        }
        binaries.executable()
    }
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            // Kotlin/Native cannot infer a bundle ID for this framework and warns unless one is set.
            binaryOption("bundleId", "sample.app.ComposeApp")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.runtime)
            implementation(libs.ui)
            implementation(libs.foundation)
            implementation(libs.material3)
            implementation(project(":logger"))
            implementation(project(":logger-coroutines"))
//            implementation(libs.logger)
        }

        android {
            namespace = "sample.app.compose"
            compileSdk {
                version = release(libs.versions.android.compileSdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
                }
            }
            minSdk = libs.versions.android.minSdk.get().toInt()

            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_11)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "sample.app.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "sample.app"
            packageVersion = "1.0.0"
        }
    }
}