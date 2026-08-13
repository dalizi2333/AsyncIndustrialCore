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

// 资产单一数据源：模型/纹理/blockstates/lang/loot 统一放在兄弟仓库 AIC-Texture
// （Blockbench 工程 furnace.bbmodel 不入资源包）
sourceSets {
    main {
        resources {
            srcDir(rootProject.file("../AIC-Texture"))
            exclude("*.bbmodel")
        }
    }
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
    // Sodium/Iris 运行时测试（与 Flywheel-AIC 同源）
    maven("https://maven.caffeinemc.net/releases") {
        name = "CaffeineMC"
    }
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
        content {
            includeGroup("maven.modrinth")
        }
    }
}

// Jar-in-Jar：AIC 内置 Flywheel（参考 Create 内置 Ponder 的模式）
// 外部已加载同 modId 的 Flywheel 时，FML 跳过内嵌版本，自动改用外部导入的
// ModDev 2.0 会自动为 main sourceSet 注册 jarJar 任务与同名 configuration，无需 enable

// Classpath-only source set：仅携带 Sodium/Iris 运行时依赖（参考 Flywheel 的 compatMain）
val compatMain = sourceSets.create("compatMain")

configurations {
    named("compatMainRuntimeClasspath") {
        extendsFrom(configurations.named("runtimeClasspath").get())
    }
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
            // 交互调试：加载 Sodium/Iris 验证兼容性
            // Flywheel 不再作为独立运行时依赖，由 jarJar 内嵌自动提供
            sourceSet.set(compatMain)
        }
        create("server") {
            server()
        }
    }
}

dependencies {
    // Flywheel：编译期引用 API，运行时 jar-in-jar 内嵌完整 mod（bundle jar 含 api/common/backend）
    // 版本协商 strictly [1.0.6-aic-alpha, 2.0)：官方 26.1.2 发布后（>1.0.6-aic-alpha）自动改用外部版本
    val flywheelVersion = rootProject.properties["flywheel_version"].toString()
    compileOnly("dev.engine_room.flywheel:flywheel-neoforge-api-26.1.2:$flywheelVersion")
    "jarJar"(runtimeOnly("dev.engine_room.flywheel:flywheel-neoforge-26.1.2:$flywheelVersion") {
        version {
            strictly("[$flywheelVersion,2.0)")
            prefer(flywheelVersion)
        }
    })

    // dotNetChecker：运行时强制依赖（确保玩家有 .NET Runtime），编译期不引用其 API
    runtimeOnly("com.goblincoders:dotNetChecker:1.0.0")

    // Sodium/Iris：仅 compatMain 运行时加载（版本与 Flywheel-AIC 对齐）
    // Sodium 发布两个 jar：主 jar（FMLModType: LIBRARY）携带 boot service，-mod jar 才是 mod 本体，运行时都要
    val sodiumVersion = rootProject.properties["sodium_version"].toString()
    val irisProject = rootProject.properties["iris_modrinth_project"].toString()
    val irisVersionId = rootProject.properties["iris_modrinth_version"].toString()
    "compatMainRuntimeOnly"("net.caffeinemc:sodium-neoforge:$sodiumVersion")
    "compatMainRuntimeOnly"("net.caffeinemc:sodium-neoforge-mod:$sodiumVersion")
    "compatMainRuntimeOnly"("maven.modrinth:$irisProject:$irisVersionId")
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
