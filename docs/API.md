# API接口文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **认证方式**: JWT Token (Bearer Token)
- **Content-Type**: `application/json`

## 认证接口

### 1. 用户注册

**接口地址**: `POST /auth/register`

**请求参数**:
```json
{
  "username": "test",
  "password": "123456",
  "realName": "测试用户",
  "email": "test@example.com",
  "phone": "13800138000"
}
```

**响应示例**:
```json
"注册成功"
```

### 2. 用户登录

**接口地址**: `POST /auth/login`

**请求参数**:
```json
{
  "username": "test",
  "password": "123456"
}
```

**响应示例**:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9..."
}
```

## 账户接口

### 1. 获取用户账户列表

**接口地址**: `GET /accounts/user/{userId}`

**请求头**:
```
Authorization: Bearer {token}
```

**响应示例**:
```json
[
  {
    "id": 1,
    "name": "招商银行",
    "type": "BANK_CARD",
    "balance": 10000.00,
    "bankName": "招商银行",
    "cardNumber": "6225881234567890",
    "status": "ACTIVE"
  }
]
```

### 2. 创建账户

**接口地址**: `POST /accounts`

**请求参数**:
```json
{
  "userId": 1,
  "type": "BANK_CARD",
  "name": "招商银行",
  "bankName": "招商银行",
  "cardNumber": "6225881234567890"
}
```

**账户类型**:
- `BANK_CARD`: 银行卡
- `CASH`: 现金
- `E_WALLET`: 电子钱包
- `INVESTMENT`: 投资账户

### 3. 更新账户

**接口地址**: `PUT /accounts/{id}`

**请求参数**:
```json
{
  "name": "招商银行",
  "bankName": "招商银行",
  "remark": "备注信息"
}
```

### 4. 更新账户余额

**接口地址**: `PUT /accounts/{id}/balance`

**请求参数**:
```json
{
  "balance": 15000.00
}
```

### 5. 冻结账户

**接口地址**: `PUT /accounts/{id}/freeze`

### 6. 注销账户

**接口地址**: `PUT /accounts/{id}/close`

## 收支接口

### 1. 创建收支记录

**接口地址**: `POST /transactions`

**请求参数**:
```json
{
  "userId": 1,
  "type": "EXPENSE",
  "amount": 100.00,
  "transactionTime": "2024-01-01T10:00:00",
  "accountId": 1,
  "categoryId": 1,
  "remark": "午餐"
}
```

**交易类型**:
- `INCOME`: 收入
- `EXPENSE`: 支出

### 2. 获取用户收支记录

**接口地址**: `GET /transactions/user/{userId}`

**响应示例**:
```json
[
  {
    "id": 1,
    "type": "EXPENSE",
    "amount": 100.00,
    "transactionTime": "2024-01-01T10:00:00",
    "account": {
      "id": 1,
      "name": "招商银行"
    },
    "category": {
      "id": 1,
      "name": "餐饮"
    },
    "remark": "午餐"
  }
]
```

### 3. 按时间范围查询

**接口地址**: `GET /transactions/user/{userId}/range?start={start}&end={end}`

**参数说明**:
- `start`: 开始时间 (ISO 8601格式)
- `end`: 结束时间 (ISO 8601格式)

### 4. 更新收支记录

**接口地址**: `PUT /transactions/{id}`

**请求参数**:
```json
{
  "amount": 150.00,
  "transactionTime": "2024-01-01T11:00:00",
  "categoryId": 2,
  "remark": "晚餐"
}
```

### 5. 删除收支记录

**接口地址**: `DELETE /transactions/{id}`

## 借贷接口

### 1. 创建借贷记录

**接口地址**: `POST /loans`

**请求参数**:
```json
{
  "type": "LEND",
  "counterparty": "张三",
  "amount": 5000.00,
  "interestRate": 5.00,
  "loanDate": "2024-01-01",
  "dueDate": "2024-06-01",
  "userId": 1,
  "accountId": 1,
  "remark": "借款给朋友"
}
```

**借贷类型**:
- `LEND`: 借出
- `BORROW`: 借入

### 2. 获取用户借贷记录

**接口地址**: `GET /loans/user/{userId}`

**响应示例**:
```json
[
  {
    "id": 1,
    "type": "LEND",
    "counterparty": "张三",
    "amount": 5000.00,
    "interestRate": 5.00,
    "loanDate": "2024-01-01",
    "dueDate": "2024-06-01",
    "status": "UNPAID",
    "repaidAmount": 0.00,
    "remark": "借款给朋友"
  }
]
```

**借贷状态**:
- `UNPAID`: 未还
- `PARTIAL`: 部分还
- `PAID`: 已还
- `OVERDUE`: 逾期

### 3. 更新还款

**接口地址**: `PUT /loans/{id}/repay`

**请求参数**:
```json
{
  "repaidAmount": 2000.00
}
```

## 统计接口

### 1. 获取统计数据

**接口地址**: `GET /statistics/{userId}?type={type}&startDate={startDate}&endDate={endDate}`

**参数说明**:
- `type`: 统计类型 (`category`/`account`/`time`)
- `startDate`: 开始日期 (YYYY-MM-DD)
- `endDate`: 结束日期 (YYYY-MM-DD)

**响应示例**:
```json
{
  "type": "分类统计",
  "data": {
    "餐饮": 500.00,
    "交通": 200.00,
    "购物": 1000.00
  },
  "totalIncome": 10000.00,
  "totalExpense": 1700.00,
  "balance": 8300.00
}
```

## 错误码说明

- `400`: 请求参数错误
- `401`: 未授权（Token无效或过期）
- `404`: 资源不存在
- `500`: 服务器内部错误

## 注意事项

1. 所有需要认证的接口都需要在请求头中携带 `Authorization: Bearer {token}`
2. 日期时间格式统一使用 ISO 8601 格式
3. 金额统一使用 `BigDecimal` 类型，保留2位小数
4. 所有接口返回的日期时间均为 UTC 时间

