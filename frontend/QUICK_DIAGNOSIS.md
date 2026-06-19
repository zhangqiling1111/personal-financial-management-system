# 快速诊断 - 用户信息丢失问题

## 3分钟快速修复

### 步骤1：打开浏览器控制台
按 `F12` 打开开发者工具，切换到 **Console** 标签

### 步骤2：登录并查看响应
1. 访问 `http://localhost:3000/login`
2. 输入用户名和密码登录
3. 在Console中查看日志：`登录响应: {...}`

### 步骤3：检查响应中是否有userId

**如果看到**：
```
登录响应: {token: "...", userId: 1, username: "admin1", ...}
```
✓ 后端正确返回了userId，问题已解决！

**如果看到**：
```
登录响应: {token: "...", user: {id: 1, username: "admin1"}, ...}
```
✓ 后端返回了嵌套的user对象，前端已支持，问题已解决！

**如果看到**：
```
登录响应: {token: "..."}
```
✗ 后端没有返回userId，需要修改后端代码

### 步骤4：验证localStorage
在Console中执行：
```javascript
console.log('userId:', localStorage.getItem('userId'))
```

**如果看到**：
```
userId: 1
```
✓ 用户信息已正确保存！

**如果看到**：
```
userId: null
```
✗ 用户信息未保存，需要检查后端返回的数据格式

---

## 如果后端没有返回userId

### 方案A：修改后端代码（推荐）

使用 `AuthController_EXAMPLE.java` 中的代码更新你的后端登录接口，确保返回：
```json
{
  "token": "...",
  "userId": 1,
  "username": "admin1",
  "realName": "管理员",
  "email": "admin@example.com"
}
```

### 方案B：临时测试（不推荐用于生产）

在浏览器Console中手动设置：
```javascript
localStorage.setItem('userId', '1')
localStorage.setItem('token', 'test-token')
```

然后访问 `/loans` 测试

---

## 验证修复成功

1. 登录后访问 `/loans`
2. 不应该看到 "用户信息丢失" 的警告
3. 应该看到借贷记录表格
4. 打开Console，应该看到：
   ```
   [API Request] GET /api/loans/user/1
   [API Response] 200 [...]
   借贷记录响应: [...]
   ```

---

## 如果还有问题

### 问题1：登录失败
- 检查用户名和密码是否正确
- 检查后端服务是否启动
- 查看Console中的错误信息

### 问题2：登录成功但userId仍为null
- 检查后端返回的JSON格式
- 确认字段名是否为 `userId` 或 `user.id`
- 如果是其他字段名，需要修改前端代码

### 问题3：借贷记录仍为空
- 确认数据库中有用户ID为1的借贷记录
- 执行SQL查询：`SELECT * FROM loan_record WHERE user_id = 1;`
- 如果没有数据，执行 `INSERT_TEST_LOAN_DATA.sql`

---

## 完整的修复流程

```
1. 检查后端登录API返回的数据
   ↓
2. 确保返回了userId字段
   ↓
3. 前端自动保存到localStorage
   ↓
4. 访问/loans时自动读取userId
   ↓
5. 发送API请求获取借贷记录
   ↓
6. 显示数据
```

---

## 需要帮助？

在Console中执行以下命令获取诊断信息：

```javascript
// 1. 检查localStorage
console.log('=== localStorage ===')
console.log('token:', localStorage.getItem('token'))
console.log('userId:', localStorage.getItem('userId'))
console.log('username:', localStorage.getItem('username'))

// 2. 检查最近的API请求
console.log('=== 打开Network标签查看API请求 ===')

// 3. 手动测试API
import { getLoans } from './src/api/loan.js'
getLoans(1).then(res => console.log('借贷记录:', res))
```

将输出结果告诉我，我可以帮你快速定位问题！
