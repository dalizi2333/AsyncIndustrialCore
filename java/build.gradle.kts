// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

plugins {
    id("net.neoforged.moddev") version "2.0.141"
    java
}

group = rootProject.properties["group"].toString()
version = rootProject.properties["version"].toString()

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

// 清除 NeoForge 插件自动添加的 maven.neoforged.net，替换为 forgecdn 镜像
repositories.clear()
repositories {
    mavenLocal()
    maven("https://maven.aliyun.com/repository/public/")
    maven("https://maven.aliyun.com/repository/central/")
    maven("https://maven.aliyun.com/repository/gradle-plugin/")
    mavenCentral()
    maven("https://libraries.minecraft.net/")
    maven("https://neoforged.forgecdn.net/releases")
    maven("https://neoforged.forgecdn.net/mojang-meta")
}

neoForge {
    version = "26.1.2.53-beta"
    validateAccessTransformers = true

    mods {
        register("asyncindustrial") {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        create("client") {
            client()
        }
        create("server") {
            server()
        }
    }
}

tasks.jar {
    archiveBaseName.set("AsyncIndustrialCore")
    from(rootProject.file("LICENSE")) {
        rename { "META-INF/LICENSE" }
    }
    manifest {
        attributes(
            "Specification-Title" to "AsyncIndustrialCore",
            "Specification-Vendor" to "GoblinTechMotive",
            "Specification-Version" to "1",
            "Implementation-Title" to project.name,
            "Implementation-Version" to project.version,
            "Implementation-Vendor" to "GoblinTechMotive",
        )
    }
}

tasks.processResources {
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to project.version)
    }
}
