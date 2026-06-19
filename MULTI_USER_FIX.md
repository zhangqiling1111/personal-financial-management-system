# 多用户数据隔离修复说明

## 问题描述
系统存在严重的多用户数据隔离问题：每个用户进入系统后，看到的都是相同的资产、账户、收支和借贷数据，而不是各自的数据。

## 根本原因
1. **前端硬编码userId**: 多个Vue组件中硬编码了 `userId: 1`，导致所有用户都查询用户1的数据
   - Dashboard.vue 第88行
   - AccountList.vue 第75、112行
   - TransactionList.vue 第84、95、103、115行
   - Statistics.vue 第63行

2. **后端缺少权限验证**: 虽然后端代码逻辑正确，但没有验证当前用户是否有权访问请求的userId数据

## 修复方案

### 1. 前端修复

#### 修改所有页面组件，从localStorage获取userId

**Dashboard.vue**
```javascript
// 从localStorage获取当前登录用户的userId
const userId = localStorage.getItem('userId')
if (!userId) {
  console.error('未找到userId，请重新登录')
  return
}
```

**AccountList.vue**
```javascript
const userId = localStorage.getItem('userId')
const form = ref({
  userId: parseInt(userId) || 1,
  // ...
})

const loadAccounts = async () => {
  const currentUserId = localStorage.getItem('userId')
  if (!currentUserId) {
    ElMessage.error('未找到用户信息，请重新登录')
    return
  }
  accounts.value = await getAccounts(currentUserId)
}
```

**TransactionList.vue**
```javascript
const userId = localStorage.getItem('userId')
const form = ref({
  userId: parseInt(userId) || 1,
  // ...
})

const loadTransactions = async () => {
  const currentUserId = localStorage.getItem('userId')
  if (!currentUserId) {
    ElMessage.error('未找到用户信息，请重新登录')
    return
  }
  transactions.value = await getTransactions(currentUserId)
}
```

**Statistics.vue**
```javascript
const loadStatistics = async () => {
  const userId = localStorage.getItem('userId')
  if (!userId) {
    ElMessage.error('未找到用户信息，请重新登录')
    return
  }
  const result = await getStatistics(userId, statType.value, startDateStr, endDateStr)
}
```

### 2. 后端修复

#### 创建权限验证工具类 (AuthUtil.java)
```java
@Component
public class AuthUtil {
    private final JwtUtil jwtUtil;

    /**
     * 获取当前登录用户的ID
     */
    public Long getCurrentUserId() {
        String token = getTokenFromRequest();
        if (token == null) {
            return null;
        }
        try {
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 验证用户是否有权访问指定的userId数据
     */
    public boolean hasAccessToUser(Long requestedUserId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }
        return currentUserId.equals(requestedUserId);
    }
}
```

#### 扩展JwtUtil工具类
添加 `getUserIdFromToken()` 方法，从JWT token中提取userId：
```java
public Long getUserIdFromToken(String token) {
    Claims claims = Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    Object userIdObj = claims.get("userId");
    if (userIdObj instanceof Number) {
        return ((Number) userIdObj).longValue();
    }
    return null;
}
```

#### 在所有控制器中添加权限验证

**AccountController**
```java
@GetMapping("/user/{userId}")
public ResponseEntity<?> getUserAccounts(@PathVariable Long userId) {
    // 验证用户权限
    if (!authUtil.hasAccessToUser(userId)) {
        return ResponseEntity.status(403).body("无权限查看其他用户的账户");
    }
    return ResponseEntity.ok(accountService.getUserAccounts(userId));
}
```

**TransactionController**
```java
@GetMapping("/user/{userId}")
public ResponseEntity<?> getUserTransactions(@PathVariable Long userId) {
    // 验证用户权限
    if (!authUtil.hasAccessToUser(userId)) {
        return ResponseEntity.status(403).body("无权限查看其他用户的交易记录");
    }
    return ResponseEntity.ok(transactionService.getUserTransactions(userId));
}
```

**LoanController**
```java
@GetMapping("/user/{userId}")
public ResponseEntity<?> getUserLoans(@PathVariable Long userId) {
    // 验证用户权限
    if (!authUtil.hasAccessToUser(userId)) {
        return ResponseEntity.status(403).body("无权限查看其他用户的借贷记录");
    }
    return ResponseEntity.ok(loanService.getUserLoans(userId));
}
```

**StatisticsController**
```java
@GetMapping("/{userId}")
public ResponseEntity<?> getStatistics(@PathVariable Long userId, ...) {
    // 验证用户权限
    if (!authUtil.hasAccessToUser(userId)) {
        return ResponseEntity.status(403).body("无权限查看其他用户的统计数据");
    }
    // ... 其他逻辑
}
```

### 3. 数据库优化

数据库设计已经很好，所有表都有 `user_id` 外键和基础索引。可选地运行 `optimize-indexes.sql` 添加复合索引以提高查询性能：

```sql
ALTER TABLE accounts ADD INDEX idx_user_status (user_id, status);
ALTER TABLE transactions ADD INDEX idx_user_time (user_id, transaction_time);
ALTER TABLE transactions ADD INDEX idx_user_type (user_id, type);
ALTER TABLE categories ADD INDEX idx_user_category_type (user_id, type);
ALTER TABLE loan_records ADD INDEX idx_user_loan_status (user_id, status);
ALTER TABLE loan_records ADD INDEX idx_user_due_date (user_id, due_date);
```

## 修改文件清单

### 前端修改
- ✅ `frontend/src/views/Dashboard.vue` - 从localStorage获取userId
- ✅ `frontend/src/views/AccountList.vue` - 从localStorage获取userId
- ✅ `frontend/src/views/TransactionList.vue` - 从localStorage获取userId
- ✅ `frontend/src/views/Statistics.vue` - 从localStorage获取userId

### 后端修改
- ✅ `backend/src/main/java/com/finance/infrastructure/util/JwtUtil.java` - 添加getUserIdFromToken()方法
- ✅ `backend/src/main/java/com/finance/infrastructure/util/AuthUtil.java` - 新建权限验证工具类
- ✅ `backend/src/main/java/com/finance/presentation/controller/AccountController.java` - 添加权限验证
- ✅ `backend/src/main/java/com/finance/presentation/controller/TransactionController.java` - 添加权限验证
- ✅ `backend/src/main/java/com/finance/presentation/controller/LoanController.java` - 添加权限验证
- ✅ `backend/src/main/java/com/finance/presentation/controller/StatisticsController.java` - 添加权限验证

### 数据库文件
- ✅ `database/optimize-indexes.sql` - 新建数据库优化脚本

## 测试步骤

### 1. 创建测试用户
```sql
-- 创建用户1
INSERT INTO users (username, password, real_name, email, phone) 
VALUES ('user1', '$2a$10$...', '用户1', 'user1@example.com', '13800000001');

-- 创建用户2
INSERT INTO users (username, password, real_name, email, phone) 
VALUES ('user2', '$2a$10$...', '用户2', 'user2@example.com', '13800000002');
```

### 2. 为不同用户创建不同的账户和交易
```sql
-- 用户1的账户
INSERT INTO accounts (user_id, name, type, balance) 
VALUES (1, '用户1的银行卡', 'BANK_CARD', 5000.00);

-- 用户2的账户
INSERT INTO accounts (user_id, name, type, balance) 
VALUES (2, '用户2的现金', 'CASH', 1000.00);
```

### 3. 登录测试
1. 用user1登录，验证看到的是user1的账户和交易
2. 用user2登录，验证看到的是user2的账户和交易
3. 尝试在浏览器控制台修改localStorage中的userId，验证后端权限验证是否生效

### 4. 权限验证测试
使用Postman或curl测试权限验证：
```bash
# 用user1的token访问user1的数据 - 应该成功
curl -H "Authorization: Bearer <user1_token>" http://localhost:8080/api/accounts/user/1

# 用user1的token访问user2的数据 - 应该返回403错误
curl -H "Authorization: Bearer <user1_token>" http://localhost:8080/api/accounts/user/2
```

## 安全性提升

### 实现的安全措施
1. **前端**: 从登录后保存的localStorage中获取userId，确保只能访问自己的数据
2. **后端**: 添加权限验证，即使前端被篡改，后端也会拒绝跨用户访问
3. **JWT Token**: 在token中包含userId，后端可以验证请求者的身份
4. **数据库**: 所有表都有user_id外键，确保数据库级别的隔离

### 建议的进一步改进
1. 添加审计日志，记录所有数据访问
2. 实现更细粒度的权限控制（如角色权限）
3. 添加API速率限制，防止暴力攻击
4. 定期进行安全审计和渗透测试

## 验证清单

- [x] 前端所有页面都从localStorage获取userId
- [x] 后端添加了权限验证工具类
- [x] 所有控制器都添加了权限验证
- [x] JWT工具类支持提取userId
- [x] 数据库设计支持多用户隔离
- [x] 创建了优化索引脚本
- [ ] 完整的多用户场景测试
- [ ] 性能测试（验证新索引的效果）

## 故障排查

### 问题：登录后看不到userId
**解决**: 检查Login.vue中是否正确保存了userId到localStorage
```javascript
localStorage.setItem('userId', res.userId)
```

### 问题：后端权限验证返回null
**解决**: 确保请求中包含Authorization header，且token格式正确
```
Authorization: Bearer <token>
```

### 问题：数据库查询变慢
**解决**: 运行optimize-indexes.sql添加复合索引

## 相关文档
- 原始README.md - 项目概览
- database/schema.sql - 数据库设计
- database/optimize-indexes.sql - 数据库优化
