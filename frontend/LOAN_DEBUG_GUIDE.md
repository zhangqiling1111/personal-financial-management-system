# 借贷管理数据不显示 - 调试指南

## 快速诊断步骤

### 第一步：访问调试页面
1. 打开浏览器访问: `http://localhost:3000/loans-debug`
2. 打开开发者工具（按 `F12`）
3. 切换到 **Console** 标签查看日志

### 第二步：测试后端连接
1. 在调试页面点击 **"测试后端连接"** 按钮
2. 查看控制台输出，应该看到：
   ```
   [API Request] GET /api/loans/user/1
   [API Response] 200 [...]
   ```

### 第三步：加载借贷记录
1. 点击 **"加载借贷记录"** 按钮
2. 查看表格是否显示数据
3. 查看控制台的 `原始响应` 日志

---

## 可能的问题和解决方案

### 问题1: 看到错误 "无法连接到服务器"

**原因**: 后端服务未启动或地址错误

**解决**:
1. 确保后端Spring Boot应用运行在 `http://localhost:8080`
2. 在浏览器地址栏访问: `http://localhost:8080/loans/user/1`
3. 如果看到JSON响应，说明后端正常
4. 如果看到错误，检查后端日志

### 问题2: 看到 CORS 错误

**原因**: 后端未配置CORS跨域

**解决**:
1. 在后端项目中添加 `CorsConfig.java`（参考 `CORS_CONFIG_EXAMPLE.java`）
2. 重启后端服务
3. 再次测试

### 问题3: 收到 401 错误

**原因**: 认证信息丢失或过期

**解决**:
1. 确保已登录（localStorage中有token）
2. 检查token是否过期
3. 重新登录

### 问题4: 收到 400 错误

**原因**: 请求参数错误

**解决**:
1. 查看控制台的错误信息
2. 检查后端API文档
3. 验证请求参数是否正确

### 问题5: 收到 200 但没有数据

**原因**: 响应数据格式不匹配

**解决**:
1. 查看控制台的 `原始响应` 日志
2. 检查响应是数组还是对象
3. 如果是对象，查看其结构（可能是 `{data: [...]}` 或 `{list: [...]}`）
4. 根据实际响应格式调整代码

---

## 响应数据格式对照表

根据后端返回的数据格式，前端需要相应调整：

| 后端返回格式 | 前端处理方式 |
|-------------|-----------|
| `[{...}, {...}]` | `loans.value = response` |
| `{data: [{...}]}` | `loans.value = response.data` |
| `{list: [{...}]}` | `loans.value = response.list` |
| `{code: 0, data: [{...}]}` | `loans.value = response.data` |

---

## 完整的调试流程

### 1. 检查后端是否启动
```bash
# 在浏览器中访问
http://localhost:8080/loans/user/1

# 或使用curl
curl -X GET http://localhost:8080/loans/user/1 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### 2. 检查前端API配置
- 打开 `src/api/request.js`
- 确认 baseURL 是 `/api`
- 确认拦截器正确处理响应

### 3. 检查响应拦截器
- 打开浏览器 F12
- 查看 Network 标签中的请求
- 检查响应头和响应体

### 4. 检查数据绑定
- 打开 Vue DevTools（需要安装浏览器插件）
- 查看 `loans` 变量的值
- 确认数据是否正确赋值

---

## 常用的调试命令

在浏览器控制台执行：

```javascript
// 查看localStorage中的token
console.log(localStorage.getItem('token'))

// 查看localStorage中的userId
console.log(localStorage.getItem('userId'))

// 手动调用API
import { getLoans } from './src/api/loan.js'
getLoans(1).then(res => console.log('响应:', res))

// 查看axios实例配置
import request from './src/api/request.js'
console.log(request.defaults)
```

---

## 如果问题仍未解决

1. **收集调试信息**:
   - 浏览器控制台的完整错误信息
   - 后端服务的日志输出
   - Network标签中的请求/响应详情

2. **检查后端代码**:
   - 确认 `LoanController` 中的 `getUserLoans` 方法
   - 确认返回的数据格式
   - 确认是否有异常被捕获

3. **检查前端代码**:
   - 确认 `LoanList.vue` 中的 `loadLoans` 方法
   - 确认 `loans` 数据是否正确赋值
   - 确认表格绑定是否正确

---

## 快速修复清单

- [ ] 后端服务已启动在 8080 端口
- [ ] 后端配置了CORS
- [ ] 前端已登录（有token）
- [ ] 浏览器控制台没有错误
- [ ] Network标签显示请求已发出
- [ ] 响应状态码是 200
- [ ] 响应体包含数据
- [ ] 前端正确解析了响应数据
