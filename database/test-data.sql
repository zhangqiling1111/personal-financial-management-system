-- 个人理财系统测试数据
-- 使用前请确保已执行 schema.sql 创建表结构

USE finance_db;

-- 清空现有数据（可选，谨慎使用）
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE loan_records;
-- TRUNCATE TABLE transactions;
-- TRUNCATE TABLE categories;
-- TRUNCATE TABLE accounts;
-- TRUNCATE TABLE users;
-- SET FOREIGN_KEY_CHECKS = 1;

-- 1. 插入测试用户
INSERT INTO users (username, password, real_name, email, phone, created_at, updated_at) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pQ0e', '管理员', 'admin@example.com', '13800138000', NOW(), NOW()),
('testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pQ0e', '测试用户', 'test@example.com', '13800138001', NOW(), NOW());

-- 注意：密码都是 123456（已加密）

-- 2. 插入账户数据（假设用户ID为1）
INSERT INTO accounts (user_id, name, type, balance, bank_name, card_number, status, remark, created_at, updated_at) VALUES
(1, '招商银行储蓄卡', 'BANK_CARD', 50000.00, '招商银行', '6225881234567890', 'ACTIVE', '主要储蓄账户', NOW(), NOW()),
(1, '建设银行信用卡', 'BANK_CARD', -2000.00, '建设银行', '6227001234567890', 'ACTIVE', '日常消费卡', NOW(), NOW()),
(1, '现金', 'CASH', 500.00, NULL, NULL, 'ACTIVE', '随身现金', NOW(), NOW()),
(1, '支付宝', 'E_WALLET', 3000.00, NULL, NULL, 'ACTIVE', '电子钱包', NOW(), NOW()),
(1, '微信钱包', 'E_WALLET', 1500.00, NULL, NULL, 'ACTIVE', '微信零钱', NOW(), NOW());

-- 3. 插入分类数据
-- 收入分类
INSERT INTO categories (user_id, name, type, parent_id, icon, remark, created_at) VALUES
(1, '工资', 'INCOME', NULL, NULL, '固定工资收入', NOW()),
(1, '兼职', 'INCOME', NULL, NULL, '兼职收入', NOW()),
(1, '投资', 'INCOME', NULL, NULL, '投资收益', NOW()),
(1, '奖金', 'INCOME', NULL, NULL, '奖金收入', NOW()),
(1, '其他收入', 'INCOME', NULL, NULL, '其他收入来源', NOW());

-- 支出分类
INSERT INTO categories (user_id, name, type, parent_id, icon, remark, created_at) VALUES
(1, '餐饮', 'EXPENSE', NULL, NULL, '餐饮支出', NOW()),
(1, '交通', 'EXPENSE', NULL, NULL, '交通出行', NOW()),
(1, '购物', 'EXPENSE', NULL, NULL, '购物消费', NOW()),
(1, '娱乐', 'EXPENSE', NULL, NULL, '娱乐休闲', NOW()),
(1, '医疗', 'EXPENSE', NULL, NULL, '医疗健康', NOW()),
(1, '教育', 'EXPENSE', NULL, NULL, '教育培训', NOW()),
(1, '住房', 'EXPENSE', NULL, NULL, '住房相关', NOW()),
(1, '其他支出', 'EXPENSE', NULL, NULL, '其他支出', NOW());

-- 子分类
INSERT INTO categories (user_id, name, type, parent_id, icon, remark, created_at) VALUES
(1, '外卖', 'EXPENSE', (SELECT id FROM categories WHERE name = '餐饮' AND user_id = 1 LIMIT 1), NULL, '外卖订餐', NOW()),
(1, '餐厅', 'EXPENSE', (SELECT id FROM categories WHERE name = '餐饮' AND user_id = 1 LIMIT 1), NULL, '餐厅就餐', NOW()),
(1, '打车', 'EXPENSE', (SELECT id FROM categories WHERE name = '交通' AND user_id = 1 LIMIT 1), NULL, '打车费用', NOW()),
(1, '地铁', 'EXPENSE', (SELECT id FROM categories WHERE name = '交通' AND user_id = 1 LIMIT 1), NULL, '地铁出行', NOW()),
(1, '网购', 'EXPENSE', (SELECT id FROM categories WHERE name = '购物' AND user_id = 1 LIMIT 1), NULL, '网络购物', NOW()),
(1, '实体店', 'EXPENSE', (SELECT id FROM categories WHERE name = '购物' AND user_id = 1 LIMIT 1), NULL, '实体店购物', NOW());

-- 4. 插入收支记录（最近3个月的数据）
-- 收入记录
INSERT INTO transactions (user_id, account_id, category_id, type, amount, transaction_time, remark, created_at) VALUES
-- 1月份收入
(1, 1, (SELECT id FROM categories WHERE name = '工资' AND user_id = 1 LIMIT 1), 'INCOME', 12000.00, '2024-01-05 09:00:00', '1月工资', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '奖金' AND user_id = 1 LIMIT 1), 'INCOME', 5000.00, '2024-01-20 10:00:00', '年终奖', NOW()),
-- 2月份收入
(1, 1, (SELECT id FROM categories WHERE name = '工资' AND user_id = 1 LIMIT 1), 'INCOME', 12000.00, '2024-02-05 09:00:00', '2月工资', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '兼职' AND user_id = 1 LIMIT 1), 'INCOME', 2000.00, '2024-02-15 14:00:00', '兼职收入', NOW()),
-- 3月份收入
(1, 1, (SELECT id FROM categories WHERE name = '工资' AND user_id = 1 LIMIT 1), 'INCOME', 12000.00, '2024-03-05 09:00:00', '3月工资', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '投资' AND user_id = 1 LIMIT 1), 'INCOME', 1500.00, '2024-03-25 15:00:00', '投资收益', NOW());

-- 支出记录
INSERT INTO transactions (user_id, account_id, category_id, type, amount, transaction_time, remark, created_at) VALUES
-- 1月份支出
(1, 1, (SELECT id FROM categories WHERE name = '外卖' AND user_id = 1 LIMIT 1), 'EXPENSE', 35.00, '2024-01-10 12:30:00', '午餐外卖', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '外卖' AND user_id = 1 LIMIT 1), 'EXPENSE', 28.00, '2024-01-11 12:30:00', '午餐外卖', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '餐厅' AND user_id = 1 LIMIT 1), 'EXPENSE', 120.00, '2024-01-15 19:00:00', '晚餐聚餐', NOW()),
(1, 4, (SELECT id FROM categories WHERE name = '打车' AND user_id = 1 LIMIT 1), 'EXPENSE', 25.00, '2024-01-12 08:30:00', '上班打车', NOW()),
(1, 4, (SELECT id FROM categories WHERE name = '地铁' AND user_id = 1 LIMIT 1), 'EXPENSE', 6.00, '2024-01-13 08:00:00', '地铁出行', NOW()),
(1, 2, (SELECT id FROM categories WHERE name = '网购' AND user_id = 1 LIMIT 1), 'EXPENSE', 299.00, '2024-01-18 20:00:00', '购买衣服', NOW()),
(1, 2, (SELECT id FROM categories WHERE name = '网购' AND user_id = 1 LIMIT 1), 'EXPENSE', 599.00, '2024-01-20 21:00:00', '购买电子产品', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '娱乐' AND user_id = 1 LIMIT 1), 'EXPENSE', 88.00, '2024-01-25 20:00:00', '看电影', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '医疗' AND user_id = 1 LIMIT 1), 'EXPENSE', 150.00, '2024-01-28 10:00:00', '买药', NOW()),

-- 2月份支出
(1, 1, (SELECT id FROM categories WHERE name = '外卖' AND user_id = 1 LIMIT 1), 'EXPENSE', 32.00, '2024-02-05 12:30:00', '午餐外卖', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '外卖' AND user_id = 1 LIMIT 1), 'EXPENSE', 45.00, '2024-02-08 12:30:00', '午餐外卖', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '餐厅' AND user_id = 1 LIMIT 1), 'EXPENSE', 180.00, '2024-02-14 19:30:00', '情人节晚餐', NOW()),
(1, 4, (SELECT id FROM categories WHERE name = '打车' AND user_id = 1 LIMIT 1), 'EXPENSE', 30.00, '2024-02-10 08:30:00', '上班打车', NOW()),
(1, 4, (SELECT id FROM categories WHERE name = '地铁' AND user_id = 1 LIMIT 1), 'EXPENSE', 6.00, '2024-02-12 08:00:00', '地铁出行', NOW()),
(1, 2, (SELECT id FROM categories WHERE name = '网购' AND user_id = 1 LIMIT 1), 'EXPENSE', 199.00, '2024-02-15 20:00:00', '购买日用品', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '娱乐' AND user_id = 1 LIMIT 1), 'EXPENSE', 120.00, '2024-02-20 19:00:00', 'KTV', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '教育' AND user_id = 1 LIMIT 1), 'EXPENSE', 500.00, '2024-02-22 10:00:00', '在线课程', NOW()),

-- 3月份支出
(1, 1, (SELECT id FROM categories WHERE name = '外卖' AND user_id = 1 LIMIT 1), 'EXPENSE', 38.00, '2024-03-05 12:30:00', '午餐外卖', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '外卖' AND user_id = 1 LIMIT 1), 'EXPENSE', 42.00, '2024-03-08 12:30:00', '午餐外卖', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '餐厅' AND user_id = 1 LIMIT 1), 'EXPENSE', 150.00, '2024-03-10 19:00:00', '晚餐聚餐', NOW()),
(1, 4, (SELECT id FROM categories WHERE name = '打车' AND user_id = 1 LIMIT 1), 'EXPENSE', 28.00, '2024-03-12 08:30:00', '上班打车', NOW()),
(1, 4, (SELECT id FROM categories WHERE name = '地铁' AND user_id = 1 LIMIT 1), 'EXPENSE', 6.00, '2024-03-15 08:00:00', '地铁出行', NOW()),
(1, 2, (SELECT id FROM categories WHERE name = '网购' AND user_id = 1 LIMIT 1), 'EXPENSE', 399.00, '2024-03-18 20:00:00', '购买书籍', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '娱乐' AND user_id = 1 LIMIT 1), 'EXPENSE', 200.00, '2024-03-20 20:00:00', '游戏充值', NOW()),
(1, 1, (SELECT id FROM categories WHERE name = '住房' AND user_id = 1 LIMIT 1), 'EXPENSE', 2500.00, '2024-03-25 09:00:00', '房租', NOW());

-- 5. 插入借贷记录
INSERT INTO loan_records (user_id, account_id, type, counterparty, amount, interest_rate, loan_date, due_date, status, repaid_amount, remark, created_at, updated_at) VALUES
-- 借出记录
(1, 1, 'LEND', '张三', 5000.00, 0.00, '2024-01-10', '2024-06-10', 'UNPAID', 0.00, '借给朋友', NOW(), NOW()),
(1, 1, 'LEND', '李四', 3000.00, 5.00, '2024-02-15', '2024-05-15', 'PARTIAL', 1000.00, '部分还款', NOW(), NOW()),
(1, 1, 'LEND', '王五', 2000.00, 0.00, '2024-03-01', '2024-04-01', 'PAID', 2000.00, '已还清', NOW(), NOW()),

-- 借入记录
(1, 1, 'BORROW', '赵六', 8000.00, 0.00, '2024-01-20', '2024-07-20', 'UNPAID', 0.00, '向朋友借款', NOW(), NOW()),
(1, 1, 'BORROW', '钱七', 5000.00, 3.00, '2024-02-10', '2024-08-10', 'PARTIAL', 2000.00, '部分还款', NOW(), NOW());

-- 更新账户余额（根据收支记录计算）
-- 注意：这里只是示例，实际应该通过事务自动更新
UPDATE accounts SET balance = 50000.00 + 
    (SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE account_id = 1 AND type = 'INCOME') -
    (SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE account_id = 1 AND type = 'EXPENSE')
WHERE id = 1;

-- 显示插入的数据统计
SELECT 'Users' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'Accounts', COUNT(*) FROM accounts
UNION ALL
SELECT 'Categories', COUNT(*) FROM categories
UNION ALL
SELECT 'Transactions', COUNT(*) FROM transactions
UNION ALL
SELECT 'Loan Records', COUNT(*) FROM loan_records;

SELECT 'Test data inserted successfully!' as message;

