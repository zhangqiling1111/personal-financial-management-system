# 分类管理功能完整实现

## 功能概述

添加了完整的分类管理功能，允许用户自定义分类，用于收支记录的分类管理。

## 实现内容

### 后端实现

#### 1. CategoryService (新建)
- `createCategory()` - 创建新分类
- `updateCategory()` - 更新分类信息
- `deleteCategory()` - 删除分类
- `getUserCategories()` - 获取用户所有分类
- `getUserCategoriesByType()` - 按类型获取分类（收入/支出）
- `getUserSubCategories()` - 获取子分类
- `getCategory()` - 获取分类详情

**文件**: `backend/src/main/java/com/finance/application/service/CategoryService.java`

#### 2. CategoryController (新建)
提供以下API端点：
- `POST /categories` - 创建分类
- `GET /categories/user/{userId}` - 获取用户所有分类
- `GET /categories/user/{userId}/type/{type}` - 按类型获取分类
- `GET /categories/user/{userId}/parent/{parentId}` - 获取子分类
- `GET /categories/{id}` - 获取分类详情
- `PUT /categories/{id}` - 更新分类
- `DELETE /categories/{id}` - 删除分类

**特点**:
- 所有端点都包含权限验证，确保用户只能操作自己的分类
- 支持分层分类（父子关系）

**文件**: `backend/src/main/java/com/finance/presentation/controller/CategoryController.java`

### 前端实现

#### 1. Category API (新建)
提供分类相关的API调用函数

**文件**: `frontend/src/api/category.js`

#### 2. CategoryList 页面 (新建)
完整的分类管理界面，包括：
- 分类列表展示
- 新增分类功能
- 编辑分类功能
- 删除分类功能
- 表单验证

**特点**:
- 支持收入/支出分类类型选择
- 支持图标和备注字段
- 新增和编辑共用一个对话框

**文件**: `frontend/src/views/CategoryList.vue`

#### 3. TransactionList 页面 (更新)
- 动态加载分类列表，替代硬编码分类
- 用户可以在创建交易时从自己的分类中选择

**更新内容**:
- 添加 `loadCategories()` 函数
- 更新分类选择器为动态列表
- 在 `onMounted` 中加载分类

**文件**: `frontend/src/views/TransactionList.vue`

#### 4. 路由配置 (更新)
- 添加分类管理路由

**文件**: `frontend/src/router/index.js`

#### 5. 导航菜单 (更新)
- 添加分类管理菜单项

**文件**: `frontend/src/layout/Layout.vue`

## 数据库设计

### categories 表结构
```sql
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,           -- 用户ID（多用户隔离）
    name VARCHAR(50) NOT NULL,          -- 分类名称
    type VARCHAR(10) NOT NULL,          -- 类型：INCOME/EXPENSE
    parent_id BIGINT,                   -- 父分类ID（支持分层）
    icon VARCHAR(200),                  -- 图标
    remark VARCHAR(500),                -- 备注
    created_at DATETIME DEFAULT NOW(),  -- 创建时间
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type)
);
```

## 使用流程

### 1. 创建分类
1. 进入"分类管理"页面
2. 点击"新增分类"按钮
3. 填写分类信息：
   - 分类名称（必填）
   - 类型：收入/支出（必填）
   - 图标（可选）
   - 备注（可选）
4. 点击"确定"保存

### 2. 编辑分类
1. 在分类列表中点击"编辑"按钮
2. 修改分类信息
3. 点击"确定"保存

### 3. 删除分类
1. 在分类列表中点击"删除"按钮
2. 确认删除

### 4. 在收支记录中使用分类
1. 进入"收支记录"页面
2. 点击"新增记录"按钮
3. 在"分类"下拉框中选择已创建的分类
4. 完成其他信息填写后保存

## 权限控制

- **后端**: CategoryController 中的所有端点都包含权限验证
  - 用户只能创建、查看、编辑、删除自己的分类
  - 跨用户访问会返回 403 Forbidden

- **前端**: 自动从 localStorage 中获取当前用户的 userId
  - 所有分类操作都基于当前登录用户

## 分层分类支持

系统支持分层分类结构：
- 创建分类时可指定 `parentId` 建立父子关系
- 可通过 `GET /categories/user/{userId}/parent/{parentId}` 获取子分类
- 删除父分类时，子分类的 parent_id 会被设置为 NULL

## 扩展建议

1. **分类模板**: 为新用户提供默认分类模板
2. **分类排序**: 添加分类排序功能
3. **分类统计**: 显示每个分类下的交易数量
4. **分类图标库**: 集成图标库供用户选择
5. **批量操作**: 支持批量删除分类

## 文件清单

### 新建文件
- ✅ `backend/src/main/java/com/finance/application/service/CategoryService.java`
- ✅ `backend/src/main/java/com/finance/presentation/controller/CategoryController.java`
- ✅ `frontend/src/api/category.js`
- ✅ `frontend/src/views/CategoryList.vue`

### 修改文件
- ✅ `frontend/src/views/TransactionList.vue` - 动态加载分类
- ✅ `frontend/src/router/index.js` - 添加路由
- ✅ `frontend/src/layout/Layout.vue` - 添加菜单

## 测试步骤

### 1. 后端测试
```bash
# 创建分类
POST /api/categories
{
  "userId": 1,
  "name": "餐饮",
  "type": "EXPENSE",
  "icon": "fork-knife",
  "remark": "食物相关支出"
}

# 获取用户分类
GET /api/categories/user/1

# 获取支出分类
GET /api/categories/user/1/type/EXPENSE

# 更新分类
PUT /api/categories/1
{
  "name": "餐饮费用",
  "remark": "更新后的备注"
}

# 删除分类
DELETE /api/categories/1
```

### 2. 前端测试
1. 登录系统
2. 进入"分类管理"页面，验证分类列表加载
3. 创建新分类，验证是否成功
4. 编辑分类，验证更新
5. 删除分类，验证删除
6. 进入"收支记录"页面，验证分类下拉框是否显示新创建的分类
7. 创建交易记录时选择分类，验证是否保存成功

### 3. 多用户隔离测试
1. 用户A创建分类"餐饮"
2. 用户B登录，验证看不到用户A的分类
3. 用户B创建自己的分类"交通"
4. 验证两个用户的分类完全隔离

## 性能优化

已在 `database/optimize-indexes.sql` 中添加复合索引：
```sql
ALTER TABLE categories ADD INDEX idx_user_category_type (user_id, type);
```

这个索引优化了按用户和类型查询分类的性能。

## 安全性

- ✅ 用户权限验证
- ✅ 多用户数据隔离
- ✅ 表单输入验证
- ✅ SQL 注入防护（使用 JPA）
- ✅ CSRF 防护（Spring Security）
