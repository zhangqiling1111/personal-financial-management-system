# 行动计划 - userId问题解决

## 问题总结

✗ 后端JWT token中没有userId
✗ 前端无法获取正确的userId
✗ API请求使用字符串userId导致400错误

---

## 立即可采取的行动

### 选项A：快速验证（5分钟）

**目标**：快速让借贷管理功能工作

**步骤**：
1. 打开浏览器F12，切换到Console
2. 执行命令：
   ```javascript
   localStorage.setItem('userId', '3')
   ```
3. 刷新页面访问 `/loans`
4. 借贷记录应该能显示

**优点**：快速验证功能
**缺点**：只是临时方案，不是真正的修复

---

### 选项B：后端永久修复（30分钟）

**目标**：彻底解决userId问题

**步骤**：

#### 1. 找到JWT token生成代码

在后端项目中搜索 `Jwts.builder()` 或 `JwtTokenProvider`

#### 2. 修改token生成逻辑

添加userId到token payload：

```java
String token = Jwts.builder()
    .setSubject(username)
    .claim("userId", userId)  // 添加这一行
    .setIssuedAt(new Date())
    .setExpiration(new Date(System.currentTimeMillis() + 86400000))
    .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
    .compact();
```

#### 3. 修改登录接口返回值

确保登录响应包含userId：

```java
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    User user = userService.authenticate(request.getUsername(), request.getPassword());
    
    String token = generateToken(user.getUsername(), user.getId());
    
    LoginResponse response = new LoginResponse();
    response.setToken(token);
    response.setUserId(user.getId());  // 添加这一行
    response.setUsername(user.getUsername());
    
    return ResponseEntity.ok(response);
}
```

#### 4. 重启后端服务

```bash
# 停止当前服务
Ctrl+C

# 重新编译和启动
mvn spring-boot:run
```

#### 5. 清除浏览器缓存

- 打开F12 → Application → Clear All

#### 6. 重新登录

- 访问 `/login`
- 输入用户名和密码
- 登录

#### 7. 验证

访问 `/loans` 页面，应该能看到借贷记录。

**优点**：彻底解决问题
**缺点**：需要修改后端代码

---

## 推荐方案

### 短期（今天）
1. 使用**选项A**快速验证功能是否正常
2. 确认借贷记录能正确显示

### 长期（本周内）
1. 使用**选项B**进行永久修复
2. 确保系统稳定运行

---

## 验证清单

### 快速验证（选项A）
- [ ] 在Console中设置userId
- [ ] 刷新页面
- [ ] 借贷记录显示
- [ ] 没有400错误

### 永久修复（选项B）
- [ ] 后端代码已修改
- [ ] 后端已重启
- [ ] 浏览器缓存已清除
- [ ] 重新登录
- [ ] 新token包含userId
- [ ] 借贷记录显示
- [ ] 没有400错误

---

## 如果遇到问题

### 问题1：不知道userId是多少

**解决**：查看数据库
```sql
SELECT id, username FROM user WHERE username = 'admin1';
```

### 问题2：修改后端代码后仍然有问题

**检查**：
1. 后端是否重启
2. 浏览器缓存是否清除
3. 是否重新登录

### 问题3：不知道如何修改后端代码

**参考**：
- `JWT_TOKEN_FIX.md` - 详细的后端修改指南
- `AuthController_EXAMPLE.java` - 完整的示例代码

---

## 时间估计

| 方案 | 时间 | 难度 |
|-----|------|------|
| 快速验证（选项A） | 5分钟 | 简单 |
| 永久修复（选项B） | 30分钟 | 中等 |

---

## 下一步

### 立即行动
1. 选择一个方案（A或B）
2. 按照步骤执行
3. 验证功能是否正常

### 后续工作
1. 实现新增借贷功能
2. 实现编辑借贷功能
3. 实现删除借贷功能
4. 添加统计信息

---

## 相关文档

- `ROOT_CAUSE_ANALYSIS.md` - 根本原因分析
- `JWT_TOKEN_FIX.md` - 后端修复指南
- `TEMPORARY_WORKAROUND.md` - 前端临时方案
- `AuthController_EXAMPLE.java` - 示例代码

---

## 快速链接

- 借贷管理页面：`http://localhost:3000/loans`
- 登录调试页面：`http://localhost:3000/login-debug`
- 借贷调试页面：`http://localhost:3000/loans-debug`

---

## 总结

问题已确认：**后端JWT token中缺少userId**

解决方案：
- **快速**：在Console中设置userId（5分钟）
- **永久**：修改后端代码添加userId（30分钟）

建议：先用快速方案验证功能，再用永久方案进行修复。
