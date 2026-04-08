# 公共与安全模块文档

## 模块范围

本模块对应目标结构中的：

- `common.config`
- `common.security`
- `common.response`
- `common.exception`
- `common.util`

## 当前实现方式

当前相关代码分散在：

- `config`
- `filter`
- `commom`
- `utils`

主要类：

- [SecurityConfiguration.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/SecurityConfiguration.java)
- [JwtAuthorizeFilter.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/filter/JwtAuthorizeFilter.java)
- [JwtUtils.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/JwtUtils.java)
- [Result.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/commom/Result.java)

## 当前运作模式

```mermaid
flowchart LR
    A[Request] --> B[Security Filter Chain]
    B --> C[JwtAuthorizeFilter]
    C --> D[JwtUtils]
    D --> E[Controller]
    E --> F[Result]
```

## 当前问题

- 安全配置和业务模块配置混在一起
- JWT、CORS、统一返回值没有统一收敛到公共层
- 通用工具与业务工具没有边界

## 重构后的职责划分

### `common.config`

- 全局配置
- 通用 Bean 配置
- 与单一业务无关的框架配置

### `common.security`

- JWT 解析
- Spring Security 配置
- 安全过滤器
- 认证上下文处理

### `common.response`

- 统一返回体
- 成功/失败/未授权响应模型

### `common.exception`

- 统一异常定义
- 全局异常处理器

### `common.util`

- 真正通用的工具方法
- 禁止放检测、报告、AI 这种业务相关逻辑

## 重构后运作方式

```mermaid
flowchart LR
    A[Request] --> B[common.security]
    B --> C[业务模块 Controller]
    C --> D[业务模块 Application]
    D --> E[common.response]
```

## 与其他模块的关系

- `account`、`detection`、`report`、`ai`、`storage` 都依赖 `common`
- `common` 不反向依赖任何业务模块

## 最终目标

公共层必须成为“基础平台层”，而不是“所有不知道放哪的类的垃圾桶”。
