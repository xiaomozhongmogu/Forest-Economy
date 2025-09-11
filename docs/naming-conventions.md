# 命名规范

为了保持前后端代码命名的一致性，制定以下规范：

## 通用原则
- 变量与函数使用 `camelCase`。
- 类、组件、枚举使用 `PascalCase`。
- 常量使用全部大写加下划线 `SNAKE_CASE`。

## 前端

### API 函数
- 调用后端接口的函数统一以动词开头，以资源名中间，并以 `Api` 结尾，例如 `getUserPageApi`、`createPlotApi`。
- 动词使用 `get`、`create`、`update`、`delete` 等 RESTful 描述。
- 文件名与导出的函数保持一致，例如 `src/api/user.js` 中导出 `getUserPageApi`。

### 组件与组合式函数
- Vue 组件文件使用 `kebab-case` 文件名，如 `user-profile.vue`。
- 组合式函数以 `use` 前缀，例如 `useChatHistory`。

## 后端

### 控制器与服务
- 方法命名使用 `camelCase`，并使用 `get`、`create`、`update`、`delete` 等动词前缀，例如 `createConversation`、`deleteUser`。
- 接口中使用的类以名词结尾，如 `UserService`、`ChatController`。
- 变量名力求语义化，避免缩写。

### 数据库实体
- Java 实体类使用 `PascalCase`，字段使用 `camelCase`。

## 文件与目录
- 前端目录使用 `kebab-case`。
- 后端包名使用小写并遵循 Java 包命名规则。

遵循上述约定，可以提升代码可读性并降低维护成本。
