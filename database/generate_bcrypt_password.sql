-- 更新admin用户密码为 BCrypt 加密后的 "123456"
-- 原密码: 123456
-- BCrypt加密后: $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi

USE blog_db;

UPDATE user 
SET password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi'
WHERE username = 'admin';

-- 验证更新
SELECT id, username, nickname, password, role 
FROM user 
WHERE username = 'admin';
