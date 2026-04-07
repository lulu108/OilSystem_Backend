# 文档生成规范

## 1. 文档分类

### 1.1 技术文档
- **架构文档**：系统整体架构设计
- **API文档**：接口定义和使用说明
- **部署文档**：部署流程和配置说明
- **开发文档**：开发规范和流程说明

### 1.2 功能文档
- **需求文档**：功能需求和业务逻辑
- **设计文档**：功能设计和技术方案
- **测试文档**：测试用例和测试结果

### 1.3 用户文档
- **使用手册**：用户操作指南
- **FAQ文档**：常见问题解答
- **更新日志**：版本更新记录

## 2. 文档格式规范

### 2.1 基本结构

```markdown
# 文档标题

## 1. 概述
- 文档目的
- 适用范围
- 读者对象

## 2. 技术背景
- 技术选型
- 架构设计
- 关键技术

## 3. 功能说明
- 功能列表
- 功能描述
- 实现细节

## 4. 使用指南
- 安装配置
- 使用步骤
- 注意事项

## 5. 常见问题
- 问题列表
- 解决方案

## 6. 参考资料
- 相关文档
- 外部链接
```

### 2.2 标题规范

- **一级标题**：文档标题，使用 `#`
- **二级标题**：主要章节，使用 `##`
- **三级标题**：子章节，使用 `###`
- **四级标题**：详细说明，使用 `####`

### 2.3 内容规范

#### 2.3.1 文本内容
- 使用简洁明了的语言
- 避免冗余和重复
- 保持段落简短
- 使用列表提高可读性

#### 2.3.2 代码示例
- 使用代码块标记语言类型
- 添加必要的注释说明
- 提供完整可运行的示例
- 标注依赖和前置条件

```java
// 示例：用户登录接口
@PostMapping("/login")
public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
    // 验证用户凭证
    User user = userService.authenticate(request.getUsername(), request.getPassword());
    
    // 生成JWT令牌
    String token = jwtUtils.generateToken(user);
    
    return ResponseEntity.ok(new LoginResponse(token));
}
```

#### 2.3.3 表格格式
- 使用Markdown表格
- 表头清晰明确
- 内容对齐整齐
- 添加必要的说明

| 接口名称 | 请求方法 | 路径 | 说明 |
|---------|---------|------|------|
| 用户登录 | POST | /api/account/login | 用户登录接口 |
| 用户注册 | POST | /api/account/register | 用户注册接口 |

## 3. 图表规范

### 3.1 使用Mermaid绘图

所有图表必须使用Mermaid语法绘制，包括：
- 流程图
- 时序图
- 类图
- 状态图
- 部署图

### 3.2 流程图

```mermaid
graph TD
    A[开始] --> B{用户登录}
    B -->|成功| C[生成令牌]
    B -->|失败| D[返回错误]
    C --> E[返回令牌]
    D --> F[结束]
    E --> F
```

### 3.3 时序图

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant Server as 服务器
    participant DB as 数据库

    Client->>Server: 发送登录请求
    Server->>DB: 查询用户信息
    DB-->>Server: 返回用户数据
    Server->>Server: 验证密码
    Server->>Server: 生成JWT令牌
    Server-->>Client: 返回令牌
```

### 3.4 类图

```mermaid
classDiagram
    class AccountController {
        +login(request) Response
        +register(request) Response
    }
    class AccountService {
        +authenticate(username, password) User
        +createUser(user) User
    }
    class Account {
        -id: Long
        -username: String
        -password: String
    }
    
    AccountController --> AccountService
    AccountService --> Account
```

### 3.5 状态图

```mermaid
stateDiagram-v2
    [*] --> 未登录
    未登录 --> 已登录: 登录成功
    已登录 --> 未登录: 登出
    已登录 --> 已登录: 刷新令牌
```

### 3.6 部署图

```mermaid
graph LR
    A[客户端] --> B[负载均衡]
    B --> C[应用服务器1]
    B --> D[应用服务器2]
    C --> E[数据库]
    D --> E
```

### 3.7 图表规范

- **标题**：每个图表必须有明确的标题
- **说明**：复杂图表需要添加文字说明
- **布局**：保持图表布局清晰，避免交叉
- **颜色**：使用不同颜色区分不同类型的节点
- **标注**：重要节点和连接需要添加标注

## 4. 文档说明方式

### 4.1 概述部分

```markdown
## 1. 概述

### 1.1 文档目的
本文档旨在说明XXX系统的架构设计和实现细节，为开发人员提供技术参考。

### 1.2 适用范围
本文档适用于XXX系统的开发、测试和维护工作。

### 1.3 读者对象
- 系统架构师
- 后端开发人员
- 测试工程师
- 运维工程师
```

### 4.2 技术背景部分

```markdown
## 2. 技术背景

### 2.1 技术选型
- **后端框架**：Spring Boot 3.5.13
- **ORM框架**：MyBatis Plus
- **数据库**：MySQL 8.0
- **缓存**：Redis

### 2.2 架构设计
系统采用分层架构设计，包括：
- 表现层：处理HTTP请求和响应
- 业务层：实现业务逻辑
- 数据层：处理数据持久化
```

### 4.3 功能说明部分

```markdown
## 3. 功能说明

### 3.1 用户认证功能

#### 3.1.1 功能描述
提供用户登录和注册功能，支持JWT令牌认证。

#### 3.1.2 技术实现
- 使用Spring Security进行安全控制
- 使用JWT进行令牌管理
- 使用BCrypt进行密码加密

#### 3.1.3 接口定义
- POST /api/account/login：用户登录
- POST /api/account/register：用户注册
```

### 4.4 使用指南部分

```markdown
## 4. 使用指南

### 4.1 环境准备
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 4.2 配置步骤
1. 修改数据库配置文件
2. 配置Redis连接信息
3. 设置JWT密钥

### 4.3 启动应用
```bash
mvn spring-boot:run
```
```

## 5. 文档质量要求

### 5.1 准确性
- 技术信息准确无误
- 代码示例可运行
- 图表与实际一致

### 5.2 完整性
- 覆盖所有重要内容
- 提供完整的示例
- 包含必要的说明

### 5.3 可读性
- 语言简洁明了
- 结构清晰合理
- 格式统一规范

### 5.4 维护性
- 定期更新内容
- 及时修正错误
- 保持版本同步

## 6. 文档模板

### 6.1 架构文档模板

```markdown
# [系统名称] 架构文档

## 1. 概述
## 2. 系统架构
## 3. 技术选型
## 4. 模块设计
## 5. 数据设计
## 6. 接口设计
## 7. 部署架构
## 8. 扩展性设计
```

### 6.2 API文档模板

```markdown
# [模块名称] API文档

## 1. 概述
## 2. 接口列表
## 3. 接口详情
## 4. 数据模型
## 5. 错误码说明
## 6. 示例代码
```

### 6.3 部署文档模板

```markdown
# [系统名称] 部署文档

## 1. 概述
## 2. 环境要求
## 3. 安装步骤
## 4. 配置说明
## 5. 启动流程
## 6. 监控维护
## 7. 故障处理
```

## 7. 注意事项

- **版本控制**：文档需要版本控制，记录变更历史
- **审核流程**：重要文档需要经过审核后发布
- **定期更新**：技术变更时及时更新文档
- **用户反馈**：收集用户反馈，持续改进文档