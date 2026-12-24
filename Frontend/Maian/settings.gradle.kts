rootProject.name = "MaiAn" // 根目录名称
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS") // 类型安全项目访问器

pluginManagement {// 插件管理
    repositories {// 仓库
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
         maven { url = uri("https://maven.pkg.jetbrains.space/public/p/compose/dev") }
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {// 依赖解析管理
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven { url = uri("https://maven.pkg.jetbrains.space/public/p/compose/dev") }
        maven { url = uri("https://jogamp.org/deployment/maven/") }
    }
}


plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":shared", ":business", ":standard", ":enterprise", ":admin") // 包含的模块

// Android 应用壳模块嵌套在各自的 KMP 模块目录下，但保持原有 Gradle 项目路径不变
include(":standard-android")
project(":standard-android").projectDir = file("standard/standard-android")
include(":enterprise-android")
project(":enterprise-android").projectDir = file("enterprise/enterprise-android")
include(":admin-android")
project(":admin-android").projectDir = file("admin/admin-android")
