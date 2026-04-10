# Vue.js 前端编码规范

## 1. 命名规范

### 1.1 文件和文件夹名称
- 使用 **kebab-case** (小写 + 连字符)
- 示例：`data-analysis.vue`, `detect-history.vue`, `user-service.js`
- Vue 单文件组件使用 `.vue` 扩展名

### 1.2 组件名称
- **PascalCase** (大驼峰)
- 文件名与组件名一致
- 示例：`DataAnalysis.vue`, `DetectHistory.vue`, `LoginView.vue`
- 在模板中使用 kebab-case：`<data-analysis />`, `<detect-history />`

### 1.3 变量名
- **camelCase** (小驼峰)
- 见名知意，避免缩写
- 示例：`userData`, `isLoading`, `submitForm`, `detectResult`

### 1.4 常量名
- **SCREAMING_SNAKE_CASE** (全大写 + 下划线)
- 置于文件顶部或专门的常量文件中
- 示例：
```javascript
const MAX_RETRY_COUNT = 3;
const DEFAULT_PAGE_SIZE = 10;
const API_BASE_URL = 'http://api.example.com';
const ERROR_MESSAGES = {
  NETWORK_ERROR: 'Network connection failed',
  VALIDATION_ERROR: 'Input validation failed'
};
```

### 1.5 方法和函数名
- **camelCase** (小驼峰)
- 使用动词作为前缀
- 示例：`handleClick()`, `fetchData()`, `validateForm()`, `submitDetection()`
- 常见前缀：
  - `get*`: 获取
  - `set*`: 设置
  - `handle*`: 处理事件
  - `fetch*`: 获取数据
  - `submit*`: 提交
  - `validate*`: 验证
  - `is*` 或 `has*`: 布尔返回

### 1.6 Vue 相关命名
- **Data 属性**: camelCase
- **Props**: camelCase（定义）、kebab-case（使用）
- **Events**: kebab-case
- **Methods**: camelCase
- **Computed**: camelCase
- **Watch**: camelCase

示例：
```javascript
export default {
  name: 'DataAnalysis',
  props: {
    userInfo: Object,
    submitData: Function
  },
  data() {
    return {
      isLoading: false,
      formData: {}
    };
  },
  computed: {
    isFormValid() { /* ... */ }
  },
  methods: {
    handleSubmit() { /* ... */ },
    fetchAnalysisData() { /* ... */ }
  }
}
```

## 2. 代码格式规范

### 2.1 缩进
- 使用 **2 个空格** 缩进（Vue 项目标准）
- 禁止使用 Tab 字符
- IDE 配置：
  ```json
  {
    "editor.tabSize": 2,
    "editor.insertSpaces": true,
    "editor.detectIndentation": false
  }
  ```

### 2.2 行宽
- 单行代码不超过 **100 个字符**
- 过长代码进行适当换行和缩进
- 示例：
```javascript
// 推荐：长行进行换行
const result = processData(data)
  .then(response => transformResponse(response))
  .then(data => saveToState(data))
  .catch(error => handleError(error));

// 不推荐：超长单行
const result = processData(data).then(response => transformResponse(response)).then(data => saveToState(data)).catch(error => handleError(error));
```

### 2.3 空行规范
- **类/组件** 内部：逻辑块之间空一行
- **方法/函数** 之间：空两行
- **导入语句** 后面：空一行
- **模板** 中逻辑块之间：空一行

示例：
```javascript
import axios from 'axios';
import { format } from 'date-fns';

const API_URL = 'http://api.example.com';
const DEFAULT_TIMEOUT = 5000;

export default {
  name: 'DataAnalysis',

  data() {
    return {
      isLoading: false,
      chartData: []
    };
  },


  methods: {
    async fetchData() {
      this.isLoading = true;
      try {
        const response = await this.getAnalysisData();
        this.chartData = response;
      } catch (error) {
        this.handleError(error);
      } finally {
        this.isLoading = false;
      }
    },


    handleError(error) {
      console.error('Data fetch failed:', error);
    }
  }
};
```

### 2.4 空格规范
- **二元运算符** 两侧各加一个空格
- **三元运算符** 两侧各加一个空格
- **逗号** 后加一个空格
- **冒号** 后加一个空格
- **大括号** 前后加空格

示例：
```javascript
// 推荐
const result = (a + b) * c;
const name = isAdmin ? 'Administrator' : 'User';
const users = ['Alice', 'Bob', 'Charlie'];
const config = { host: 'localhost', port: 8080 };

// 不推荐
const result=(a+b)*c;
const name=isAdmin?'Administrator':'User';
const users=['Alice','Bob','Charlie'];
const config={host:'localhost',port:8080};
```

### 2.5 引号规范
- 优先使用 **单引号** `'`
- 模板字符串使用 **反引号** `` ` ``
- HTML 属性中使用双引号 `"`

示例：
```javascript
// 推荐
const message = 'Hello, World!';
const template = `User: ${name}`;
const html = '<div class="container"></div>';

// 不推荐
const message = "Hello, World!";
const template = 'User: ' + name;
```

### 2.6 分号规范
- 每个语句末尾 **必须** 加分号
- 不依赖 ASI (Automatic Semicolon Insertion)

示例：
```javascript
// 推荐
const name = 'John';
const greeting = `Hello, ${name}`;
const result = getData();

// 不推荐
const name = 'John'
const greeting = `Hello, ${name}`
const result = getData()
```

## 3. Vue 组件规范

### 3.1 组件结构
组件应按以下顺序组织：

```vue
<template>
  <!-- HTML 模板 -->
</template>

<script>
// 1. 导入
import axios from 'axios';
import { formatDate } from '@/utils/date';

// 2. 导出组件
export default {
  name: 'ComponentName',
  
  // 3. 注册其他组件
  components: {
    ChildComponent
  },

  // 4. Props
  props: {
    modelValue: {
      type: String,
      default: ''
    }
  },

  // 5. 数据
  data() {
    return {
      isLoading: false,
      items: []
    };
  },

  // 6. 计算属性
  computed: {
    filteredItems() {
      return this.items.filter(item => item.active);
    }
  },

  // 7. 侦听器
  watch: {
    modelValue(newVal) {
      this.handleValueChange(newVal);
    }
  },

  // 8. 生命周期钩子（按调用顺序）
  beforeCreate() {},
  created() {},
  beforeMount() {},
  mounted() {
    this.loadData();
  },
  beforeUpdate() {},
  updated() {},
  beforeUnmount() {},
  unmounted() {},

  // 9. 方法
  methods: {
    async loadData() {
      this.isLoading = true;
      try {
        this.items = await this.fetchItems();
      } finally {
        this.isLoading = false;
      }
    },

    async fetchItems() {
      return await axios.get('/api/items');
    },

    handleValueChange(value) {
      this.$emit('update:modelValue', value);
    }
  }
};
</script>

<style scoped>
/* 组件特定的样式 */
</style>
```

### 3.2 Props 定义规范
```javascript
// 推荐：详细定义
props: {
  status: {
    type: String,
    required: true,
    validator(value) {
      return ['pending', 'completed', 'failed'].includes(value);
    }
  },
  maxRetry: {
    type: Number,
    default: 3
  },
  onSubmit: {
    type: Function,
    required: true
  }
}

// 不推荐：简洁但不清晰
props: ['status', 'maxRetry', 'onSubmit']
```

### 3.3 数据与计算属性
```javascript
// 推荐
data() {
  return {
    isLoading: false,
    userData: null,
    errorMessage: ''
  };
},

computed: {
  hasError() {
    return this.errorMessage.length > 0;
  },

  displayName() {
    return this.userData ? this.userData.name : 'Unknown';
  }
}

// 不推荐
data() {
  return {
    loading: false,
    user: null,
    error: ''
  };
}
```

### 3.4 Methods 规范
```javascript
methods: {
  // 事件处理
  handleClick() {
    this.submitForm();
  },

  // 异步操作
  async submitForm() {
    try {
      this.isLoading = true;
      const response = await this.sendRequest();
      this.handleSuccess(response);
    } catch (error) {
      this.handleError(error);
    } finally {
      this.isLoading = false;
    }
  },

  // 辅助方法
  handleSuccess(data) {
    this.$message.success('Operation successful');
    this.$emit('success', data);
  },

  handleError(error) {
    this.$message.error(error.message);
    this.errorMessage = error.message;
  }
}
```

## 4. 模板规范

### 4.1 模板基本规则
```vue
<template>
  <!-- 使用 kebab-case 引入组件 -->
  <div class="container">
    <!-- 属性值始终使用双引号 -->
    <input 
      v-model="formData.username"
      type="text"
      placeholder="Enter username"
    >

    <!-- v-if / v-show 的顺序在前 -->
    <div v-if="isLoading" class="loading">Loading...</div>
    
    <!-- v-for 循环缩进清晰 -->
    <div v-for="item in items" :key="item.id" class="item">
      {{ item.name }}
    </div>

    <!-- 事件处理使用小驼峰 -->
    <button @click="handleSubmit">Submit</button>
  </div>
</template>
```

### 4.2 条件渲染
```vue
<!-- 推荐：v-if 用于初始化不展示 -->
<div v-if="isReady">Content</div>

<!-- 推荐：v-show 用于频繁切换 -->
<div v-show="isVisible">Content</div>

<!-- 推荐：使用 template 包装多个元素 -->
<template v-if="hasError">
  <p class="error">Error occurred</p>
  <button @click="retry">Retry</button>
</template>

<!-- 不推荐：复杂逻辑直接在模板中 -->
<div v-if="items && items.length > 0 && items[0].status === 'active'">
  ...
</div>
```

### 4.3 列表渲染
```vue
<!-- 推荐：始终提供 key，使用唯一标识符 -->
<div v-for="item in items" :key="item.id" class="item">
  {{ item.name }}
</div>

<!-- 推荐：访问索引时的用法 -->
<div v-for="(item, index) in items" :key="item.id">
  {{ index }}: {{ item.name }}
</div>

<!-- 不推荐：使用 index 作为 key -->
<div v-for="(item, index) in items" :key="index">
  {{ item.name }}
</div>

<!-- 不推荐：没有 key -->
<div v-for="item in items">
  {{ item.name }}
</div>
```

### 4.4 事件处理
```vue
<!-- 推荐：内联处理简单逻辑 -->
<button @click="isVisible = !isVisible">Toggle</button>

<!-- 推荐：复杂逻辑委托给方法 -->
<button @click="handleComplexLogic">Submit</button>

<!-- 推荐：使用事件修饰符 -->
<input @keyup.enter="handleEnter">
<form @submit.prevent="handleSubmit">

<!-- 不推荐：复杂逻辑在模板中 -->
<button @click="data = transformData(data); isLoading = true; sendRequest()">
  Submit
</button>
```

### 4.5 属性绑定
```vue
<!-- 推荐：使用动态属性 -->
<div :class="{ active: isActive, 'is-disabled': isDisabled }">
  Content
</div>

<div :style="{ color: textColor, fontSize: fontSize + 'px' }">
  Content
</div>

<!-- 推荐：使用计算属性处理复杂逻辑 -->
<div :class="computedClasses">Content</div>

<!-- 不推荐：在属性中进行复杂计算 -->
<div :class="{ active: items.filter(x => x.active).length > 0 }">
  Content
</div>
```

## 5. JavaScript 规范

### 5.1 变量声明
```javascript
// 推荐：使用 const 为默认选择
const maxRetries = 3;

// 当需要重新赋值时使用 let
let currentIndex = 0;
currentIndex++;

// 不推荐：避免使用 var
var userName = 'John';

// 推荐：一起声明相关的变量
const firstName = 'John';
const lastName = 'Doe';

// 不推荐：分散声明
const firstName = 'John';
// ... 其他代码
const lastName = 'Doe';
```

### 5.2 箭头函数
```javascript
// 推荐：简单表达式省略大括号
const double = x => x * 2;

// 推荐：多个参数使用括号
const add = (a, b) => a + b;

// 推荐：函数体多行使用大括号
const process = (data) => {
  const result = transform(data);
  return validate(result);
};

// 推荐：匿名函数中使用箭头函数
items.map(item => item.name);
items.filter(item => item.active);

// 不推荐：单参数不必要的括号
const double = (x) => x * 2;
```

### 5.3 对象和数组
```javascript
// 推荐：对象字面量写法
const user = {
  name: 'John',
  age: 30,
  email: 'john@example.com'
};

// 推荐：对象解构
const { name, email } = user;

// 推荐：数组解构
const [first, second, ...rest] = items;

// 推荐：扩展运算符
const newUser = { ...user, age: 31 };
const allItems = [...items1, ...items2];

// 推荐：简写属性
const name = 'John';
const email = 'john@example.com';
const user = { name, email };

// 不推荐：冗余写法
const user = {
  name: name,
  email: email
};
```

### 5.4 字符串处理
```javascript
// 推荐：使用模板字符串
const greeting = `Hello, ${name}!`;
const message = `
  Line 1
  Line 2
`;

// 推荐：长字符串分段
const text = 'This is a very long string that '
  + 'continues on multiple lines '
  + 'for better readability';

// 不推荐：字符串拼接
const greeting = 'Hello, ' + name + '!';
```

### 5.5 异步操作
```javascript
// 推荐：async/await
async function fetchData() {
  try {
    const response = await axios.get('/api/data');
    return response.data;
  } catch (error) {
    console.error('Failed to fetch data:', error);
    throw error;
  }
}

// 推荐：Promise 链式调用
getData()
  .then(response => processResponse(response))
  .then(data => saveData(data))
  .catch(error => handleError(error))
  .finally(() => cleanup());

// 不推荐：嵌套回调（回调地狱）
getData((error, data) => {
  if (error) {
    handleError(error);
  } else {
    processData(data, (err, result) => {
      // ...
    });
  }
});
```

### 5.6 条件语句
```javascript
// 推荐：简洁的条件表达式
if (isActive) {
  handleActive();
}

// 推荐：三元运算符用于简单赋值
const status = isActive ? 'active' : 'inactive';

// 推荐：使用逻辑运算符的短路求值
const config = userConfig || defaultConfig;
const name = user && user.profile && user.profile.name;

// 推荐：提前返回减少嵌套
function validate(data) {
  if (!data) {
    return false;
  }
  if (!data.name) {
    return false;
  }
  return true;
}

// 不推荐：复杂的三元嵌套
const status = isActive ? (isAdmin ? 'admin' : 'user') : (isBanned ? 'banned' : 'guest');

// 不推荐：过深的嵌套
if (data) {
  if (data.valid) {
    if (data.items.length > 0) {
      // ...
    }
  }
}
```

## 6. 注释规范

### 6.1 注释原则
- 写有意义的注释，解释"为什么"而不是"是什么"
- 不要重复代码本身能表达的内容
- 定期检查和更新注释

### 6.2 单行注释
```javascript
// 推荐：解释复杂逻辑或业务原因
// 根据用户权限过滤列表项，权限级别为 0 表示无权限
const filtered = items.filter(item => item.level > userLevel);

// 推荐：标记 TODO 或 FIXME
// TODO: 完成用户认证功能
// FIXME: 修复内存泄漏问题

// 不推荐：重复代码含义
let count = 0; // 设置 count 为 0
```

### 6.3 多行注释
```javascript
/**
 * 检查用户是否有权限执行操作
 * @param {Object} user - 用户对象
 * @param {string} user.id - 用户 ID
 * @param {Array} user.roles - 用户角色数组
 * @param {string} operation - 要执行的操作
 * @returns {boolean} 是否有权限
 */
function hasPermission(user, operation) {
  return user.roles.includes('admin') || 
         user.permissions.includes(operation);
}
```

### 6.4 组件注释
```vue
<script>
/**
 * 数据分析组件
 * 用于展示数据统计和分析结果
 * 
 * Props:
 * - data: 要分析的数据数组
 * - config: 配置对象，用于自定义图表样式
 * 
 * Events:
 * - export: 导出数据
 * - refresh: 刷新数据
 */
export default {
  name: 'DataAnalysis',
  props: {
    data: Array,
    config: Object
  }
}
</script>
```

## 7. 文件规范

### 7.1 文件组织结构
```
src/
├── components/          # 可复用组件
│   ├── common/         # 通用组件
│   │   ├── Button.vue
│   │   └── Modal.vue
│   ├── layout/         # 布局组件
│   │   ├── Header.vue
│   │   └── Sidebar.vue
│   └── features/       # 功能组件
│       ├── DataAnalysis.vue
│       └── DetectHistory.vue
├── views/              # 页面级组件
│   ├── LoginView.vue
│   └── MainView.vue
├── router/             # 路由配置
│   └── index.js
├── store/              # 状态管理（如使用 Vuex）
│   ├── index.js
│   └── modules/
├── utils/              # 工具函数
│   ├── request.js      # API 请求
│   ├── date.js         # 日期工具
│   └── validators.js   # 验证工具
├── api/                # API 调用
│   ├── user.js
│   └── detection.js
├── assets/             # 静态资源
│   ├── images/
│   ├── icons/
│   └── styles/
├── App.vue
└── main.js
```

### 7.2 单文件组件大小
- 单个组件不超过 400 行代码
- 如超过 400 行，考虑拆分为子组件或提取逻辑
- 复杂业务逻辑提取到 utils 或 composables

### 7.3 文件命名
- 组件文件：PascalCase（如 `DataAnalysis.vue`）
- 工具文件：camelCase（如 `dateUtils.js`）
- 配置文件：camelCase（如 `apiConfig.js`）
- 常量文件：camelCase（如 `constants.js`）

## 8. 最佳实践

### 8.1 组件设计
```javascript
// 推荐：单一职责原则
// DataDisplay.vue - 只负责展示数据
export default {
  props: ['data'],
  template: '<div>{{ data }}</div>'
}

// 推荐：使用 Props 和 Events 进行通信
export default {
  props: {
    modelValue: String
  },
  emits: ['update:modelValue'],
  methods: {
    updateValue(value) {
      this.$emit('update:modelValue', value);
    }
  }
}

// 不推荐：复杂逻辑混在组件中
export default {
  data() {
    return {
      rawData: [],
      formattedData: [],
      filtered: [],
      sorted: []
      // ... 还有很多其他数据和方法
    }
  }
}
```

### 8.2 API 请求模式
```javascript
// utils/request.js
import axios from 'axios';

const instance = axios.create({
  baseURL: process.env.VUE_APP_API_URL,
  timeout: 10000
});

instance.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => Promise.reject(error)
);

instance.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      // 处理未授权
    }
    return Promise.reject(error);
  }
);

export default instance;
```

### 8.3 状态管理
```javascript
// 推荐：使用组件本地状态管理简单数据
export default {
  data() {
    return {
      isVisible: false
    };
  }
}

// 推荐：对于复杂的全局状态，使用 Pinia 或 Vuex
// store/modules/user.js
export const useUserStore = defineStore('user', {
  state: () => ({
    currentUser: null,
    isLoading: false
  }),

  getters: {
    isLoggedIn: (state) => !!state.currentUser
  },

  actions: {
    async login(credentials) {
      this.isLoading = true;
      try {
        this.currentUser = await api.login(credentials);
      } finally {
        this.isLoading = false;
      }
    }
  }
});
```

### 8.4 避免常见错误
```javascript
// 不推荐：直接修改 Props
export default {
  props: ['user'],
  methods: {
    changeName() {
      this.user.name = 'New Name'; // 错误
    }
  }
}

// 推荐：通过 emit 通知父组件
export default {
  props: ['user'],
  methods: {
    changeName() {
      this.$emit('update:user', { ...this.user, name: 'New Name' });
    }
  }
}

// 不推荐：在模板中进行大量计算
<div>{{ items.map(x => x.name).filter(x => x.includes('a')).sort().join(', ') }}</div>

// 推荐：使用计算属性
computed: {
  processedItems() {
    return this.items
      .map(x => x.name)
      .filter(x => x.includes('a'))
      .sort()
      .join(', ');
  }
}
```

## 9. 代码检查工具配置

### 9.1 ESLint 配置
```javascript
// .eslintrc.js
module.exports = {
  root: true,
  env: {
    node: true,
    browser: true,
    es2021: true
  },
  extends: [
    'plugin:vue/vue3-essential',
    'eslint:recommended'
  ],
  parserOptions: {
    ecmaVersion: 2020,
    sourceType: 'module'
  },
  rules: {
    'semi': ['error', 'always'],
    'quotes': ['error', 'single'],
    'indent': ['error', 2],
    'comma-dangle': ['error', 'never'],
    'no-console': process.env.NODE_ENV === 'production' ? 'error' : 'warn',
    'no-unused-vars': 'warn',
    'vue/multi-word-component-names': 'off'
  }
};
```

### 9.2 Prettier 配置
```json
{
  "semi": true,
  "singleQuote": true,
  "tabWidth": 2,
  "trailingComma": "none",
  "printWidth": 100,
  "arrowParens": "always"
}
```

## 10. 性能优化规范

### 10.1 大列表优化
```javascript
// 推荐：使用虚拟滚动处理大列表
import { RecycleScroller } from 'vue-virtual-scroller';

export default {
  components: { RecycleScroller },
  template: `
    <recycle-scroller
      :items="items"
      :item-size="50"
      class="scroller"
    >
      <template v-slot="{ item }">
        <div>{{ item.name }}</div>
      </template>
    </recycle-scroller>
  `
}
```

### 10.2 懒加载
```javascript
// 推荐：组件懒加载
const HeavyComponent = () => import('./HeavyComponent.vue');

export default {
  components: { HeavyComponent }
}

// 推荐：路由懒加载
const routes = [
  {
    path: '/dashboard',
    component: () => import('@/views/Dashboard.vue')
  }
];
```

### 10.3 Computed vs Methods
```javascript
// 推荐：频繁访问的数据使用 computed（有缓存）
computed: {
  expensiveCalculation() {
    return this.items.filter(...).map(...).reduce(...);
  }
}

// 推荐：一次性操作使用 methods
methods: {
  exportData() {
    // 导出逻辑
  }
}
```

## 总结

遵循本规范的核心原则：
1. **一致性**: 整个项目保持一致的代码风格
2. **可读性**: 优先考虑代码的可读性和可维护性
3. **简洁性**: 避免不必要的复杂性
4. **性能**: 注意性能影响，特别是大列表和复杂计算
5. **团队协作**: 使用工具（ESLint、Prettier）强制执行规范
