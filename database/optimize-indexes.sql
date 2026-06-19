-- 数据库优化脚本 - 添加复合索引以提高查询性能

USE finance_db;

-- 为accounts表添加复合索引（user_id + status）
ALTER TABLE accounts ADD INDEX idx_user_status (user_id, status);

-- 为transactions表添加复合索引（user_id + transaction_time）
ALTER TABLE transactions ADD INDEX idx_user_time (user_id, transaction_time);

-- 为transactions表添加复合索引（user_id + type）
ALTER TABLE transactions ADD INDEX idx_user_type (user_id, type);

-- 为categories表添加复合索引（user_id + type）
ALTER TABLE categories ADD INDEX idx_user_category_type (user_id, type);

-- 为loan_records表添加复合索引（user_id + status）
ALTER TABLE loan_records ADD INDEX idx_user_loan_status (user_id, status);

-- 为loan_records表添加复合索引（user_id + due_date）
ALTER TABLE loan_records ADD INDEX idx_user_due_date (user_id, due_date);

-- 验证索引是否创建成功
SHOW INDEX FROM accounts;
SHOW INDEX FROM transactions;
SHOW INDEX FROM categories;
SHOW INDEX FROM loan_records;
