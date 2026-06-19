# 收支记录自动更新账户余额

## 功能说明

当创建、编辑或删除收支记录时，对应账户的余额会自动更新：

- **创建收支记录**
  - 收入 → 账户余额 + 金额
  - 支出 → 账户余额 - 金额

- **编辑收支记录**
  - 先回滚原金额
  - 再应用新金额

- **删除收支记录**
  - 回滚账户余额

## 后端实现

### TransactionService

已实现以下方法：

1. **createTransaction()** - 创建时更新余额
2. **updateTransaction()** - 编辑时回滚并重新计算余额
3. **deleteTransaction()** - 删除时回滚余额

### TransactionController

- POST `/transactions` - 创建收支记录
- PUT `/transactions/{id}` - 编辑收支记录
- DELETE `/transactions/{id}` - 删除收支记录

## 需要重新编译后端

由于后端代码已经实现了这个功能，但可能还没有被编译部署，需要：

### 方案 1：使用快速编译脚本

```bash
rebuild-backend.bat
start-backend.bat
```

### 方案 2：手动编译

```bash
cd backend
mvn clean install -DskipTests
mvn spring-boot:run
```

## 编译完成后的验证

1. 创建一个新账户，初始余额 1000 元
2. 创建一条支出记录，金额 100 元
3. 检查账户余额是否变为 900 元
4. 编辑支出记录为 200 元
5. 检查账户余额是否变为 800 元
6. 删除支出记录
7. 检查账户余额是否恢复为 1000 元

## 注意事项

- 所有余额更新都在数据库事务中进行，确保数据一致性
- 金额使用 BigDecimal 类型，避免浮点数精度问题
- 支持多用户隔离，每个用户只能操作自己的账户

## 如果仍然不工作

1. 确保后端已经重新编译并启动
2. 检查浏览器控制台是否有错误信息
3. 查看后端日志是否有异常
4. 确认账户和收支记录的 user_id 匹配
