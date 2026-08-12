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
    // Flywheel（Create 团队 Maven，无国内镜像，需代理）
    maven("https://maven.createmod.net")
}

// dotNetChecker 已发布到本地 Maven（com.goblincoders:dotNetChecker:1.0.0）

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

dependencies {
    // Flywheel-AIC：编译期引用 API jar，运行时加载完整 mod（bundle jar 含 api/common/backend）
    // 产物来自 ../Flywheel-git 26.1.2/dev-aic 分支 publishToMavenLocal，官方 26.1.2 发布后可切回远程坐标
    val flywheelVersion = rootProject.properties["flywheel_version"].toString()
    compileOnly("dev.engine_room.flywheel:flywheel-neoforge-api-26.1.2:$flywheelVersion")
    runtimeOnly("dev.engine_room.flywheel:flywheel-neoforge-26.1.2:$flywheelVersion")

    // dotNetChecker：运行时强制依赖（确保玩家有 .NET Runtime），编译期不引用其 API
    runtimeOnly("com.goblincoders:dotNetChecker:1.0.0")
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
