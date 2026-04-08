# 账户模块文档

## 模块范围

重构后，原来的 `auth` 与 `account` 不再拆成两个模块，而是合并为一个统一的 `account` 模块。

该模块统一负责：

- 登录
- 注册
- 验证码发送与校验
- 密码重置
- Token 协作
- 头像上传
- 密码修改
- 账户资料维护

合并的原因很直接：

- 当前认证和账户资料本来就围绕同一张 `Account` 表运作
- 登录态、密码、头像、资料更新都共享用户主数据
- 如果继续拆成两个业务模块，边界会停留在“概念上拆开”，但实现层依然高度耦合
- 对现阶段这个单体项目来说，合并成一个 `account` 模块更利于落地和后续维护

## 当前实现方式

当前相关代码主要集中在：

- [AuthorizeController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AuthorizeController.java)
- [AccountController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AccountController.java)
- [AccountServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/AccountServiceImpl.java)
- [AccountMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/AccountMapper.java)
- [Account.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/Account.java)

当前运行模式大致如下：

```mermaid
flowchart LR
    A[Client] --> B[AuthorizeController / AccountController]
    B --> C[AccountServiceImpl]
    C --> D[(MySQL)]
    C --> E[(Redis)]
    C --> F[RabbitMQ]
    C --> G[MinIO]
    C --> H[Spring Security]
```

## 当前问题

- 认证流程和资料维护流程都堆在 `AccountServiceImpl`
- `AuthorizeController` 与 `AccountController` 实际共享同一批底层能力，但没有形成清晰分层
- 登录、注册、验证码、密码重置、资料更新、头像上传之间缺少明确的流程编排边界
- 业务规则、基础设施调用、Spring Security 协作逻辑混在一起
- 后续新增“修改邮箱”“账号冻结”“安全审计”等能力时，会继续堆大单个 Service

## 重构目标

重构后只保留一个 `account` 模块，内部按照职责分层：

```text
account/
  controller/
  application/
  domain/
  infrastructure/
```

其中：

- `controller` 只做 HTTP 入口适配
- `application` 负责核心业务编排
- `domain` 负责账户领域对象和规则
- `infrastructure` 负责数据库、缓存、验证码、头像存储、Spring Security 适配

## 目标目录结构

建议目录结构如下：

```text
src/main/java/com/backend/account
  controller/
    AuthController.java
    AccountProfileController.java

  application/
    AuthenticationApplicationService.java
    RegistrationApplicationService.java
    VerificationCodeApplicationService.java
    PasswordResetApplicationService.java
    AccountProfileApplicationService.java
    AccountCredentialApplicationService.java
    dto/
      LoginCommand.java
      RegisterCommand.java
      SendVerifyCodeCommand.java
      ResetPasswordCommand.java
      ChangePasswordCommand.java
      UpdateProfileCommand.java
      UploadAvatarCommand.java
      LoginResult.java
      AccountProfileDto.java

  domain/
    model/
      Account.java
      AccountProfile.java
      AccountCredential.java
      VerificationCode.java
    service/
      AccountDomainService.java
      PasswordPolicyService.java
      VerificationCodeDomainService.java
    repository/
      AccountRepository.java
    enums/
      AccountStatus.java
      VerifyCodeType.java

  infrastructure/
    persistence/
      AccountRepositoryImpl.java
      mapper/
        AccountMapper.java
    security/
      AccountDetailsService.java
      TokenIssuer.java
      TokenReader.java
    cache/
      VerificationCodeCache.java
      LoginThrottleCache.java
    storage/
      AccountAvatarStorageGateway.java
    messaging/
      VerifyCodeSender.java
```

## 类设计

### 1. Controller 层

#### `AuthController`

职责：

- 提供登录、注册、验证码发送、密码重置等接口
- 只做参数接收、基础校验、调用 application service
- 不直接访问 Mapper、Redis、Token 工具类

建议接口归属：

- `POST /auth/login`
- `GET /auth/askcode`
- `POST /auth/register`
- `POST /auth/reset_password`

#### `AccountProfileController`

职责：

- 提供头像上传、密码修改、账户资料查询和更新接口
- 只做请求转发和返回值封装

建议接口归属：

- `POST /account/avatar`
- `POST /account/password`
- `GET /account/me`
- `PUT /account/profile`

### 2. Application 层

这里是账户模块真正的核心业务编排层。

#### `AuthenticationApplicationService`

职责：

- 处理登录流程
- 校验账号状态
- 校验密码
- 生成登录态与 Token
- 记录必要的登录行为

典型方法：

- `LoginResult login(LoginCommand command)`
- `void logout(Long accountId)` 如果后续需要登出控制

依赖：

- `AccountRepository`
- `PasswordPolicyService`
- `TokenIssuer`
- `LoginThrottleCache`

#### `RegistrationApplicationService`

职责：

- 校验注册参数
- 校验验证码
- 检查账号唯一性
- 创建账户
- 完成注册后的默认初始化

典型方法：

- `Long register(RegisterCommand command)`

依赖：

- `AccountRepository`
- `VerificationCodeDomainService`
- `PasswordPolicyService`

#### `VerificationCodeApplicationService`

职责：

- 发送验证码
- 限制发送频率
- 校验验证码是否可用
- 区分注册、找回密码等不同验证码场景

典型方法：

- `void sendCode(SendVerifyCodeCommand command)`
- `boolean verifyCode(String email, VerifyCodeType type, String code)`

依赖：

- `VerificationCodeCache`
- `VerifyCodeSender`
- `VerificationCodeDomainService`

#### `PasswordResetApplicationService`

职责：

- 基于验证码完成密码重置
- 校验重置场景是否成立
- 更新账户凭证

典型方法：

- `void resetPassword(ResetPasswordCommand command)`

依赖：

- `AccountRepository`
- `VerificationCodeApplicationService`
- `PasswordPolicyService`

#### `AccountProfileApplicationService`

职责：

- 查询当前账户资料
- 更新昵称、邮箱展示信息、头像等基础资料
- 对外返回账户资料 DTO

典型方法：

- `AccountProfileDto getProfile(Long accountId)`
- `void updateProfile(Long accountId, UpdateProfileCommand command)`
- `String uploadAvatar(Long accountId, UploadAvatarCommand command)`

依赖：

- `AccountRepository`
- `AccountAvatarStorageGateway`

#### `AccountCredentialApplicationService`

职责：

- 已登录状态下修改密码
- 校验旧密码
- 更新密码哈希
- 处理修改密码后的登录态策略

典型方法：

- `void changePassword(Long accountId, ChangePasswordCommand command)`

依赖：

- `AccountRepository`
- `PasswordPolicyService`
- `TokenReader` 或后续会话管理组件

### 3. Domain 层

Domain 层不负责调度 HTTP 和外部系统，而是负责账户领域本身的规则和对象表达。

#### `Account`

职责：

- 表示账户聚合根
- 持有账户基础信息、认证状态、密码摘要、头像等关键数据
- 对外暴露账户级规则行为，例如启用、禁用、更新资料

建议包含规则：

- 账户是否允许登录
- 是否允许修改密码
- 是否允许进入密码重置流程

#### `AccountProfile`

职责：

- 表达面向资料维护的账户信息视图
- 隔离账户身份信息与资料信息

#### `AccountCredential`

职责：

- 聚焦密码摘要、密码更新时间等凭证相关信息
- 方便把“资料修改”和“凭证修改”分开治理

#### `VerificationCode`

职责：

- 表达验证码实体或值对象
- 描述验证码类型、过期时间、使用状态

#### `AccountDomainService`

职责：

- 放无法自然归入单个实体的方法
- 例如注册时的唯一性规则组合判断

#### `PasswordPolicyService`

职责：

- 统一密码复杂度规则
- 提供密码明文校验、密码哈希比对协作

#### `VerificationCodeDomainService`

职责：

- 负责验证码过期、场景匹配、重复使用限制等规则

### 4. Infrastructure 层

#### `AccountRepositoryImpl`

职责：

- 封装账户持久化
- 对上只暴露领域语义，不直接泄漏 Mapper 细节

#### `AccountMapper`

职责：

- 继续承担 MyBatis 数据访问
- 但不再成为业务层直接依赖对象

#### `AccountDetailsService`

职责：

- 适配 Spring Security 的 `UserDetailsService`
- 只负责把账户数据桥接给认证框架
- 不承担完整登录流程编排

#### `TokenIssuer`

职责：

- 统一签发 Token
- 屏蔽 JWT 工具细节

#### `TokenReader`

职责：

- 从当前登录态中读取用户身份
- 屏蔽 `SecurityContextHolder` 等框架细节

#### `VerificationCodeCache`

职责：

- 封装验证码在 Redis 中的读写
- 统一 key 规则、过期时间、频控逻辑

#### `LoginThrottleCache`

职责：

- 记录登录失败次数和限制窗口
- 防止登录接口成为暴力破解入口

#### `AccountAvatarStorageGateway`

职责：

- 封装头像上传与访问地址生成
- 对接 `storage` 模块，而不是让账户模块直接碰 MinIO SDK

#### `VerifyCodeSender`

职责：

- 封装邮件或消息方式的验证码发送
- 后续可以切换为 MQ、SMTP 或第三方短信网关

## 运行方式

### 登录流程

```mermaid
flowchart LR
    client[Client] --> controller[AuthController]
    controller --> app[AuthenticationApplicationService]
    app --> repo[AccountRepository]
    app --> policy[PasswordPolicyService]
    app --> throttle[LoginThrottleCache]
    app --> token[TokenIssuer]
    repo --> mysql[(MySQL)]
```

### 注册流程

```mermaid
flowchart LR
    client[Client] --> controller[AuthController]
    controller --> app[RegistrationApplicationService]
    app --> codeApp[VerificationCodeApplicationService]
    app --> repo[AccountRepository]
    app --> policy[PasswordPolicyService]
    codeApp --> codeCache[VerificationCodeCache]
    codeApp --> sender[VerifyCodeSender]
    repo --> mysql[(MySQL)]
    codeCache --> redis[(Redis)]
```

### 资料维护流程

```mermaid
flowchart LR
    client[Client] --> controller[AccountProfileController]
    controller --> profileApp[AccountProfileApplicationService]
    controller --> credentialApp[AccountCredentialApplicationService]
    profileApp --> repo[AccountRepository]
    profileApp --> avatar[AccountAvatarStorageGateway]
    credentialApp --> repo
    credentialApp --> policy[PasswordPolicyService]
    repo --> mysql[(MySQL)]
    avatar --> storage[storage.application]
```

## 调度原则

- `AuthController` 和 `AccountProfileController` 只做入口适配
- 所有业务流程调度统一放到 application 层
- 账户领域规则放到 domain 层，不直接依赖 Redis、MinIO、JWT、Spring MVC
- Spring Security、Redis、MinIO、邮件发送都属于 infrastructure 层
- `storage` 是外部文件能力提供方，`account` 通过 gateway 协作，不直接耦合对象存储实现

## 当前类到目标类的迁移建议

### 现有类保留并迁移

- [AuthorizeController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AuthorizeController.java)
  迁移为 `account.controller.AuthController`
- [AccountController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AccountController.java)
  迁移为 `account.controller.AccountProfileController`
- [Account.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/Account.java)
  迁移为 `account.domain.model.Account`
- [AccountMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/AccountMapper.java)
  迁移为 `account.infrastructure.persistence.mapper.AccountMapper`

### 现有大类拆分

- [AccountServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/AccountServiceImpl.java)
  需要拆分为：
  - `AuthenticationApplicationService`
  - `RegistrationApplicationService`
  - `VerificationCodeApplicationService`
  - `PasswordResetApplicationService`
  - `AccountProfileApplicationService`
  - `AccountCredentialApplicationService`
  - `AccountDetailsService`
  - `AccountRepositoryImpl`

## 重构落地顺序

1. 先创建 `account` 包结构，不改接口路径，不改数据库表。
2. 把 `AuthorizeController` 和 `AccountController` 迁到 `account.controller`。
3. 把 `AccountServiceImpl` 先按“认证编排、资料编排、凭证编排、安全适配、持久化适配”拆成多个类。
4. 把验证码缓存、Token 协作、头像上传封装进 infrastructure。
5. 最后再回收领域规则到 `domain`，减少 application 层对底层细节的直接感知。

## 目标效果

- 账户相关能力只在一个模块内收敛，不再出现跨模块来回拆分
- 登录、注册、找回密码和资料维护在同一领域内分层清晰
- Spring Security 与业务编排解耦
- 头像上传、验证码、Token 这些基础设施能力不再散落在 Controller 或大 Service 中
- 后续新增“修改邮箱”“账号禁用”“多端登录控制”“安全审计”时，可以直接挂到 `account` 模块下扩展
