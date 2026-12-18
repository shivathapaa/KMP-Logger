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

// The Kotlin/JS test tooling pins mocha 11.8.0. For four of its dependencies, the fixes for their
// current advisories only exist in a newer major than mocha's range allows, so force that major:
// serialize-javascript (GHSA-5c6j-r48x-rmvq and two more), glob (GHSA-c6wh-w8c3-cv3g,
// GHSA-3g3m-2fjr-6pw4), minimatch (GHSA-c859-jr93-m5j4, GHSA-g3hv-75wg-m249) and diff
// (GHSA-73rr-hh4g-fpgx). Mocha 11.8.0 only calls APIs these majors keep: `glob.sync` and
// `glob.hasMagic`, `minimatch()`, `diff.createPatch`. It loads serialize-javascript only in parallel
// mode, which the Kotlin test runner never enables. Revisit these when KGP moves past mocha 11.8.0.
plugins.withType<org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin> {
    the<org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootExtension>().apply {
        resolution("serialize-javascript", "^7.1.3")
        resolution("**/mocha/glob", "^15.0.8")
        resolution("**/mocha/minimatch", "^11.0.8")
        resolution("**/mocha/diff", "^8.0.3")
    }
}