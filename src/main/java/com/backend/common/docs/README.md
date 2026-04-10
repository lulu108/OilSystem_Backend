# Common 模块说明

## 1. 模块定位与架构

`common` 模块不是业务模块，而是整个后端的公共基础设施层，负责全局配置、统一响应、安全过滤链和工具类。

这个模块本身不承载单独业务用例，但支撑所有模块运行。结构分为：

- `config`：Spring 基础 Bean、异步、MyBatis、RabbitMQ、Web 等配置
- `response`：统一接口返回结构
- `security`：JWT、Spring Security、跨域处理
- `util`：通用常量和工具函数

整体职责位置如下：

```text
业务模块(controller/application)
  -> common.response.Result
  -> common.security.SecurityConfiguration / JwtAuthorizeFilter
  -> common.config 中注册的 Bean
  -> Spring 基础设施
```

## 2. 现有接口与功能

当前 `common` 模块没有独立对外 HTTP Controller。

它对系统提供的是横切能力：

- 统一返回：`Result`
- 安全鉴权：`SecurityConfiguration`、`JwtAuthorizeFilter`、`JwtUtils`
- 跨域处理：`CorsFilter`
- Spring Bean 配置：`RestTemplate`、异步线程池、MyBatis Plus、RabbitMQ 等
- 通用工具：限流/流程工具、JSON 工具、常量定义

## 3. 文件结构详细说明

```text
common
├─ config
│  ├─ AsyncConfig.java
│  ├─ MybatisPlusConfig.java
│  ├─ Neo4jConfig.java
│  ├─ RabbitConfiguration.java
│  ├─ RestTemplateConfig.java
│  └─ WebConfiguration.java
├─ response
│  └─ Result.java
├─ security
│  ├─ CorsFilter.java
│  ├─ JwtAuthorizeFilter.java
│  ├─ JwtUtils.java
│  └─ SecurityConfiguration.java
├─ util
│  ├─ Const.java
│  ├─ FlowUtils.java
│  └─ JsonUtil.java
└─ docs
   └─ README.md
```

各目录职责说明：

- `config`：注册全局共享配置，供其他模块自动注入使用
- `response`：定义统一响应协议，避免各模块返回结构不一致
- `security`：集中处理登录放行、JWT 校验、未授权响应、跨域
- `util`：放无明显业务归属的基础工具类

## 4. 当前实现特点

- `Neo4jConfig` 仍然保留，但你当前确认项目主流程并未真正使用 Neo4j
- 安全配置集中在 `common.security`，因此认证控制流横跨 `common` 与 `account`
- 这个模块后续如果继续演进，适合保持“只放横切能力，不放业务逻辑”的边界
