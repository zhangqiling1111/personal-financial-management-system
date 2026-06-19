-- 检查用户是否存在
USE finance_db;

-- 查看所有用户
SELECT id, username, real_name, email, phone, created_at FROM users;

-- 查看admin1用户
SELECT id, username, real_name, email, phone, created_at, 
       LENGTH(password) as password_length 
FROM users WHERE username = 'admin1';

-- 如果用户不存在，可以通过以下方式创建（但密码需要BCrypt加密）
-- 建议通过前端注册功能创建用户

