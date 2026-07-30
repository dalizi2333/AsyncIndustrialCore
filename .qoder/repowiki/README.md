# RepoWiki

本目录包含项目的结构化知识库与 wiki 构建配置。

## 目录说明

| 路径 | 内容 | 版本控制 |
|------|------|----------|
| `wiki_plan.yaml` | wiki 构建配置（页面白名单、notes、模板） | 跟踪 |
| `knowledge/zh/` | 知识卡片（架构决策、模块设计、编码规范） | 跟踪 |
| `zh/` | 自动生成的 wiki 页面 | **已忽略**（可重建） |

## 重建 wiki

`zh/` 目录下的 wiki 页面由 [Qoder](https://qoder.ai) 的 **Repo Wiki** 功能从 `knowledge/` + `wiki_plan.yaml` 自动生成，未纳入版本控制。

如需重建：在 Qoder 中打开本项目，使用 RepoWiki 功能重新生成即可。
