import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

// Browser build of the shared app (Kotlin/Wasm). `./gradlew :webApp:wasmJsBrowserDistribution`
// writes a static site to webApp/build/dist/wasmJs/productionExecutable.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "medget.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
        }
    }
}
