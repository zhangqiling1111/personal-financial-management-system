# 系统架构设计文档

## 1. 架构概述

本系统采用**分层架构 + 微服务思想**的设计，确保模块间低耦合、高内聚，支持后续功能扩展。

## 2. 分层架构

### 2.1 表现层 (Presentation Layer)

**职责**: 处理HTTP请求，参数验证，响应格式化

**组件**:
- `Controller`: RESTful API控制器
- `DTO`: 数据传输对象

**位置**: `com.finance.presentation`

### 2.2 应用层 (Application Layer)

**职责**: 业务逻辑编排，事务管理

**组件**:
- `Service`: 业务服务类
- `DTO`: 业务数据传输对象

**位置**: `com.finance.application`

### 2.3 领域层 (Domain Layer)

**职责**: 核心业务模型，业务规则，设计模式实现

**组件**:
- `Model`: 领域实体
- `Repository`: 数据访问接口
- `Strategy`: 策略模式实现
- `Observer`: 观察者模式实现
- `Factory`: 工厂模式实现

**位置**: `com.finance.domain`

### 2.4 基础设施层 (Infrastructure Layer)

**职责**: 技术实现，外部依赖

**组件**:
- `Config`: 配置类
- `Util`: 工具类
- 数据库、缓存、消息队列等

**位置**: `com.finance.infrastructure`

## 3. 设计模式应用

### 3.1 策略模式 (Strategy Pattern)

**应用场景**: 统计分析算法多样性

**实现**:
```
StatisticsStrategy (接口)
├── CategoryStatistics (按分类统计)
├── AccountStatistics (按账户统计)
└── TimeStatistics (按时间统计)
```

**优势**: 易于扩展新的统计维度，符合开闭原则

### 3.2 观察者模式 (Observer Pattern)

**应用场景**: 借贷记录状态变更联动

**实现**:
```
LoanRecord (被观察者)
├── ReminderService (提醒观察者)
└── ReportService (报表观察者)
```

**优势**: 状态变更自动触发相关操作，解耦业务逻辑

### 3.3 工厂模式 (Factory Pattern)

**应用场景**: 账户类型创建复杂性

**实现**:
```
AccountFactory
├── createAccount(BANK_CARD) -> BankCardAccount
├── createAccount(CASH) -> CashAccount
└── createAccount(E_WALLET) -> EWalletAccount
```

**优势**: 统一创建入口，隐藏创建细节

## 4. 数据模型设计

### 4.1 核心实体关系

```
User (用户)
├── Account (账户) [1:N]
├── Transaction (收支记录) [1:N]
├── Category (分类) [1:N]
└── LoanRecord (借贷记录) [1:N]

Account (账户)
└── Transaction (收支记录) [1:N]

Category (分类)
├── Transaction (收支记录) [1:N]
└── Category (子分类) [1:N] (自关联)
```

### 4.2 数据库设计原则

1. **外键约束**: 保证数据完整性
2. **索引优化**: 常用查询字段建立索引
3. **软删除**: 重要数据支持逻辑删除（预留）
4. **审计字段**: 创建时间、更新时间自动维护

## 5. 技术选型

### 5.1 后端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.0 | 应用框架 |
| Java | 17 | 编程语言 |
| MySQL | 8.0 | 关系数据库 |
| Redis | 6.2 | 缓存 |
| JWT | 0.11.5 | 认证授权 |
| JPA | - | ORM框架 |

### 5.2 前端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.3 | 前端框架 |
| Element Plus | 2.4 | UI组件库 |
| Vite | 5.0 | 构建工具 |
| ECharts | 5.4 | 图表库 |
| Axios | 1.6 | HTTP客户端 |

## 6. 安全设计

### 6.1 认证授权

- **JWT Token**: 无状态认证
- **密码加密**: BCrypt加密存储
- **Token过期**: 24小时自动过期

### 6.2 数据安全

- **SQL注入防护**: JPA参数化查询
- **XSS防护**: 前端输入验证
- **CORS配置**: 跨域请求控制

## 7. 性能优化

### 7.1 缓存策略

- **统计结果缓存**: Redis缓存1小时
- **Token缓存**: Redis存储
- **热点数据**: 账户列表、分类列表缓存

### 7.2 数据库优化

- **索引优化**: 常用查询字段建立索引
- **分页查询**: 大数据量列表分页
- **连接池**: HikariCP连接池

## 8. 扩展性设计

### 8.1 预留接口

- **AI分析接口**: LLM财务建议生成
- **第三方支付**: 支付宝/微信支付对接
- **数据导出**: Excel/PDF导出
- **消息通知**: 短信/邮件通知

### 8.2 微服务拆分

未来可拆分为以下微服务：
- 用户服务
- 账户服务
- 交易服务
- 统计服务
- 通知服务

## 9. 部署架构

### 9.1 开发环境

```
前端 (Vite Dev Server) :3000
    ↓
后端 (Spring Boot) :8080
    ↓
MySQL :3306
Redis :6379
```

### 9.2 生产环境（建议）

```
Nginx (反向代理)
    ↓
前端静态资源
    ↓
后端服务集群
    ↓
MySQL主从
Redis集群
```

## 10. 监控与日志

### 10.1 日志

- **日志框架**: Logback
- **日志级别**: DEBUG/INFO/WARN/ERROR
- **日志格式**: 时间戳 + 线程 + 级别 + 消息

### 10.2 监控（预留）

- **应用监控**: Spring Boot Actuator
- **性能监控**: APM工具集成
- **错误追踪**: 异常日志收集

