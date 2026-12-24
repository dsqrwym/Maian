import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    android {
        namespace = "org.dsqrwym.standard"
        compileSdk {
            version = release(
                libs.versions.android.compileSdk.get().toInt()
            ) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
        androidResources {
            enable = true
        }
        packaging {
            resources {
                excludes += "/META-INF/{AL2.0,LGPL2.1}"
            }
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm("desktop")

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName = "standardComposeApp"
        browser {
            commonWebpackConfig {
                outputFileName = "standardComposeApp.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        val androidMain = getByName("androidMain")
        androidMain.dependencies {
            // implementation(project(":shared"))
        }

        val commonMain = getByName("commonMain")
        commonMain.dependencies {
            implementation(project(":shared"))
        }

        val desktopMain = getByName("desktopMain")
        desktopMain.dependencies {
            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material)
            //implementation(project(":shared"))
        }

        webMain.dependencies {
            //implementation(project(":shared"))
        }
    }
}

compose.resources {
    publicResClass = true
    nameOfResClass = "StandardRes"
    generateResClass = always
}

compose.desktop {
    application {
        mainClass = "org.dsqrwym.standard.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "MaiAn.Standard"
            packageVersion = "1.0.0"
            vendor = "DSQRWYM"
            copyright = "© 2025 DSQRWYM. All rights reserved."

            windows {
                iconFile.set(project.file("src/desktopMain/resources/icons/windows/StoreLogo.ico"))
            }
            linux {
                iconFile.set(project.file("src/desktopMain/resources/icons/linux/StoreLogo.png"))
            }
            macOS {
                iconFile.set(project.file("src/desktopMain/resources/icons/macos/StoreLogo.png"))
            }
        }

        jvmArgs("--add-opens", "java.desktop/sun.awt=ALL-UNNAMED")
        jvmArgs("--add-opens", "java.desktop/java.awt.peer=ALL-UNNAMED") // recommended but not necessary

        if (System.getProperty("os.name").contains("Mac")) {
            jvmArgs("--add-opens", "java.desktop/sun.lwawt=ALL-UNNAMED")
            jvmArgs("--add-opens", "java.desktop/sun.lwawt.macosx=ALL-UNNAMED")
        }

        buildTypes.release.proguard {
            obfuscate.set(true)
            optimize.set(false)
            configurationFiles.from(
                rootProject.file("desktop-proguard-rules.pro"),
                project.file("standard-android/proguard-rules.pro")
            )
        }
    }
}

// Exclude kotlinx-coroutines-test from desktop runtime to prevent
// ExceptionCollectorAsService ServiceLoader error in release builds.
configurations.configureEach {
    if (name.contains("desktopRuntime") || name.contains("desktopCompile")) {
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-test")
    }
}

afterEvaluate {
    tasks.withType<JavaExec> {
        jvmArgs("--add-opens", "java.desktop/sun.awt=ALL-UNNAMED")
        jvmArgs("--add-opens", "java.desktop/java.awt.peer=ALL-UNNAMED")

        if (System.getProperty("os.name").contains("Mac")) {
            jvmArgs("--add-opens", "java.desktop/sun.awt=ALL-UNNAMED")
            jvmArgs("--add-opens", "java.desktop/sun.lwawt=ALL-UNNAMED")
            jvmArgs("--add-opens", "java.desktop/sun.lwawt.macosx=ALL-UNNAMED")
        }
    }
}
