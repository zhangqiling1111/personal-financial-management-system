# 临时解决方案 - 快速让借贷管理工作

## 问题

后端JWT token中没有userId，导致前端无法获取正确的userId。

## 快速修复（5分钟）

### 方案1：在浏览器Console中手动设置userId

1. 打开浏览器F12
2. 切换到Console标签
3. 执行以下命令：

```javascript
// 从token中解析用户信息
const token = localStorage.getItem('token')
const parts = token.split('.')
const payload = JSON.parse(atob(parts[1]))

console.log('Token payload:', payload)

// 根据实际情况设置userId
// 如果你知道admin1用户的ID是3，执行：
localStorage.setItem('userId', '3')

// 验证
console.log('userId:', localStorage.getItem('userId'))
```

4. 刷新页面访问 `/loans`
5. 借贷记录应该能正常显示

### 方案2：修改前端代码使用硬编码userId

编辑 `src/views/LoanList.vue`，找到第104行：

```javascript
// 如果仍然没有userId，使用默认值3（根据登录诊断页面的结果）
const finalUserId = userId || 3
```

改为你实际的用户ID：

```javascript
// 如果仍然没有userId，使用默认值（改为实际的用户ID）
const finalUserId = userId || 3  // 改为你的用户ID
```

---

## 永久解决方案

需要后端修改JWT token生成代码，在payload中添加userId字段。

参考 `JWT_TOKEN_FIX.md` 中的详细说明。

---

## 验证临时方案是否有效

1. 在浏览器Console中设置userId
2. 刷新页面
3. 查看Console中的日志，应该看到：
   ```
   使用userId: 3
   [API Request] GET /api/loans/user/3
   [API Response] 200 [...]
   成功加载 X 条借贷记录
   ```

4. 页面应该显示借贷记录表格

---

## 如何找到正确的userId

### 方法1：查看数据库

```sql
SELECT id, username FROM user WHERE username = 'admin1';
```

### 方法2：从登录响应中获取

在登录调试页面 `http://localhost:3000/login-debug` 中，查看登录响应中的userId字段。

### 方法3：从后端日志中查看

查看后端启动日志或用户创建日志，找到对应用户的ID。

---

## 注意事项

- 这只是临时方案，用于快速验证功能
- 永久解决方案需要后端修改JWT token生成代码
- 不要在生产环境中使用硬编码的userId

---

## 下一步

1. **临时方案**：使用上述方法快速让功能工作
2. **永久方案**：按照 `JWT_TOKEN_FIX.md` 修改后端代码
3. **验证**：修改后重新登录，确认新token包含userId

---

## 需要帮助？

- 查看 `JWT_TOKEN_FIX.md` 了解后端修改方法
- 查看 `FINAL_DIAGNOSIS.md` 了解诊断方法
- 使用调试页面 `http://localhost:3000/login-debug` 查看token内容
