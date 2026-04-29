-- 更新用户密码为BCrypt加密后的值
-- 原密码: admin123
-- BCrypt加密后: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl.jPidQXLO

USE blog_db;

UPDATE user 
SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl.jPidQXLO'
WHERE username = 'admin';

-- 验证更新
SELECT id, username, nickname, password, role 
FROM user 
WHERE username = 'admin';
