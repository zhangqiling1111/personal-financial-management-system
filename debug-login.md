# 调试登录问题 - admin1用户

## 立即检查

### 1. 确认后端已重启

**重要**：修改JWT代码后必须重启后端！

检查方法：
- 查看后端控制台，应该看到Spring Boot启动完成的日志
- 如果还在运行旧代码，需要停止并重启

### 2. 检查用户是否存在

在Navicat中执行：
```sql
USE finance_db;
SELECT id, username, real_name, created_at FROM users WHERE username = 'admin1';
```

如果查询结果为空，说明用户创建失败。

### 3. 查看后端日志

登录时，后端控制台应该显示：
- 接收到的登录请求
- 查询用户的结果
- 密码验证的结果
- 如果有错误，会显示错误堆栈

### 4. 查看浏览器Network响应

1. F12 → Network标签
2. 尝试登录
3. 点击失败的login请求
4. 查看Response标签

## 可能的问题

### 问题A：用户不存在

**症状**：后端返回"用户名或密码错误"

**解决**：
1. 删除用户：`DELETE FROM users WHERE username = 'admin1';`
2. 通过前端重新注册

### 问题B：密码不匹配

**症状**：用户存在但登录失败

**原因**：密码加密方式问题

**解决**：删除用户，重新注册（让系统自动加密密码）

### 问题C：后端未重启

**症状**：仍然显示JWT密钥错误

**解决**：重启后端服务

### 问题D：注册时出错

**症状**：注册失败或注册后无法登录

**解决**：
1. 查看注册时的错误信息
2. 检查数据库连接
3. 重新注册

## 快速测试

在浏览器控制台执行：

```javascript
// 测试登录
fetch('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: {'Content-Type': 'application/json'},
  body: JSON.stringify({username: 'admin1', password: '123456'})
})
.then(r => r.text())
.then(d => console.log('登录结果:', d))
.catch(e => console.error('错误:', e));
```

## 下一步

请告诉我：
1. 后端是否已重启？
2. 用户admin1是否存在？（在Navicat中查询）
3. 浏览器Network标签中显示的具体错误信息是什么？

这样我可以更准确地帮你解决问题！

