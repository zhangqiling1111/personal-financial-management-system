# 个人理财系统

## 项目简介

本系统是一个基于Spring Boot 3.0和Vue 3的个人财务管理平台，旨在解决个人财务管理中的核心痛点，提供账户管理、收支记录、借贷管理、统计分析等一站式服务。

## 技术栈

### 后端
- **框架**: Spring Boot 3.0
- **语言**: Java 17
- **数据库**: MySQL 8.0
- **缓存**: Redis 6.2
- **ORM**: Spring Data JPA
- **安全**: JWT + BCrypt
- **构建工具**: Maven

### 前端
- **框架**: Vue 3
- **构建工具**: Vite
- **UI组件库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router
- **图表**: ECharts

## 系统架构

### 分层架构设计

```
┌─────────────────────────────────────┐
│        表现层 (Presentation)         │
│    Controller层 - RESTful API      │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│        应用层 (Application)          │
│    Service层 - 业务逻辑处理          │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│        领域层 (Domain)               │
│    Model + Repository + Strategy    │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│     基础设施层 (Infrastructure)       │
│    Database + Cache + Util          │
└─────────────────────────────────────┘
```

### 核心设计模式

1. **策略模式** - 统计分析算法
   - `StatisticsStrategy` 接口
   - `CategoryStatistics` - 按分类统计
   - `AccountStatistics` - 按账户统计
   - `TimeStatistics` - 按时间统计

2. **观察者模式** - 借贷提醒联动
   - `LoanObserver` 接口
   - `ReminderService` - 还款提醒
   - `ReportService` - 报表更新

3. **工厂模式** - 账户创建
   - `AccountFactory` - 统一账户创建入口
   - 支持多种账户类型（银行卡、现金、电子钱包等）

## 功能模块

### 1. 用户管理
- 用户注册/登录
- JWT Token认证
- 个人信息维护

### 2. 账户管理
- 多账户支持（银行卡、现金、电子钱包、投资账户）
- 账户余额管理
- 账户状态管理（正常/冻结/注销）

### 3. 收支管理
- 收入/支出记录
- 分类管理（支持父子分类）
- 账户余额自动更新
- 记录查询与统计

### 4. 借贷管理
- 借出/借入记录
- 还款状态跟踪
- 还款提醒（观察者模式）
- 逾期预警

### 5. 统计分析
- 多维度统计（分类/账户/时间）
- 收支占比分析
- 趋势图表展示
- 数据导出（预留）

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+
- Redis 6.2+

### 后端启动

1. 创建数据库
```bash
mysql -u root -p < database/schema.sql
```

2. 修改配置文件
编辑 `backend/src/main/resources/application.yml`，配置数据库和Redis连接信息。

3. 启动后端服务
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 前端启动

1. 安装依赖
```bash
cd frontend
npm install
```

2. 启动开发服务器
```bash
npm run dev
```

前端服务将在 `http://localhost:3000` 启动。

## API文档

### 认证接口

#### 用户注册
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "test",
  "password": "123456",
  "realName": "测试用户",
  "email": "test@example.com",
  "phone": "13800138000"
}
```

#### 用户登录
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "test",
  "password": "123456"
}

Response:
{
  "token": "eyJhbGciOiJIUzUxMiJ9..."
}
```

### 账户接口

#### 获取用户账户列表
```
GET /api/accounts/user/{userId}
Authorization: Bearer {token}
```

#### 创建账户
```
POST /api/accounts
Authorization: Bearer {token}
Content-Type: application/json

{
  "userId": 1,
  "type": "BANK_CARD",
  "name": "招商银行",
  "bankName": "招商银行",
  "cardNumber": "6225881234567890"
}
```

### 收支接口

#### 创建收支记录
```
POST /api/transactions
Authorization: Bearer {token}
Content-Type: application/json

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

### 统计接口

#### 获取统计数据
```
GET /api/statistics/{userId}?type=category&startDate=2024-01-01&endDate=2024-01-31
Authorization: Bearer {token}
```

## 数据库设计

### 核心表结构

- **users** - 用户表
- **accounts** - 账户表
- **categories** - 分类表
- **transactions** - 收支记录表
- **loan_records** - 借贷记录表

详细表结构请参考 `database/schema.sql`。

## 项目结构

```
.
├── backend/                 # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/finance/
│   │   │   │   ├── domain/          # 领域层
│   │   │   │   │   ├── model/       # 领域模型
│   │   │   │   │   ├── repository/  # 数据访问
│   │   │   │   │   ├── strategy/    # 策略模式
│   │   │   │   │   ├── observer/    # 观察者模式
│   │   │   │   │   └── factory/     # 工厂模式
│   │   │   │   ├── application/     # 应用层
│   │   │   │   │   ├── service/     # 业务服务
│   │   │   │   │   └── dto/         # 数据传输对象
│   │   │   │   ├── presentation/    # 表现层
│   │   │   │   │   └── controller/  # 控制器
│   │   │   │   └── infrastructure/  # 基础设施层
│   │   │   │       ├── config/      # 配置类
│   │   │   │       └── util/        # 工具类
│   │   │   └── resources/
│   │   │       └── application.yml  # 配置文件
│   │   └── pom.xml
├── frontend/                # 前端项目
│   ├── src/
│   │   ├── api/            # API接口
│   │   ├── views/          # 页面组件
│   │   ├── layout/         # 布局组件
│   │   ├── router/         # 路由配置
│   │   └── main.js
│   ├── package.json
│   └── vite.config.js
├── database/               # 数据库脚本
│   └── schema.sql
└── README.md
```

## 设计亮点

1. **分层架构清晰** - 严格按照DDD思想划分层次，职责明确
2. **设计模式应用** - 策略、观察者、工厂模式解决实际问题
3. **可扩展性强** - 预留AI接口、第三方支付接口等扩展点
4. **代码规范** - 遵循Spring Boot最佳实践，代码结构清晰

## 后续扩展

- [ ] AI财务分析（LLM接口集成）
- [ ] 第三方支付接口对接
- [ ] 数据导出（Excel/PDF）
- [ ] 移动端适配优化
- [ ] 多用户家庭财务共享
- [ ] 消费趋势预测

## 许可证

MIT License

## 联系方式

如有问题或建议，欢迎提交Issue或Pull Request。

