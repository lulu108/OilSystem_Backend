# `gm` Skill

## 目标

当用户使用 `/gm`、`gmskill`、`gm skill` 时，AI 必须读取本文件并直接执行完整 Git 提交流程：
1. 检查当前分支和工作区状态
2. 必要时创建符合规范的新分支
3. 暂存所有变更
4. 基于实际代码改动生成合适的提交信息
5. 执行 `git commit`
6. 执行 `git push`

默认不反问用户确认，除非遇到明确风险：
- 存在冲突
- push 需要额外认证且当前环境无法完成
- 当前变更明显混杂了多个无关需求，无法生成单一提交说明

## 分支规范

### 分支类型

优先使用当前仓库已有管理方式：
- `feat/`
- `fix/`
- `docs/`
- `refactor/`
- `test/`
- `chore/`

### 分支命名规则

格式：
```text
<type>/<git-user-name>/<short-description>
```

要求：
- `git-user-name` 来自 `git config user.name`
- `short-description` 使用英文、小写、下划线
- 避免空格和中文

示例：
- `feat/MakiIsCoding/ai_skill_refactor`
- `fix/MakiIsCoding/pr_creation_flow`
- `docs/MakiIsCoding/update_skill_docs`

### 自动建分支规则

执行 `/gm` 时：

1. 先读取当前分支：`git branch --show-current`
2. 如果当前分支是 `master` 或 `main`：
   - AI 必须根据改动内容判断分支类型
   - 自动创建新分支并切换过去
   - 分支描述应概括这次改动主题

示例命令：
```bash
git checkout -b feat/MakiIsCoding/ai_skill_refactor
```

3. 如果当前分支不是 `master` 且不是 `main`：
   - 必须直接使用当前分支名
   - 不重新命名分支
   - 不自动创建新分支
   - push 时直接推送当前分支到远端

示例：
```bash
git push -u origin feat/Jeff.Lee/ai_common
```

## 提交信息规范

### 格式

提交信息必须使用中文类型前缀：
```text
<类型>(<范围>): <描述>
```

如果没有合适范围，可省略：
```text
<类型>: <描述>
```

### 允许的类型
- `功能`
- `修复`
- `文档`
- `重构`
- `测试`
- `维护`

### 生成规则

AI 必须根据实际 diff 生成提交信息，不得使用泛化描述，例如：
- 不要写：`功能: 更新代码`
- 不要写：`修复: 修复问题`
- 不要写：`维护: 提交修改`
- 不要写：`feat: update code`
- 不要写：`fix: 修复问题`

应优先生成具体说明，例如：
- `功能(ai): 新增 Git 提交与 PR 创建 skill 流程`
- `修复(auth): 修复登录态校验空指针问题`
- `文档(skill): 更新 gm 与 pr 的使用说明`
- `重构(service): 拆分任务处理逻辑并收敛公共方法`

## 执行流程

### 步骤 1：读取状态
必须先执行并分析：
```bash
git status --short --branch
git branch --show-current
git config user.name
git diff --stat
git diff --cached --stat
```

如果没有任何变更，直接告知用户无需提交，停止执行。

### 步骤 2：判断分支
- 如果在 `master` 或 `main`，自动创建新分支
- 如果当前分支不是 `master` 且不是 `main`，一律继续使用当前分支名并直接推送

### 步骤 3：暂存代码
必须执行：
```bash
git add -A
```

### 步骤 4：生成提交信息
AI 必须基于以下信息生成 commit message：
- `git diff --cached --stat`
- `git diff --cached`
- 受影响文件名
- 改动内容的主题

### 步骤 5：提交
执行：
```bash
git commit -m "<生成的提交信息>"
```

如果没有可提交内容，停止并说明原因。

### 步骤 6：推送
优先执行：
```bash
git push -u origin <current-branch>
```

如果当前分支不是 `master` 且不是 `main`，`<current-branch>` 必须就是当前本地分支名。

如果当前分支已跟踪远端，也可以执行：
```bash
git push
```

## 输出要求

执行完成后，AI 应汇总以下信息：
- 当前分支名
- 最终提交信息
- 是否已成功 push
- 对应远端分支名

## 注意事项

- 不要修改用户已有的无关提交历史
- 不要默认执行 `git commit --amend`
- 不要默认执行强推
- 仅在 push 因“上游分支不存在”失败时，改为 `git push -u origin <branch>`
- 如果远端认证失败，明确告诉用户需要补齐本机 GitHub 凭证
