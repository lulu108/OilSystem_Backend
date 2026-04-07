# AI 辅助开发说明

## 1. 代码生成规范

### 1.1 生成流程

1. **读取规范**：在生成代码前，必须先读取 `.ai/rules/coding_rules.md` 中的编码规范
2. **遵循规范**：生成的代码必须符合编码规范中的命名、格式、注释等要求
3. **保持一致**：生成的代码风格必须与现有代码保持一致
4. **测试验证**：生成的代码需要经过测试验证，确保功能正确

### 1.2 生成要求

- **命名规范**：遵循大驼峰、小驼峰、全大写等命名规则
- **格式规范**：使用4个空格缩进，行宽不超过120字符
- **注释规范**：包含类注释、方法注释、字段注释等
- **架构规范**：遵循分层架构，禁止跨层调用
- **安全规范**：输入验证、密码处理、SQL注入防护

## 2. 技能说明与使用方式

### 2.1 现有技能

#### 2.1.1 编码规范（.ai/rules/coding_rules.md）
- **内容**：Java后端编码规范，包括命名、格式、注释、架构等
- **使用方式**：生成代码前参考该规范，确保代码风格一致

#### 2.1.2 文档生成规范（.ai/rules/doc_generation_rules.md）
- **内容**：技术文档生成规范，包括格式、说明方式、Mermaid绘图等
- **使用方式**：生成文档时参考该规范，确保文档格式统一

#### 2.1.3 Git Commit 技能（.ai/skills/gm.md）
- **内容**：Git提交和推送技能，包括扫描代码更改、生成提交信息、执行本地提交、推送到云端
- **使用方式**：使用 `/gm` 命令自动提交代码并推送到远程仓库

#### 2.1.4 PR 技能（.ai/skills/pr.md）
- **内容**：PR合并技能，包括扫描分支差异、压缩提交记录、合并到master
- **使用方式**：使用 `/pr` 命令将分支提交压缩后合并到master分支

### 2.2 技能调用方式

#### 2.2.1 代码生成
```
# 生成Controller类
/generate controller --name AccountController --path src/main/java/com/backend/controller

# 生成Service接口
/generate service --name AccountService --path src/main/java/com/backend/service

# 生成Service实现类
/generate serviceImpl --name AccountServiceImpl --path src/main/java/com/backend/service/impl
```

#### 2.2.2 代码审查
```
# 审查代码风格
/review style --file src/main/java/com/backend/controller/AccountController.java

# 审查代码安全
/review security --file src/main/java/com/backend/service/AccountServiceImpl.java
```

#### 2.2.3 文档生成
```
# 生成API文档
/generate api-docs --path docs/api.md

# 生成架构文档
/generate architecture-docs --path docs/architecture.md
```

#### 2.2.4 Git 操作
```
# 提交代码并推送到远程仓库
/gm

# 压缩提交并合并到master
/pr
```

## 3. 技能扩展

### 3.1 添加新技能

1. **创建技能文件**：在 `.ai/skills/` 目录下创建新的技能文件
2. **编写技能内容**：包含技能的目的、使用方法、示例等
3. **更新说明文档**：在 `ai.md` 中添加新技能的说明

### 3.2 技能模板

```markdown
# 技能名称

## 1. 技能目的

- 技能的作用和价值

## 2. 使用方法

- 技能的使用方式和参数

## 3. 示例

- 技能的使用示例

## 4. 注意事项

- 技能的使用注意事项
```

## 4. 最佳实践

### 4.1 开发流程

1. **需求分析**：理解需求，确定开发方向
2. **规范参考**：阅读编码规范，确定代码风格
3. **代码生成**：使用AI辅助生成代码
4. **代码审查**：审查生成的代码，确保符合规范
5. **测试验证**：测试代码功能，确保正确
6. **提交代码**：遵循Git Commit规范提交代码

### 4.2 团队协作

- **统一规范**：团队成员共同遵循编码规范
- **技能共享**：团队成员共享开发技能
- **定期更新**：定期更新规范和技能，保持与时俱进

## 5. 常见问题

### 5.1 代码风格不一致
**解决方案**：生成代码前先读取编码规范，确保风格一致

### 5.2 提交信息不规范
**解决方案**：使用Git Commit规范技能，生成规范的提交信息

### 5.3 技能使用不熟练
**解决方案**：阅读技能文档，参考示例进行练习

## 6. 版本历史

- **v1.0**：初始版本，包含编码规范和Git Commit规范

---
**更新时间**：2026-04-07
**版本**：v1.0