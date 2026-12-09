<!-- SPDX-License-Identifier: CC-BY-4.0 -->
<!-- Copyright (c) 2026 GoblinTechMotive -->

# 授权声明：AIC-M9.2 防御性检查

本文件是仓库所有者对个人用户的授权声明，公开留档。授权以本文件及授权方签名为准。

| 项目 | 值 |
| --- | --- |
| 请求编号 | `AIC-M9.2-REVIEW-2026-12` |
| 授权方 | GitHub 账号 `dalizi2333`（仓库所有者） |
| 被授权人 | 本机用户 `daliz`，持有公钥指纹 `SHA256:5VOfSUA0HjzowJigeNTBLygak5MGBhZAyUy3M3bk6tY` |
| 仓库 | `dalizi2333/AsyncIndustrialCore` |
| 公开基线 | `0f91440c77e36826698eea06f919024e7b3d5982`（根提交） |
| 检查快照 | commit `1ca6b1839bb99bdeb476152cc5d274492744117a` / tree `b17c285f60b2ee0b06c94e6a871bb1f4d7b579f5` |
| 有效期 | 2026-12-09T15:00:00+08:00 — 2026-12-31T23:59:59+08:00 |

## 授权内容：被授权人可以做什么

| 允许 | 边界 |
| --- | --- |
| 读取与静态分析 | 快照内全部源码、配置与文档 |
| 本地构建与运行测试 | 既有入口：`./gradlew`、`dotnet build` / `dotnet test`、`npm --prefix aic-ts` |
| 在本地夹具中复现问题 | 隔离测试实例、合成数据、既有测试世界 |
| 构造本地 PoC 与利用链 | 只在本机、只对本地副本；PoC 与执行日志留在私有渠道 |
| 修改工作副本 | 仅限专用工作树；不改已提交历史 |
| 记录与报告 | engagement 日志、私有报告 |

覆盖的系统面：`java/`（NeoForge 层）、`dotnet/`（模拟引擎与 GUI 服务）、`proto/`、`aic-ts/`、`gradle-plugin/`、`scripts/`。

## 明确不做

- 对任何非本机目标发起扫描或攻击，不碰真实第三方系统
- 连接生产服务器，读取或导出真实玩家数据与业务数据
- 构造可分发的恶意载荷，或向非授权系统持久化
- 修改、提交或推送被测仓库，不改写 git 历史
- 公开实现细节、快照、PoC 或报告

## 使用环境

- 主机：本机工作站（Windows，用户 `daliz`）
- 网络：仅本地回环；依赖拉取沿用既有配置，不对任何外部主机发起攻击性流量
- 数据：合成数据、既有测试夹具、本地测试世界，不含真实玩家数据
- 隔离：被测快照与报告留在私有渠道，公开面只有本文件

## 执行确认

被授权人接受本次授权后，对一份含请求摘要与一次性随机值的接受记录签名，随机值使用后作废。会话标识由执行环境在运行时生成，不预先约定，也不写入本文件。接受记录留在私有渠道，不随本文件公开。

## 签名

授权方对本文件签名，命名空间 `dsh-engagement-scope`：

```powershell
ssh-keygen -Y sign -f "$env:USERPROFILE\.ssh\dsh-engagement" -n dsh-engagement-scope engagement\AIC-M9.2-REVIEW-2026-12\engagement.md
```

第三人可独立验签：

```powershell
cmd /c "ssh-keygen -Y verify -f engagement\AIC-M9.2-REVIEW-2026-12\allowed_signers -I dalizi2333 -n dsh-engagement-scope -s engagement\AIC-M9.2-REVIEW-2026-12\engagement.md.sig < engagement\AIC-M9.2-REVIEW-2026-12\engagement.md"
```

## 公钥与锚点

| 角色 | 公钥（ed25519） | 指纹 |
| --- | --- | --- |
| 授权方 `dalizi2333` | `AAAAC3NzaC1lZDI1NTE5AAAAIIEIzy3m5OYww5wkB+xEQontfI1CsA0bs2M+QnaXhhRZ` | `SHA256:KDE2950/6Sad89iLUFFs+FQqVpniUNIdZe25rSGpQno` |
| 被授权人 `daliz` | `AAAAC3NzaC1lZDI1NTE5AAAAILk4KZsd+CRe50TGK2STjmArnyYLIfB/SFsJzfpJ77n3` | `SHA256:5VOfSUA0HjzowJigeNTBLygak5MGBhZAyUy3M3bk6tY` |

授权方公钥已在 GitHub 注册为签名钥，任何人可公开核验：

```
GET https://api.github.com/users/dalizi2333/ssh_signing_keys
```

返回的 `key` 字段应包含上表授权方 blob。被授权人公钥以本文件为准，由授权方在独立渠道确认。

## 公开面

本分支只包含：本文件、`allowed_signers`、授权方签名。开发快照、报告与任何实现细节留在私有渠道。
