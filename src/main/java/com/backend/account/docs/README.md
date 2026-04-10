# Account 模块说明

## 1. 模块定位与架构

`account` 模块负责用户身份与账户资料相关能力，覆盖登录、注册、验证码、密码重置、密码修改、头像上传等场景。

当前模块采用分层结构：

- `controller`：提供账户相关 HTTP 接口，负责接收参数和返回统一 `Result`
- `application`：承接业务编排，串联领域服务、仓储、缓存、消息、存储等依赖
- `domain`：定义账户核心模型、仓储接口、密码策略和验证码领域规则
- `infrastructure`：提供 MySQL、Redis、邮件发送、JWT、对象存储等具体实现

整体调用链路如下：

```text
HTTP Request
  -> controller
  -> application service
  -> domain service / repository interface
  -> infrastructure(repository/cache/messaging/security/storage)
  -> MySQL / Redis / Mail / MinIO / JWT
```

登录场景有一部分特殊性：

- `/auth/login` 由 Spring Security 接管
- `SecurityConfiguration` 配置登录入口和成功/失败处理器
- `AuthenticationApplicationService` 与 `AccountDetailsService` 负责查找账号
- `TokenIssuer` 负责签发 JWT

## 2. 现有接口与功能

### 认证接口

- `POST /auth/login`
  - 功能：账号密码登录，成功后返回 JWT、用户信息、角色、头像等
  - 底层逻辑：`SecurityConfiguration` -> `AuthenticationApplicationService` -> `AccountDetailsService` -> `TokenIssuer`

- `GET /auth/askcode`
  - 功能：发送邮箱验证码，用于注册或重置密码
  - 底层逻辑：`AuthController` -> `VerificationCodeApplicationService` -> `VerificationCodeDomainService` -> `VerificationCodeCache` / `VerifyCodeSender`

- `POST /auth/register`
  - 功能：注册新账户
  - 底层逻辑：`AuthController` -> `RegistrationApplicationService` -> `AccountDomainService` / `PasswordPolicyService` -> `AccountRepository`

- `POST /auth/reset_password`
  - 功能：通过邮箱验证码重置密码
  - 底层逻辑：`AuthController` -> `PasswordResetApplicationService` -> `VerificationCodeDomainService` -> `AccountRepository`

### 账户资料接口

- `POST /account/updatePassword`
  - 功能：登录后修改密码
  - 底层逻辑：`AccountProfileController` -> `AccountCredentialApplicationService` -> `AccountRepository`

- `POST /account/uploadAvatar`
  - 功能：上传头像并写回账户头像地址
  - 底层逻辑：`AccountProfileController` -> `AccountProfileApplicationService` -> `AccountAvatarStorageGateway` -> `MinioService` -> `AccountRepository`

## 3. 文件结构详细说明

```text
account
├─ application
│  ├─ AccountCredentialApplicationService.java
│  ├─ AccountProfileApplicationService.java
│  ├─ AuthenticationApplicationService.java
│  ├─ PasswordResetApplicationService.java
│  ├─ RegistrationApplicationService.java
│  └─ VerificationCodeApplicationService.java
├─ controller
│  ├─ AccountProfileController.java
│  ├─ AuthController.java
│  └─ response
│     ├─ AuthorizeVO.java
│     └─ ProfileVO.java
├─ domain
│  ├─ model
│  │  └─ Account.java
│  ├─ repository
│  │  └─ AccountRepository.java
│  └─ service
│     ├─ AccountDomainService.java
│     ├─ PasswordPolicyService.java
│     └─ VerificationCodeDomainService.java
├─ infrastructure
│  ├─ cache
│  │  ├─ LoginThrottleCache.java
│  │  └─ VerificationCodeCache.java
│  ├─ messaging
│  │  └─ VerifyCodeSender.java
│  ├─ persistence
│  │  ├─ AccountRepositoryImpl.java
│  │  └─ mapper
│  │     └─ AccountMapper.java
│  ├─ security
│  │  ├─ AccountDetailsService.java
│  │  ├─ TokenIssuer.java
│  │  └─ TokenReader.java
│  └─ storage
│     └─ AccountAvatarStorageGateway.java
└─ docs
   └─ README.md
```

各目录职责说明：

- `application`：模块入口层，负责一个用例对应一个服务类
- `controller`：账户模块对外 HTTP 适配层
- `domain/model`：账户聚合根当前只有 `Account`
- `domain/repository`：定义账户持久化抽象
- `domain/service`：放密码校验、验证码校验、账户构造等业务规则
- `infrastructure/cache`：Redis 等缓存能力封装
- `infrastructure/messaging`：邮件验证码发送能力
- `infrastructure/persistence`：MyBatis Mapper 与仓储实现
- `infrastructure/security`：Spring Security 适配与 JWT 发放/解析
- `infrastructure/storage`：头像上传到对象存储的网关适配

## 4. 当前实现特点

- 认证入口同时存在 Spring Security 过滤链和业务应用服务，控制流不完全在 `controller`
- 账户基础信息与认证信息仍存放在同一张 `account` 表中
- 头像上传直接依赖存储模块，模块边界已经比旧版清晰，但后续仍可继续拆分成更明确的账户资料子域
