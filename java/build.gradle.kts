// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

plugins {
    id("net.neoforged.moddev") version "2.0.141"
    java
}

import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.jvm.tasks.Jar
import java.util.zip.ZipFile

group = rootProject.properties["group"].toString()
version = rootProject.properties["version"].toString()

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
}

// 资源内嵌于 java/src/main/resources（assets/data），仓库自包含、远程可复现
// （2026-08-14 前曾外挂兄弟仓库 AIC-Texture 作单一数据源，已废弃）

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
    // Registrate（Gegy Maven）
    maven("https://maven.gegy.dev/releases") {
        name = "Gegy"
        content {
            includeGroup("com.tterrag.registrate")
        }
    }
}

// Jar-in-Jar：AIC 内置 Flywheel（参考 Create 内置 Ponder 的模式）
// 外部已加载同 modId 的 Flywheel 时，FML 跳过内嵌版本，自动改用外部导入的
// ModDev 2.0 会自动为 main sourceSet 注册 jarJar 任务与同名 configuration，无需 enable

// ===== Baseline 抽象层 source set =====
// baseline：原生核心，纯 Java，不依赖 Minecraft/NeoForge
// api：反射式外部表面，禁止 import baseline 内部类（:java:apiCheck 强制）
// testMod：示例/测试机器（强化熔炉），依赖 baseline + main（26.1.2 Adapter）
val baseline = sourceSets.create("baseline")
val api = sourceSets.create("api")
val testMod = sourceSets.create("testMod")
// smoke：无头冒烟测试 source set（仅 runServerSmoke 加载，自动 halt，不进任何 jar）
val smoke = sourceSets.create("smoke")

// Classpath-only source set：仅携带 Sodium/Iris 运行时依赖（参考 Flywheel 的 compatMain）
// 其运行时 classpath 延伸到 testMod，确保 runClient 能加载示例机器
val compatMain = sourceSets.create("compatMain")

configurations {
    // testMod 在 main（26.1.2 Adapter）基础上编译/运行
    named("testModCompileClasspath") {
        extendsFrom(configurations.named("compileClasspath").get())
    }
    named("testModRuntimeClasspath") {
        extendsFrom(configurations.named("runtimeClasspath").get())
    }
    // smoke 在 main 基础上编译/运行（无 GPU，服务端专用）
    named("smokeCompileClasspath") {
        extendsFrom(configurations.named("compileClasspath").get())
    }
    named("smokeRuntimeClasspath") {
        extendsFrom(configurations.named("runtimeClasspath").get())
    }
    // 单元测试能引用 testMod 示例机器，并保留 MC/NeoForge 依赖
    named("testCompileClasspath") {
        extendsFrom(configurations.named("testModCompileClasspath").get())
    }
    named("testRuntimeClasspath") {
        extendsFrom(configurations.named("testModRuntimeClasspath").get())
    }
    named("compatMainRuntimeClasspath") {
        extendsFrom(configurations.named("testModRuntimeClasspath").get())
    }
}

// Classpath-only source set：仅携带 Mekanism 运行时依赖（与 Iris 互斥，分开测试）
val mekCompat = sourceSets.create("mekCompat")

configurations {
    named("mekCompatRuntimeClasspath") {
        extendsFrom(configurations.named("testModRuntimeClasspath").get())
    }
}

// dotNetChecker 已发布到本地 Maven（com.goblincoders:dotNetChecker:1.0.0）

neoForge {
    version = "26.1.2.76"
    validateAccessTransformers = true

    mods {
        register("asyncindustrial") {
            sourceSet(sourceSets.main.get())
            // 示例/测试机器（强化熔炉）与 Adapter 一起打包为开发期 mod；
            // 正式 jar = main Adapter + baseline 核心（baseline 随 jar 打包），
            // testMod 示例机器不进正式 jar；需要带熔炉的演示包用 demoJar
            sourceSet(testMod)
            // 无头冒烟类也进入开发期 mod 的 classloader 可见范围，
            // 但只有 runServerSmoke 设置 aic.smoke.enabled=true 才生效；
            // smoke 不进任何 jar
            sourceSet(smoke)
        }
    }

    runs {
        create("client") {
            client()
            // 渲染测试配置：加载 Sodium/Iris，验证渲染兼容性（不加载 Mekanism）
            // Flywheel 不再作为独立运行时依赖，由 jarJar 内嵌自动提供
            sourceSet.set(compatMain)
        }
        create("clientMek") {
            client()
            // Mekanism 交互测试配置：加载 Mekanism，验证化学品/交互（不加载 Iris）
            sourceSet.set(mekCompat)
        }
        create("server") {
            server()
        }
        create("serverSmoke") {
            server()
            // 无头冒烟：aic.smoke.enabled=true 触发 AicSmoke 安装监听，
            // 启动完成后自动校验注册项并 halt 进程，不依赖 timeout；
            // 普通 runServer/runClient 不设置该属性，行为不变
            systemProperty("aic.smoke.enabled", "true")
            sourceSet.set(smoke)
            gameDirectory.set(layout.projectDirectory.dir("run/smoke"))
        }
    }
}

dependencies {
    // ===== Baseline / API / testMod 接线 =====
    // main（26.1.2 Adapter）编译/运行期可见 Baseline 纯 Java 核心
    implementation(baseline.output)
    // testMod（示例机器）依赖 Baseline + main Adapter
    "testModImplementation"(baseline.output)
    "testModImplementation"(sourceSets.main.get().output)
    // smoke（无头冒烟）依赖 Baseline + main Adapter
    "smokeImplementation"(baseline.output)
    "smokeImplementation"(sourceSets.main.get().output)
    // 单元测试引用 Baseline、API 与 testMod 示例机器（无 MC 逻辑测试）
    testImplementation(baseline.output)
    testImplementation(api.output)
    testImplementation(testMod.output)
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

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

    // ===== 26.1.2 依赖策略 =====

    // Configuration：编译期 API + 运行时 jar-in-jar 内置（与 Registrate 同策略，
    // 玩家环境不要求额外下载；主 jar 内嵌后 mods.toml 无需手工声明依赖）
    compileOnly("maven.modrinth:configuration:4.1.2+26.1.2")
    "jarJar"(runtimeOnly("maven.modrinth:configuration:4.1.2+26.1.2") {
        version {
            strictly("[4.1.2+26.1.2, 5.0)")
            prefer("4.1.2+26.1.2")
        }
    })

    // Registrate：内置（jarJar），编译期 API + 运行时 jar-in-jar
    compileOnly("com.tterrag.registrate:Registrate:MC26.1-1.5.7")
    "jarJar"(runtimeOnly("com.tterrag.registrate:Registrate:MC26.1-1.5.7") {
        version {
            strictly("[MC26.1-1.5.7, MC26.2)")
            prefer("MC26.1-1.5.7")
        }
    })

    // Mekanism / JEI / REI / Jade：未来主动联动，当前仅参与编译，不打包
    compileOnly("mekanism:Mekanism:26.1.2-10.8.0.0")
    compileOnly("maven.modrinth:jei:29.22.0.73")
    compileOnly("maven.modrinth:rei:26.1.819+neoforge")
    compileOnly("maven.modrinth:jade:26.1.10+neoforge")

    // 可选：Mekanism 交互测试配置（clientMek）运行时加载，不打包
    // JEI/REI 一并加载：便于在 Mekanism 机器/配方里导航操作
    "mekCompatRuntimeOnly"("mekanism:Mekanism:26.1.2-10.8.0.0")
    "mekCompatRuntimeOnly"("maven.modrinth:jei:29.22.0.73")
    "mekCompatRuntimeOnly"("maven.modrinth:rei:26.1.819+neoforge")
    // REI 的硬依赖（mods.toml：architectury [20.0,) + cloth_config [19.0,)）
    "mekCompatRuntimeOnly"("maven.modrinth:architectury-api:20.0.12+neoforge")
    "mekCompatRuntimeOnly"("maven.modrinth:cloth-config:26.1.154+neoforge")

    // 运行时测试防冲突（不参与编译；若需修复冲突再补 compileOnly）
    runtimeOnly("maven.modrinth:spark:1.10.173-neoforge")
    runtimeOnly("maven.modrinth:modernfix:5.27.20+mc26.1.2")
    runtimeOnly("maven.modrinth:c2me-neoforge:0.4.0-alpha.0.98+26.1.2")
    runtimeOnly("maven.modrinth:ferrite-core:9.0.0-neoforge")
    runtimeOnly("maven.modrinth:modern-ui:3.13.0.5")
    runtimeOnly("maven.modrinth:mouse-tweaks:26.1-2.31-neoforge")

    // Sodium/Iris：仅 compatMain 运行时加载（版本与 Flywheel-AIC 对齐）
    // Sodium 发布两个 jar：主 jar（FMLModType: LIBRARY）携带 boot service，-mod jar 才是 mod 本体，运行时都要
    val sodiumVersion = rootProject.properties["sodium_version"].toString()
    val irisProject = rootProject.properties["iris_modrinth_project"].toString()
    val irisVersionId = rootProject.properties["iris_modrinth_version"].toString()
    "compatMainRuntimeOnly"("net.caffeinemc:sodium-neoforge:$sodiumVersion")
    "compatMainRuntimeOnly"("net.caffeinemc:sodium-neoforge-mod:$sodiumVersion")
    // Iris：仅在渲染测试配置（client）加载；Mekanism 走 clientMek 配置，二者互斥
    "compatMainRuntimeOnly"("maven.modrinth:$irisProject:$irisVersionId")
}

tasks.jar {
    archiveBaseName.set("AsyncIndustrialCore")
    // baseline 核心必须随主 jar 发布（main 直接引用 baseline，缺失会 NoClassDefFoundError）
    from(baseline.output)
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
    // CI 断言：防回归，确保 baseline 类真的进了发布产物
    doLast {
        val jarFile = archiveFile.get().asFile
        ZipFile(jarFile).use { zip ->
            if (zip.getEntry("com/goblincoders/asyncindustrial/baseline/AicIdentifier.class") == null) {
                throw GradleException("发布 jar 缺少 baseline 类（AicIdentifier.class），检查 from(baseline.output) 是否被移除")
            }
        }
    }
}

// 演示包：main + baseline + testMod（示例熔炉）合并为一个可运行 mod。
// 已发布的 demo 存档包含 asyncindustrial:furnace，升级演示版时用它保持内容兼容；
// 正式框架 jar 仍只含 main + baseline。
val demoJar = tasks.register<Jar>("demoJar") {
    group = "build"
    description = "打包带示例熔炉的演示 mod（main + baseline + testMod，兼容旧 demo 存档）"
    archiveBaseName.set("AsyncIndustrialCore-demo")
    from(sourceSets.main.get().output)
    from(baseline.output)
    from(testMod.output)
    manifest {
        attributes(
            "Specification-Title" to "AsyncIndustrialCore Demo",
            "Specification-Vendor" to "GoblinTechMotive",
            "Implementation-Version" to project.version,
        )
    }
}

tasks.named("assemble") {
    dependsOn(demoJar)
}

tasks.processResources {
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to project.version)
    }
}

// ===== 测试与 API 边界检查 =====

tasks.test {
    useJUnitPlatform()
    // S13：API 版本与项目版本保持同步的 CI 断言
    systemProperty("aic.project.version", project.version.toString())
}

// api source set 参与 build，并提供可单独发布的 api jar
tasks.named("build") {
    dependsOn(api.classesTaskName)
}

val apiJar = tasks.register<Jar>("apiJar") {
    group = "build"
    description = "打包反射式 API（不包含任何 baseline/main 内部类，可单独发布）"
    archiveBaseName.set("AsyncIndustrialCore-api")
    from(api.output)
    manifest {
        attributes(
            "Specification-Title" to "AsyncIndustrialCore API",
            "Specification-Vendor" to "GoblinTechMotive",
            "Specification-Version" to project.version,
        )
    }
}

tasks.named("assemble") {
    dependsOn(apiJar)
}

// API 边界检查（参考 Flywheel 的轻量版）：
// 1. api 源码不得 import 任何兄弟内部包（baseline/main 等），只允许 .api. 自身
// 2. api 编译 classpath 不得包含项目依赖（必须可单独打包）
// 反射/代理通过类名字符串访问是设计允许的，不检查字符串字面量
val apiCheck = tasks.register("apiCheck") {
    group = "verification"
    description = "检查 api source set 不引用内部实现（import 与项目依赖双重检查）"
    dependsOn(api.classesTaskName)
    doLast {
        val apiDir = layout.projectDirectory.dir("src/api/java").asFile
        val violations = mutableListOf<String>()

        apiDir.walkTopDown()
            .filter { it.isFile && it.extension == "java" }
            .forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    val trimmed = line.trimStart()
                    // 剥离 "import static" 前缀后再比对，堵住静态导入绕行
                    val imported = trimmed.removePrefix("import ").removePrefix("static ")
                    if (imported.startsWith("com.goblincoders.asyncindustrial.")
                            && !imported.startsWith("com.goblincoders.asyncindustrial.api.")) {
                        violations += "${file.relativeTo(apiDir)}:${index + 1}: $line"
                    }
                }
            }

        val projectDependencies = configurations.getByName(api.compileClasspathConfigurationName)
            .allDependencies
            .filterIsInstance<ProjectDependency>()
        if (projectDependencies.isNotEmpty()) {
            violations += "api 编译 classpath 存在项目依赖（必须可单独打包）: " + projectDependencies.joinToString { it.name }
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "API 边界检查失败（api 只允许依赖自身与 JDK，禁止引用 baseline/main 等内部实现）:\n"
                        + violations.joinToString("\n"),
            )
        }
    }
}

tasks.named("check") {
    dependsOn(apiCheck)
}
