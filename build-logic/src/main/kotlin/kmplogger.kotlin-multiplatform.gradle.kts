import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

private val Project.libs
    get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

kotlin {
    // PlatformLogger, LogContextHolder and LogContextElement are expect/actual classes on purpose.
    // Opting in to that Beta feature stops the compiler warning on each declaration.
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.findLibrary("kotlinx-coroutines-test").get())
        }

        android {
            compileSdk = libs.findVersion("android-compileSdk").get().requiredVersion.toInt()
            minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()

            withJava()
            withHostTest {}

            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_11)
            }

            packaging {
                resources {
                    excludes += "/META-INF/{AL2.0,LGPL2.1}"
                }
            }
        }
    }

    jvm {
        // Without an explicit target, Kotlin emits bytecode for whichever JDK runs the build (21 on CI),
        // which consumers on an older Java cannot load. Match the Android target instead.
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
        testRuns["test"].executionTask.configure {
            useJUnit()
        }
    }

    js {
        browser {
            // Kotlin 2.5 deprecates Karma. Its Playwright runner replaces it and keeps Karma's npm
            // dependency tree, which carries advisories with no compatible fix, out of the yarn lock.
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                chromium()
            }
        }
        nodejs {
            testTask {
                useMocha {
                    timeout = "60s"
                }
            }
        }
        useEsModules()
        binaries.executable()
        binaries.library()
    }

    wasmJs {
        browser {
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                chromium()
            }
        }
        // Wasm Node tests use KGP's own runner, which ignores (and warns about) Mocha settings.
        nodejs()
        binaries.executable()
        binaries.library()
    }

    iosArm64()
    iosSimulatorArm64()
    macosArm64()
    linuxX64()
    mingwX64()

    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget> {
        compilations["main"].compileTaskProvider.configure {
            compilerOptions {
                freeCompilerArgs.add("-Xexport-kdoc")
            }
        }
        compilations["test"].compileTaskProvider.configure {
            compilerOptions {
                freeCompilerArgs.add("-Xexport-kdoc")
            }
        }
    }
}