# Java后端编码规范

## 1. 命名规范

### 1.1 包名
- 全小写，使用点分隔
- 域名倒序 + 项目名 + 模块名
- 示例：`com.backend.controller`, `com.backend.service.impl`

### 1.2 类名
- 大驼峰式 (PascalCase)
- 名词或名词短语
- 示例：`AccountController`, `DetectionService`, `UserVO`

### 1.3 接口名
- 大驼峰式 (PascalCase)
- 业务名称 + `Service` 结尾
- 示例：`AccountService`, `DetectionRecordService`, `DifyService`

### 1.4 方法名
- 小驼峰式 (camelCase)
- 动词或动词短语
- 示例：`getAccountById`, `submitDetectionTask`, `calculateTotal`

### 1.5 变量名
- 小驼峰式 (camelCase)
- 见名知意，避免缩写
- 示例：`accountNumber`, `taskName`, `totalAmount`

### 1.6 常量名
- 全大写，下划线分隔
- 静态常量使用 `static final` 修饰
- 示例：`MAX_RETRY_COUNT`, `DEFAULT_PAGE_SIZE`, `DATE_FORMAT_PATTERN`

### 1.7 参数名
- 小驼峰式 (camelCase)
- 见名知意
- 示例：`accountId`, `pageNum`, `pageSize`

## 2. 格式规范

### 2.1 缩进
- 使用4个空格缩进
- 禁止使用Tab字符
- IDE配置：设置Tab为4个空格

### 2.2 行宽
- 每行不超过120个字符
- 过长代码适当换行
- 示例：
```java
// 推荐写法
LambdaQueryWrapper<Account> queryWrapper = new LambdaQueryWrapper<>();
queryWrapper.eq(Account::getAccountNumber, accountNumber)
            .or()
            .eq(Account::getEmail, email)
            .ge(Account::getCreateTime, LocalDateTime.now().minusDays(7));
```

### 2.3 空行
- 逻辑块之间空一行
- 方法之间空两行
- 类成员之间空一行
- 示例：
```java
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Account getAccountById(Integer accountId) {
        // 实现
    }

    @Override
    public boolean updateAccount(Account account) {
        // 实现
    }
}
```

### 2.4 空格
- 运算符两侧各加一个空格
- 逗号后加一个空格
- 大括号前加一个空格
- 示例：
```java
// 推荐写法
int total = (count + pageSize - 1) / pageSize;
List<String> names = Arrays.asList("Alice", "Bob", "Charlie");

// 不推荐写法
int total=(count+pageSize-1)/pageSize;
List<String> names=Arrays.asList("Alice","Bob","Charlie");
```

## 3. 注释规范

### 3.1 类注释
- 使用Javadoc格式
- 统一格式：@author -> @version -> @description -> @since -> @see
- 包含类的功能、职责、设计思路
- 示例：
```java
/**
 * @author tyuou2
 * @version 1.0
 * {@code @description:} 账户控制器 - 处理用户账户相关的HTTP请求
 * 提供用户注册、登录、信息查询和修改等功能
 * 采用RESTful API设计，遵循HTTP协议规范
 * @since 2025
 * @see AccountService
 * @see Account
 */
@RestController
@RequestMapping("/api/account")
public class AccountController {
    // 实现
}
```

### 3.2 方法注释
- 使用Javadoc格式
- 统一格式：方法描述 -> 业务逻辑 -> @param -> @return -> @throws -> @see
- 包含方法的功能、业务规则、实现思路
- 示例1（简单方法）：
```java
/**
 * 根据用户id查询用户
 * 从数据库中获取指定ID的用户信息
 * 包含用户基本信息、角色权限等
 * @param accountId 用户ID，不能为空
 * @return 用户信息，不存在时返回null
 * @see Account
 */
Account getAccountById(Integer accountId);
```

- 示例2（复杂方法）：
```java
/**
 * 上传用户头像
 * 1. 验证文件格式和大小
 * 2. 生成唯一文件名
 * 3. 上传到MinIO存储
 * 4. 更新用户头像URL
 * @param accountId 用户ID，不能为空
 * @param file 用户上传的头像文件，支持JPG/PNG格式
 * @return 上传成功后的头像URL
 * @throws BusinessException 文件格式错误、大小超出限制或上传失败时抛出
 * @see MinioService
 * @see FileUtils
 */
String uploadAvatar(Integer accountId, MultipartFile file);
```

- 示例3（无参数方法）：
```java
/**
 * 获取当前登录用户信息
 * 从JWT令牌中解析用户ID，查询数据库获取用户信息
 * 用于身份验证和权限控制
 * @return 当前登录用户信息
 * @throws BusinessException 用户未登录或令牌无效时抛出
 * @see JwtUtils
 */
Account getCurrentUser();
```

### 3.3 字段注释
- 对所有非 trivial 字段进行注释
- 统一格式：字段描述 -> 业务规则 -> 约束说明
- 包含字段的用途、业务规则、数据库约束
- 示例：
```java
/**
 * 用户账号
 * 系统内唯一标识用户的账号，用于登录和显示
 * 由字母、数字和下划线组成，长度为6-20位
 * @see AccountValidator#validateAccountNumber
 */
@Column(name = "account_number", unique = true, nullable = false, length = 20)
private String accountNumber;

/**
 * 用户邮箱
 * 用于接收系统通知、密码重置和重要公告
 * 必须是有效的邮箱格式，系统会发送验证邮件
 * @see EmailValidator#validateEmail
 */
@Column(name = "email", unique = true, length = 50)
private String email;

/**
 * 用户状态
 * 0: 正常, 1: 禁用, 2: 待激活
 * 新注册用户默认状态为2（待激活）
 * @see AccountStatusEnum
 */
@Column(name = "status", nullable = false, columnDefinition = "int default 2")
private Integer status;
```

### 3.4 行注释
- 使用 `//` 进行单行注释
- 注释与代码之间空一个空格
- 用于解释复杂逻辑、算法或非直观的代码
- 示例：
```java
// 计算总页数，向上取整
// 公式：(总记录数 + 每页大小 - 1) / 每页大小
int totalPages = (total + pageSize - 1) / pageSize;

// 处理特殊情况：当总记录数为0时，返回1页
if (total == 0) {
    totalPages = 1;
}
```

### 3.5 块注释
- 使用 `/* ... */` 进行多行注释
- 用于注释复杂代码块、业务规则或算法说明
- 包含输入输出、业务规则、实现思路
- 示例：
```java
/*
 * 批量插入用户数据
 * 业务规则：
 * 1. 验证数据合法性（账号、邮箱唯一性）
 * 2. 分批次插入，每批次100条
 * 3. 处理插入结果，记录成功和失败数量
 * 4. 失败时回滚整个批次
 * 输入：用户列表
 * 输出：插入结果（成功数、失败数、失败原因）
 */
public BatchResult batchInsertUsers(List<Account> users) {
    // 实现
}
```

## 4. 代码结构规范

### 4.1 类结构
- 类成员顺序：静态常量 -> 成员变量 -> 构造方法 -> 静态方法 -> 实例方法
- 示例：
```java
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {
    // 静态常量
    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);
    private static final int MAX_RETRY_COUNT = 3;

    // 成员变量
    @Autowired
    private PasswordEncoder passwordEncoder;

    // 构造方法
    public AccountServiceImpl() {
        // 实现
    }

    // 静态方法
    public static String encryptPassword(String password) {
        // 实现
    }

    // 实例方法
    @Override
    public Account getAccountById(Integer accountId) {
        // 实现
    }
}
```

### 4.2 方法结构
- 方法内逻辑顺序：参数验证 -> 业务逻辑 -> 返回结果
- 避免过长方法，超过50行考虑拆分
- 示例：
```java
public Result<Account> login(String username, String password) {
    // 参数验证
    if (StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
        return Result.error("用户名或密码不能为空");
    }

    // 业务逻辑
    Account account = accountService.findByUsername(username);
    if (account == null || !passwordEncoder.matches(password, account.getPassword())) {
        return Result.error("用户名或密码错误");
    }

    // 返回结果
    String token = jwtUtils.generateToken(account);
    return Result.success(new LoginVO(token, account));
}
```

## 5. 异常处理规范

### 5.1 异常分类
- **业务异常**：`BusinessException` - 处理业务逻辑错误
- **系统异常**：`SystemException` - 处理系统级错误
- **参数异常**：`IllegalArgumentException` - 处理参数错误

### 5.2 异常处理
- 捕获具体异常，避免捕获 `Exception`
- 记录异常日志，包含异常信息和堆栈
- 向上抛出或返回错误结果
- 示例：
```java
try {
    accountService.save(account);
} catch (DuplicateKeyException e) {
    log.error("账号已存在: {}", account.getAccountNumber(), e);
    throw new BusinessException("账号已存在");
} catch (SQLException e) {
    log.error("数据库操作失败", e);
    throw new SystemException("数据库操作失败");
}
```

### 5.3 全局异常处理
- 使用 `@RestControllerAdvice` 实现全局异常处理
- 示例：
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(SystemException.class)
    public Result<Void> handleSystemException(SystemException e) {
        log.error("系统异常", e);
        return Result.error("系统异常，请稍后重试");
    }
}
```

## 6. 日志规范

### 6.1 日志框架
- 使用SLF4J作为日志门面
- 使用Logback作为日志实现

### 6.2 日志级别
- `ERROR`：记录错误信息，影响业务流程
- `WARN`：记录警告信息，不影响业务流程
- `INFO`：记录重要业务操作
- `DEBUG`：记录调试信息，开发环境使用
- `TRACE`：记录详细跟踪信息，生产环境禁用

### 6.3 日志使用
- 类级别声明日志对象
- 日志消息使用占位符 `{}`
- 示例：
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

private static final Logger log = LoggerFactory.getLogger(AccountController.class);

// 错误日志
log.error("用户登录失败: {}", username, e);

// 信息日志
log.info("用户登录成功: {}", username);

// 调试日志
log.debug("查询用户信息: {}", id);
```

## 7. 架构规范

### 7.1 分层架构
- **Controller层**：处理HTTP请求，参数验证，调用Service层
- **Service层**：处理业务逻辑，调用Mapper层
- **Mapper层**：处理数据库操作
- **Entity层**：数据库表映射实体
- **DTO层**：数据传输对象
- **VO层**：视图对象

### 7.2 依赖关系
- Controller → Service → Mapper → Database
- 禁止跨层调用
- 示例：
```java
// 推荐写法
@RestController
public class AccountController {
    @Autowired
    private IAccountService accountService;
    
    // 实现
}

// 不推荐写法
@RestController
public class AccountController {
    @Autowired
    private AccountMapper accountMapper; // 直接依赖Mapper层
    
    // 实现
}
```

### 7.3 接口与实现分离
- 业务逻辑定义接口，实现类单独存放
- 示例：
```java
// 接口
public interface IAccountService {
    Account getAccountById(Integer id);
}

// 实现类
@Service
public class AccountServiceImpl implements IAccountService {
    @Override
    public Account getAccountById(Integer id) {
        // 实现
    }
}
```

## 8. 安全规范

### 8.1 输入验证
- 对所有外部输入进行验证
- 使用 `@Valid` 或 `@Validated` 进行参数验证
- 示例：
```java
@PostMapping("/register")
public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
    // 实现
}
```

### 8.2 密码处理
- 使用BCrypt或Argon2进行密码加密
- 禁止明文存储密码
- 示例：
```java
String encryptedPassword = passwordEncoder.encode(rawPassword);
boolean matches = passwordEncoder.matches(rawPassword, encryptedPassword);
```

### 8.3 SQL注入防护
- 使用参数化查询
- 禁止拼接SQL语句
- 示例：
```java
// 推荐写法
Account account = accountMapper.selectById(id);

// 不推荐写法
String sql = "SELECT * FROM account WHERE id = " + id;
Account account = accountMapper.selectBySql(sql);
```

## 9. 性能规范

### 9.1 缓存使用
- 对热点数据使用缓存
- 合理设置缓存过期时间
- 示例：
```java
@Cacheable(value = "account", key = "#id")
public Account getAccountById(Integer id) {
    return accountMapper.selectById(id);
}
```

### 9.2 批量操作
- 对大量数据使用批量操作
- 示例：
```java
accountService.saveBatch(userList, 100); // 每次插入100条
```

### 9.3 资源释放
- 使用try-with-resources自动释放资源
- 示例：
```java
try (Connection connection = dataSource.getConnection()) {
    // 数据库操作
} catch (SQLException e) {
    // 异常处理
}
```

## 10. 测试规范

### 10.1 单元测试
- 编写单元测试覆盖核心业务逻辑
- 使用JUnit 5 + Mockito
- 示例：
```java
@SpringBootTest
public class AccountServiceTest {
    @Autowired
    private IAccountService accountService;
    
    @Test
    public void testGetAccountById() {
        Account account = accountService.getAccountById(1);
        assertNotNull(account);
    }
}
```

### 10.2 集成测试
- 测试模块间交互
- 测试数据库操作
- 示例：
```java
@SpringBootTest
public class DatabaseConnectionTest {
    @Autowired
    private DataSource dataSource;
    
    @Test
    public void testConnection() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertNotNull(connection);
        }
    }
}
```