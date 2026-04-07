# `pr` Skill

## 目标

当用户使用 `/pr`、`prskill`、`pr skill` 时，AI 必须读取本文件并直接执行 GitHub Pull Request 创建流程。

目标结果：
1. 检查当前分支是否适合发起 PR
2. 如有未提交或未推送变更，先自动执行 `gm` 流程
3. 分析当前分支相对目标分支的改动
4. 生成合适的 PR 标题与正文
5. 调用 GitHub 能力创建 PR

## 关键结论

仅依赖本地 Git 信息，无法真正“创建” GitHub PR。

本地 Git 信息只能用于推导：
- 当前仓库
- 当前分支
- 目标分支
- 提交记录
- diff 内容

真正创建 PR 必须调用 GitHub 服务，允许两种方式：
1. `gh pr create`
2. GitHub REST API

因此，`pr` skill 的标准实现是：
- 优先使用 `gh pr create`
- 若未安装 `gh`，则使用 GitHub API
- 若两者都不可用，则输出已生成好的标题与正文，并说明缺少认证或网络能力

## 目标分支规则

默认目标分支优先级：
1. 用户显式指定的目标分支
2. 仓库默认分支
3. `master`

建议通过以下命令推导：
```bash
git symbolic-ref refs/remotes/origin/HEAD
```

若无法获取，回退到：
```bash
master
```

## 创建前检查

执行 `/pr` 时，必须先检查：
```bash
git branch --show-current
git status --short --branch
git remote get-url origin
git log --oneline --decorate -n 10
```

### 检查规则
- 如果当前分支是 `master` 或 `main`，停止执行，并提示用户应在功能分支发起 PR
- 如果有未提交修改，自动执行 `gm`
- 如果本地提交尚未 push 到远端，自动执行 `gm` 的 push 阶段
- 如果没有 `origin`，停止执行并说明缺少远端仓库

## 差异分析

必须分析当前分支相对目标分支的差异：
```bash
git diff <base>...HEAD --name-only
git diff <base>...HEAD --stat
git log <base>..HEAD --pretty=format:"%s"
git diff <base>...HEAD
```

AI 需要根据 diff 判断本次 PR 类型：
- `功能`
- `修复`
- `文档`
- `重构`
- `测试`
- `维护`

## PR 标题规范

标题使用中文类型前缀：
```text
【<类型>】<描述>
```

示例：
- `【功能】新增 gm 与 pr skill 自动化流程`
- `【修复】修复 PR 创建流程中的分支检测问题`
- `【文档】补充 AI skill 使用说明`

## PR 正文规范

PR 正文必须基于实际变更生成，优先使用以下结构：

```markdown
## 变更概述
- 简述本次改动解决的问题或新增的能力

## 主要修改
- 列出关键文件和关键改动点

## 测试与验证
- 说明已执行的验证
- 如果未测试，明确写明未测试

## 风险与注意事项
- 标明可能的影响范围
```

如果变更偏文档，可将“测试与验证”改写为“校对情况”。

## GitHub 仓库推导

从 `git remote get-url origin` 推导仓库信息。

支持以下 remote 格式：
- `https://github.com/<owner>/<repo>.git`
- `git@github.com:<owner>/<repo>.git`

解析后得到：
- `owner`
- `repo`

## 创建 PR 的执行策略

### 方案 A：优先使用 `gh`

如果本机存在 `gh` 且已登录，执行：
```bash
gh pr create --base <base> --head <current-branch> --title "<title>" --body "<body>"
```

### 方案 B：回退到 GitHub API

如果没有 `gh`，但存在 GitHub Token，可调用 API：
- 环境变量优先：`GITHUB_TOKEN`
- 也可从本机安全配置中读取，但不得把 token 写入仓库

API：
```text
POST https://api.github.com/repos/<owner>/<repo>/pulls
```

请求体：
```json
{
  "title": "<title>",
  "head": "<current-branch>",
  "base": "<base>",
  "body": "<body>"
}
```

### 方案 C：无法联网或无认证

如果无法直接创建 PR，AI 仍应输出：
- 推导出的 GitHub 仓库
- 目标分支
- 生成好的 PR 标题
- 生成好的 PR 正文
- 缺失项：`gh` / `GITHUB_TOKEN` / 网络权限

## 输出要求

如果创建成功，必须返回：
- PR 标题
- PR 链接
- 源分支
- 目标分支

如果未成功创建，也必须返回：
- 已生成的标题与正文
- 当前阻塞原因
- 下一步建议

## 与 `gm` 的协作规则

`pr` 依赖 `gm` 保证分支已提交并已推送。

当出现以下情况时，必须先自动执行 `gm` 再继续：
- 有未提交文件
- 有未暂存文件
- 分支尚未推送到远端

## 注意事项

- 不要执行本地 squash、rebase、merge 到 `master`
- 不要直接在本地合并分支来替代创建 PR
- 不要把 GitHub Token 写入仓库文件
- PR 标题和正文必须贴合实际 diff，不要使用空泛模板
