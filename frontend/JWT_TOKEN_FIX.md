# JWT Token userId问题 - 修复指南

## 问题诊断

✓ 前端成功从token中解析了payload
✗ Token中只有 `sub: 'admin1'`（用户名），没有 `userId`
✗ 前端使用用户名 `admin1` 作为userId发送请求
✗ 后端期望userId是数字，收到字符串导致400错误

**错误信息**：
```
Failed to convert value of type 'java.lang.String' to required type 'java.lang.Long'
For input string: "admin1"
```

---

## 根本原因

后端生成JWT token时，没有在payload中包含userId字段。

**当前token payload**：
```json
{
  "sub": "admin1",      // 用户名
  "iat": 1763304363,    // 签发时间
  "exp": 1763390763     // 过期时间
}
```

**应该是**：
```json
{
  "sub": "admin1",      // 用户名
  "userId": 3,          // 用户ID（必须）
  "iat": 1763304363,    // 签发时间
  "exp": 1763390763     // 过期时间
}
```

---

## 解决方案

### 后端修复（必须）

在后端的JWT token生成代码中，添加userId字段。

**使用Spring Security + JWT的示例**：

```java
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;

public class JwtTokenProvider {
    private static final String SECRET_KEY = "your-secret-key";
    private static final long EXPIRATION_TIME = 86400000; // 24小时

    public String generateToken(String username, Long userId) {
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)  // 添加userId到token
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
                .compact();
    }

    public Long getUserIdFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody()
                .get("userId", Long.class);
    }
}
```

**在登录接口中使用**：

```java
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    // 验证用户
    User user = userService.authenticate(request.getUsername(), request.getPassword());
    
    if (user == null) {
        return ResponseEntity.badRequest().body("用户名或密码错误");
    }
    
    // 生成token，包含userId
    String token = jwtTokenProvider.generateToken(user.getUsername(), user.getId());
    
    // 返回响应
    LoginResponse response = new LoginResponse();
    response.setToken(token);
    response.setUserId(user.getId());
    response.setUsername(user.getUsername());
    
    return ResponseEntity.ok(response);
}
```

---

## 前端临时方案

如果后端暂时无法修改，前端可以使用以下临时方案：

### 方案1：使用默认userId（快速）

在 `LoanList.vue` 中硬编码userId：

```javascript
const finalUserId = 3  // 改为实际的用户ID
```

### 方案2：从登录时保存的userId（推荐）

确保登录时正确保存userId到localStorage：

```javascript
// Login.vue
const handleLogin = async () => {
  const res = await login(form.username, form.password)
  
  // 保存token和userId
  localStorage.setItem('token', res.token)
  localStorage.setItem('userId', res.userId)  // 从登录响应中获取
  
  router.push('/dashboard')
}
```

---

## 完整的修复步骤

### 步骤1：后端修改JWT生成代码

1. 找到JWT token生成的地方（通常在认证服务或JWT工具类中）
2. 添加userId到token payload
3. 重新编译和启动后端

### 步骤2：重新登录

1. 清除浏览器localStorage
2. 重新登录
3. 检查新生成的token是否包含userId

### 步骤3：验证

在浏览器Console中执行：

```javascript
// 获取token
const token = localStorage.getItem('token')

// 解析token payload
const parts = token.split('.')
const payload = JSON.parse(atob(parts[1]))

console.log('Token payload:', payload)
console.log('userId:', payload.userId)
```

应该看到：
```
Token payload: {sub: "admin1", userId: 3, iat: 1763304363, exp: 1763390763}
userId: 3
```

---

## 验证修复成功

修复后，访问 `/loans` 页面应该：

1. ✓ 从token中正确解析userId
2. ✓ 发送正确的API请求：`GET /api/loans/user/3`
3. ✓ 收到200响应
4. ✓ 显示借贷记录

---

## 常见问题

### Q: 如何在JWT中添加自定义字段？

A: 使用 `claim()` 方法添加自定义字段：

```java
.claim("userId", userId)
.claim("username", username)
.claim("email", email)
```

### Q: 如何从JWT中提取userId？

A: 使用 `get()` 方法提取：

```java
Long userId = claims.get("userId", Long.class);
String username = claims.getSubject();
```

### Q: 为什么要在token中包含userId？

A: 
1. 避免依赖localStorage（可能被清除）
2. 提高安全性（token中的信息是签名的）
3. 简化前端逻辑（不需要额外的API调用）

### Q: 如果用户名和userId都在token中，哪个作为sub？

A: 通常使用用户名作为sub，userId作为自定义claim：

```json
{
  "sub": "admin1",      // 用户名（标准claim）
  "userId": 3,          // 用户ID（自定义claim）
  "iat": 1763304363,
  "exp": 1763390763
}
```

---

## 相关文件

- `AuthController_EXAMPLE.java` - 登录接口示例（已包含userId）
- `LoanList.vue` - 借贷列表页面（已改进token解析逻辑）
- `Login.vue` - 登录页面（应保存userId）

---

## 下一步

1. **修改后端JWT生成代码** - 添加userId到token
2. **重启后端服务** - 使用新的代码
3. **重新登录** - 生成新的token
4. **验证功能** - 访问/loans页面

---

## 总结

问题：JWT token中没有userId
解决：后端需要在token payload中添加userId字段

修复后，整个流程应该是：
```
登录 → 生成包含userId的token → 前端保存token
    ↓
访问/loans → 从token中解析userId
    ↓
发送 GET /api/loans/user/{userId}
    ↓
后端返回借贷记录
    ↓
前端显示数据
```
