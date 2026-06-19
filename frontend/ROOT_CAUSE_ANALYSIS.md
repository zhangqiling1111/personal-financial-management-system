# 根本原因分析 - userId问题

## 问题现象

访问 `/loans` 页面时收到400错误：
```
Failed to convert value of type 'java.lang.String' to required type 'java.lang.Long'
For input string: "admin1"
```

API请求：
```
GET /api/loans/user/admin1 → 400 Bad Request
```

---

## 问题诊断过程

### 第一步：检查localStorage
```
localStorage.userId = null
localStorage.token = "eyJhbGciOiJIUzI1NiJ9..."
```
✗ userId没有被保存

### 第二步：检查token payload
```javascript
const payload = JSON.parse(atob(token.split('.')[1]))
// 结果：{sub: 'admin1', iat: 1763304363, exp: 1763390763}
```
✗ Token中没有userId字段，只有sub（用户名）

### 第三步：前端解析逻辑
前端代码尝试从token中提取userId：
```javascript
userId = payload.userId || payload.id  // 都是undefined
```
✗ 无法获取userId

### 第四步：使用默认值
```javascript
const finalUserId = userId || 3  // 使用默认值3
```
但实际上应该使用的是 `admin1` 用户对应的ID

### 第五步：发送请求
```
GET /api/loans/user/admin1  // 错误！userId应该是数字
```
✗ 后端期望数字，收到字符串，返回400错误

---

## 根本原因

**后端JWT token生成代码没有在payload中包含userId字段**

### 当前实现（错误）
```java
String token = Jwts.builder()
    .setSubject(username)  // 只有用户名
    .setIssuedAt(new Date())
    .setExpiration(new Date(...))
    .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
    .compact();
```

### 正确实现
```java
String token = Jwts.builder()
    .setSubject(username)
    .claim("userId", userId)  // 添加这一行
    .setIssuedAt(new Date())
    .setExpiration(new Date(...))
    .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
    .compact();
```

---

## 问题链

```
后端JWT token中没有userId
    ↓
前端无法从token中获取userId
    ↓
localStorage中也没有userId（登录时没有保存）
    ↓
前端使用默认值或从token的sub字段获取用户名
    ↓
前端发送 GET /api/loans/user/admin1
    ↓
后端期望userId是Long类型
    ↓
收到字符串"admin1"，类型转换失败
    ↓
返回400 Bad Request
```

---

## 解决方案

### 短期（前端临时方案）

在浏览器Console中执行：
```javascript
localStorage.setItem('userId', '3')  // 改为实际的用户ID
```

然后刷新页面，借贷记录应该能显示。

### 长期（后端永久方案）

修改后端JWT token生成代码，添加userId字段。

参考 `JWT_TOKEN_FIX.md` 中的详细说明。

---

## 为什么会出现这个问题？

1. **后端设计不完整** - JWT token中应该包含足够的用户信息
2. **前端缺乏userId保存** - 登录时应该从响应中提取并保存userId
3. **缺乏集成测试** - 没有端到端测试验证整个流程

---

## 最佳实践

### JWT Token应该包含的信息

```json
{
  "sub": "admin1",           // 用户名（标准claim）
  "userId": 3,               // 用户ID（自定义claim）
  "email": "admin@example.com",  // 邮箱（可选）
  "roles": ["ADMIN"],        // 角色（可选）
  "iat": 1763304363,         // 签发时间
  "exp": 1763390763          // 过期时间
}
```

### 登录响应应该包含的信息

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 3,
  "username": "admin1",
  "email": "admin@example.com",
  "roles": ["ADMIN"]
}
```

### 前端应该保存的信息

```javascript
localStorage.setItem('token', response.token)
localStorage.setItem('userId', response.userId)
localStorage.setItem('username', response.username)
```

---

## 验证修复

### 修复前
```
Token payload: {sub: "admin1", iat: ..., exp: ...}
API Request: GET /api/loans/user/admin1
Response: 400 Bad Request
```

### 修复后
```
Token payload: {sub: "admin1", userId: 3, iat: ..., exp: ...}
API Request: GET /api/loans/user/3
Response: 200 OK
```

---

## 相关文件

- `JWT_TOKEN_FIX.md` - 后端修复指南
- `TEMPORARY_WORKAROUND.md` - 前端临时方案
- `AuthController_EXAMPLE.java` - 正确的登录接口示例
- `LoanList.vue` - 已改进的前端代码

---

## 总结

| 项目 | 现状 | 问题 |
|-----|------|------|
| JWT Token | 只有sub | 缺少userId |
| 登录响应 | 有token | 缺少userId |
| localStorage | 有token | 没有userId |
| 前端逻辑 | 尝试从token解析 | 无法获取userId |
| API请求 | 使用字符串userId | 后端期望数字 |
| 响应 | 400错误 | 类型转换失败 |

**根本原因**：后端JWT token中缺少userId字段

**解决方案**：后端添加userId到token payload
