# 用户信息存储 - 完整指南

## 问题诊断

前端显示：**"用户信息丢失，使用默认用户ID: 1"**

原因：登录后 `localStorage` 中没有保存 `userId`

---

## 解决方案

### 第一步：检查后端登录API返回的数据

在浏览器中测试登录API：

```bash
# 使用curl测试
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin1","password":"123456"}'
```

**预期返回格式**（至少包含以下字段之一）：
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "admin1",
  "realName": "管理员",
  "email": "admin@example.com"
}
```

### 第二步：确保后端返回userId

如果后端没有返回 `userId`，需要修改后端代码。

使用 `AuthController_EXAMPLE.java` 作为参考，确保登录接口返回：
- `token` - 认证令牌
- `userId` - 用户ID（**必须**）
- `username` - 用户名
- `realName` - 真实姓名
- `email` - 邮箱

### 第三步：前端已自动处理多种格式

前端 `Login.vue` 已经更新，支持多种后端返回格式：

```javascript
// 格式1：直接返回userId
if (res.userId) {
  localStorage.setItem('userId', res.userId)
}

// 格式2：嵌套在user对象中
else if (res.user?.id) {
  localStorage.setItem('userId', res.user.id)
}

// 格式3：嵌套在data对象中
else if (res.data?.userId) {
  localStorage.setItem('userId', res.data.userId)
}

// 格式4：嵌套在data.user中
else if (res.data?.user?.id) {
  localStorage.setItem('userId', res.data.user.id)
}
```

---

## 验证步骤

### 步骤1：检查登录响应
1. 打开浏览器 F12
2. 切换到 **Console** 标签
3. 登录
4. 查看日志输出：`登录响应: {...}`
5. 确认响应中包含 `userId` 或 `user.id`

### 步骤2：检查localStorage
在浏览器控制台执行：
```javascript
console.log('token:', localStorage.getItem('token'))
console.log('userId:', localStorage.getItem('userId'))
console.log('username:', localStorage.getItem('username'))
```

应该看到类似输出：
```
token: eyJhbGciOiJIUzI1NiJ9...
userId: 1
username: admin1
```

### 步骤3：验证借贷管理页面
1. 登录成功后访问 `/loans`
2. 不应该再看到 "用户信息丢失" 的警告
3. 应该正确加载用户的借贷记录

---

## 常见问题

### Q: 登录后还是显示"用户信息丢失"？

**原因1：后端没有返回userId**
- 检查后端登录API的返回值
- 使用 `AuthController_EXAMPLE.java` 更新后端代码

**原因2：前端没有正确解析响应**
- 打开浏览器控制台
- 查看 "登录响应" 日志
- 检查响应中的字段名是否与前端代码匹配

**原因3：localStorage被禁用**
- 检查浏览器隐私设置
- 尝试使用无痕模式打开

### Q: 如何手动设置userId进行测试？

在浏览器控制台执行：
```javascript
localStorage.setItem('userId', '1')
localStorage.setItem('token', 'test-token')
```

然后刷新页面访问 `/loans`

### Q: userId应该存储在哪里？

**当前方案：localStorage**
- 优点：简单易用，跨页面共享
- 缺点：刷新页面后需要重新登录

**更好的方案：Pinia状态管理**
- 优点：更安全，更易维护
- 缺点：需要额外配置

---

## 改进方案：使用Pinia存储用户信息

### 步骤1：创建用户store

创建文件 `src/stores/user.js`：

```javascript
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userId = ref(localStorage.getItem('userId'))
  const username = ref(localStorage.getItem('username'))
  const token = ref(localStorage.getItem('token'))

  const setUserInfo = (id, name, authToken) => {
    userId.value = id
    username.value = name
    token.value = authToken
    
    localStorage.setItem('userId', id)
    localStorage.setItem('username', name)
    localStorage.setItem('token', authToken)
  }

  const clearUserInfo = () => {
    userId.value = null
    username.value = null
    token.value = null
    
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('token')
  }

  return {
    userId,
    username,
    token,
    setUserInfo,
    clearUserInfo
  }
})
```

### 步骤2：在登录页面使用store

```javascript
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const handleLogin = async () => {
  // ... 登录逻辑 ...
  const res = await login(form.username, form.password)
  
  // 使用store保存用户信息
  userStore.setUserInfo(res.userId, res.username, res.token)
  
  router.push('/dashboard')
}
```

### 步骤3：在借贷页面使用store

```javascript
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const loadLoans = async () => {
  const userId = userStore.userId || 1
  const response = await getLoans(userId)
  loans.value = response
}
```

---

## 完整的用户信息流

```
用户输入用户名密码
    ↓
点击登录按钮
    ↓
前端发送 POST /api/auth/login
    ↓
后端验证用户名密码
    ↓
后端返回 {token, userId, username, ...}
    ↓
前端保存到localStorage（或Pinia store）
    ↓
前端跳转到 /dashboard
    ↓
访问 /loans 时，从localStorage读取userId
    ↓
发送 GET /api/loans/user/{userId}
    ↓
后端返回借贷记录
    ↓
前端显示数据
```

---

## 检查清单

- [ ] 后端登录API返回了userId
- [ ] 前端能正确解析登录响应
- [ ] localStorage中有userId
- [ ] 访问/loans时不再显示"用户信息丢失"
- [ ] 借贷记录正确显示

---

## 需要帮助？

1. **查看登录响应**：打开浏览器F12，登录，查看Console中的"登录响应"日志
2. **检查localStorage**：在Console中执行 `localStorage.getItem('userId')`
3. **检查后端**：确认后端登录API返回了userId字段

如果问题仍未解决，请提供：
- 登录响应的完整JSON
- 浏览器Console的错误信息
- 后端登录接口的代码
