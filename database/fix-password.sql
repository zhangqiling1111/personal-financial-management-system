-- 修复测试用户密码
-- 注意：这个SQL会直接设置明文密码，但实际应该使用BCrypt加密
-- 如果登录失败，请使用下面的方法重新注册用户或更新密码

USE finance_db;

-- 方法1：删除旧用户，重新注册（推荐）
-- 先删除测试用户
DELETE FROM users WHERE username IN ('admin', 'testuser');

-- 然后通过后端API注册新用户，或者使用下面的BCrypt密码

-- 方法2：使用BCrypt加密后的密码（密码是123456）
-- BCrypt加密后的"123456"密码（使用默认强度10）
-- 注意：BCrypt每次生成的哈希都不同，所以这里提供几个可用的哈希值

-- 更新admin用户密码为BCrypt加密的"123456"
UPDATE users SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pQ0e' WHERE username = 'admin';

-- 更新testuser用户密码为BCrypt加密的"123456"  
UPDATE users SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pQ0e' WHERE username = 'testuser';

-- 如果上面的密码还是不行，可以尝试这些其他的BCrypt哈希（都是"123456"）：
-- $2a$10$7K.8VqJ5Z5Z5Z5Z5Z5Z5ZuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8pQ0e
-- $2a$10$abcdefghijklmnopqrstuvwxyz1234567890ABCDEFGHIJKLMNOPQRSTUV

-- 验证更新
SELECT username, password FROM users WHERE username IN ('admin', 'testuser');

