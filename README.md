# AsyncIndustrialCore

NeoForge 机器框架库 Mod —— 基于 Flywheel 的世界渲染、基于 .NET 的 Web GUI 与高速工业模拟后端、跨平台 TypeScript 脚本引擎。

**开发者**: dalizi233 (`dalizi233@qq.com`)  
**所属计划**: GoblinTechMotive

---

## 版本策略

| 版本 | 状态 | 说明 |
|------|------|------|
| Minecraft 26.1.2 + NeoForge | **主开发** | 当前主要开发目标 |
| Minecraft 26.3+ | **基准** | 内部接口命名与架构设计以此为准，兼容壳向上飘 |
| Minecraft 1.21.1 + NeoForge | 分支 | 拉分支维护 |
| Minecraft 1.20.1 + Forge | 保留 | 网易特供版本 |
| Fabric / 其他版本 | 社区 | 其他人自行 fork 开发 |

> Java 壳外部会套兼容壳适配不同 MC 版本，Java 壳内部接口命名以“基准”（MC 26.3+）为准。

---

## 协议分层声明 Licensing Layers

本仓库采用**单仓库多协议**模式。除非子目录中有独立的 `LICENSE` 文件另行声明，否则默认适用根目录的 Apache-2.0 协议。

| 模块 | 路径 | 协议 | 说明 |
|------|------|------|------|
| Java 框架层 | `java/` | [Apache-2.0](LICENSE) | 允许自由 fork、换加载器（Fabric 等）、其他 Mod mixin、商用 |
| .NET 核心引擎 | `dotnet/` | [BSL 1.1](dotnet/LICENSE) | 源码公开，禁止修改核心后分发，禁止未经授权的商业使用 |
| TS 脚本引擎 | `ts-engine/` | [MIT](ts-engine/LICENSE) | 完全开放，社区自由开发与盈利 |
| 接口协议规范 | `proto/` | [CC-BY-4.0](proto/LICENSE) | 任何人都可基于规范实现自己的后端 |
| 文档 | `docs/` | CC-BY-4.0 | 自由使用，注明出处即可 |

### 商业授权

如需将 .NET 核心引擎用于商业产品或服务，请联系：`dalizi233@qq.com`

---

## 项目结构

```
AsyncIndustrialCore/
├── java/                       # Java 层 (Apache-2.0)
│   ├── api/                    # 公共 API 接口定义（基准：MC 26.3+）
│   ├── neoforge-shell/         # NeoForge 加载器实现
│   └── ts-bridge/              # Java 侧 TS 引擎桥接
├── dotnet/                     # .NET 层 (BSL 1.1)
│   ├── simulation-engine/      # 高速工业模拟后端
│   └── gui-server/             # Web GUI 渲染服务
├── ts-engine/                  # TS 脚本引擎 (MIT)
├── proto/                      # 跨语言接口协议定义 (CC-BY-4.0)
├── docs/                       # 项目文档 (CC-BY-4.0)
├── .github/workflows/          # CI/CD
├── LICENSE                     # 根协议 Apache-2.0
└── CLA.md                      # 贡献者许可协议
```

---

## 贡献指南

1. 所有贡献者必须签署 [CLA](CLA.md)
2. Java 层代码遵循 Apache-2.0，欢迎 fork 和 PR
3. .NET 层 PR 需经过严格 review，合并后版权归项目方所有
4. TS 附加包由作者自行决定协议和分发方式

---

## 技术栈

- **主框架**: NeoForge (Java 25+)
- **渲染层**: Flywheel
- **模拟后端 & GUI**: .NET 8+
- **脚本引擎**: TypeScript (跨 Java/.NET 运行时)
- **跨语言通信**: gRPC / WebSocket (定义于 `proto/`)
- **包名规范**: `com.goblincoders.asyncindustrial` / `GoblinCoders.AsyncIndustrial`
