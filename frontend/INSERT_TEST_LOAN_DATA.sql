-- 插入测试借贷数据
-- 根据你的数据库表结构调整字段名

-- 假设表名为 loan_record，字段如下：
-- id, user_id, type, counterparty, amount, interest_rate, loan_date, due_date, status, remark, account_id, created_at, updated_at

INSERT INTO loan_record (user_id, type, counterparty, amount, interest_rate, loan_date, due_date, status, remark, account_id, created_at, updated_at) VALUES
(1, 'LEND', '张三', 5000.00, 0.05, '2024-11-01', '2024-12-01', 'UNPAID', '借给张三的钱', 1, NOW(), NOW()),
(1, 'BORROW', '李四', 3000.00, 0.03, '2024-10-15', '2024-11-15', 'PARTIAL', '从李四借的钱', 2, NOW(), NOW()),
(1, 'LEND', '王五', 10000.00, 0.08, '2024-09-01', '2024-12-01', 'PAID', '借给王五的钱', 1, NOW(), NOW()),
(1, 'BORROW', '赵六', 2000.00, 0.02, '2024-11-10', '2024-11-20', 'OVERDUE', '从赵六借的钱', 3, NOW(), NOW());

-- 如果表结构不同，请根据实际情况调整
-- 主要字段说明：
-- user_id: 用户ID（对应前端查询的用户ID）
-- type: 借贷类型（LEND=借出，BORROW=借入）
-- counterparty: 对方名称
-- amount: 金额
-- interest_rate: 利率
-- loan_date: 借贷日期
-- due_date: 还款日期
-- status: 状态（UNPAID=未还，PARTIAL=部分还，PAID=已还，OVERDUE=逾期）
-- remark: 备注
-- account_id: 账户ID
