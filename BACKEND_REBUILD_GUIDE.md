# 后端重新编译指南

## 问题

前端报错 `404 Not Found` 访问 `/api/categories/user/3`，这是因为后端的 CategoryController 还没有被编译。

## 解决方案

### 方案 1：使用快速重启脚本（推荐）

1. 在项目根目录找到 `rebuild-backend.bat` 脚本
2. 双击运行该脚本
3. 等待编译完成（通常需要 1-2 分钟）
4. 编译完成后，运行 `start-backend.bat` 启动后端

### 方案 2：手动编译

1. **停止当前运行的后端服务**
   - 如果后端正在运行，按 `Ctrl+C` 停止

2. **打开命令行，进入项目根目录**
   ```bash
   cd c:\Users\86152\Desktop\新建文件夹
   ```

3. **进入后端目录**
   ```bash
   cd backend
   ```

4. **清理并编译**
   ```bash
   mvn clean install -DskipTests
   ```

5. **启动后端服务**
   ```bash
   mvn spring-boot:run
   ```

### 方案 3：使用 IDE 编译（如果使用 IntelliJ IDEA）

1. 在 IDE 中打开项目
2. 右键点击 `backend` 文件夹
3. 选择 "Maven" → "Reimport"
4. 等待 IDE 重新加载依赖
5. 点击 "Run" → "Run 'FinanceApplication'" 启动应用

## 编译过程中可能遇到的问题

### 问题 1：Maven 未找到
**错误信息**: `'mvn' 不是内部或外部命令`

**解决方案**:
- 确保已安装 Maven 3.6+
- 将 Maven 的 bin 目录添加到系统 PATH 环境变量
- 重启命令行窗口

### 问题 2：Java 版本不匹配
**错误信息**: `Unsupported class version 55.0`

**解决方案**:
- 确保已安装 JDK 1.8+（推荐 JDK 11+）
- 检查 Java 版本: `java -version`

### 问题 3：MySQL 或 Redis 连接失败
**错误信息**: `Connection refused` 或 `Cannot get a connection`

**解决方案**:
- 确保 MySQL 服务已启动
- 确保 Redis 服务已启动
- 检查 `application.yml` 中的数据库配置是否正确

### 问题 4：编译失败，提示缺少依赖
**错误信息**: `Could not find artifact`

**解决方案**:
- 删除 `backend/.m2` 目录（如果存在）
- 运行 `mvn clean install -U` 强制更新依赖
- 检查网络连接

## 验证编译成功

编译完成后，你应该看到类似的输出：
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
[INFO] Finished at: 2024-XX-XX XXX
```

## 启动后端后的验证

1. **检查后端是否正常运行**
   - 打开浏览器访问 `http://localhost:8080/api/categories/user/3`
   - 如果返回 JSON 数据（即使是空数组），说明后端正常

2. **检查前端是否能正常加载分类**
   - 刷新前端页面
   - 进入"分类管理"或"收支记录"页面
   - 应该能看到分类列表或分类下拉框

## 新增的后端文件

编译时会自动编译以下新文件：
- `backend/src/main/java/com/finance/application/service/CategoryService.java`
- `backend/src/main/java/com/finance/presentation/controller/CategoryController.java`
- `backend/src/main/java/com/finance/infrastructure/util/AuthUtil.java`（已在之前添加）

## 编译时间预估

- 首次编译：3-5 分钟（需要下载依赖）
- 后续编译：1-2 分钟

## 快速检查清单

- [ ] 后端已停止运行
- [ ] Maven 已安装且在 PATH 中
- [ ] Java 版本 >= 1.8
- [ ] MySQL 服务已启动
- [ ] Redis 服务已启动
- [ ] 运行了 `mvn clean install -DskipTests`
- [ ] 看到 `BUILD SUCCESS` 消息
- [ ] 后端已启动（`mvn spring-boot:run`）
- [ ] 前端已刷新
- [ ] 分类功能正常工作

## 如果问题仍然存在

1. **清除浏览器缓存**
   - 按 `F12` 打开开发者工具
   - 右键点击刷新按钮，选择"清空缓存并硬性重新加载"

2. **检查浏览器控制台**
   - 打开浏览器开发者工具 (`F12`)
   - 查看 Console 标签中的错误信息
   - 查看 Network 标签中的请求详情

3. **查看后端日志**
   - 检查后端控制台输出
   - 查找 `CategoryController` 相关的日志

4. **重启所有服务**
   - 停止后端
   - 停止前端
   - 重启 MySQL 和 Redis
   - 重新启动后端和前端

## 联系支持

如果问题仍未解决，请提供以下信息：
- 完整的编译错误信息
- `mvn -version` 的输出
- `java -version` 的输出
- 后端启动日志
- 浏览器控制台错误信息
