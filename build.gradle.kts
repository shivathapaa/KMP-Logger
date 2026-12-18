plugins {
    alias(libs.plugins.kotlinMultiplatform).apply(false)
    alias(libs.plugins.composeMultiplatform).apply(false)
    alias(libs.plugins.compose.compiler).apply(false)
    alias(libs.plugins.android.application).apply(false)
    alias(libs.plugins.android.kotlin.multiplatform.library).apply(false)
    alias(libs.plugins.dokka).apply(false)
}

// Dokka multi-module aggregation. The root project is the aggregator: it applies Dokka and pulls
// each documented module in through the `dokka` configuration, producing one combined HTML site at
// `build/dokka/html`. Per-module settings (source links, visibility, kotlinx cross-links) live in
// the `kmplogger.dokka` convention plugin; only the site-wide identity is set here.
//
// `apply false` above keeps Dokka's classes on the root's classpath; the root then applies it
// imperatively to act as aggregator without also being documented itself.
apply(plugin = "org.jetbrains.dokka")

dependencies {
    "dokka"(project(":logger"))
    "dokka"(project(":logger-coroutines"))
}

extensions.configure<org.jetbrains.dokka.gradle.DokkaExtension> {
    moduleName.set("KMP Logger")
}

// The Kotlin/JS test tooling pins mocha 11.8.0, which asks for `serialize-javascript ^6.0.2`. The fixes
// for GHSA-5c6j-r48x-rmvq (RCE) and two lesser advisories only exist in 7.x, so force that line. Mocha
// loads the package only in parallel mode, which the Kotlin test runner never enables. This resolution
// becomes redundant once KGP moves to mocha 12, which depends on 7.x itself.
plugins.withType<org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin> {
    the<org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootExtension>()
        .resolution("serialize-javascript", "^7.1.3")
}