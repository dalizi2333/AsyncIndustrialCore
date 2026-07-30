---
kind: build_system
name: 多语言构建系统：Gradle + .NET SDK + npm 聚合工程
source: user
category: build_system
scope:
    - '**'
source_files:
    - build.gradle.kts
    - gradle.properties
    - settings.gradle.kts
    - java/build.gradle.kts
    - dotnet/AsyncIndustrialCore.sln
    - ts-engine/package.json
---

## 构建系统概览

该项目采用**多语言、多工具链的聚合构建模式**，通过 Gradle（Java/NeoForge）、.NET SDK（C#）和 npm（TypeScript）三种独立构建系统分别管理各子模块，再由顶层 Gradle 配置统一入口。

## 核心构建工具与版本

- **Java 层**：Gradle Kotlin DSL (`build.gradle.kts`) + NeoForge ModDev 插件 `2.0.141`，Java 工具链锁定 Java 25，MC `26.1.2`，NeoForge `26.1.2.53-beta`
- **.NET 层**：Visual Studio Solution (`dotnet/AsyncIndustrialCore.sln`) 管理 SimulationEngine 和 GuiServer，目标框架 `net8.0`，启用 ImplicitUsings + Nullable
- **TypeScript 层**：npm 脚本（`ts-engine/package.json`），Node.js `>=20.0.0`，包名 `@goblincoders/async-industrial-ts-engine`

## 依赖管理

- **Java/Gradle**：版本集中在 `gradle.properties`，子模块通过 `rootProject.properties[...]` 引用；`settings.gradle.kts` 配置阿里云镜像 + ForgeCDN + Maven Central；`java/build.gradle.kts` 中 `repositories.clear()` 后重新声明镜像源
- **.NET**：当前 `.csproj` 未显式声明 `<PackageReference>`，GuiServer 通过 `<ProjectReference>` 引用 SimulationEngine
- **TypeScript/npm**：当前无第三方依赖声明，仅提供 build/dev/lint 脚本
- **Proto 契约**：`proto/machine_sync.proto` 作为三语言共享契约，各语言栈需保持 protobuf 版本一致

## 关键配置文件

- `gradle.properties`：版本号、组名、MC/NeoForge 依赖版本、Gradle JVM 参数（`-Xmx3G`）
- `settings.gradle.kts`：仓库源（阿里云镜像优先）、引入 `java` 子项目
- `java/build.gradle.kts`：NeoForge 模组构建主配置（源码集、运行任务、JAR 打包）
- `dotnet/AsyncIndustrialCore.sln`：.NET 解决方案文件
- `ts-engine/package.json`：TS 包定义

## 构建架构与约定

1. **单一入口**：根目录 `build.gradle.kts` 仅聚合占位，实际逻辑下沉到 `java/build.gradle.kts`
2. **版本统一管理**：所有版本集中在 `gradle.properties`
3. **镜像加速**：Gradle 分发、Maven 仓库均配置阿里云镜像
4. **资源处理**：`processResources` 对 `META-INF/neoforge.mods.toml` 进行版本变量替换
5. **多平台输出**：.NET 支持 Debug/Release，Java 通过 NeoForge runs 支持客户端/服务端调试

## 开发者规范

- 修改版本号只需更新 `gradle.properties` 中的 `version` 字段
- 新增依赖需确认镜像可用；禁止在源码中硬编码版本号
- 三个语言栈均未启用依赖锁定，建议 CI 引入 `gradle-dependency-lock`、`dotnet restore --locked-mode`、`npm ci`
- 修改 `machine_sync.proto` 后需同步更新各语言侧的 protobuf 生成步骤
- 当前无 CI/CD 流水线，本地构建为唯一方式