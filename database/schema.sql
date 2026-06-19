-- 个人理财系统数据库设计
-- 创建数据库
CREATE DATABASE IF NOT EXISTS finance_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE finance_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 账户表
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '账户名称',
    type VARCHAR(20) NOT NULL COMMENT '账户类型：BANK_CARD/CASH/E_WALLET/INVESTMENT',
    balance DECIMAL(15,2) DEFAULT 0.00 COMMENT '余额',
    bank_name VARCHAR(50) COMMENT '银行名称',
    card_number VARCHAR(30) COMMENT '卡号',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/FROZEN/CLOSED',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户表';

-- 分类表
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    type VARCHAR(10) NOT NULL COMMENT '类型：INCOME/EXPENSE',
    parent_id BIGINT COMMENT '父分类ID',
    icon VARCHAR(200) COMMENT '图标',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 收支记录表
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    account_id BIGINT NOT NULL COMMENT '账户ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    type VARCHAR(10) NOT NULL COMMENT '类型：INCOME/EXPENSE',
    amount DECIMAL(15,2) NOT NULL COMMENT '金额',
    transaction_time DATETIME NOT NULL COMMENT '交易时间',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_account_id (account_id),
    INDEX idx_category_id (category_id),
    INDEX idx_transaction_time (transaction_time),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收支记录表';

-- 借贷记录表
CREATE TABLE IF NOT EXISTS loan_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    account_id BIGINT COMMENT '关联账户ID',
    transaction_id BIGINT COMMENT '关联交易ID',
    type VARCHAR(10) NOT NULL COMMENT '类型：LEND/BORROW',
    counterparty VARCHAR(50) NOT NULL COMMENT '对方（借款人/出借人）',
    amount DECIMAL(15,2) NOT NULL COMMENT '金额',
    interest_rate DECIMAL(5,2) COMMENT '利率（百分比）',
    loan_date DATE NOT NULL COMMENT '借款日期',
    due_date DATE NOT NULL COMMENT '还款日期',
    status VARCHAR(20) DEFAULT 'UNPAID' COMMENT '状态：UNPAID/PARTIAL/PAID/OVERDUE',
    repaid_amount DECIMAL(15,2) DEFAULT 0.00 COMMENT '已还金额',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL,
    FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借贷记录表';

-- 插入默认分类数据（示例）
INSERT INTO categories (user_id, name, type, parent_id) VALUES
(1, '工资', 'INCOME', NULL),
(1, '兼职', 'INCOME', NULL),
(1, '投资', 'INCOME', NULL),
(1, '餐饮', 'EXPENSE', NULL),
(1, '交通', 'EXPENSE', NULL),
(1, '购物', 'EXPENSE', NULL),
(1, '外卖', 'EXPENSE', (SELECT id FROM categories WHERE name = '餐饮' LIMIT 1)),
(1, '打车', 'EXPENSE', (SELECT id FROM categories WHERE name = '交通' LIMIT 1));

