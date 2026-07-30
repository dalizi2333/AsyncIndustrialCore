// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

pluginManagement {
    repositories {
        maven("https://neoforged.forgecdn.net/releases")
        maven("https://maven.aliyun.com/repository/gradle-plugin/")
        maven("https://maven.aliyun.com/repository/public/")
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "async-industrial-core"

include("java")
